from dataclasses import dataclass
from pathlib import Path
import os
from dotenv import load_dotenv

load_dotenv()

@dataclass(frozen=True)
class Settings:
    serial_port: str = os.getenv("SERIAL_PORT")
    api_base_url: str = os.getenv("API_BASE_URL").rstrip("/")
    serial_baud: int = int(os.getenv("SERIAL_BAUD"))
    audio_dir: Path = Path(os.getenv("AUDIO_STORAGE_DIR"))

settings = Settings()