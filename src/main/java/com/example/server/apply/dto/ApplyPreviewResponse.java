package com.example.server.apply.dto;

import java.util.List;

public class ApplyPreviewResponse {

    private String applyNo;
    private int parsedQuantity;
    private boolean canImport;
    private List<String> missingSerialNumbers;
    private List<String> occupiedSerialNumbers;

    public String getApplyNo() {
        return applyNo;
    }

    public void setApplyNo(String applyNo) {
        this.applyNo = applyNo;
    }

    public int getParsedQuantity() {
        return parsedQuantity;
    }

    public void setParsedQuantity(int parsedQuantity) {
        this.parsedQuantity = parsedQuantity;
    }

    public boolean isCanImport() {
        return canImport;
    }

    public void setCanImport(boolean canImport) {
        this.canImport = canImport;
    }

    public List<String> getMissingSerialNumbers() {
        return missingSerialNumbers;
    }

    public void setMissingSerialNumbers(List<String> missingSerialNumbers) {
        this.missingSerialNumbers = missingSerialNumbers;
    }

    public List<String> getOccupiedSerialNumbers() {
        return occupiedSerialNumbers;
    }

    public void setOccupiedSerialNumbers(List<String> occupiedSerialNumbers) {
        this.occupiedSerialNumbers = occupiedSerialNumbers;
    }
}

