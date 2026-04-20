package com.example.server.apply.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class ApplyImportRequest {

    @NotBlank(message = "领用单位不能为空")
    private String unitName;

    @NotBlank(message = "联系人不能为空")
    private String contactPerson;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    private String reason;

    @NotBlank(message = "领用前位置不能为空")
    private String preLocation;

    @NotBlank(message = "领用后位置不能为空")
    private String postLocation;

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    private Integer quantity;

    private List<String> configParams;

    @NotEmpty(message = "序列号不能为空")
    private List<String> serialNumbers;

    private String assetOwnerSign;

    private String applyUnitOwnerSign;

    private String receiverSign;

    private String applyImageBase64;

    private String applyImageContentType;

    private String applyImageName;


    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPreLocation() {
        return preLocation;
    }

    public void setPreLocation(String preLocation) {
        this.preLocation = preLocation;
    }

    public String getPostLocation() {
        return postLocation;
    }

    public void setPostLocation(String postLocation) {
        this.postLocation = postLocation;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public List<String> getConfigParams() {
        return configParams;
    }

    public void setConfigParams(List<String> configParams) {
        this.configParams = configParams;
    }

    public List<String> getSerialNumbers() {
        return serialNumbers;
    }

    public void setSerialNumbers(List<String> serialNumbers) {
        this.serialNumbers = serialNumbers;
    }

    public String getAssetOwnerSign() {
        return assetOwnerSign;
    }

    public void setAssetOwnerSign(String assetOwnerSign) {
        this.assetOwnerSign = assetOwnerSign;
    }

    public String getApplyUnitOwnerSign() {
        return applyUnitOwnerSign;
    }

    public void setApplyUnitOwnerSign(String applyUnitOwnerSign) {
        this.applyUnitOwnerSign = applyUnitOwnerSign;
    }

    public String getReceiverSign() {
        return receiverSign;
    }

    public void setReceiverSign(String receiverSign) {
        this.receiverSign = receiverSign;
    }

    public String getApplyImageBase64() {
        return applyImageBase64;
    }

    public void setApplyImageBase64(String applyImageBase64) {
        this.applyImageBase64 = applyImageBase64;
    }

    public String getApplyImageContentType() {
        return applyImageContentType;
    }

    public void setApplyImageContentType(String applyImageContentType) {
        this.applyImageContentType = applyImageContentType;
    }

    public String getApplyImageName() {
        return applyImageName;
    }

    public void setApplyImageName(String applyImageName) {
        this.applyImageName = applyImageName;
    }
}

