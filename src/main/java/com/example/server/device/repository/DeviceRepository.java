package com.example.server.device.repository;

import com.example.server.device.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long>, JpaSpecificationExecutor<Device> {

    Optional<Device> findBySnCode(String snCode);

    boolean existsBySnCode(String snCode);

    List<Device> findBySnCodeIn(Collection<String> snCodes);
}

