package com.community.reporting;

import org.springframework.stereotype.Service;
import java.util.List;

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
}