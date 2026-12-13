package com.example.Pasieka.service;

import org.springframework.stereotype.Service;
import com.example.Pasieka.dto.HiveDashboardResponse;
import com.example.Pasieka.dto.HiveSummaryResponse;
import com.example.Pasieka.model.AudioAnalysis;
import com.example.Pasieka.model.SensorMeasurement;
import com.example.Pasieka.repository.AudioAnalysisRepository;
import com.example.Pasieka.repository.SensorMeasurementRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class PasiekaService {

    private final SensorMeasurementRepository sensorRepo;
    private final AudioAnalysisRepository audioRepo;

    public PasiekaService(SensorMeasurementRepository sensorRepo, AudioAnalysisRepository audioRepo) {
        this.sensorRepo = sensorRepo;
        this.audioRepo = audioRepo;
    }

    public SensorMeasurement saveSensorMeasurement(SensorMeasurement measurement) {
        if (measurement.getTimestamp() == null) {
            measurement.setTimestamp(LocalDateTime.now());
        }
        return sensorRepo.save(measurement);
    }

    public AudioAnalysis saveAudioAnalysis(AudioAnalysis analysis) {
        if (analysis.getTimestamp() == null) {
            analysis.setTimestamp(LocalDateTime.now());
        }
        return audioRepo.save(analysis);
    }

    public List<HiveSummaryResponse> getAllHivesSummary() {
        return sensorRepo.findDistinctHiveIds().stream().map(hiveId -> {
            SensorMeasurement s = sensorRepo.findFirstByHiveIdOrderByTimestampDesc(hiveId).orElse(null);
            AudioAnalysis a = audioRepo.findFirstByHiveIdOrderByTimestampDesc(hiveId).orElse(null);
            return new HiveSummaryResponse(
                    hiveId,
                    s != null ? s.getBeeRace() : "Nieznana",
                    s != null ? s.getTempC() : null,
                    s != null ? s.getHumidityPct() : null,
                    s != null ? s.getStatusOverall() : "BRAK DANYCH",
                    a != null ? a.getConclusion() : "Brak pomiaru audio",
                    s != null ? s.getTimestamp() : null
            );
        }).toList();
    }

    public Optional<HiveDashboardResponse> getHiveDashboard(int hiveId) {
        SensorMeasurement latestSensor = sensorRepo.findFirstByHiveIdOrderByTimestampDesc(hiveId).orElse(null);
        AudioAnalysis latestAudio = audioRepo.findFirstByHiveIdOrderByTimestampDesc(hiveId).orElse(null);

        if (latestSensor == null && latestAudio == null) {
            return Optional.empty();
        }

        String race = latestSensor != null ? latestSensor.getBeeRace() : latestAudio.getBeeRace();
        String season = latestSensor != null ? latestSensor.getSeason() : latestAudio.getSeason();

        return Optional.of(new HiveDashboardResponse(hiveId, race, season, latestSensor, latestAudio));
    }

    public List<SensorMeasurement> getHiveHistory(int hiveId) {
        List<SensorMeasurement> list = sensorRepo.findTop60ByHiveIdOrderByTimestampDesc(hiveId);
        Collections.reverse(list);
        return list;
    }
}
