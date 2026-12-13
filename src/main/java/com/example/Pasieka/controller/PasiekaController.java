package com.example.Pasieka.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.Pasieka.dto.HiveDashboardResponse;
import com.example.Pasieka.dto.HiveSummaryResponse;
import com.example.Pasieka.model.AudioAnalysis;
import com.example.Pasieka.model.SensorMeasurement;
import com.example.Pasieka.service.PasiekaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PasiekaController {

    private final PasiekaService pasiekaService;

    public PasiekaController(PasiekaService pasiekaService) {
        this.pasiekaService = pasiekaService;
    }

    // ENDPOINTY DLA SKRYPTU PYTHONA

    @PostMapping("/measurements/sensor")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> receiveSensorData(@RequestBody SensorMeasurement measurement) {
        SensorMeasurement saved = pasiekaService.saveSensorMeasurement(measurement);
        return Map.of("status", "saved", "id", saved.getId());
    }

    @PostMapping("/measurements/audio")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> receiveAudioData(@RequestBody AudioAnalysis analysis) {
        AudioAnalysis saved = pasiekaService.saveAudioAnalysis(analysis);
        return Map.of("status", "saved", "id", saved.getId());
    }

    // ENDPOINTY DLA APLIKACJI MOBILNEJ

    @GetMapping("/hives")
    public List<HiveSummaryResponse> getAllHives() {
        return pasiekaService.getAllHivesSummary();
    }

    @GetMapping("/hives/{hiveId}/dashboard")
    public ResponseEntity<HiveDashboardResponse> getHiveDashboard(@PathVariable int hiveId) {
        return pasiekaService.getHiveDashboard(hiveId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/hives/{hiveId}/history")
    public List<SensorMeasurement> getHiveHistory(@PathVariable int hiveId) {
        return pasiekaService.getHiveHistory(hiveId);
    }
}