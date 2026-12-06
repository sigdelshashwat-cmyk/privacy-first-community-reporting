package com.community.reporting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest
{
    @Test
    void testComplaintCreation()
    {
        Complaint complaint = new Complaint(
            "Pothole",
            "Main Street",
            "Large pothole near intersection"
        );

        assertEquals("Pothole", complaint.getCategory());
        assertEquals("Main Street", complaint.getLocation());
        assertEquals("Large pothole near intersection",
                     complaint.getDescription());
    }

    @Test
    void testDefaultValues()
    {
        Complaint complaint = new Complaint(
            "Pothole", "Main Street", "Large pothole"
        );

        assertEquals("PENDING", complaint.getStatus());
        assertNotNull(complaint.getCreatedAt());
        assertNull(complaint.getResolvedAt());
    }
}
