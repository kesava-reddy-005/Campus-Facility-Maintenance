package com.example.demo.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.service.AnalyticsService;

@Controller
public class DashboardController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        Map<String, Object> stats = analyticsService.computeAnalytics();
        stats.forEach(model::addAttribute);
        return "dashboard";
    }
}
