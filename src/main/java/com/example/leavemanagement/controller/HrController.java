package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.LeaveRequest;
import com.example.leavemanagement.model.User;
import com.example.leavemanagement.service.CalendarService;
import com.example.leavemanagement.service.LeaveService;
import com.example.leavemanagement.util.SecurityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/hr")
public class HrController {

    private final LeaveService leaveService;
    private final CalendarService calendarService;

    public HrController(LeaveService leaveService, CalendarService calendarService) {
        this.leaveService = leaveService;
        this.calendarService = calendarService;
    }

    @GetMapping("/overview")
    public String overview(Model model) {
        List<LeaveRequest> approved = calendarService.approvedLeaves();
        model.addAttribute("approved", approved);
        return "hr-overview";
    }

    @GetMapping("/dashboard")
    public String hrDashboard(Model model) {
        List<LeaveRequest> approved = calendarService.approvedLeaves();
        model.addAttribute("approvedCount", approved.size());
        return "hr-dashboard";
    }

    @GetMapping("/approvals")
    public String hrApprovals(Model model) {
        // HR can see ALL pending requests from entire organization
        List<LeaveRequest> allPending = leaveService.allPendingRequests();
        model.addAttribute("pending", allPending);
        model.addAttribute("isHr", true);
        return "approvals";
    }

    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String comment) {
        User me = leaveService.findUserByUsername(SecurityUtils.currentUsername()).orElseThrow();
        leaveService.approve(id, me, comment);
        return "redirect:/hr/approvals?approved";
    }

    @PostMapping("/reject/{id}")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String comment) {
        User me = leaveService.findUserByUsername(SecurityUtils.currentUsername()).orElseThrow();
        leaveService.reject(id, me, comment);
        return "redirect:/hr/approvals?rejected";
    }
}



