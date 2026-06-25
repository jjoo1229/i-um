from pathlib import Path

import soundfile as sf
import torch
from qwen_tts import Qwen3TTSModel


ROOT_DIR = Path(__file__).resolve().parents[1]
MODEL_DIR = ROOT_DIR / "models" / "Qwen3-TTS-12Hz-1.7B-CustomVoice"
OUTPUT_DIR = ROOT_DIR / "output"
OUTPUT_FILE = OUTPUT_DIR / "qwen_tts_test.wav"


def main() -> None:
    OUTPUT_DIR.mkdir(exist_ok=True)

    if torch.cuda.is_available():
        device_map = "cuda:0"
        dtype = torch.bfloat16
    else:
        device_map = "cpu"
        dtype = torch.float32

    model = Qwen3TTSModel.from_pretrained(
        str(MODEL_DIR),
        device_map=device_map,
        dtype=dtype,
    )

    wavs, sample_rate = model.generate_custom_voice(
        text="안녕하세요. 아이움 미술관 도슨트입니다. 이 작품은 따뜻한 빛과 섬세한 붓터치가 인상적인 작품입니다.",
        language="Korean",
        speaker="Sohee",
        instruct="차분하고 따뜻한 미술관 도슨트처럼, 또박또박 자연스럽게 설명해줘.",
    )

    sf.write(OUTPUT_FILE, wavs[0], sample_rate)
    print(f"Saved: {OUTPUT_FILE}")


if __name__ == "__main__":
    main()
