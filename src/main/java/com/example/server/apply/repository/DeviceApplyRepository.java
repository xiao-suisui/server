package com.example.server.apply.repository;

import com.example.server.apply.entity.DeviceApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DeviceApplyRepository extends JpaRepository<DeviceApply, Long>, JpaSpecificationExecutor<DeviceApply> {
}

