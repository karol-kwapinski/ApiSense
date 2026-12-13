package com.example.Pasieka.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "outdoor_measurements")
public class OutdoorMeasurement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private Integer deviceId;
    private Long uptimeS;
    private Double temp;
    private Double hum;
    private Double pres;
    private Double pm25;
    private Double pm10;
    private String stWeather;
    private String stAir;
    private String season;

    public OutdoorMeasurement() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Integer deviceId) {
        this.deviceId = deviceId;
    }

    public Long getUptimeS() {
        return uptimeS;
    }

    public void setUptimeS(Long uptimeS) {
        this.uptimeS = uptimeS;
    }

    public Double getTemp() {
        return temp;
    }

    public void setTemp(Double temp) {
        this.temp = temp;
    }

    public Double getHum() {
        return hum;
    }

    public void setHum(Double hum) {
        this.hum = hum;
    }

    public Double getPres() {
        return pres;
    }

    public void setPres(Double pres) {
        this.pres = pres;
    }

    public Double getPm25() {
        return pm25;
    }

    public void setPm25(Double pm25) {
        this.pm25 = pm25;
    }

    public Double getPm10() {
        return pm10;
    }

    public void setPm10(Double pm10) {
        this.pm10 = pm10;
    }

    public String getStWeather() {
        return stWeather;
    }

    public void setStWeather(String stWeather) {
        this.stWeather = stWeather;
    }

    public String getStAir() {
        return stAir;
    }

    public void setStAir(String stAir) {
        this.stAir = stAir;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }
}
