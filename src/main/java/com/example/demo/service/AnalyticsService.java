package com.example.demo.service;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.BlockSummary;
import com.example.demo.model.MaintenanceRequest;
import com.example.demo.repository.MaintenanceRequestRepository;

@Service
public class AnalyticsService {

    @Autowired
    private MaintenanceRequestRepository repository;

    public Map<String, Object> computeAnalytics() {
        List<MaintenanceRequest> all = repository.findAll();
        Map<String, Object> stats = new LinkedHashMap<>();

        long total = all.size();
        stats.put("totalRequests", total);

        // Status counts
        long pending = all.stream().filter(r -> "Pending".equals(r.getRequestStatus())).count();
        long resolved = all.stream().filter(r -> "Resolved".equals(r.getRequestStatus())).count();
        long extraCost = all.stream().filter(r -> "Resolved with Extra Cost".equals(r.getRequestStatus())).count();
        stats.put("pendingRequests", pending);
        stats.put("resolvedRequests", resolved);
        stats.put("extraCostRequests", extraCost);

        // Category counts
        long routine = all.stream().filter(r -> "Routine".equals(r.getMaintenanceCategory())).count();
        long important = all.stream().filter(r -> "Important".equals(r.getMaintenanceCategory())).count();
        long urgent = all.stream().filter(r -> "Urgent".equals(r.getMaintenanceCategory())).count();
        stats.put("routineRequests", routine);
        stats.put("importantRequests", important);
        stats.put("urgentRequests", urgent);

        // Department-wise count
        Map<String, Long> deptCount = all.stream()
                .collect(Collectors.groupingBy(MaintenanceRequest::getDepartment, TreeMap::new, Collectors.counting()));
        stats.put("departmentWise", deptCount);

        // Block-wise count
        Map<String, Long> blockCount = all.stream()
                .collect(Collectors.groupingBy(MaintenanceRequest::getBlockName, TreeMap::new, Collectors.counting()));
        stats.put("blockWise", blockCount);

        // Facility-type-wise count
        Map<String, Long> facilityCount = all.stream()
                .collect(Collectors.groupingBy(MaintenanceRequest::getFacilityType, TreeMap::new, Collectors.counting()));
        stats.put("facilityTypeWise", facilityCount);

        // Severity-wise count
        Map<String, Long> severityCount = all.stream()
                .collect(Collectors.groupingBy(MaintenanceRequest::getIssueSeverity, TreeMap::new, Collectors.counting()));
        stats.put("severityWise", severityCount);

        // Cost totals
        double totalEstCost = all.stream().mapToDouble(r -> r.getEstimatedRepairCost() != null ? r.getEstimatedRepairCost() : 0).sum();
        double totalActCost = all.stream().mapToDouble(r -> r.getActualRepairCost() != null ? r.getActualRepairCost() : 0).sum();
        stats.put("totalEstimatedCost", Math.round(totalEstCost * 100.0) / 100.0);
        stats.put("totalActualCost", Math.round(totalActCost * 100.0) / 100.0);

        // Averages
        double avgDowntime = all.stream().mapToDouble(r -> r.getDowntimeHours() != null ? r.getDowntimeHours() : 0).average().orElse(0);
        double avgPriority = all.stream().mapToInt(r -> r.getPriorityScore() != null ? r.getPriorityScore() : 0).average().orElse(0);
        stats.put("avgDowntimeHours", Math.round(avgDowntime * 100.0) / 100.0);
        stats.put("avgPriorityScore", Math.round(avgPriority * 100.0) / 100.0);

        // Min/Max priority
        int highestPriority = all.stream().mapToInt(r -> r.getPriorityScore() != null ? r.getPriorityScore() : 0).max().orElse(0);
        int lowestPriority = all.stream().mapToInt(r -> r.getPriorityScore() != null ? r.getPriorityScore() : 0).min().orElse(0);
        stats.put("highestPriorityScore", highestPriority);
        stats.put("lowestPriorityScore", lowestPriority);

        // Block with highest urgent requests
        String blockMostUrgent = all.stream()
                .filter(r -> "Urgent".equals(r.getMaintenanceCategory()))
                .collect(Collectors.groupingBy(MaintenanceRequest::getBlockName, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
        stats.put("blockHighestUrgent", blockMostUrgent);

        // Resolved percentage
        double resolvedPct = total > 0 ? Math.round(((resolved + extraCost) * 100.0 / total) * 100.0) / 100.0 : 0;
        stats.put("resolvedPercentage", resolvedPct);

        // Block-wise summary table
        stats.put("blockSummaries", computeBlockSummaries(all));

        // Top 5 by priority score (desc), then downtime (desc), then est cost (desc)
        List<MaintenanceRequest> top5 = all.stream()
                .sorted(Comparator
                        .comparing(MaintenanceRequest::getPriorityScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MaintenanceRequest::getDowntimeHours, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MaintenanceRequest::getEstimatedRepairCost, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .collect(Collectors.toList());
        stats.put("top5Requests", top5);

        return stats;
    }

    private List<BlockSummary> computeBlockSummaries(List<MaintenanceRequest> all) {
        Map<String, List<MaintenanceRequest>> byBlock = all.stream()
                .collect(Collectors.groupingBy(MaintenanceRequest::getBlockName, TreeMap::new, Collectors.toList()));

        List<BlockSummary> summaries = new ArrayList<>();
        for (Map.Entry<String, List<MaintenanceRequest>> entry : byBlock.entrySet()) {
            List<MaintenanceRequest> blockReqs = entry.getValue();
            BlockSummary bs = new BlockSummary(entry.getKey());
            long t = blockReqs.size();
            long p = blockReqs.stream().filter(r -> "Pending".equals(r.getRequestStatus())).count();
            long res = blockReqs.stream().filter(r -> "Resolved".equals(r.getRequestStatus()) || "Resolved with Extra Cost".equals(r.getRequestStatus())).count();
            long urg = blockReqs.stream().filter(r -> "Urgent".equals(r.getMaintenanceCategory())).count();
            double estCost = blockReqs.stream().mapToDouble(r -> r.getEstimatedRepairCost() != null ? r.getEstimatedRepairCost() : 0).sum();
            double actCost = blockReqs.stream().mapToDouble(r -> r.getActualRepairCost() != null ? r.getActualRepairCost() : 0).sum();
            double avgDt = blockReqs.stream().mapToDouble(r -> r.getDowntimeHours() != null ? r.getDowntimeHours() : 0).average().orElse(0);

            bs.setTotalRequests(t);
            bs.setPendingRequests(p);
            bs.setResolvedRequests(res);
            bs.setUrgentRequests(urg);
            bs.setTotalEstimatedCost(Math.round(estCost * 100.0) / 100.0);
            bs.setTotalActualCost(Math.round(actCost * 100.0) / 100.0);
            bs.setAvgDowntimeHours(Math.round(avgDt * 100.0) / 100.0);
            bs.setResolvedPercentage(t > 0 ? Math.round((res * 100.0 / t) * 100.0) / 100.0 : 0);
            summaries.add(bs);
        }
        return summaries;
    }
}
