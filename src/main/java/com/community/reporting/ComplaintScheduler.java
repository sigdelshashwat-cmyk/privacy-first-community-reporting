package com.community.reporting;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

@Component
public class ComplaintScheduler
{
    private final ComplaintService complaintService;

    public ComplaintScheduler(ComplaintService complaintService)
    {
        this.complaintService = complaintService;
    }

    @Scheduled(fixedDelay = 3600000)
    public void cleanupExpiredComplaints()
    {
        int deleted = complaintService.deleteExpiredComplaints();

        System.out.println(
            "Expired complaints deleted: " + deleted
        );
    }

    @Scheduled(fixedDelay = 3600000)
    public void renewUnresolvedComplaints()
    {
        int renewed = complaintService.renewUnresolvedComplaints();

        System.out.println(
            "Unresolved complaints renewed: " + renewed
        );
    }
}
