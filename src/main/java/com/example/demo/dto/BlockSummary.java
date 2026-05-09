package com.example.demo.dto;

public class BlockSummary {
    private String blockName;
    private long totalRequests;
    private long pendingRequests;
    private long resolvedRequests;
    private long urgentRequests;
    private double totalEstimatedCost;
    private double totalActualCost;
    private double avgDowntimeHours;
    private double resolvedPercentage;

    public BlockSummary() {}

    public BlockSummary(String blockName) {
        this.blockName = blockName;
    }

    public String getBlockName() { return blockName; }
    public void setBlockName(String blockName) { this.blockName = blockName; }

    public long getTotalRequests() { return totalRequests; }
    public void setTotalRequests(long totalRequests) { this.totalRequests = totalRequests; }

    public long getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }

    public long getResolvedRequests() { return resolvedRequests; }
    public void setResolvedRequests(long resolvedRequests) { this.resolvedRequests = resolvedRequests; }

    public long getUrgentRequests() { return urgentRequests; }
    public void setUrgentRequests(long urgentRequests) { this.urgentRequests = urgentRequests; }

    public double getTotalEstimatedCost() { return totalEstimatedCost; }
    public void setTotalEstimatedCost(double totalEstimatedCost) { this.totalEstimatedCost = totalEstimatedCost; }

    public double getTotalActualCost() { return totalActualCost; }
    public void setTotalActualCost(double totalActualCost) { this.totalActualCost = totalActualCost; }

    public double getAvgDowntimeHours() { return avgDowntimeHours; }
    public void setAvgDowntimeHours(double avgDowntimeHours) { this.avgDowntimeHours = avgDowntimeHours; }

    public double getResolvedPercentage() { return resolvedPercentage; }
    public void setResolvedPercentage(double resolvedPercentage) { this.resolvedPercentage = resolvedPercentage; }
}
