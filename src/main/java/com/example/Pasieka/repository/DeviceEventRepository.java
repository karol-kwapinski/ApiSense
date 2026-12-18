package com.example.Pasieka.repository;
import com.example.Pasieka.model.DeviceEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceEventRepository extends JpaRepository<DeviceEvent, Long> {}