package com.example.Pasieka.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_measurements")
public class SensorMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private Integer hiveId;
    private Long arduinoUptimeS;
    private Double tempC;
    private Double humidityPct;
    private Double pressureHpa;
    private String statusTemp;
    private String statusHumidity;
    private String statusPressure;
    private String statusOverall;
    private String beeRace;
    private String season;

    public SensorMeasurement() {}

    public Long getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Integer getHiveId() { return hiveId; }
    public void setHiveId(Integer hiveId) { this.hiveId = hiveId; }
    public Long getArduinoUptimeS() { return arduinoUptimeS; }
    public void setArduinoUptimeS(Long arduinoUptimeS) { this.arduinoUptimeS = arduinoUptimeS; }
    public Double getTempC() { return tempC; }
    public void setTempC(Double tempC) { this.tempC = tempC; }
    public Double getHumidityPct() { return humidityPct; }
    public void setHumidityPct(Double humidityPct) { this.humidityPct = humidityPct; }
    public Double getPressureHpa() { return pressureHpa; }
    public void setPressureHpa(Double pressureHpa) { this.pressureHpa = pressureHpa; }
    public String getStatusTemp() { return statusTemp; }
    public void setStatusTemp(String statusTemp) { this.statusTemp = statusTemp; }
    public String getStatusHumidity() { return statusHumidity; }
    public void setStatusHumidity(String statusHumidity) { this.statusHumidity = statusHumidity; }
    public String getStatusPressure() { return statusPressure; }
    public void setStatusPressure(String statusPressure) { this.statusPressure = statusPressure; }
    public String getStatusOverall() { return statusOverall; }
    public void setStatusOverall(String statusOverall) { this.statusOverall = statusOverall; }
    public String getBeeRace() { return beeRace; }
    public void setBeeRace(String beeRace) { this.beeRace = beeRace; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
}