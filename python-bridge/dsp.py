from datetime import datetime
from pathlib import Path
import wave
import numpy as np
import scipy.signal

from models import AudioAnalysisResult

MIN_ENERGY_THRESHOLD = 1e-8
MIN_QUEEN_ABS_ENERGY = 2e-7

def analyze_hive_sound(wav_path: Path, recorded_at: datetime) -> AudioAnalysisResult:
    is_winter = recorded_at.month >= 10 or recorded_at.month <= 3

    with wave.open(str(wav_path), "rb") as wf:
        framerate = wf.getframerate()
        raw_frames = wf.readframes(wf.getnframes())
        wave_data = np.frombuffer(raw_frames, dtype=np.int16)

    if wave_data.size == 0:
        return AudioAnalysisResult(
            e_ventilation=0.0,
            e_drone=0.0,
            e_queen=0.0,
            e_hiss=0.0,
            peak_freq_hz=0.0,
            conclusion="Spokoj (Brak probek)",
            alert_code="OK",
        )

    data_normalized = wave_data.astype(np.float64) / 32768.0
    nperseg = min(1024, data_normalized.size)
    freqs, psd = scipy.signal.welch(data_normalized, framerate, nperseg=nperseg)

    e_vent = float(np.sum(psd[(freqs >= 121) & (freqs <= 174)]))
    e_drone = float(np.sum(psd[(freqs >= 180) & (freqs <= 210)]))
    e_queen = float(np.sum(psd[(freqs >= 300) & (freqs <= 550)]))
    e_hiss = float(np.sum(psd[(freqs >= 3000) & (freqs <= 8000)]))

    bee_mask = (freqs >= 100) & (freqs <= 600)
    peak_freq = (
        round(float(freqs[bee_mask][np.argmax(psd[bee_mask])]), 1)
        if np.any(bee_mask)
        else 0.0
    )

    conclusion = "Spokoj"
    alert_code = "OK"

    if e_vent > MIN_ENERGY_THRESHOLD:
        if e_hiss > (e_vent * 0.7):
            conclusion = "ALARM: AGRESJA"
            alert_code = "HISS"
        elif e_queen > (e_vent * 1.2) and e_queen > MIN_QUEEN_ABS_ENERGY:
            if is_winter:
                conclusion = "Grzanie w ulu"
            else:
                conclusion = "ALARM: ROJKA"
                alert_code = "WARBLE"
        elif not is_winter and (e_vent > (e_drone * 1.5) or e_queen > (e_vent * 0.85)):
            conclusion = "Wentylacja"
    else:
        conclusion = "Spokoj (Cisza)"

    return AudioAnalysisResult(
        e_ventilation=e_vent,
        e_drone=e_drone,
        e_queen=e_queen,
        e_hiss=e_hiss,
        peak_freq_hz=peak_freq,
        conclusion=conclusion,
        alert_code=alert_code,
    )