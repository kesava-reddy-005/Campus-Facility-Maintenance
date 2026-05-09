package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.model.MaintenanceRequest;

@Service
public class PriorityCalculatorService {

    /**
     * Calculates and sets all auto-computed fields:
     * priorityScore, maintenanceCategory, requestStatus,
     * and the sub-scores (severityScore, downtimeScore, costScore).
     */
    public void calculateAll(MaintenanceRequest request) {
        calculateScores(request);
        calculateCategory(request);
        calculateStatus(request);
    }

    private void calculateScores(MaintenanceRequest request) {
        // Severity Score: High=30, Medium=20, Low=10
        int sevScore = 10;
        if ("High".equalsIgnoreCase(request.getIssueSeverity())) {
            sevScore = 30;
        } else if ("Medium".equalsIgnoreCase(request.getIssueSeverity())) {
            sevScore = 20;
        }

        // Downtime Score: <5hrs=10, 5-24hrs=20, >24hrs=30
        int dtScore = 10;
        double downtime = request.getDowntimeHours() != null ? request.getDowntimeHours() : 0;
        if (downtime > 24) {
            dtScore = 30;
        } else if (downtime >= 5) {
            dtScore = 20;
        }

        // Cost Score: <1000=10, 1000-5000=20, >5000=30
        int cScore = 10;
        double estCost = request.getEstimatedRepairCost() != null ? request.getEstimatedRepairCost() : 0;
        if (estCost > 5000) {
            cScore = 30;
        } else if (estCost >= 1000) {
            cScore = 20;
        }

        // Set sub-scores
        request.setSeverityScore(sevScore);
        request.setDowntimeScore(dtScore);
        request.setCostScore(cScore);

        // Total priority score = severity + downtime + cost
        request.setPriorityScore(sevScore + dtScore + cScore);
    }

    private void calculateCategory(MaintenanceRequest request) {
        int priority = request.getPriorityScore() != null ? request.getPriorityScore() : 0;

        // Base category based on priority score
        String category;
        if (priority >= 70) {
            category = "Urgent";
        } else if (priority >= 50) {
            category = "Important";
        } else {
            category = "Routine";
        }

        // Special rule: High severity + downtime > 24hrs => force Urgent
        double downtime = request.getDowntimeHours() != null ? request.getDowntimeHours() : 0;
        if ("High".equalsIgnoreCase(request.getIssueSeverity()) && downtime > 24) {
            category = "Urgent";
        }

        request.setMaintenanceCategory(category);
    }

    private void calculateStatus(MaintenanceRequest request) {
        if (request.getResolvedDate() == null) {
            // No resolved date => Pending
            request.setRequestStatus("Pending");
        } else {
            double actual = request.getActualRepairCost() != null ? request.getActualRepairCost() : 0;
            double estimated = request.getEstimatedRepairCost() != null ? request.getEstimatedRepairCost() : 0;

            if (actual > estimated) {
                request.setRequestStatus("Resolved with Extra Cost");
            } else {
                request.setRequestStatus("Resolved");
            }
        }
    }
}
