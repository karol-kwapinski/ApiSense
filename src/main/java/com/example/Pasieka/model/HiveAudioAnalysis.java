package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "hive_audio_analyses")
@Getter @Setter @NoArgsConstructor
public class HiveAudioAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime recordedAt = OffsetDateTime.now(ZoneOffset.UTC);

    @Column(name = "wav_file_path", nullable = false, length = 255)
    private String wavFilePath;

    @Column(name = "e_ventilation", nullable = false)
    private Double energyVentilation;

    @Column(name = "e_drone", nullable = false)
    private Double energyDrone;

    @Column(name = "e_queen", nullable = false)
    private Double energyQueen;

    @Column(name = "e_hiss", nullable = false)
    private Double energyHiss;

    @Column(name = "peak_freq_hz", nullable = false)
    private Double peakFreqHz;

    @Column(name = "conclusion", nullable = false, length = 100)
    private String conclusion;

    @Column(name = "alert_code", nullable = false, length = 20)
    private String alertCode;

    @Column(name = "season", nullable = false, length = 10)
    private String season;
}