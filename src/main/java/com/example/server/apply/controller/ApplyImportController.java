package com.example.server.apply.controller;

import com.example.server.apply.dto.ApplyImportRequest;
import com.example.server.apply.dto.ApplyPreviewResponse;
import com.example.server.apply.dto.ApplyRecordResponse;
import com.example.server.apply.entity.DeviceApply;
import com.example.server.apply.service.ApplyImportService;
import com.example.server.apply.service.ApplyImageUploadService;
import com.example.server.common.ApiResponse;
import com.example.server.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api/apply-import")
@Validated
public class ApplyImportController {

    private final ApplyImportService applyImportService;
    private final ApplyImageUploadService applyImageUploadService;

    public ApplyImportController(ApplyImportService applyImportService,
                                 ApplyImageUploadService applyImageUploadService) {
        this.applyImportService = applyImportService;
        this.applyImageUploadService = applyImageUploadService;
    }

    @PostMapping("/preview")
    public ApiResponse<ApplyPreviewResponse> preview(@Valid @RequestBody ApplyImportRequest request) {
        return ApiResponse.success(applyImportService.preview(request));
    }

    @PostMapping("/confirm")
    public ApiResponse<Map<String, String>> confirm(@Valid @RequestBody ApplyImportRequest request) {
        Long applyId = applyImportService.confirmImport(request);
        return ApiResponse.success(Map.of("applyId", String.valueOf(applyId)));
    }

    @GetMapping("/records")
    public ApiResponse<PageResponse<ApplyRecordResponse>> pageRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(applyImportService.pageRecords(keyword, page, size));
    }

    @PutMapping("/records/{applyId}")
    public ApiResponse<ApplyRecordResponse> updateRecord(@PathVariable Long applyId,
                                                         @Valid @RequestBody ApplyImportRequest request) {
        return ApiResponse.success(applyImportService.updateRecord(applyId, request));
    }

    @PostMapping("/upload-image")
    public ApiResponse<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(applyImageUploadService.upload(file));
    }

    @GetMapping("/{applyId}/image")
    public ResponseEntity<byte[]> previewImage(@PathVariable Long applyId) {
        DeviceApply apply = applyImportService.getApplyById(applyId);
        byte[] bytes = Base64.getDecoder().decode(apply.getApplyImageBase64());

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(apply.getApplyImageContentType());
        } catch (Exception ignore) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        if (apply.getApplyImageName() != null) {
            headers.setContentDispositionFormData("inline", apply.getApplyImageName());
        }

        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}

