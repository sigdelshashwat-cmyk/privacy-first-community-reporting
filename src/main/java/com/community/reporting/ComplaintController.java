package com.community.reporting;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/complaints")
public class ComplaintController
{
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService)
    {
        this.complaintService = complaintService;
    }

    @PostMapping
    public Complaint submitComplaint(
        @RequestParam String category,
        @RequestParam String location,
        @RequestParam String description)
    {
        return complaintService.submitComplaint(
            category, location, description
        );
    }

    @GetMapping
    public List<Complaint> getAllComplaints()
    {
        return complaintService.getAllComplaints();
    }
}
