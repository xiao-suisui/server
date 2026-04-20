package com.example.server.apply.repository;

import com.example.server.apply.entity.DeviceApply;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceApplyRepository extends JpaRepository<DeviceApply, Long> {

    boolean existsByApplyNo(String applyNo);
}

