package com.example.Pasieka.repository;
import com.example.Pasieka.model.OutdoorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OutdoorReadingRepository extends JpaRepository<OutdoorReading, Long> {
    Optional<OutdoorReading> findFirstByDeviceIdOrderByRecordedAtDesc(Long deviceId);
}