package com.community.reporting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ComplaintServiceTest
{
    @Test
    void testSubmitComplaint()
    {
        ComplaintService service = new ComplaintService();

        Complaint complaint = service.submitComplaint(
            "Pothole", "Main Street", "Large pothole"
        );

        assertEquals(1L, complaint.getId());
        assertEquals("PENDING", complaint.getStatus());
        assertEquals(1, service.getAllComplaints().size());
    }

    @Test
    void testUniqueComplaintIds()
    {
        ComplaintService service = new ComplaintService();

        Complaint first = service.submitComplaint(
            "Pothole", "Main Street", "Damaged road"
        );

        Complaint second = service.submitComplaint(
            "Streetlight", "Queen Street", "Broken light"
        );

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());
        assertEquals(2, service.getAllComplaints().size());
    }
}
