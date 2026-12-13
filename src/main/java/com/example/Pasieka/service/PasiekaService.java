package com.example.Pasieka.service;

import com.example.Pasieka.dto.*;
import com.example.Pasieka.model.*;
import com.example.Pasieka.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class PasiekaService {

    private final DeviceRepository deviceRepo;
    private final HiveRepository hiveRepo;
    private final BeeRaceRepository raceRepo;
    private final HiveMicroclimateReadingRepository microclimateRepo;
    private final HiveAudioAnalysisRepository audioRepo;
    private final OutdoorReadingRepository outdoorRepo;
    private final AlertRepository alertRepo;
    private final DeviceEventRepository eventRepo;

    public PasiekaService(
            DeviceRepository deviceRepo,
            HiveRepository hiveRepo,
            BeeRaceRepository raceRepo,
            HiveMicroclimateReadingRepository microclimateRepo,
            HiveAudioAnalysisRepository audioRepo,
            OutdoorReadingRepository outdoorRepo,
            AlertRepository alertRepo,
            DeviceEventRepository eventRepo
    ) {
        this.deviceRepo = deviceRepo;
        this.hiveRepo = hiveRepo;
        this.raceRepo = raceRepo;
        this.microclimateRepo = microclimateRepo;
        this.audioRepo = audioRepo;
        this.outdoorRepo = outdoorRepo;
        this.alertRepo = alertRepo;
        this.eventRepo = eventRepo;
    }

    private Hive getOrCreateHive(Integer hiveNumber, String raceName) {
        BeeRace race = raceName != null ? raceRepo.findByName(raceName).orElse(null) : null;
        return hiveRepo.findByHiveNumber(hiveNumber).map(existing -> {
            if (race != null && (existing.getRace() == null || !existing.getRace().getId().equals(race.getId()))) {
                existing.setRace(race);
                hiveRepo.save(existing);
            }
            return existing;
        }).orElseGet(() -> {
            Device device = getOrCreateDevice("HIVE", hiveNumber);
            Hive hive = new Hive();
            hive.setDevice(device);
            hive.setHiveNumber(hiveNumber);
            hive.setRace(race);
            return hiveRepo.save(hive);
        });
    }

    private Device getOrCreateDevice(String mode, Integer deviceNumber) {
        String normalizedType = "OUTDOOR".equalsIgnoreCase(mode) ? "OUTDOOR" : "HIVE";
        return deviceRepo.findByDeviceTypeAndDeviceNumber(normalizedType, deviceNumber)
                .orElseGet(() -> {
                    Device d = new Device();
                    d.setDeviceType(normalizedType);
                    d.setDeviceNumber(deviceNumber);
                    d.setExternalCode(String.format("%s-%02d", normalizedType, deviceNumber));
                    d.setName(("HIVE".equals(normalizedType) ? "Ul #" : "Stacja zewnętrzna #") + deviceNumber);
                    return deviceRepo.save(d);
                });
    }

    @Transactional
    public Long saveHiveMeasurement(HiveMeasurementRequest req) {
        Hive hive = getOrCreateHive(req.hiveId(), req.beeRace());
        OffsetDateTime ts = req.timestamp() != null ? req.timestamp() : OffsetDateTime.now(ZoneOffset.UTC);

        HiveMicroclimateReading reading = new HiveMicroclimateReading();
        reading.setDevice(hive.getDevice());
        reading.setRecordedAt(ts);
        reading.setUptimeS(req.arduinoUptimeS());
        reading.setTempC(req.tempC());
        reading.setHumidityPct(req.humidityPct());
        reading.setPressureHpa(req.pressureHpa());
        reading.setStatusTemp(req.statusTemp());
        reading.setStatusHumidity(req.statusHumidity());
        reading.setStatusPressure(req.statusPressure());
        reading.setStatusOverall(req.statusOverall());
        reading.setSeason(req.season());

        HiveMicroclimateReading saved = microclimateRepo.save(reading);

        if ("ZAGROZENIE ZYCIA".equals(req.statusOverall()) || "WYMAGANA INTERWENCJA".equals(req.statusOverall())) {
            Alert alert = new Alert();
            alert.setDevice(hive.getDevice());
            alert.setSource("MICROCLIMATE");
            alert.setSeverity("ZAGROZENIE ZYCIA".equals(req.statusOverall()) ? "CRITICAL" : "WARN");
            alert.setCode(req.statusOverall());
            alert.setMessage(String.format("%s | T: %s (%s°C), W: %s (%s%%), P: %s (%s hPa)",
                    req.statusOverall(), req.statusTemp(), req.tempC(),
                    req.statusHumidity(), req.humidityPct(), req.statusPressure(), req.pressureHpa()));
            alert.setTriggeredAt(ts);
            alertRepo.save(alert);
        }

        return saved.getId();
    }

    @Transactional
    public Long saveAudioAnalysis(AudioAnalysisRequest req) {
        Hive hive = getOrCreateHive(req.hiveId(), req.beeRace());
        OffsetDateTime ts = req.timestamp() != null ? req.timestamp() : OffsetDateTime.now(ZoneOffset.UTC);
        String code = req.alertCode() != null ? req.alertCode() : "OK";

        HiveAudioAnalysis analysis = new HiveAudioAnalysis();
        analysis.setDevice(hive.getDevice());
        analysis.setRecordedAt(ts);
        analysis.setWavFilePath(req.fileName());
        analysis.setEnergyVentilation(req.energyVentilation());
        analysis.setEnergyDrone(req.energyDrone());
        analysis.setEnergyQueen(req.energyQueen());
        analysis.setEnergyHiss(req.energyHiss());
        analysis.setPeakFreqHz(req.peakFreq());
        analysis.setConclusion(req.conclusion());
        analysis.setAlertCode(code);
        analysis.setSeason(req.season());

        HiveAudioAnalysis saved = audioRepo.save(analysis);

        if ("HISS".equals(code) || "WARBLE".equals(code)) {
            Alert alert = new Alert();
            alert.setDevice(hive.getDevice());
            alert.setSource("AUDIO");
            alert.setSeverity("CRITICAL");
            alert.setCode(code);
            alert.setMessage(String.format("%s (peak=%s Hz, plik=%s)", req.conclusion(), req.peakFreq(), req.fileName()));
            alert.setTriggeredAt(ts);
            alertRepo.save(alert);
        }

        return saved.getId();
    }

    @Transactional
    public Long saveOutdoorReading(OutdoorMeasurementRequest req) {
        Device device = getOrCreateDevice("OUTDOOR", req.deviceId());
        OffsetDateTime ts = req.timestamp() != null ? req.timestamp() : OffsetDateTime.now(ZoneOffset.UTC);

        OutdoorReading reading = new OutdoorReading();
        reading.setDevice(device);
        reading.setRecordedAt(ts);
        reading.setUptimeS(req.uptimeS());
        reading.setTempC(req.tempC());
        reading.setHumidityPct(req.humidityPct());
        reading.setPressureHpa(req.pressureHpa());
        reading.setPm25(req.pm25());
        reading.setPm10(req.pm10());
        reading.setStatusWeather(req.statusWeather());
        reading.setStatusAir(req.statusAir());
        reading.setSeason(req.season());

        OutdoorReading saved = outdoorRepo.save(reading);

        if (req.statusAir() != null && (req.statusAir().startsWith("ALARM") || req.statusAir().startsWith("OSTRZEZENIE"))) {
            Alert alert = new Alert();
            alert.setDevice(device);
            alert.setSource("OUTDOOR");
            alert.setSeverity(req.statusAir().startsWith("ALARM") ? "CRITICAL" : "WARN");
            alert.setCode(req.statusAir());
            alert.setMessage(String.format("%s | PM2.5=%s, PM10=%s | %s",
                    req.statusAir(), req.pm25(), req.pm10(), req.statusWeather()));
            alert.setTriggeredAt(ts);
            alertRepo.save(alert);
        }

        return saved.getId();
    }

    @Transactional
    public Long saveDeviceEvent(DeviceEventRequest req) {
        Device device = getOrCreateDevice(req.mode(), req.deviceId());
        DeviceEvent event = new DeviceEvent();
        event.setDevice(device);
        event.setRecordedAt(req.timestamp() != null ? req.timestamp() : OffsetDateTime.now(ZoneOffset.UTC));
        event.setEventType(req.type());
        event.setDescription(req.description());
        return eventRepo.save(event).getId();
    }

    @Transactional(readOnly = true)
    public List<HiveSummaryResponse> getAllHivesSummary() {
        return hiveRepo.findAllByOrderByHiveNumberAsc().stream().map(hive -> {
            HiveMicroclimateReading s = microclimateRepo
                    .findFirstByDeviceIdOrderByRecordedAtDesc(hive.getDeviceId()).orElse(null);
            HiveAudioAnalysis a = audioRepo
                    .findFirstByDeviceIdOrderByRecordedAtDesc(hive.getDeviceId()).orElse(null);
            String raceName = hive.getRace() != null ? hive.getRace().getName() : "Nieznana";
            return new HiveSummaryResponse(
                    hive.getHiveNumber(),
                    raceName,
                    s != null ? s.getTempC() : null,
                    s != null ? s.getHumidityPct() : null,
                    s != null ? s.getStatusOverall() : "BRAK DANYCH",
                    a != null ? a.getConclusion() : "Brak pomiaru audio",
                    s != null ? s.getRecordedAt() : null
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public Optional<HiveDashboardResponse> getHiveDashboard(int hiveNumber) {
        return hiveRepo.findByHiveNumber(hiveNumber).map(hive -> {
            String raceName = hive.getRace() != null ? hive.getRace().getName() : "Nieznana";
            HiveMicroclimateReading latestSensor = microclimateRepo
                    .findFirstByDeviceIdOrderByRecordedAtDesc(hive.getDeviceId()).orElse(null);
            HiveAudioAnalysis latestAudio = audioRepo
                    .findFirstByDeviceIdOrderByRecordedAtDesc(hive.getDeviceId()).orElse(null);

            String season = latestSensor != null ? latestSensor.getSeason()
                    : (latestAudio != null ? latestAudio.getSeason() : "LATO");

            return new HiveDashboardResponse(
                    hiveNumber,
                    raceName,
                    season,
                    latestSensor != null ? toMicroclimateDto(latestSensor, hiveNumber, raceName) : null,
                    latestAudio != null ? toAudioDto(latestAudio, hiveNumber, raceName) : null
            );
        });
    }

    @Transactional(readOnly = true)
    public List<MicroclimateReadingDto> getHiveHistory(int hiveNumber) {
        return hiveRepo.findByHiveNumber(hiveNumber).map(hive -> {
            String raceName = hive.getRace() != null ? hive.getRace().getName() : "Nieznana";
            List<HiveMicroclimateReading> list = new ArrayList<>(
                    microclimateRepo.findTop60ByDeviceIdOrderByRecordedAtDesc(hive.getDeviceId())
            );
            Collections.reverse(list);
            return list.stream().map(r -> toMicroclimateDto(r, hiveNumber, raceName)).toList();
        }).orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<AlertDto> getActiveAlerts() {
        return alertRepo.findTop50ByAcknowledgedAtIsNullOrderByTriggeredAtDesc().stream()
                .map(a -> new AlertDto(
                        a.getId(),
                        a.getDevice().getExternalCode(),
                        a.getSource(),
                        a.getSeverity(),
                        a.getCode(),
                        a.getMessage(),
                        a.getTriggeredAt(),
                        a.getAcknowledgedAt()
                )).toList();
    }

    private MicroclimateReadingDto toMicroclimateDto(HiveMicroclimateReading r, int hiveNumber, String raceName) {
        return new MicroclimateReadingDto(
                r.getId(), r.getRecordedAt(), hiveNumber, r.getUptimeS(),
                r.getTempC(), r.getHumidityPct(), r.getPressureHpa(),
                r.getStatusTemp(), r.getStatusHumidity(), r.getStatusPressure(),
                r.getStatusOverall(), raceName, r.getSeason()
        );
    }

    private AudioAnalysisDto toAudioDto(HiveAudioAnalysis a, int hiveNumber, String raceName) {
        return new AudioAnalysisDto(
                a.getId(), a.getRecordedAt(), hiveNumber, a.getWavFilePath(),
                raceName, a.getSeason(), a.getEnergyVentilation(), a.getEnergyDrone(),
                a.getEnergyQueen(), a.getEnergyHiss(), a.getPeakFreqHz(),
                a.getConclusion(), a.getAlertCode()
        );
    }
}