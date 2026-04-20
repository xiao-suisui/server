package com.example.server.screen.service;

import com.example.server.apply.dto.ApplyRecordResponse;
import com.example.server.apply.service.ApplyImportService;
import com.example.server.common.PageResponse;
import com.example.server.device.entity.Device;
import com.example.server.device.repository.DeviceRepository;
import com.example.server.screen.dto.ScreenStatsResponse;
import com.example.server.screen.dto.ScreenTypeStatResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScreenService {

    private final DeviceRepository deviceRepository;
    private final ApplyImportService applyImportService;

    public ScreenService(DeviceRepository deviceRepository, ApplyImportService applyImportService) {
        this.deviceRepository = deviceRepository;
        this.applyImportService = applyImportService;
    }

    public ScreenStatsResponse stats() {
        List<Device> devices = deviceRepository.findAll();
        long totalCount = devices.size();
        long usedCount = devices.stream().filter(x -> x.getStatus() != null && x.getStatus() == 1).count();

        Map<String, ScreenTypeStatResponse> grouped = new LinkedHashMap<>();
        for (Device device : devices) {
            String key = StringUtils.hasText(device.getDeviceName()) ? device.getDeviceName() : "未命名设备";
            ScreenTypeStatResponse item = grouped.computeIfAbsent(key, ignored -> {
                ScreenTypeStatResponse type = new ScreenTypeStatResponse();
                type.setDeviceName(key);
                return type;
            });
            item.setTotalCount(item.getTotalCount() + 1);
            if (device.getStatus() != null && device.getStatus() == 1) {
                item.setUsedCount(item.getUsedCount() + 1);
            } else {
                item.setAvailableCount(item.getAvailableCount() + 1);
            }
        }

        List<ScreenTypeStatResponse> typeStats = new ArrayList<>(grouped.values());
        typeStats.sort((a, b) -> Long.compare(b.getTotalCount(), a.getTotalCount()));

        ScreenStatsResponse response = new ScreenStatsResponse();
        response.setTotalCount(totalCount);
        response.setUsedCount(usedCount);
        response.setAvailableCount(totalCount - usedCount);
        response.setTypeStats(typeStats);
        return response;
    }

    public PageResponse<ApplyRecordResponse> pageApplyRecords(String keyword, int page, int size) {
        return applyImportService.pageRecords(keyword, page, size);
    }
}


