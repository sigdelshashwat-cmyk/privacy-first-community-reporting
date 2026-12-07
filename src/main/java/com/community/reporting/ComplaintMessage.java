package com.community.reporting;

import java.time.LocalDateTime;

public class ComplaintMessage
{
    private Long id;
    private Long complaintId;
    private String sender;
    private String message;
    private LocalDateTime createdAt;

    public ComplaintMessage(
        Long id,
        Long complaintId,
        String sender,
        String message,
        LocalDateTime createdAt)
    {
        this.id = id;
        this.complaintId = complaintId;
        this.sender = sender;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId()
    {
        return id;
    }

    public Long getComplaintId()
    {
        return complaintId;
    }

    public String getSender()
    {
        return sender;
    }

    public String getMessage()
    {
        return message;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }
}
