from datetime import datetime
import httpx

from models import AudioAnalysisResult, EventFrame, HiveDataFrame, OutdoorDataFrame

class ApiClient:
    def __init__(self, base_url: str, timeout: float = 10.0):
        self.client = httpx.Client(base_url=base_url, timeout=timeout)

    def send_hive_measurement(self, frame: HiveDataFrame, recorded_at: datetime) -> dict:
        payload = {
            "hiveId": frame.device_id,
            "timestamp": recorded_at.isoformat(),
            "arduinoUptimeS": frame.uptime_s,
            "tempC": frame.temp,
            "humidityPct": frame.hum,
            "pressureHpa": frame.pres,
            "statusTemp": frame.st_temp,
            "statusHumidity": frame.st_hum,
            "statusPressure": frame.st_pres,
            "statusOverall": frame.st_all,
            "beeRace": frame.race,
            "season": frame.season,
        }
        resp = self.client.post("/measurements/sensor", json=payload)
        resp.raise_for_status()
        return resp.json()

    def send_audio_analysis(
        self,
        hive_id: int,
        race: str,
        season: str,
        wav_file_path: str,
        result: AudioAnalysisResult,
        recorded_at: datetime,
    ) -> dict:
        payload = {
            "hiveId": hive_id,
            "timestamp": recorded_at.isoformat(),
            "fileName": wav_file_path,
            "beeRace": race,
            "season": season,
            "energyVentilation": result.e_ventilation,
            "energyDrone": result.e_drone,
            "energyQueen": result.e_queen,
            "energyHiss": result.e_hiss,
            "peakFreq": result.peak_freq_hz,
            "conclusion": result.conclusion,
            "alertCode": result.alert_code,
        }
        resp = self.client.post("/measurements/audio", json=payload)
        resp.raise_for_status()
        return resp.json()

    def send_outdoor_measurement(self, frame: OutdoorDataFrame, recorded_at: datetime) -> dict:
        payload = {
            "deviceId": frame.device_id,
            "timestamp": recorded_at.isoformat(),
            "uptimeS": frame.uptime_s,
            "tempC": frame.temp,
            "humidityPct": frame.hum,
            "pressureHpa": frame.pres,
            "pm25": frame.pm25,
            "pm10": frame.pm10,
            "statusWeather": frame.st_weather,
            "statusAir": frame.st_air,
            "season": frame.season,
        }
        resp = self.client.post("/measurements/outdoor", json=payload)
        resp.raise_for_status()
        return resp.json()

    def send_event(self, frame: EventFrame, recorded_at: datetime) -> dict:
        payload = {
            "mode": frame.mode,
            "deviceId": frame.device_id,
            "timestamp": recorded_at.isoformat(),
            "type": frame.type,
            "description": frame.desc,
        }
        resp = self.client.post("/events", json=payload)
        resp.raise_for_status()
        return resp.json()

    def close(self) -> None:
        self.client.close()