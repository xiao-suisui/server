package com.example.server.device.service;

import com.example.server.common.JsonHelper;
import com.example.server.common.PageResponse;
import com.example.server.device.dto.DeviceImportResult;
import com.example.server.device.dto.DeviceRequest;
import com.example.server.device.dto.DeviceResponse;
import com.example.server.device.entity.Device;
import com.example.server.device.repository.DeviceRepository;
import com.example.server.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final JsonHelper jsonHelper;

    public DeviceService(DeviceRepository deviceRepository, JsonHelper jsonHelper) {
        this.deviceRepository = deviceRepository;
        this.jsonHelper = jsonHelper;
    }

    public PageResponse<DeviceResponse> page(String keyword, Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
        Specification<Device> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                Predicate nameLike = cb.like(root.get("deviceName"), "%" + keyword.trim() + "%");
                Predicate snLike = cb.like(root.get("snCode"), "%" + keyword.trim() + "%");
                predicates.add(cb.or(nameLike, snLike));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<DeviceResponse> result = deviceRepository.findAll(specification, pageable).map(this::toResponse);
        return PageResponse.from(result);
    }

    public DeviceResponse detail(Long id) {
        Device entity = deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));
        return toResponse(entity);
    }

    @Transactional
    public DeviceResponse create(DeviceRequest request) {
        if (deviceRepository.existsBySnCode(request.getSnCode())) {
            throw new BusinessException("SN码已存在: " + request.getSnCode());
        }
        Device entity = new Device();
        fillDevice(entity, request);
        return toResponse(deviceRepository.save(entity));
    }

    @Transactional
    public DeviceResponse update(Long id, DeviceRequest request) {
        Device entity = deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));

        if (!entity.getSnCode().equals(request.getSnCode()) && deviceRepository.existsBySnCode(request.getSnCode())) {
            throw new BusinessException("SN码已存在: " + request.getSnCode());
        }

        fillDevice(entity, request);
        return toResponse(deviceRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Device entity = deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));
        if (entity.getStatus() == 1) {
            throw new BusinessException("设备已领用，不允许删除");
        }
        deviceRepository.delete(entity);
    }

    @Transactional
    public DeviceImportResult importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("导入文件不能为空");
        }

        List<Device> parsedDevices = parseExcel(file);
        if (parsedDevices.isEmpty()) {
            throw new BusinessException("Excel未读取到有效数据");
        }

        Set<String> duplicateInFile = findDuplicates(parsedDevices.stream().map(Device::getSnCode).toList());
        if (!duplicateInFile.isEmpty()) {
            throw new BusinessException("Excel中存在重复SN: " + String.join(",", duplicateInFile));
        }

        List<String> conflictSn = parsedDevices.stream()
                .map(Device::getSnCode)
                .filter(deviceRepository::existsBySnCode)
                .toList();
        if (!conflictSn.isEmpty()) {
            throw new BusinessException("SN冲突，已拒绝导入: " + String.join(",", conflictSn));
        }

        deviceRepository.saveAll(parsedDevices);
        return new DeviceImportResult(parsedDevices.size(), parsedDevices.size());
    }

    private Set<String> findDuplicates(List<String> values) {
        Set<String> seen = new HashSet<>();
        Set<String> duplicate = new LinkedHashSet<>();
        for (String value : values) {
            if (!seen.add(value)) {
                duplicate.add(value);
            }
        }
        return duplicate;
    }

    private List<Device> parseExcel(MultipartFile file) {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            List<Device> results = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String deviceName = formatter.formatCellValue(row.getCell(0)).trim();
                String snCode = formatter.formatCellValue(row.getCell(1)).trim();
                String paramsRaw = formatter.formatCellValue(row.getCell(2)).trim();
                String location = formatter.formatCellValue(row.getCell(3)).trim();

                if (!StringUtils.hasText(deviceName) && !StringUtils.hasText(snCode)) {
                    continue;
                }
                if (!StringUtils.hasText(deviceName) || !StringUtils.hasText(snCode) || !StringUtils.hasText(paramsRaw)) {
                    throw new BusinessException("第" + (i + 1) + "行数据不完整");
                }

                List<String> params = Arrays.stream(paramsRaw.split("\\r?\\n|;"))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toList());
                if (params.isEmpty()) {
                    throw new BusinessException("第" + (i + 1) + "行参数不能为空");
                }

                Device device = new Device();
                device.setDeviceName(deviceName);
                device.setSnCode(snCode);
                device.setParams(jsonHelper.toJson(params));
                device.setStatus(0);
                device.setLocation(location);
                results.add(device);
            }
            return results;
        } catch (IOException e) {
            throw new BusinessException("Excel读取失败");
        }
    }

    private void fillDevice(Device entity, DeviceRequest request) {
        entity.setDeviceName(request.getDeviceName().trim());
        entity.setSnCode(request.getSnCode().trim());
        entity.setParams(jsonHelper.toJson(request.getParams()));
        entity.setStatus(request.getStatus());
        entity.setLocation(request.getLocation());
    }

    private DeviceResponse toResponse(Device entity) {
        DeviceResponse response = new DeviceResponse();
        response.setDeviceId(entity.getDeviceId());
        response.setDeviceName(entity.getDeviceName());
        response.setSnCode(entity.getSnCode());
        response.setParams(jsonHelper.toStringList(entity.getParams()));
        response.setStatus(entity.getStatus());
        response.setLocation(entity.getLocation());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}

