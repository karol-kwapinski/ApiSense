package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record HiveMeasurementRequest(
        Integer hiveId,
        OffsetDateTime timestamp,
        Long arduinoUptimeS,
        Double tempC,
        Double humidityPct,
        Double pressureHpa,
        String statusTemp,
        String statusHumidity,
        String statusPressure,
        String statusOverall,
        String beeRace,
        String season
) {}