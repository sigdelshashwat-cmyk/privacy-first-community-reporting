package com.community.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class AdminController
{
    private final ComplaintService complaintService;

    public AdminController(ComplaintService complaintService)
    {
        this.complaintService = complaintService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model)
    {
        List<Complaint> complaints =
            complaintService.getAllComplaints();

        long pending = complaints.stream()
            .filter(c -> "PENDING".equals(c.getStatus()))
            .count();

        long inProgress = complaints.stream()
            .filter(c -> "IN_PROGRESS".equals(c.getStatus()))
            .count();

        long resolved = complaints.stream()
            .filter(c -> "RESOLVED".equals(c.getStatus()))
            .count();

        model.addAttribute("complaints", complaints);
        model.addAttribute("total", complaints.size());
        model.addAttribute("pending", pending);
        model.addAttribute("inProgress", inProgress);
        model.addAttribute("resolved", resolved);

        return "admin";
    }

    @PostMapping("/admin/complaints/{id}/status")
    public String updateStatus(
        @PathVariable Long id,
        @RequestParam String status)
    {
        complaintService.updateComplaintStatus(id, status);

        return "redirect:/admin";
    }
}
