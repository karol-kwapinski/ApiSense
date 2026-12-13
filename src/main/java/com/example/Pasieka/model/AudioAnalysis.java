package com.example.Pasieka.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audio_analyses")
public class AudioAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private Integer hiveId;
    private String fileName;
    private String beeRace;
    private String season;
    private Double energyVentilation;
    private Double energyDrone;
    private Double energyQueen;
    private Double energyHiss;
    private Double peakFreq;
    private String conclusion;

    public AudioAnalysis() {}

    public Long getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Integer getHiveId() { return hiveId; }
    public void setHiveId(Integer hiveId) { this.hiveId = hiveId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getBeeRace() { return beeRace; }
    public void setBeeRace(String beeRace) { this.beeRace = beeRace; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public Double getEnergyVentilation() { return energyVentilation; }
    public void setEnergyVentilation(Double energyVentilation) { this.energyVentilation = energyVentilation; }
    public Double getEnergyDrone() { return energyDrone; }
    public void setEnergyDrone(Double energyDrone) { this.energyDrone = energyDrone; }
    public Double getEnergyQueen() { return energyQueen; }
    public void setEnergyQueen(Double energyQueen) { this.energyQueen = energyQueen; }
    public Double getEnergyHiss() { return energyHiss; }
    public void setEnergyHiss(Double energyHiss) { this.energyHiss = energyHiss; }
    public Double getPeakFreq() { return peakFreq; }
    public void setPeakFreq(Double peakFreq) { this.peakFreq = peakFreq; }
    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }
}
