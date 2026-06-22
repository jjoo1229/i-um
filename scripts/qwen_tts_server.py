from __future__ import annotations

import hashlib
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse

import soundfile as sf
import torch
from qwen_tts import Qwen3TTSModel


ROOT_DIR = Path(__file__).resolve().parents[1]
MODEL_DIR = ROOT_DIR / "models" / "Qwen3-TTS-12Hz-1.7B-CustomVoice"
OUTPUT_DIR = ROOT_DIR / "output" / "qwen_tts_cache"
HOST = "0.0.0.0"
PORT = 8766

_model: Qwen3TTSModel | None = None
_device_map: str | None = None
_dtype: torch.dtype | None = None


def load_model() -> Qwen3TTSModel:
    global _model, _device_map, _dtype
    if _model is not None:
        return _model

    if torch.cuda.is_available():
        _device_map = "cuda:0"
        _dtype = torch.bfloat16
    else:
        _device_map = "cpu"
        _dtype = torch.float32

    _model = Qwen3TTSModel.from_pretrained(
        str(MODEL_DIR),
        device_map=_device_map,
        dtype=_dtype,
    )
    return _model


def synthesize(text: str) -> Path:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    key = hashlib.sha256(text.encode("utf-8")).hexdigest()[:24]
    output_file = OUTPUT_DIR / f"{key}.wav"
    if output_file.is_file():
        return output_file

    wavs, sample_rate = load_model().generate_custom_voice(
        text=text,
        language="Korean",
        speaker="Sohee",
        instruct="차분하고 따뜻한 미술관 도슨트처럼, 또박또박 자연스럽게 설명해줘.",
    )
    sf.write(output_file, wavs[0], sample_rate)
    return output_file


class QwenTtsHandler(BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        if urlparse(self.path).path != "/health":
            self.send_error(404)
            return
        payload = {
            "status": "ok",
            "modelDir": str(MODEL_DIR),
            "device": _device_map or ("cuda:0" if torch.cuda.is_available() else "cpu"),`r`n            "torch": torch.__version__,`r`n            "cudaAvailable": str(torch.cuda.is_available()),`r`n            "cudaVersion": str(torch.version.cuda),
        }
        self._send_json(payload)

    def do_POST(self) -> None:
        if urlparse(self.path).path != "/tts":
            self.send_error(404)
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))
            payload = json.loads(self.rfile.read(length).decode("utf-8"))
            text = str(payload.get("text", "")).strip()
            if not text:
                self.send_error(400, "text is required")
                return

            wav_file = synthesize(text)
            data = wav_file.read_bytes()
            self.send_response(200)
            self.send_header("Content-Type", "audio/wav")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
        except Exception as exc:
            self.send_error(500, str(exc))

    def log_message(self, format: str, *args: object) -> None:
        print(f"{self.address_string()} - {format % args}")

    def _send_json(self, payload: dict[str, str]) -> None:
        data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


def main() -> None:
    if not MODEL_DIR.is_dir():
        raise SystemExit(f"Model directory not found: {MODEL_DIR}")
    server = ThreadingHTTPServer((HOST, PORT), QwenTtsHandler)
    print(f"Qwen TTS server listening on http://{HOST}:{PORT}")
    print("POST /tts with JSON: {\"text\":\"...\"}")
    server.serve_forever()


if __name__ == "__main__":
    main()
