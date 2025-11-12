package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.LeaveRequest;
import com.example.leavemanagement.service.CalendarService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping
    public String calendarView(Model model) {
        return "calendar";
    }

    @GetMapping(value = "/events", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Map<String, Object>> events() {
        List<LeaveRequest> approved = calendarService.approvedLeaves();
        return approved.stream().map(lr -> {
            Map<String, Object> event = new HashMap<>();
            // Title and date range (FullCalendar treats end as exclusive for all-day events)
            event.put("title", lr.getEmployee().getFullName() + " (" + lr.getLeaveType().name() + ")");
            event.put("start", lr.getStartDate().toString());
            event.put("end", lr.getEndDate().plusDays(1).toString());
            event.put("allDay", true);
            // Simple color mapping by leave type to make calendar clearer
            String color = switch (lr.getLeaveType()) {
                case CASUAL -> "#48c774"; // green
                case SICK -> "#ffdd57";  // yellow
                case EARNED -> "#3273dc"; // blue
                default -> "#7a7a7a";
            };
            event.put("color", color);
            // extended props for client-side use (status, days, id)
            Map<String, Object> props = new HashMap<>();
            props.put("status", lr.getStatus().name());
            props.put("days", lr.getTotalDays());
            props.put("employeeId", lr.getEmployee().getId());
            props.put("requestId", lr.getId());
            props.put("type", lr.getLeaveType().name());
            props.put("reason", lr.getReason());
            props.put("managerComment", lr.getManagerComment());
            props.put("hasDocument", lr.getDocumentPath() != null);
            event.put("extendedProps", props);
            return event;
        }).collect(Collectors.toList());
    }
}


