package com.example.server.device.controller;

import com.example.server.common.ApiResponse;
import com.example.server.common.PageResponse;
import com.example.server.device.dto.DeviceImportResult;
import com.example.server.device.dto.DeviceRequest;
import com.example.server.device.dto.DeviceResponse;
import com.example.server.device.service.DeviceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/devices")
@Validated
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public ApiResponse<PageResponse<DeviceResponse>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页数量最小为1") int size) {
        return ApiResponse.success(deviceService.page(keyword, status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<DeviceResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(deviceService.detail(id));
    }

    @PostMapping
    public ApiResponse<DeviceResponse> create(@Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<DeviceResponse> update(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/import/excel")
    public ApiResponse<DeviceImportResult> importExcel(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(deviceService.importExcel(file));
    }
}

