package com.example.server.apply.service;

import com.example.server.apply.dto.ApplyImportRequest;
import com.example.server.apply.dto.ApplyPreviewResponse;
import com.example.server.apply.entity.DeviceApply;
import com.example.server.apply.repository.DeviceApplyRepository;
import com.example.server.common.JsonHelper;
import com.example.server.device.entity.Device;
import com.example.server.device.repository.DeviceRepository;
import com.example.server.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApplyImportService {

    private final DeviceApplyRepository deviceApplyRepository;
    private final DeviceRepository deviceRepository;
    private final JsonHelper jsonHelper;

    public ApplyImportService(DeviceApplyRepository deviceApplyRepository,
                              DeviceRepository deviceRepository,
                              JsonHelper jsonHelper) {
        this.deviceApplyRepository = deviceApplyRepository;
        this.deviceRepository = deviceRepository;
        this.jsonHelper = jsonHelper;
    }

    public ApplyPreviewResponse preview(ApplyImportRequest request) {
        List<String> serialNumbers = request.getSerialNumbers().stream().distinct().toList();
        List<Device> devices = deviceRepository.findBySnCodeIn(serialNumbers);
        Map<String, Device> bySn = devices.stream().collect(Collectors.toMap(Device::getSnCode, Function.identity()));

        List<String> missing = new ArrayList<>();
        List<String> occupied = new ArrayList<>();
        for (String sn : serialNumbers) {
            Device device = bySn.get(sn);
            if (device == null) {
                missing.add(sn);
            } else if (device.getStatus() != 0) {
                occupied.add(sn);
            }
        }

        ApplyPreviewResponse response = new ApplyPreviewResponse();
        response.setApplyNo(request.getApplyNo());
        response.setParsedQuantity(serialNumbers.size());
        response.setMissingSerialNumbers(missing);
        response.setOccupiedSerialNumbers(occupied);
        response.setCanImport(missing.isEmpty() && occupied.isEmpty() && !deviceApplyRepository.existsByApplyNo(request.getApplyNo()));
        return response;
    }

    @Transactional
    public String confirmImport(ApplyImportRequest request) {
        if (deviceApplyRepository.existsByApplyNo(request.getApplyNo())) {
            throw new BusinessException("申请单号已存在: " + request.getApplyNo());
        }

        ApplyPreviewResponse preview = preview(request);
        if (!preview.getMissingSerialNumbers().isEmpty()) {
            throw new BusinessException("存在无效SN: " + String.join(",", preview.getMissingSerialNumbers()));
        }
        if (!preview.getOccupiedSerialNumbers().isEmpty()) {
            throw new BusinessException("存在已领用设备SN: " + String.join(",", preview.getOccupiedSerialNumbers()));
        }

        List<String> serialNumbers = request.getSerialNumbers().stream().distinct().toList();
        List<Device> devices = deviceRepository.findBySnCodeIn(serialNumbers);
        devices.forEach(device -> {
            device.setStatus(1);
            device.setLocation(request.getPostLocation());
        });
        deviceRepository.saveAll(devices);

        DeviceApply apply = new DeviceApply();
        apply.setApplyNo(request.getApplyNo());
        apply.setUnitName(request.getUnitName());
        apply.setContactPerson(request.getContactPerson());
        apply.setContactPhone(request.getContactPhone());
        apply.setReason(request.getReason());
        apply.setPreLocation(request.getPreLocation());
        apply.setPostLocation(request.getPostLocation());
        apply.setDeviceName(request.getDeviceName());
        apply.setQuantity(request.getQuantity() == null ? serialNumbers.size() : request.getQuantity());
        apply.setConfigParams(jsonHelper.toJson(request.getConfigParams() == null ? List.of() : request.getConfigParams()));
        apply.setSerialNumbers(jsonHelper.toJson(serialNumbers));
        apply.setAssetOwnerSign(request.getAssetOwnerSign());
        apply.setApplyUnitOwnerSign(request.getApplyUnitOwnerSign());
        apply.setReceiverSign(request.getReceiverSign());

        deviceApplyRepository.save(apply);
        return request.getApplyNo();
    }
}

