package com.example.server.apply.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "t_device_apply")
public class DeviceApply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "apply_id")
    private Long applyId;

    @Column(name = "unit_name", nullable = false, length = 128)
    private String unitName;

    @Column(name = "contact_person", nullable = false, length = 64)
    private String contactPerson;

    @Column(name = "contact_phone", nullable = false, length = 32)
    private String contactPhone;

    @Column(name = "reason")
    private String reason;

    @Column(name = "pre_location", nullable = false, length = 256)
    private String preLocation;

    @Column(name = "post_location", nullable = false, length = 256)
    private String postLocation;

    @Column(name = "device_name", nullable = false, length = 128)
    private String deviceName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "config_params", columnDefinition = "json")
    private String configParams;

    @Column(name = "serial_numbers", nullable = false, columnDefinition = "json")
    private String serialNumbers;

    @Column(name = "asset_owner_sign", length = 256)
    private String assetOwnerSign;

    @Column(name = "apply_unit_owner_sign", length = 256)
    private String applyUnitOwnerSign;

    @Column(name = "receiver_sign", length = 256)
    private String receiverSign;

    @Lob
    @Column(name = "apply_image_base64", columnDefinition = "longtext")
    private String applyImageBase64;

    @Column(name = "apply_image_content_type", length = 64)
    private String applyImageContentType;

    @Column(name = "apply_image_name", length = 255)
    private String applyImageName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getApplyId() {
        return applyId;
    }

    public void setApplyId(Long applyId) {
        this.applyId = applyId;
    }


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

    public String getConfigParams() {
        return configParams;
    }

    public void setConfigParams(String configParams) {
        this.configParams = configParams;
    }

    public String getSerialNumbers() {
        return serialNumbers;
    }

    public void setSerialNumbers(String serialNumbers) {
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

