package com.community.reporting;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComplaintService
{
    private final List<Complaint> complaints = new ArrayList<>();
    private long nextId = 1;

    public Complaint submitComplaint(String category,
                                     String location,
                                     String description)
    {
        Complaint complaint = new Complaint(
            category, location, description
        );

        complaint.setId(nextId);
        nextId++;

        complaints.add(complaint);

        return complaint;
    }

    public List<Complaint> getAllComplaints()
    {
        return new ArrayList<>(complaints);
    }
}