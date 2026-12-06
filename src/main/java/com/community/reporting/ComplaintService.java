package com.community.reporting;

import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class ComplaintService
{
    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository)
    {
        this.complaintRepository = complaintRepository;
    }

    public Complaint submitComplaint(String category,
                                     String location,
                                     String description)
    {
        Complaint complaint = new Complaint(
            category, location, description
        );

        complaintRepository.save(complaint);

        return complaint;
    }
        public List<Complaint> getAllComplaints()
    {
        return complaintRepository.findAll();
    }

    // New method starts here
    public boolean updateComplaintStatus(Long id, String status)
    {
        if (!"PENDING".equals(status) &&
            !"IN_PROGRESS".equals(status) &&
            !"RESOLVED".equals(status))
        {
            throw new IllegalArgumentException("Invalid complaint status");
        }

        LocalDateTime resolvedAt = null;

        if ("RESOLVED".equals(status))
        {
            resolvedAt = LocalDateTime.now();
        }

        return complaintRepository.updateStatus(
            id, status, resolvedAt
        );
    }
        public int deleteExpiredComplaints()
    {
        LocalDateTime cutoff =
            LocalDateTime.now().minusDays(30);

        return complaintRepository.deleteExpiredComplaints(cutoff);
    }
        public int renewUnresolvedComplaints()
    {
        return complaintRepository.renewUnresolvedComplaints(
            LocalDateTime.now()
        );
    }
}