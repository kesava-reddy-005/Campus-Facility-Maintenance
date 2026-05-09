package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.MaintenanceRequest;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    @Query("SELECT m FROM MaintenanceRequest m WHERE " +
           "(:department IS NULL OR :department = '' OR m.department = :department) AND " +
           "(:blockName IS NULL OR :blockName = '' OR m.blockName = :blockName) AND " +
           "(:facilityType IS NULL OR :facilityType = '' OR m.facilityType = :facilityType) AND " +
           "(:issueSeverity IS NULL OR :issueSeverity = '' OR m.issueSeverity = :issueSeverity) AND " +
           "(:requestStatus IS NULL OR :requestStatus = '' OR m.requestStatus = :requestStatus) AND " +
           "(:maintenanceCategory IS NULL OR :maintenanceCategory = '' OR m.maintenanceCategory = :maintenanceCategory)")
    List<MaintenanceRequest> searchRequests(
            @Param("department") String department,
            @Param("blockName") String blockName,
            @Param("facilityType") String facilityType,
            @Param("issueSeverity") String issueSeverity,
            @Param("requestStatus") String requestStatus,
            @Param("maintenanceCategory") String maintenanceCategory);

    @Query("SELECT DISTINCT m.department FROM MaintenanceRequest m ORDER BY m.department")
    List<String> findDistinctDepartments();

    @Query("SELECT DISTINCT m.blockName FROM MaintenanceRequest m ORDER BY m.blockName")
    List<String> findDistinctBlockNames();

    @Query("SELECT DISTINCT m.facilityType FROM MaintenanceRequest m ORDER BY m.facilityType")
    List<String> findDistinctFacilityTypes();

    @Query("SELECT DISTINCT m.maintenanceCategory FROM MaintenanceRequest m ORDER BY m.maintenanceCategory")
    List<String> findDistinctMaintenanceCategories();
}
