package com.example.demo.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.MaintenanceRequest;
import com.example.demo.repository.MaintenanceRequestRepository;

@Service
public class MaintenanceRequestService {

    @Autowired
    private MaintenanceRequestRepository repository;

    @Autowired
    private PriorityCalculatorService priorityCalculator;

    /**
     * Returns all requests sorted by priorityScore DESC,
     * then by downtimeHours DESC as tiebreaker.
     */
    public List<MaintenanceRequest> getAllRequests() {
        return sortByPriority(repository.findAll());
    }

    public Optional<MaintenanceRequest> getRequestById(Long id) {
        return repository.findById(id);
    }

    /**
     * Auto-calculates priorityScore, maintenanceCategory, and requestStatus
     * before persisting.
     */
    public MaintenanceRequest saveRequest(MaintenanceRequest request) {
        priorityCalculator.calculateAll(request);
        return repository.save(request);
    }

    public void deleteRequest(Long id) {
        repository.deleteById(id);
    }

    public List<MaintenanceRequest> searchRequests(String department, String blockName,
            String facilityType, String issueSeverity, String requestStatus, String maintenanceCategory) {
        return sortByPriority(repository.searchRequests(department, blockName, facilityType,
                issueSeverity, requestStatus, maintenanceCategory));
    }

    public List<String> getDistinctDepartments() {
        return repository.findDistinctDepartments();
    }

    public List<String> getDistinctBlockNames() {
        return repository.findDistinctBlockNames();
    }

    public List<String> getDistinctFacilityTypes() {
        return repository.findDistinctFacilityTypes();
    }

    public List<String> getDistinctMaintenanceCategories() {
        return repository.findDistinctMaintenanceCategories();
    }

    /**
     * Sort by priorityScore descending; if same score, higher downtime first;
     * if downtime also same, higher estimated repair cost first.
     */
    private List<MaintenanceRequest> sortByPriority(List<MaintenanceRequest> requests) {
        return requests.stream()
                .sorted(Comparator
                        .comparing(MaintenanceRequest::getPriorityScore,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MaintenanceRequest::getDowntimeHours,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MaintenanceRequest::getEstimatedRepairCost,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }
}
