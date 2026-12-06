package com.community.reporting;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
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

    @PatchMapping("/{id}/status")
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

            return ResponseEntity.ok("Status updated successfully");
        }
        catch (IllegalArgumentException e)
        {
            return ResponseEntity.badRequest()
                .body(e.getMessage());
        }
    }
}
