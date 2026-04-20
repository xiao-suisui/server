package com.example.server.screen.controller;

import com.example.server.apply.dto.ApplyRecordResponse;
import com.example.server.common.ApiResponse;
import com.example.server.common.PageResponse;
import com.example.server.screen.dto.ScreenStatsResponse;
import com.example.server.screen.service.ScreenService;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/screen")
@Validated
public class  ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @GetMapping("/stats")
    public ApiResponse<ScreenStatsResponse> stats() {
        return ApiResponse.success(screenService.stats());
    }

    @GetMapping("/apply-records")
    public ApiResponse<PageResponse<ApplyRecordResponse>> pageApplyRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "每页数量最小为1") int size) {
        return ApiResponse.success(screenService.pageApplyRecords(keyword, page, size));
    }
}

