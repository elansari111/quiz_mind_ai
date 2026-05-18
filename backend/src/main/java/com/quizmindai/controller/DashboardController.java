package com.quizmindai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard-prof")
    public String professorDashboard() {
        return "dashboard-prof";
    }

    @GetMapping("/dashboard-student")
    public String studentDashboard() {
        return "dashboard-student";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }
}
