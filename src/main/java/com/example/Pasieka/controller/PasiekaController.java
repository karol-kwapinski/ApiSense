package com.example.Pasieka.controller;

import com.example.Pasieka.dto.*;
import com.example.Pasieka.service.PasiekaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public Map<String, Object> receiveSensorData(@RequestBody HiveMeasurementRequest request) {
        Long id = pasiekaService.saveHiveMeasurement(request);
        return Map.of("status", "saved", "id", id);
    }

    @PostMapping("/measurements/audio")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> receiveAudioData(@RequestBody AudioAnalysisRequest request) {
        Long id = pasiekaService.saveAudioAnalysis(request);
        return Map.of("status", "saved", "id", id);
    }

    @PostMapping("/measurements/outdoor")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> receiveOutdoorData(@RequestBody OutdoorMeasurementRequest request) {
        Long id = pasiekaService.saveOutdoorReading(request);
        return Map.of("status", "saved", "id", id);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> receiveDeviceEvent(@RequestBody DeviceEventRequest request) {
        Long id = pasiekaService.saveDeviceEvent(request);
        return Map.of("status", "saved", "id", id);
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
    public List<MicroclimateReadingDto> getHiveHistory(@PathVariable int hiveId) {
        return pasiekaService.getHiveHistory(hiveId);
    }

    @GetMapping("/alerts")
    public List<AlertDto> getActiveAlerts() {
        return pasiekaService.getActiveAlerts();
    }
}