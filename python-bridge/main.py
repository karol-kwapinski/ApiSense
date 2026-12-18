from datetime import datetime, timezone
import json
from pathlib import Path
import wave
import httpx
from pydantic import ValidationError

from api_client import ApiClient
from config import settings
from dsp import analyze_hive_sound
from models import AudioStartFrame, EventFrame, HiveDataFrame, OutdoorDataFrame
from serial_client import SerialClient

def save_pcm_as_wav(
    pcm_bytes: bytes, out_path: Path, sample_rate: int, channels: int, bits: int
) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(out_path), "wb") as wf:
        wf.setnchannels(channels)
        wf.setsampwidth(bits // 8)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm_bytes)

def get_season_for_dt(dt: datetime) -> str:
    return "ZIMA" if (dt.month >= 10 or dt.month <= 3) else "LATO"

def main() -> None:
    api = ApiClient(settings.api_base_url)
    client = SerialClient(settings.serial_port, settings.serial_baud)
    client.connect()

    last_race_by_hive: dict[int, str] = {}

    try:
        while True:
            line = client.read_line()
            if not line or ";" not in line:
                continue

            prefix, json_part = line.split(";", 1)
            try:
                payload = json.loads(json_part)
            except json.JSONDecodeError as exc:
                print(f"[WARN] Uszkodzony JSON ({prefix}): {exc}")
                continue

            now = datetime.now(timezone.utc)

            try:
                if prefix == "DATA":
                    mode = payload.get("mode")
                    if mode == "HIVE":
                        frame = HiveDataFrame.model_validate(payload)
                        last_race_by_hive[frame.device_id] = frame.race
                        resp = api.send_hive_measurement(frame, now)
                        print(
                            f"[HIVE #{frame.device_id}] id={resp['id']} | "
                            f"T={frame.temp}°C H={frame.hum}% | {frame.st_all}"
                        )
                    elif mode == "OUTDOOR":
                        frame = OutdoorDataFrame.model_validate(payload)
                        resp = api.send_outdoor_measurement(frame, now)
                        print(
                            f"[OUTDOOR #{frame.device_id}] id={resp['id']} | "
                            f"T={frame.temp}°C PM2.5={frame.pm25} | {frame.st_air}"
                        )

                elif prefix == "AUDIO_START":
                    meta = AudioStartFrame.model_validate(payload)
                    print(
                        f"[AUDIO] Ul #{meta.device_id} - odbieranie "
                        f"{meta.bytes} B ({meta.sample_rate} Hz)..."
                    )
                    pcm = client.read_exact_bytes(meta.bytes)

                    rel_path = (
                        Path(f"hive_{meta.device_id}")
                        / now.strftime("%Y-%m")
                        / f"audio_{now.strftime('%Y%m%d_%H%M%S')}.wav"
                    )
                    full_path = settings.audio_dir / rel_path
                    save_pcm_as_wav(
                        pcm, full_path, meta.sample_rate, meta.channels, meta.bits
                    )

                    result = analyze_hive_sound(full_path, now)
                    race = last_race_by_hive.get(meta.device_id, "A. m. carnica")
                    resp = api.send_audio_analysis(
                        hive_id=meta.device_id,
                        race=race,
                        season=get_season_for_dt(now),
                        wav_file_path=rel_path.as_posix(),
                        result=result,
                        recorded_at=now,
                    )
                    print(
                        f"[AUDIO] Ul #{meta.device_id} | id={resp['id']} | "
                        f"{result.conclusion} -> STATUS:{result.alert_code}"
                    )
                    client.send_command(f"STATUS:{result.alert_code}")

                elif prefix == "EVENT":
                    event = EventFrame.model_validate(payload)
                    resp = api.send_event(event, now)
                    print(
                        f"[EVENT] {event.mode} #{event.device_id} | "
                        f"{event.type}: {event.desc} (id={resp['id']})"
                    )

                elif prefix == "CONFIG":
                    if payload.get("mode") == "HIVE" and "device_id" in payload and "race" in payload:
                        last_race_by_hive[int(payload["device_id"])] = str(payload["race"])
                    print(f"[CONFIG] {payload}")

            except (ValidationError, TimeoutError, httpx.HTTPError) as exc:
                print(f"[WARN] Błąd przetwarzania {prefix}: {exc}")

    except KeyboardInterrupt:
        print("\nZamykanie python-bridge...")
    finally:
        client.close()
        api.close()

if __name__ == "__main__":
    main()