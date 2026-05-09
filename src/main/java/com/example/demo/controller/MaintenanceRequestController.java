package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.MaintenanceRequest;
import com.example.demo.service.MaintenanceRequestService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceRequestController {

    @Autowired
    private MaintenanceRequestService service;

    // List all requests (with optional search/filter)
    @GetMapping
    public String listRequests(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String blockName,
            @RequestParam(required = false) String facilityType,
            @RequestParam(required = false) String issueSeverity,
            @RequestParam(required = false) String requestStatus,
            @RequestParam(required = false) String maintenanceCategory,
            Model model) {

        List<MaintenanceRequest> requests;

        boolean hasFilter = isNotEmpty(department) || isNotEmpty(blockName) || isNotEmpty(facilityType)
                || isNotEmpty(issueSeverity) || isNotEmpty(requestStatus) || isNotEmpty(maintenanceCategory);

        if (hasFilter) {
            requests = service.searchRequests(department, blockName, facilityType,
                    issueSeverity, requestStatus, maintenanceCategory);
        } else {
            requests = service.getAllRequests();
        }

        model.addAttribute("requests", requests);
        model.addAttribute("selectedDepartment", department);
        model.addAttribute("selectedBlockName", blockName);
        model.addAttribute("selectedFacilityType", facilityType);
        model.addAttribute("selectedIssueSeverity", issueSeverity);
        model.addAttribute("selectedRequestStatus", requestStatus);
        model.addAttribute("selectedMaintenanceCategory", maintenanceCategory);

        // Populate filter dropdowns
        model.addAttribute("departments", service.getDistinctDepartments());
        model.addAttribute("blockNames", service.getDistinctBlockNames());
        model.addAttribute("facilityTypes", service.getDistinctFacilityTypes());
        model.addAttribute("maintenanceCategories", service.getDistinctMaintenanceCategories());

        return "list";
    }

    // Show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("maintenanceRequest", new MaintenanceRequest());
        model.addAttribute("pageTitle", "Add New Maintenance Request");
        return "form";
    }

    // Save new request (priorityScore, category, status are auto-calculated)
    @PostMapping("/save")
    public String saveRequest(@Valid @ModelAttribute("maintenanceRequest") MaintenanceRequest request,
                              BindingResult result, Model model, RedirectAttributes redirectAttributes) {

        // Custom validation: resolvedDate must not be before requestDate
        if (request.getResolvedDate() != null && request.getRequestDate() != null
                && request.getResolvedDate().isBefore(request.getRequestDate())) {
            result.rejectValue("resolvedDate", "error.resolvedDate",
                    "Resolved date cannot be earlier than request date");
        }

        if (result.hasErrors()) {
            model.addAttribute("pageTitle",
                    request.getRequestId() == null ? "Add New Maintenance Request" : "Edit Maintenance Request");
            return "form";
        }

        service.saveRequest(request);
        redirectAttributes.addFlashAttribute("successMessage",
                request.getRequestId() != null ? "Request updated successfully!" : "Request added successfully!");
        return "redirect:/maintenance";
    }

    // View single request
    @GetMapping("/view/{id}")
    public String viewRequest(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return service.getRequestById(id)
                .map(request -> {
                    model.addAttribute("request", request);
                    return "view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
                    return "redirect:/maintenance";
                });
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return service.getRequestById(id)
                .map(request -> {
                    model.addAttribute("maintenanceRequest", request);
                    model.addAttribute("pageTitle", "Edit Maintenance Request");
                    return "form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
                    return "redirect:/maintenance";
                });
    }

    // Delete request
    @GetMapping("/delete/{id}")
    public String deleteRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (service.getRequestById(id).isPresent()) {
            service.deleteRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Request deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
        }
        return "redirect:/maintenance";
    }

    // Redirect root to /maintenance
    @GetMapping("/")
    public String redirectToMaintenance() {
        return "redirect:/maintenance";
    }

    private boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
