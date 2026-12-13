package com.example.Pasieka.repository;
import com.example.Pasieka.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByDeviceTypeAndDeviceNumber(String deviceType, Integer deviceNumber);
}