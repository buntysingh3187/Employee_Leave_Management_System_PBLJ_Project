package com.example.leavemanagement.controller;

import com.example.leavemanagement.model.LeaveRequest;
import com.example.leavemanagement.service.ReportService;
import com.example.leavemanagement.service.ReportService.LeaveEntry;
import com.example.leavemanagement.service.ReportService.ListWrapper;
import com.example.leavemanagement.service.CalendarService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final CalendarService calendarService;
    private final ReportService reportService;

    public ReportController(CalendarService calendarService, ReportService reportService) {
        this.calendarService = calendarService;
        this.reportService = reportService;
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel() {
        List<LeaveRequest> approved = calendarService.approvedLeaves();
        byte[] data = reportService.exportExcel(approved);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=leaves.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }
}



