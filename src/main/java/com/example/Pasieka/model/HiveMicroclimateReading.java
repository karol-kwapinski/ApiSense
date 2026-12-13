package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "hive_microclimate_readings")
@Getter @Setter @NoArgsConstructor
public class HiveMicroclimateReading {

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

    @Column(name = "status_temp", nullable = false, length = 100)
    private String statusTemp;

    @Column(name = "status_humidity", nullable = false, length = 100)
    private String statusHumidity;

    @Column(name = "status_pressure", nullable = false, length = 100)
    private String statusPressure;

    @Column(name = "status_overall", nullable = false, length = 100)
    private String statusOverall;

    @Column(name = "season", nullable = false, length = 10)
    private String season;
}