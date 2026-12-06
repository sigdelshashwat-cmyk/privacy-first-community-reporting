package com.community.reporting;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
public class ComplaintController
{
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService)
    {
        this.complaintService = complaintService;
    }

    @PostMapping("/complaints")
    public ResponseEntity<?> submitComplaint(
        @RequestParam String category,
        @RequestParam String location,
        @RequestParam String description,
        @RequestParam(defaultValue = "") String website,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String otherCategory)
    {
        if (!website.isBlank())
        {
            return ResponseEntity.badRequest()
                .body("Invalid submission");
        }

        if ("Other".equals(category))
        {
            if (otherCategory == null || otherCategory.isBlank())
            {
                return ResponseEntity.badRequest()
                    .body("Please specify the issue category");
            }

            category = otherCategory.trim();
        }

        try
        {
            ComplaintReceipt receipt =
                complaintService.submitTrackedComplaint(
                    category, location, description, email
                );

            return ResponseEntity.ok(receipt);
        }
        catch (IllegalArgumentException e)
        {
            return ResponseEntity.badRequest()
                .body(e.getMessage());
        }
    }

    @GetMapping("/complaints")
    public List<Complaint> getAllComplaints()
    {
        return complaintService.getAllComplaints();
    }

    @PatchMapping("/complaints/{id}/status")
    public ResponseEntity<String> updateStatus(
        @PathVariable Long id,
        @RequestParam String status)
    {
        try
        {
            boolean updated =
                complaintService.updateComplaintStatus(id, status);

            if (!updated)
            {
                return ResponseEntity.status(404)
                    .body("Complaint not found");
            }

            return ResponseEntity.ok(
                "Status updated successfully"
            );
        }
        catch (IllegalArgumentException e)
        {
            return ResponseEntity.badRequest()
                .body(e.getMessage());
        }
    }

    @PostMapping("/track")
    public ResponseEntity<String> trackComplaint(
        @RequestParam String trackingCode)
    {
        String status = complaintService.trackComplaint(
            trackingCode.trim()
        );

        if (status == null)
        {
            return ResponseEntity.status(404)
                .body("Complaint not found or expired");
        }

        return ResponseEntity.ok(status);
    }
}