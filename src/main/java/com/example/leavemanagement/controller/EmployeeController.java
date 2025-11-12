package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.LeaveType;
import com.example.leavemanagement.model.User;
import com.example.leavemanagement.service.LeaveService;
import com.example.leavemanagement.util.SecurityUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    private final LeaveService leaveService;

    public EmployeeController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping("/apply")
    public String applyForm(Model model) {
        model.addAttribute("types", LeaveType.values());
        return "apply";
    }

    @PostMapping("/apply")
    public String applySubmit(@RequestParam("type") LeaveType type,
                              @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                              @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                              @RequestParam("reason") String reason,
                              @RequestParam(value = "doc", required = false) MultipartFile doc,
                              Model model) {
        try {
            // Validate file size if provided
            if (doc != null && !doc.isEmpty()) {
                long fileSizeInMB = doc.getSize() / (1024 * 1024);
                if (fileSizeInMB > 10) {
                    throw new IllegalArgumentException("File size must be less than 10MB. Your file is " + fileSizeInMB + "MB");
                }
                
                // Validate file type
                String contentType = doc.getContentType();
                if (contentType == null || (!contentType.equals("application/pdf") && 
                    !contentType.startsWith("image/"))) {
                    throw new IllegalArgumentException("Only PDF and image files are allowed");
                }
            }
            
            String username = SecurityUtils.currentUsername();
            User me = leaveService.findUserByUsername(username).orElseThrow();
            
            // Find manager from the same department as the employee
            User manager = leaveService.findManagerForDepartment(me.getDepartment()).orElse(null);
            if (manager == null) {
                throw new IllegalStateException("No manager available in your department to assign this request");
            }
            
            leaveService.apply(me, manager, type, start, end, reason, doc);
            return "redirect:/employee/dashboard?applied";
        } catch (Exception e) {
            model.addAttribute("types", LeaveType.values());
            model.addAttribute("error", e.getMessage());
            return "apply";
        }
    }

    @GetMapping("/dashboard")
    public String employeeDashboard(Model model) {
        String username = SecurityUtils.currentUsername();
        User me = leaveService.findUserByUsername(username).orElseThrow();
        
        // Check if user has EMPLOYEE role ONLY (not MANAGER, HR, or ADMIN)
        boolean hasEmployeeRole = me.getRoles().stream()
                .anyMatch(role -> role.getName().equals("EMPLOYEE"));
        boolean hasHigherRole = me.getRoles().stream()
                .anyMatch(role -> role.getName().equals("MANAGER") || 
                                   role.getName().equals("HR") || 
                                   role.getName().equals("ADMIN"));
        
        // If user has higher role, redirect them to their appropriate dashboard
        if (hasHigherRole) {
            if (me.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN") || role.getName().equals("HR"))) {
                return "redirect:/hr/overview";
            } else if (me.getRoles().stream().anyMatch(role -> role.getName().equals("MANAGER"))) {
                return "redirect:/manager/approvals";
            }
        }
        
        model.addAttribute("me", me);
        model.addAttribute("balances", leaveService.balances(me));
        model.addAttribute("myLeaves", leaveService.myLeaves(me));
        return "dashboard";
    }
}



