package com.community.reporting;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ComplaintService
{
    private final ComplaintRepository complaintRepository;
    private final EmailService emailService;

    @Autowired
    public ComplaintService(
        ComplaintRepository complaintRepository,
        EmailService emailService)
    {
        this.complaintRepository = complaintRepository;
        this.emailService = emailService;
    }

    public ComplaintService(ComplaintRepository complaintRepository)
    {
        this(complaintRepository, null);
    }

    public Complaint submitComplaint(
        String category, String location, String description)
    {
        if (category == null || category.isBlank())
        {
            throw new IllegalArgumentException("Category is required");
        }

        if (location == null || location.isBlank())
        {
            throw new IllegalArgumentException("Location is required");
        }

        if (description == null || description.isBlank())
        {
            throw new IllegalArgumentException("Description is required");
        }

        if (category.length() > 50 ||
            location.length() > 200 ||
            description.length() > 1000)
        {
            throw new IllegalArgumentException(
                "Input exceeds maximum allowed length"
            );
        }

        // Duplicate complaint prevention
        if (complaintRepository.existsDuplicate(
            category.trim(),
            location.trim(),
            description.trim()))
        {
            throw new IllegalArgumentException(
                "A similar unresolved complaint already exists"
            );
        }

        Complaint complaint = new Complaint(
            category.trim(),
            location.trim(),
            description.trim()
        );

        complaintRepository.save(complaint);

        return complaint;
    }

    public List<Complaint> getAllComplaints()
    {
        return complaintRepository.findAll();
    }

    public synchronized boolean updateComplaintStatus(
        Long id, String status)
    {
        if (!"PENDING".equals(status) &&
            !"IN_PROGRESS".equals(status) &&
            !"RESOLVED".equals(status))
        {
            throw new IllegalArgumentException(
                "Invalid complaint status"
            );
        }

        Complaint existingComplaint = null;

        for (Complaint complaint : complaintRepository.findAll())
        {
            if (complaint.getId().equals(id))
            {
                existingComplaint = complaint;
                break;
            }
        }

        if (existingComplaint == null)
        {
            return false;
        }

        String previousStatus = existingComplaint.getStatus();

        if (previousStatus.equals(status))
        {
            return true;
        }

        LocalDateTime resolvedAt = null;

        if ("RESOLVED".equals(status))
        {
            resolvedAt = LocalDateTime.now();
        }

        boolean updated = complaintRepository.updateStatus(
            id, status, resolvedAt
        );

        if (updated && emailService != null)
        {
            String email =
                complaintRepository.findEmailByComplaintId(id);

            if (email != null && !email.isBlank())
            {
                emailService.sendStatusUpdate(email, status);
            }
        }

        return updated;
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

    @Transactional
    public ComplaintReceipt submitTrackedComplaint(
        String category,
        String location,
        String description,
        String email)
    {
        if (email != null)
        {
            email = email.trim();

            if (email.isEmpty())
            {
                email = null;
            }
            else if (email.length() > 254 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            {
                throw new IllegalArgumentException(
                    "Invalid email address"
                );
            }
        }

        Complaint complaint = submitComplaint(
            category, location, description
        );

        String trackingCode = UUID.randomUUID().toString();

        complaintRepository.saveTrackingInformation(
            complaint.getId(),
            trackingCode,
            email
        );

        return new ComplaintReceipt(
            complaint.getId(),
            trackingCode,
            complaint.getStatus()
        );
    }

    public String trackComplaint(String trackingCode)
    {
        return complaintRepository.findStatusByTrackingCode(
            trackingCode
        );
    }
}