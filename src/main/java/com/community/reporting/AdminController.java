package com.community.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
public class AdminController
{
    private final ComplaintService complaintService;
    private final PhotoService photoService;

    public AdminController(
        ComplaintService complaintService,
        PhotoService photoService)
    {
        this.complaintService = complaintService;
        this.photoService = photoService;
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

        Map<Long, List<Long>> complaintPhotos =
            new HashMap<>();

        for (Complaint complaint : complaints)
        {
            complaintPhotos.put(
                complaint.getId(),
                photoService.getPhotoIds(complaint.getId())
            );
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("total", complaints.size());
        model.addAttribute("pending", pending);
        model.addAttribute("inProgress", inProgress);
        model.addAttribute("resolved", resolved);
        model.addAttribute("complaintPhotos", complaintPhotos);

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
