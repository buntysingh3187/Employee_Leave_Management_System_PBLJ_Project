package com.example.leavemanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// DISABLED - This controller was causing conflicts with ManagerController
// Keeping file but disabling functionality
//@Controller
//@RequestMapping("/manager")
public class ManagerDashboardController {

    //@GetMapping({"/dashboard", ""})
    public String managerLanding() {
        return "redirect:/manager/approvals";
    }
}


