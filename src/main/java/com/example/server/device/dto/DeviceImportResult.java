package com.example.server.device.dto;

public class DeviceImportResult {

    private int totalRows;
    private int successRows;

    public DeviceImportResult(int totalRows, int successRows) {
        this.totalRows = totalRows;
        this.successRows = successRows;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getSuccessRows() {
        return successRows;
    }

    public void setSuccessRows(int successRows) {
        this.successRows = successRows;
    }
}

