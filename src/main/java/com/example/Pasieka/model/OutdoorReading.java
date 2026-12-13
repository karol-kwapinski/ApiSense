package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "outdoor_readings")
@Getter @Setter @NoArgsConstructor
public class OutdoorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime recordedAt = OffsetDateTime.now(ZoneOffset.UTC);

    @Column(name = "uptime_s")
    private Long uptimeS;

    @Column(name = "temp_c")
    private Double tempC;

    @Column(name = "humidity_pct")
    private Double humidityPct;

    @Column(name = "pressure_hpa")
    private Double pressureHpa;

    @Column(name = "pm25")
    private Double pm25;

    @Column(name = "pm10")
    private Double pm10;

    @Column(name = "status_weather", nullable = false, length = 100)
    private String statusWeather;

    @Column(name = "status_air", nullable = false, length = 100)
    private String statusAir;

    @Column(name = "season", nullable = false, length = 10)
    private String season;
}