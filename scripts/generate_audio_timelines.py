import argparse
import json
import math
import re
import subprocess
from pathlib import Path

import librosa
import numpy as np
import soundfile as sf


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_AUDIO_DIR = ROOT / "backend" / "uploads" / "audio"
DEFAULT_OUTPUT_DIR = ROOT / "backend" / "uploads" / "audio-timelines"


def fetch_audio_guides(container: str, database: str, user: str) -> list[dict]:
    query = """
        select coalesce(json_agg(row_to_json(t))::text, '[]')
        from (
            select
                id,
                artwork_id as "artworkId",
                lower(mode) as mode,
                voice,
                script,
                audio_url as "audioUrl",
                duration_ms as "durationMs"
            from artwork_audio_guide
            order by artwork_id
        ) t;
    """
    result = subprocess.run(
        ["docker", "exec", container, "psql", "-U", user, "-d", database, "-t", "-A", "-c", query],
        check=True,
        capture_output=True,
        text=True,
        encoding="utf-8",
    )
    return json.loads(result.stdout.strip() or "[]")


def split_script(script: str) -> list[str]:
    normalized = re.sub(r"\s+", " ", script).strip()
    if not normalized:
        return []
    chunks = re.split(r"(?<=[.!?。！？])\s+", normalized)
    chunks = [chunk.strip() for chunk in chunks if chunk.strip()]
    return chunks or [normalized]


def speech_regions(audio: np.ndarray, sample_rate: int) -> list[tuple[int, int]]:
    frame_length = 2048
    hop_length = 512
    rms = librosa.feature.rms(y=audio, frame_length=frame_length, hop_length=hop_length)[0]
    if len(rms) == 0:
        return [(0, int(len(audio) / sample_rate * 1000))]

    threshold = max(float(np.quantile(rms, 0.25)) * 2.5, float(np.max(rms)) * 0.035)
    speech = rms > threshold
    times = librosa.frames_to_time(np.arange(len(rms)), sr=sample_rate, hop_length=hop_length)
    frame_ms = np.round(times * 1000).astype(int)

    regions: list[tuple[int, int]] = []
    start = None
    for index, is_speech in enumerate(speech):
        if is_speech and start is None:
            start = int(frame_ms[index])
        elif not is_speech and start is not None:
            end = int(frame_ms[index])
            if end - start >= 180:
                regions.append((start, end))
            start = None
    if start is not None:
        regions.append((start, int(len(audio) / sample_rate * 1000)))

    if not regions:
        return [(0, int(len(audio) / sample_rate * 1000))]

    merged: list[tuple[int, int]] = []
    for start_ms, end_ms in regions:
        if merged and start_ms - merged[-1][1] <= 360:
            merged[-1] = (merged[-1][0], end_ms)
        else:
            merged.append((start_ms, end_ms))

    return [(start_ms, end_ms) for start_ms, end_ms in merged if end_ms - start_ms >= 250] or merged


def cumulative_speech_to_absolute(regions: list[tuple[int, int]], target_ms: float) -> int:
    remaining = target_ms
    for start_ms, end_ms in regions:
        length = end_ms - start_ms
        if remaining <= length:
            return int(round(start_ms + remaining))
        remaining -= length
    return regions[-1][1]


def build_timeline(script: str, audio_path: Path, duration_hint_ms: int | None) -> dict:
    sentences = split_script(script)
    audio, sample_rate = sf.read(audio_path, always_2d=False)
    if audio.ndim > 1:
        audio = np.mean(audio, axis=1)
    audio = audio.astype(np.float32)

    actual_duration_ms = int(round(len(audio) / sample_rate * 1000))
    duration_ms = actual_duration_ms or duration_hint_ms or 0
    regions = speech_regions(audio, sample_rate)
    total_speech_ms = sum(end_ms - start_ms for start_ms, end_ms in regions)

    weights = [max(1, sum(1 for char in sentence if char.isalnum() or ord(char) > 127)) for sentence in sentences]
    total_weight = sum(weights) or 1
    cumulative = 0
    segments = []
    for index, sentence in enumerate(sentences):
        start_speech = total_speech_ms * cumulative / total_weight
        cumulative += weights[index]
        end_speech = total_speech_ms * cumulative / total_weight
        start_ms = cumulative_speech_to_absolute(regions, start_speech)
        end_ms = cumulative_speech_to_absolute(regions, end_speech)
        if index == 0:
            start_ms = max(0, start_ms - 80)
        if index == len(sentences) - 1:
            end_ms = min(duration_ms, end_ms + 120)
        segments.append(
            {
                "index": index,
                "startMs": int(max(0, min(start_ms, duration_ms))),
                "endMs": int(max(start_ms + 120, min(end_ms, duration_ms))),
                "text": sentence,
            }
        )

    return {
        "durationMs": duration_ms,
        "generator": "energy-draft-v1",
        "needsReview": True,
        "speechRegions": [{"startMs": start, "endMs": end} for start, end in regions],
        "segments": segments,
    }


def audio_filename(audio_url: str, artwork_id: str, mode: str) -> str:
    filename = audio_url.rstrip("/").split("/")[-1]
    return filename or f"{artwork_id}-{mode}.wav"


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate draft audio timelines from DB scripts and local WAV files.")
    parser.add_argument("--container", default="ium-postgres")
    parser.add_argument("--database", default="ium")
    parser.add_argument("--user", default="ium")
    parser.add_argument("--audio-dir", type=Path, default=DEFAULT_AUDIO_DIR)
    parser.add_argument("--output-dir", type=Path, default=DEFAULT_OUTPUT_DIR)
    args = parser.parse_args()

    args.output_dir.mkdir(parents=True, exist_ok=True)
    guides = fetch_audio_guides(args.container, args.database, args.user)
    index = []
    for guide in guides:
        artwork_id = guide["artworkId"]
        mode = guide["mode"]
        filename = audio_filename(guide["audioUrl"], artwork_id, mode)
        audio_path = args.audio_dir / filename
        if not audio_path.exists():
            print(f"skip missing audio: {audio_path}")
            continue

        timeline = build_timeline(guide["script"], audio_path, guide.get("durationMs"))
        timeline.update(
            {
                "audioGuideId": guide["id"],
                "artworkId": artwork_id,
                "mode": mode,
                "voice": guide["voice"],
                "audioFile": filename,
            }
        )
        output_path = args.output_dir / f"{artwork_id}-{mode}.timeline.json"
        output_path.write_text(json.dumps(timeline, ensure_ascii=False, indent=2), encoding="utf-8")
        index.append(
            {
                "artworkId": artwork_id,
                "mode": mode,
                "timelineFile": output_path.name,
                "segments": len(timeline["segments"]),
                "durationMs": timeline["durationMs"],
            }
        )
        print(f"wrote {output_path} ({len(timeline['segments'])} segments)")

    (args.output_dir / "index.json").write_text(json.dumps(index, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"wrote {args.output_dir / 'index.json'}")


if __name__ == "__main__":
    main()
