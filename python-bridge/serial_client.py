from datetime import datetime
import time
from typing import Optional
import serial

class SerialClient:
    def __init__(self, port: str, baudrate: int, timeout: float = 1.0):
        self.port = port
        self.baudrate = baudrate
        self.timeout = timeout
        self.ser: Optional[serial.Serial] = None

    def connect(self) -> None:
        while self.ser is None:
            try:
                self.ser = serial.Serial(self.port, self.baudrate, timeout=self.timeout)
                time.sleep(2)
                print(f"[SERIAL] Połączono z {self.port} ({self.baudrate} baud)")
                self.send_command(f"MONTH:{datetime.now().month}")
            except serial.SerialException:
                print(f"[SERIAL] Oczekiwanie na port {self.port}...")
                time.sleep(2)

    def read_line(self) -> Optional[str]:
        if not self.ser:
            return None
        raw = self.ser.readline()
        if not raw:
            return None
        return raw.decode("utf-8", errors="ignore").strip()

    def read_exact_bytes(self, expected_bytes: int, max_wait_s: float = 35.0) -> bytes:
        if not self.ser:
            raise RuntimeError("Port szeregowy nie jest otwarty.")

        buf = bytearray()
        deadline = time.monotonic() + max_wait_s
        while len(buf) < expected_bytes:
            if time.monotonic() > deadline:
                raise TimeoutError(
                    f"Przekroczono czas odbioru audio: odebrano {len(buf)}/{expected_bytes} B"
                )
            remaining = expected_bytes - len(buf)
            chunk = self.ser.read(min(4096, remaining))
            if chunk:
                buf.extend(chunk)
        return bytes(buf)

    def send_command(self, cmd: str) -> None:
        if self.ser and self.ser.is_open:
            self.ser.write(f"{cmd}\n".encode("utf-8"))
            self.ser.flush()

    def close(self) -> None:
        if self.ser and self.ser.is_open:
            self.ser.close()