package com.example.server.apply.controller;

import com.example.server.apply.dto.ApplyImportRequest;
import com.example.server.apply.dto.ApplyPreviewResponse;
import com.example.server.apply.service.ApplyImportService;
import com.example.server.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/apply-import")
public class ApplyImportController {

    private final ApplyImportService applyImportService;

    public ApplyImportController(ApplyImportService applyImportService) {
        this.applyImportService = applyImportService;
    }

    @PostMapping("/preview")
    public ApiResponse<ApplyPreviewResponse> preview(@Valid @RequestBody ApplyImportRequest request) {
        return ApiResponse.success(applyImportService.preview(request));
    }

    @PostMapping("/confirm")
    public ApiResponse<Map<String, String>> confirm(@Valid @RequestBody ApplyImportRequest request) {
        String applyNo = applyImportService.confirmImport(request);
        return ApiResponse.success(Map.of("applyNo", applyNo));
    }
}

