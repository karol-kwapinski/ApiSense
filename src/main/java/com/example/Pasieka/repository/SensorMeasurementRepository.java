package com.example.Pasieka.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.example.Pasieka.model.SensorMeasurement;

import java.util.List;
import java.util.Optional;

public interface SensorMeasurementRepository extends JpaRepository<SensorMeasurement, Long> {
    Optional<SensorMeasurement> findFirstByHiveIdOrderByTimestampDesc(Integer hiveId);
    List<SensorMeasurement> findTop60ByHiveIdOrderByTimestampDesc(Integer hiveId);

    @Query("SELECT DISTINCT s.hiveId FROM SensorMeasurement s ORDER BY s.hiveId ASC")
    List<Integer> findDistinctHiveIds();
}
