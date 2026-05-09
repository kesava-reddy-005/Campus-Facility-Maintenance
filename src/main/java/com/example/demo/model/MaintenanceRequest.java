package com.example.demo.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "maintenance_requests")
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @NotBlank(message = "Raised-by name is required")
    @Column(nullable = false)
    private String raisedByName;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Block name is required")
    private String blockName;

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotBlank(message = "Facility type is required")
    private String facilityType;

    @NotBlank(message = "Issue description is required")
    @Column(columnDefinition = "TEXT")
    private String issueDescription;

    @NotNull(message = "Request date is required")
    private LocalDate requestDate;

    private LocalDate resolvedDate;

    @NotBlank(message = "Issue severity is required")
    private String issueSeverity;

    @NotNull(message = "Estimated repair cost is required")
    @DecimalMin(value = "0.0", message = "Estimated repair cost cannot be negative")
    private Double estimatedRepairCost;

    @NotNull(message = "Actual repair cost is required")
    @DecimalMin(value = "0.0", message = "Actual repair cost cannot be negative")
    private Double actualRepairCost;

    @NotNull(message = "Downtime hours is required")
    @DecimalMin(value = "0.0", message = "Downtime hours cannot be negative")
    private Double downtimeHours;

    // Auto-calculated fields (no manual validation needed)
    private Integer priorityScore;

    private String requestStatus;

    private String maintenanceCategory;

    // Sub-scores for display breakdown
    private Integer severityScore;
    private Integer downtimeScore;
    private Integer costScore;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    // Default constructor
    public MaintenanceRequest() {
    }

    // Getters and Setters

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getRaisedByName() {
        return raisedByName;
    }

    public void setRaisedByName(String raisedByName) {
        this.raisedByName = raisedByName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getBlockName() {
        return blockName;
    }

    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getFacilityType() {
        return facilityType;
    }

    public void setFacilityType(String facilityType) {
        this.facilityType = facilityType;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDate getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDate resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getIssueSeverity() {
        return issueSeverity;
    }

    public void setIssueSeverity(String issueSeverity) {
        this.issueSeverity = issueSeverity;
    }

    public Double getEstimatedRepairCost() {
        return estimatedRepairCost;
    }

    public void setEstimatedRepairCost(Double estimatedRepairCost) {
        this.estimatedRepairCost = estimatedRepairCost;
    }

    public Double getActualRepairCost() {
        return actualRepairCost;
    }

    public void setActualRepairCost(Double actualRepairCost) {
        this.actualRepairCost = actualRepairCost;
    }

    public Double getDowntimeHours() {
        return downtimeHours;
    }

    public void setDowntimeHours(Double downtimeHours) {
        this.downtimeHours = downtimeHours;
    }

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getMaintenanceCategory() {
        return maintenanceCategory;
    }

    public void setMaintenanceCategory(String maintenanceCategory) {
        this.maintenanceCategory = maintenanceCategory;
    }

    public Integer getSeverityScore() {
        return severityScore;
    }

    public void setSeverityScore(Integer severityScore) {
        this.severityScore = severityScore;
    }

    public Integer getDowntimeScore() {
        return downtimeScore;
    }

    public void setDowntimeScore(Integer downtimeScore) {
        this.downtimeScore = downtimeScore;
    }

    public Integer getCostScore() {
        return costScore;
    }

    public void setCostScore(Integer costScore) {
        this.costScore = costScore;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
