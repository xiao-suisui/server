package com.example.server.apply.service;

import com.example.server.apply.dto.ApplyImportRequest;
import com.example.server.apply.dto.ApplyPreviewResponse;
import com.example.server.apply.dto.ApplyRecordResponse;
import com.example.server.apply.entity.DeviceApply;
import com.example.server.apply.repository.DeviceApplyRepository;
import com.example.server.common.PageResponse;
import com.example.server.common.JsonHelper;
import com.example.server.device.entity.Device;
import com.example.server.device.repository.DeviceRepository;
import com.example.server.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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
        response.setParsedQuantity(serialNumbers.size());
        response.setMissingSerialNumbers(missing);
        response.setOccupiedSerialNumbers(occupied);
        response.setCanImport(missing.isEmpty() && occupied.isEmpty());
        return response;
    }

    public PageResponse<ApplyRecordResponse> pageRecords(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page - 1, 0),
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Specification<DeviceApply> specification = (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return cb.conjunction();
            }
            String likeKeyword = "%" + keyword.trim() + "%";
            Predicate unitNameLike = cb.like(root.get("unitName"), likeKeyword);
            Predicate contactPersonLike = cb.like(root.get("contactPerson"), likeKeyword);
            Predicate deviceNameLike = cb.like(root.get("deviceName"), likeKeyword);
            return cb.or(unitNameLike, contactPersonLike, deviceNameLike);
        };

        Page<ApplyRecordResponse> result = deviceApplyRepository.findAll(specification, pageable).map(this::toRecordResponse);
        return PageResponse.from(result);
    }

    @Transactional
    public Long confirmImport(ApplyImportRequest request) {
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
        apply.setApplyImageBase64(request.getApplyImageBase64());
        apply.setApplyImageContentType(request.getApplyImageContentType());
        apply.setApplyImageName(request.getApplyImageName());

        DeviceApply saved = deviceApplyRepository.save(apply);
        return saved.getApplyId();
    }

    public DeviceApply getApplyById(Long applyId) {
        DeviceApply apply = deviceApplyRepository.findById(applyId)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!StringUtils.hasText(apply.getApplyImageBase64())) {
            throw new BusinessException("该申请未保存导入图片");
        }
        return apply;
    }

    @Transactional
    public ApplyRecordResponse updateRecord(Long applyId, ApplyImportRequest request) {
        DeviceApply apply = deviceApplyRepository.findById(applyId)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));

        List<String> serialNumbers = request.getSerialNumbers().stream().distinct().toList();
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
        if (StringUtils.hasText(request.getApplyImageBase64())) {
            apply.setApplyImageBase64(request.getApplyImageBase64());
            apply.setApplyImageContentType(request.getApplyImageContentType());
            apply.setApplyImageName(request.getApplyImageName());
        }

        return toRecordResponse(deviceApplyRepository.save(apply));
    }

    private ApplyRecordResponse toRecordResponse(DeviceApply apply) {
        ApplyRecordResponse response = new ApplyRecordResponse();
        response.setApplyId(apply.getApplyId());
        response.setUnitName(apply.getUnitName());
        response.setContactPerson(apply.getContactPerson());
        response.setContactPhone(apply.getContactPhone());
        response.setReason(apply.getReason());
        response.setPreLocation(apply.getPreLocation());
        response.setPostLocation(apply.getPostLocation());
        response.setDeviceName(apply.getDeviceName());
        response.setQuantity(apply.getQuantity());
        response.setConfigParams(jsonHelper.toStringList(apply.getConfigParams()));
        response.setSerialNumbers(jsonHelper.toStringList(apply.getSerialNumbers()));
        response.setCreatedAt(apply.getCreatedAt());
        response.setHasImage(StringUtils.hasText(apply.getApplyImageBase64()));
        return response;
    }
}

