package com.example.server.device.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class DeviceRequest {

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    @NotBlank(message = "SN码不能为空")
    private String snCode;

    @NotEmpty(message = "设备参数不能为空")
    private List<String> params;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态仅支持0或1")
    @Max(value = 1, message = "状态仅支持0或1")
    private Integer status;

    private String location;

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getSnCode() {
        return snCode;
    }

    public void setSnCode(String snCode) {
        this.snCode = snCode;
    }

    public List<String> getParams() {
        return params;
    }

    public void setParams(List<String> params) {
        this.params = params;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}

