package com.example.server.screen.dto;

import java.util.ArrayList;
import java.util.List;

public class ScreenStatsResponse {

    private long totalCount;
    private long usedCount;
    private long availableCount;
    private List<ScreenTypeStatResponse> typeStats = new ArrayList<>();

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public long getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(long usedCount) {
        this.usedCount = usedCount;
    }

    public long getAvailableCount() {
        return availableCount;
    }

    public void setAvailableCount(long availableCount) {
        this.availableCount = availableCount;
    }

    public List<ScreenTypeStatResponse> getTypeStats() {
        return typeStats;
    }

    public void setTypeStats(List<ScreenTypeStatResponse> typeStats) {
        this.typeStats = typeStats;
    }
}

