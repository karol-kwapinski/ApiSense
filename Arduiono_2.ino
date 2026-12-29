#include <Wire.h>
#include <ReefwingLPS22HB.h>
#include <PDM.h>
#include <DHT.h>
#include <ArduinoJson.h>

UART sim800a(digitalPinToPinName(A7), digitalPinToPinName(A6), NC, NC);
String numerOdbiorcy = "+48723232401";

// --- DEFINICJA TRYBÓW PRACY PŁYTKI ---
enum DeviceMode {
  MODE_HIVE,     // Urządzenie wewnątrz ula (pszczoły + audio + GSM)
  MODE_OUTDOOR   // Urządzenie za oknem (pogoda + zanieczyszczenia powietrza)
};

// Domyślny tryb przy starcie (można zmienić z aplikacji komendą SET_MODE:OUTDOOR)
DeviceMode trybUrzadzenia = MODE_HIVE; 
int ID_URZADZENIA = 1; // Numer ula (dla HIVE) lub numer stacji pogodowej (dla OUTDOOR)

// --- CZUJNIKI ---
#define DHTPIN 12    
#define DHTTYPE DHT22 
ReefwingLPS22HB LPS22HB; 
DHT dht(DHTPIN, DHTTYPE);

// [NOWY CZUJNIK GAZU] Lewe górne złącze od spodu (SDA = A4, SCL = A5)
#define GAS_AOUT_PIN A4
#define GAS_DOUT_PIN A5

// Flaga dla przyszłego czujnika smogu (zmień na true, gdy kupicie moduł PM2.5/PM10)
bool MA_CZUJNIK_SMOGU = false;

#define LEDR 22
#define LEDG 23
#define LEDB 24

// --- AUDIO (TYLKO DLA TRYBU HIVE) ---
#define SAMPLE_RATE 16000
#define CHANNELS 1
#define RECORD_SECONDS 20
#define BUFFER_SIZE 1024 

int16_t sampleBuffer[BUFFER_SIZE]; 
volatile int samplesRead = 0; 
unsigned long lastAudioTime = 0; 
unsigned long lastSensorTime = 0;

unsigned long sensorInterval = 60000;  // 60 s
unsigned long audioInterval = 600000;  // 10 min

float lastT = 0, lastH = 0, lastP = 0;
float lastPM25 = NAN, lastPM10 = NAN;
float extTempFromPython = NAN; // Opcjonalna temp. z zewnątrz przysłana przez Pythona

// [NOWY CZUJNIK GAZU] Ostatnie odczyty
int lastGasRaw = 0;
float lastGasPct = 0.0;
bool lastGasAlert = false;

int aktualnyMiesiac = 2; 
bool trybZimowy = true; 

void aktualizujSezon() {
  trybZimowy = (aktualnyMiesiac >= 10 || aktualnyMiesiac <= 3);
}

// --- BAZA RAS PSZCZÓŁ (TYLKO DLA TRYBU HIVE) ---
struct BeeConfig {
  String nazwaRasy;         
  float T01_Crit_Heat; float T02_Warn_Stress_Heat; float T03_Adult_Norm_Max; 
  float T04_Brood_Warn_Max; float T05_Brood_Ideal_Max; float T06_Brood_Ideal_Min;  
  float T07_Brood_Warn_Min; float T08_Adult_Norm_Min; float T09_Warn_Stress_Cold; 
  float T10_Crit_Cold;         
  float H01_Crit_Winter; float H02_Warn_Winter;      
  float H03_Crit_Egg_Dry; float H04_Warn_Egg_Max;     
  float H05_Adult_Norm_Min; float H06_Adult_Norm_Max;   
  float H07_Hatch_Ideal_Min; float H08_Hatch_Ideal_Max;  
  float H09_Adult_Ideal_Min; float H10_Adult_Ideal_Max;  
  float H11_Warn_Fungus; float H12_Crit_Fungus;      
};

BeeConfig baza_jemenitica = {"A. m. jemenitica", 61.0, 45.0, 45.0, 36.0, 36.0, 34.0, 34.0, 20.0, 20.0, 0.0, 10.0, 40.0, 40.0, 50.0, 50.0, 100.0, 90.0, 95.0, 40.0, 70.0, 70.0, 90.0};
BeeConfig baza_ligustica  = {"A. m. ligustica",  51.7, 44.0, 44.0, 36.0, 36.0, 34.0, 34.0, 16.0, 16.0, -6.0, 25.0, 40.0, 45.0, 55.0, 55.0, 100.0, 90.0, 95.0, 45.0, 70.0, 70.0, 90.0};
BeeConfig baza_carnica    = {"A. m. carnica",    50.3, 42.0, 42.0, 36.0, 36.0, 34.0, 34.0, 15.0, 15.0, -6.0, 25.0, 40.0, 45.0, 55.0, 55.0, 100.0, 90.0, 95.0, 45.0, 70.0, 70.0, 90.0};
BeeConfig baza_mellifera  = {"A. m. mellifera",  50.0, 42.0, 42.0, 36.0, 36.0, 34.0, 34.0, 10.0, 10.0, -6.0, 25.0, 40.0, 50.0, 55.0, 55.0, 100.0, 90.0, 95.0, 50.0, 70.0, 70.0, 90.0};

struct KonfiguracjaUla {
  int numerUla;
  BeeConfig* przypisanaRasa;
  String ostatniStatus;
};

KonfiguracjaUla pasieka[] = { 
  {1, &baza_carnica, "OK"}, {2, &baza_ligustica, "OK"}, {3, &baza_jemenitica, "OK"}, 
  {4, &baza_mellifera, "OK"}, {5, &baza_ligustica, "OK"}, {6, &baza_jemenitica, "OK"}, 
  {7, &baza_carnica, "OK"}, {8, &baza_mellifera, "OK"}, {9, &baza_mellifera, "OK"}, 
  {10, &baza_carnica, "OK"} 
};
int LICZBA_ULI = sizeof(pasieka) / sizeof(pasieka[0]);
KonfiguracjaUla* mojUl = nullptr;
BeeConfig selectedBee; 

#define PRESSURE_HISTORY_SIZE 60
float pressureHistory[PRESSURE_HISTORY_SIZE]; 
int pressureIndex = 0; 
bool pressureBufferFull = false; 

String nazwaTrybu() {
  return (trybUrzadzenia == MODE_HIVE) ? "HIVE" : "OUTDOOR";
}

// --- WYSYŁANIE ZDARZEŃ I KONFIGURACJI DO PYTHONA ---
void wyslijZdarzenie(String typ, String opis) {
  StaticJsonDocument<256> doc;
  doc["mode"] = nazwaTrybu();
  doc["device_id"] = ID_URZADZENIA;
  doc["type"] = typ;
  doc["desc"] = opis;
  Serial.print("EVENT;");
  serializeJson(doc, Serial);
  Serial.println();
}

void wyslijKonfiguracje() {
  StaticJsonDocument<320> doc;
  doc["mode"] = nazwaTrybu();
  doc["device_id"] = ID_URZADZENIA;
  doc["phone"] = numerOdbiorcy;
  doc["month"] = aktualnyMiesiac;
  doc["winter"] = trybZimowy;
  doc["sensor_interval_s"] = sensorInterval / 1000;
  if (trybUrzadzenia == MODE_HIVE) {
    doc["race"] = selectedBee.nazwaRasy;
    doc["audio_interval_s"] = audioInterval / 1000;
  } else {
    doc["air_sensor_enabled"] = MA_CZUJNIK_SMOGU;
  }
  Serial.print("CONFIG;");
  serializeJson(doc, Serial);
  Serial.println();
}

void sendSMS(String message) {
  sim800a.println("AT+CMGF=1"); 
  delay(200);
  sim800a.println("AT+CMGS=\"" + numerOdbiorcy + "\"");
  delay(500);
  sim800a.print(message);
  sim800a.write(26); 
  delay(3000); 
  wyslijZdarzenie("SMS_SENT", message);
}

String budujSmsDane(String tytul) {
  String msg = tytul + "\n";
  msg += "Temp: " + String(lastT, 1) + " C\n";
  msg += "Wilg: " + String(lastH, 0) + " %\n";
  msg += "Cisn: " + String(lastP, 1) + " hPa";
  return msg;
}

void onPDMdata() {
  int bytesAvailable = PDM.available();
  PDM.read(sampleBuffer, bytesAvailable);
  samplesRead = bytesAvailable / 2;
}

void setLED(bool r, bool g, bool b) {
  digitalWrite(LEDR, r ? LOW : HIGH); 
  digitalWrite(LEDG, g ? LOW : HIGH);
  digitalWrite(LEDB, b ? LOW : HIGH);
}

void konfigurujUl(int szukanyNumer) {
  ID_URZADZENIA = szukanyNumer;
  for (int i = 0; i < LICZBA_ULI; i++) {
    if (pasieka[i].numerUla == szukanyNumer) {
      mojUl = &pasieka[i];
      selectedBee = *mojUl->przypisanaRasa;
      return;
    }
  }
  mojUl = &pasieka[0];
  selectedBee = *mojUl->przypisanaRasa;
}

void ustawRasePoNazwie(String nazwa) {
  if (nazwa.indexOf("jemenitica") >= 0) mojUl->przypisanaRasa = &baza_jemenitica;
  else if (nazwa.indexOf("ligustica") >= 0) mojUl->przypisanaRasa = &baza_ligustica;
  else if (nazwa.indexOf("carnica") >= 0) mojUl->przypisanaRasa = &baza_carnica;
  else if (nazwa.indexOf("mellifera") >= 0) mojUl->przypisanaRasa = &baza_mellifera;
  selectedBee = *mojUl->przypisanaRasa;
}

// =========================================================================
// LOGIKA 1: POMIAR WEWNĄTRZ ULA (TRYB HIVE)
// =========================================================================
void pomiarDlaUla(bool czySmsDozwolony) {
  String statusTemp = "TEMP OK";
  String statusWilg = "WILG OK";
  String statusPres = "Stabilnie";
  bool rT=false, gT=true, bT=false;

  if (isnan(lastH) || isnan(lastT) || isnan(lastP)) { 
    if (isnan(lastH) || isnan(lastT)) { statusTemp = "BLAD_DHT"; statusWilg = "BLAD_DHT"; }
    if (isnan(lastP)) { statusPres = "BLAD_BARO"; } 
    setLED(true, true, false); gT = false; 
  } 

  if (!isnan(lastT)) {
    if (trybZimowy) {
      if (lastT >= selectedBee.T01_Crit_Heat) { statusTemp = "KRYTYCZNY: GORACO"; rT=true; }
      else if (lastT <= selectedBee.T10_Crit_Cold) { statusTemp = "KRYTYCZNY: ZIMNO"; bT=true; }
      else if (lastT >= selectedBee.T08_Adult_Norm_Min && lastT <= selectedBee.T03_Adult_Norm_Max) statusTemp = "ZIMOWLA: TEMP NORMA";
      else statusTemp = "ZIMOWLA: POZA OPTIMUM";
    } else {
      if (lastT >= selectedBee.T01_Crit_Heat) { statusTemp = "KRYTYCZNY: GORACO"; rT=true; }
      else if (lastT <= selectedBee.T10_Crit_Cold) { statusTemp = "KRYTYCZNY: ZIMNO"; bT=true; }
      else if (lastT >= selectedBee.T02_Warn_Stress_Heat) { statusTemp = "ALARM: STRES CIEPLNY"; rT=true; gT=true; }
      else if (lastT <= selectedBee.T09_Warn_Stress_Cold) { statusTemp = "ALARM: STRES CHLODU"; bT=true; gT=true; }
      else if (lastT > selectedBee.T04_Brood_Warn_Max) statusTemp = "OSTRZEZENIE: CZERW (ZA CIEPLO)";
      else if (lastT < selectedBee.T07_Brood_Warn_Min) statusTemp = "OSTRZEZENIE: CZERW (ZA ZIMNO)";
      else if (lastT >= selectedBee.T06_Brood_Ideal_Min && lastT <= selectedBee.T05_Brood_Ideal_Max) statusTemp = "INKUBACJA IDEALNA";
      else statusTemp = "LATO: TEMP NORMA";
    }
  }

  if (!isnan(lastH) && !isnan(lastT)) {
    if (lastT <= 24.0 && lastH > selectedBee.H12_Crit_Fungus) statusWilg = "KRYTYCZNY: GRZYBICA";
    else if (lastT <= 34.0 && lastH >= selectedBee.H11_Warn_Fungus) statusWilg = "ALARM: RYZYKO GRZYBICY";
    else {
      if (trybZimowy) {
        if (lastH <= selectedBee.H01_Crit_Winter) statusWilg = "KRYTYCZNY: WYCIENCZENIE ZIMOWE";
        else if (lastH <= selectedBee.H02_Warn_Winter) statusWilg = "ALARM: OSLABIENIE ZIMOWE";
        else statusWilg = "ZIMA: WILGOTNOSC OK";
      } else {
        if (lastH <= selectedBee.H03_Crit_Egg_Dry) statusWilg = "KRYTYCZNY: WYSYCHANIE JAJ";
        else if (lastH <= selectedBee.H04_Warn_Egg_Max) statusWilg = "OSTRZEZENIE: SUCHO DLA JAJ";
        else if (lastH >= selectedBee.H07_Hatch_Ideal_Min && lastH <= selectedBee.H08_Hatch_Ideal_Max) statusWilg = "WYLEG: IDEALNIE";
        else statusWilg = "LATO: WILGOTNOSC OK";
      }
    }
  }

  if (pressureBufferFull && !isnan(lastP)) {
    float oldP = pressureHistory[pressureIndex];
    if (!isnan(oldP) && (oldP - lastP) >= 1.0) statusPres = "ALARM: BURZA";
  }
  pressureHistory[pressureIndex] = lastP;
  pressureIndex = (pressureIndex + 1) % PRESSURE_HISTORY_SIZE;
  if (pressureIndex == 0) pressureBufferFull = true;

  String statusOgolny = "";
  if (statusTemp.startsWith("KRYTYCZNY") || statusWilg.startsWith("KRYTYCZNY")) statusOgolny = "ZAGROZENIE ZYCIA";
  else if (statusTemp.startsWith("ALARM") || statusWilg.startsWith("ALARM") || statusPres.startsWith("ALARM")) statusOgolny = "WYMAGANA INTERWENCJA";
  else if (statusTemp.startsWith("INKUBACJA")) statusOgolny = "WARUNKI WZORCOWE";
  else statusOgolny = trybZimowy ? "ZIMOWLA PRAWIDLOWA" : "WARUNKI SREDNIE";

  // Opcjonalna korekta alarmu upału, jeśli Python przysłał temp. z zewnątrz i jest upał za oknem
  if (!isnan(extTempFromPython) && extTempFromPython > 35.0 && statusTemp == "ALARM: STRES CIEPLNY") {
    statusOgolny = "UPAL ZEWNĘTRZNY (OBSERWACJA)";
  }

  if (czySmsDozwolony && (statusOgolny == "ZAGROZENIE ZYCIA" || statusOgolny == "WYMAGANA INTERWENCJA")) {
    String smsContent = "ALARM ULA " + String(ID_URZADZENIA) + ": " + statusOgolny + "\n";
    smsContent += "T: " + statusTemp + " (" + String(lastT, 1) + "C)\n";
    smsContent += "W: " + statusWilg + " (" + String(lastH, 0) + "%)\n";
    smsContent += "P: " + statusPres + " (" + String(lastP, 1) + "hPa)";
    sendSMS(smsContent);
  }

  StaticJsonDocument<768> doc; // [NOWY CZUJNIK GAZU] Powiększono bufor z 512 na 768
  doc["mode"] = "HIVE";
  doc["device_id"] = ID_URZADZENIA;
  doc["uptime_s"] = millis() / 1000;
  if (isnan(lastT)) doc["temp"] = nullptr; else doc["temp"] = serialized(String(lastT, 2));
  if (isnan(lastH)) doc["hum"]  = nullptr; else doc["hum"]  = serialized(String(lastH, 2));
  if (isnan(lastP)) doc["pres"] = nullptr; else doc["pres"] = serialized(String(lastP, 2));
  // [NOWY CZUJNIK GAZU]
  doc["gas_raw"]   = lastGasRaw;
  doc["gas_pct"]   = serialized(String(lastGasPct, 1));
  doc["gas_alert"] = lastGasAlert;
  doc["st_temp"] = statusTemp;
  doc["st_hum"]  = statusWilg;
  doc["st_pres"] = statusPres;
  doc["st_all"]  = statusOgolny;
  doc["race"] = selectedBee.nazwaRasy;
  doc["season"] = trybZimowy ? "ZIMA" : "LATO";

  Serial.print("DATA;");
  serializeJson(doc, Serial);
  Serial.println();

  setLED(rT, gT, bT); delay(200); setLED(false, false, false);
}

// =========================================================================
// LOGIKA 2: POMIAR ZA OKNEM (TRYB OUTDOOR - POGODA + SMOG)
// =========================================================================
void pomiarDlaZewnatrz() {
  String statusPogoda = "POGODA OPTYMALNA";
  String statusSmog = "BRAK_CZUJNIKA";
  bool rT=false, gT=true, bT=false;

  if (isnan(lastT) || isnan(lastH)) {
    statusPogoda = "BLAD_DHT";
    rT=true; gT=true;
  } else {
    // Porównanie z optymalnymi warunkami lotnymi pszczół (15-30 C, 40-75% wilg.)
    if (lastT < 8.0) { statusPogoda = "ZIMNO: BRAK OBLOTOW"; bT=true; gT=false; }
    else if (lastT > 34.0) { statusPogoda = "UPAL: RYZYKO PRZEGRZANIA"; rT=true; gT=false; }
    else if (lastT < 15.0) { statusPogoda = "CHLODNO: SLABE OBLOTY"; bT=true; }
    else if (lastH > 85.0) { statusPogoda = "WYSOKA WILGOTNOSC / DESZCZ"; bT=true; }
    else { statusPogoda = "WARUNKI LOTNE OPTYMALNE"; }
  }

  if (MA_CZUJNIK_SMOGU) {
    // Tutaj w przyszłości wpiszecie odczyt z modułu PM2.5 / PM10
    if (!isnan(lastPM25)) {
      if (lastPM25 > 50.0 || lastPM10 > 100.0) { statusSmog = "ALARM: SILNY SMOG"; rT=true; gT=false; }
      else if (lastPM25 > 25.0 || lastPM10 > 50.0) { statusSmog = "OSTRZEZENIE: ZANIECZYSZCZENIE"; rT=true; gT=true; }
      else { statusSmog = "POWIETRZE OPTYMALNE"; }
    }
  }

  StaticJsonDocument<768> doc; // [NOWY CZUJNIK GAZU] Powiększono bufor z 512 na 768
  doc["mode"] = "OUTDOOR";
  doc["device_id"] = ID_URZADZENIA;
  doc["uptime_s"] = millis() / 1000;
  if (isnan(lastT)) doc["temp"] = nullptr; else doc["temp"] = serialized(String(lastT, 2));
  if (isnan(lastH)) doc["hum"]  = nullptr; else doc["hum"]  = serialized(String(lastH, 2));
  if (isnan(lastP)) doc["pres"] = nullptr; else doc["pres"] = serialized(String(lastP, 2));
  if (MA_CZUJNIK_SMOGU && !isnan(lastPM25)) doc["pm25"] = serialized(String(lastPM25, 1)); else doc["pm25"] = nullptr;
  if (MA_CZUJNIK_SMOGU && !isnan(lastPM10)) doc["pm10"] = serialized(String(lastPM10, 1)); else doc["pm10"] = nullptr;
  // [NOWY CZUJNIK GAZU]
  doc["gas_raw"]   = lastGasRaw;
  doc["gas_pct"]   = serialized(String(lastGasPct, 1));
  doc["gas_alert"] = lastGasAlert;
  doc["st_weather"] = statusPogoda;
  doc["st_air"]     = statusSmog;
  doc["season"]     = trybZimowy ? "ZIMA" : "LATO";

  Serial.print("DATA;");
  serializeJson(doc, Serial);
  Serial.println();

  setLED(rT, gT, bT); delay(200); setLED(false, false, false);
}

void wykonajPomiar(bool czySmsDozwolony) {
  lastH = dht.readHumidity(); 
  lastT = dht.readTemperature(); 
  lastP = LPS22HB.readPressure();

  // [NOWY CZUJNIK GAZU] Odczyt analogowy z A4 (uśrednienie 10 próbek) i cyfrowy z A5
  long gasSum = 0;
  for (int i = 0; i < 10; i++) {
    gasSum += analogRead(GAS_AOUT_PIN);
    delay(5);
  }
  lastGasRaw   = gasSum / 10;
  lastGasPct   = (lastGasRaw / 1023.0) * 100.0;
  lastGasAlert = (digitalRead(GAS_DOUT_PIN) == LOW);

  if (trybUrzadzenia == MODE_HIVE) {
    pomiarDlaUla(czySmsDozwolony);
  } else {
    pomiarDlaZewnatrz();
  }
}

void nagrajIWyslijAudio() {
  if (trybUrzadzenia != MODE_HIVE) return; // W trybie OUTDOOR nie nagrywamy ula
  Serial.println("START_AUDIO");
  unsigned long start = millis(); 
  while (millis() - start < RECORD_SECONDS * 1000) { 
    if (samplesRead > 0) { 
      Serial.write((uint8_t*)sampleBuffer, samplesRead * 2); 
      samplesRead = 0; 
    } 
  } 
  Serial.println("END_AUDIO");
}

void setup() {
  Serial.begin(115200); Serial.setTimeout(50); 
  sim800a.begin(9600);
  pinMode(GAS_DOUT_PIN, INPUT); // [NOWY CZUJNIK GAZU]
  konfigurujUl(ID_URZADZENIA); 
  aktualizujSezon();
  for(int i=0; i<PRESSURE_HISTORY_SIZE; i++) pressureHistory[i] = 0.0;
  LPS22HB.begin(); dht.begin();
  pinMode(LEDR, OUTPUT); pinMode(LEDG, OUTPUT); pinMode(LEDB, OUTPUT); setLED(false, false, false);
  PDM.onReceive(onPDMdata); PDM.begin(CHANNELS, SAMPLE_RATE); PDM.setGain(100); 
  
  delay(2000);
  sim800a.println("AT");
  wyslijZdarzenie("BOOT", "Uruchomiono w trybie " + nazwaTrybu());
  wyslijKonfiguracje();
}

void loop() {
  // --- NASŁUCH KOMEND Z PYTHONA ---
  if (Serial.available() > 0) {
    String odebrane = Serial.readStringUntil('\n');
    odebrane.trim();

    if (odebrane.startsWith("SET_MODE:")) {
      String nowyTryb = odebrane.substring(9);
      if (nowyTryb == "OUTDOOR") trybUrzadzenia = MODE_OUTDOOR;
      else if (nowyTryb == "HIVE") trybUrzadzenia = MODE_HIVE;
      wyslijZdarzenie("MODE_CHANGE", "Zmieniono tryb na " + nazwaTrybu());
      wyslijKonfiguracje();
    }
    else if (odebrane.startsWith("STATUS:") && trybUrzadzenia == MODE_HIVE) {
      String kod = odebrane.substring(7);
      if (kod == "WARBLE") {
        setLED(true, false, true); 
        sendSMS(budujSmsDane("ALARM ULA " + String(ID_URZADZENIA) + ": ROJKA!"));
      }
      else if (kod == "HISS") {
        setLED(true, false, false); 
        sendSMS(budujSmsDane("ALARM ULA " + String(ID_URZADZENIA) + ": AGRESJA!"));
      }
    }
    else if (odebrane.startsWith("EXT_TEMP:")) {
      // Opcjonalne: Python przesyła temp. ze stacji OUTDOOR do węzła HIVE
      extTempFromPython = odebrane.substring(9).toFloat();
    }
    else if (odebrane.startsWith("MONTH:")) {
      int m = odebrane.substring(6).toInt();
      if (m >= 1 && m <= 12) { aktualnyMiesiac = m; aktualizujSezon(); wyslijKonfiguracje(); }
    }
    else if (odebrane == "GET_CONFIG") {
      wyslijKonfiguracje();
    }
    else if (odebrane == "MEASURE_NOW") {
      wykonajPomiar(false);
    }
    else if (odebrane == "RECORD_NOW") {
      lastAudioTime = millis();
      nagrajIWyslijAudio();
    }
    else if (odebrane.startsWith("SET_HIVE:")) {
      konfigurujUl(odebrane.substring(9).toInt());
      wyslijZdarzenie("CONFIG_CHANGE", "Zmieniono ID na " + String(ID_URZADZENIA));
      wyslijKonfiguracje();
    }
    else if (odebrane.startsWith("SET_RACE:")) {
      ustawRasePoNazwie(odebrane.substring(9));
      wyslijKonfiguracje();
    }
    else if (odebrane.startsWith("SET_PHONE:")) {
      String tel = odebrane.substring(10);
      if (tel.length() >= 9) { numerOdbiorcy = tel; wyslijKonfiguracje(); }
    }
    else if (odebrane == "TEST_SMS") {
      sendSMS(budujSmsDane("TEST STACJI (" + nazwaTrybu() + ") ID: " + String(ID_URZADZENIA)));
    }
  }

  if (millis() - lastSensorTime >= sensorInterval) { 
    lastSensorTime = millis();
    wykonajPomiar(true);
  }

  if (trybUrzadzenia == MODE_HIVE && (millis() - lastAudioTime >= audioInterval)) { 
    lastAudioTime = millis(); 
    nagrajIWyslijAudio();
  }
}
