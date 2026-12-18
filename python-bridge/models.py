from typing import Literal, Optional
from pydantic import BaseModel, Field

class HiveDataFrame(BaseModel):
    mode: Literal["HIVE"]
    device_id: int = Field(ge=1)
    uptime_s: int = Field(ge=0)
    temp: Optional[float] = Field(default=None, ge=-40.0, le=85.0)
    hum: Optional[float] = Field(default=None, ge=0.0, le=100.0)
    pres: Optional[float] = Field(default=None, ge=800.0, le=1150.0)
    st_temp: str
    st_hum: str
    st_pres: str
    st_all: str
    race: str
    season: Literal["ZIMA", "LATO"]

class OutdoorDataFrame(BaseModel):
    mode: Literal["OUTDOOR"]
    device_id: int = Field(ge=1)
    uptime_s: int = Field(ge=0)
    temp: Optional[float] = Field(default=None, ge=-40.0, le=85.0)
    hum: Optional[float] = Field(default=None, ge=0.0, le=100.0)
    pres: Optional[float] = Field(default=None, ge=800.0, le=1150.0)
    pm25: Optional[float] = Field(default=None, ge=0.0, le=1000.0)
    pm10: Optional[float] = Field(default=None, ge=0.0, le=2000.0)
    st_weather: str
    st_air: str
    season: Literal["ZIMA", "LATO"]

class EventFrame(BaseModel):
    mode: Literal["HIVE", "OUTDOOR"]
    device_id: int = Field(ge=1)
    type: str
    desc: str

class AudioStartFrame(BaseModel):
    device_id: int = Field(ge=1)
    sample_rate: int = Field(default=16000, ge=8000, le=48000)
    channels: int = Field(default=1, ge=1, le=2)
    bits: Literal[16] = 16
    bytes: int = Field(gt=0, le=10_000_000)

class AudioAnalysisResult(BaseModel):
    e_ventilation: float
    e_drone: float
    e_queen: float
    e_hiss: float
    peak_freq_hz: float
    conclusion: str
    alert_code: Literal["OK", "WARBLE", "HISS"]