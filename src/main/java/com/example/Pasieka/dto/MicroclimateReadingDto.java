package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record MicroclimateReadingDto(
        Long id,
        OffsetDateTime timestamp,
        Integer hiveId,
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