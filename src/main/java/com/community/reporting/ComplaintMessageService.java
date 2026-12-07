package com.community.reporting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintMessageService
{
    private final ComplaintMessageRepository messageRepository;
    private final ComplaintRepository complaintRepository;

    public ComplaintMessageService(
        ComplaintMessageRepository messageRepository,
        ComplaintRepository complaintRepository)
    {
        this.messageRepository = messageRepository;
        this.complaintRepository = complaintRepository;
    }

    private void validateMessage(String message)
    {
        if (message == null || message.isBlank())
        {
            throw new IllegalArgumentException(
                "Message cannot be empty"
            );
        }

        if (message.length() > 1000)
        {
            throw new IllegalArgumentException(
                "Message cannot exceed 1000 characters"
            );
        }
    }

    @Transactional
    public void sendAdminMessage(
        Long complaintId, String message)
    {
        validateMessage(message);

        boolean exists = complaintRepository.findAll()
            .stream()
            .anyMatch(c -> c.getId().equals(complaintId));

        if (!exists)
        {
            throw new IllegalArgumentException(
                "Complaint not found"
            );
        }

        ComplaintMessage newMessage = new ComplaintMessage(
            null,
            complaintId,
            "ADMIN",
            message.trim(),
            LocalDateTime.now()
        );

        messageRepository.save(newMessage);
    }

    @Transactional
    public void sendResidentMessage(
        String trackingCode, String message)
    {
        validateMessage(message);

        Long complaintId = getComplaintId(trackingCode);

        ComplaintMessage newMessage = new ComplaintMessage(
            null,
            complaintId,
            "RESIDENT",
            message.trim(),
            LocalDateTime.now()
        );

        messageRepository.save(newMessage);
    }

    public List<ComplaintMessage> getAdminMessages(
        Long complaintId)
    {
        return messageRepository.findByComplaintId(
            complaintId
        );
    }

    @Transactional(readOnly = true)
    public List<ComplaintMessage> getResidentMessages(
        String trackingCode)
    {
        Long complaintId = getComplaintId(trackingCode);

        return messageRepository.findByComplaintId(
            complaintId
        );
    }

    private Long getComplaintId(String trackingCode)
    {
        if (trackingCode == null || trackingCode.isBlank())
        {
            throw new IllegalArgumentException(
                "Tracking code is required"
            );
        }

        Long complaintId = complaintRepository
            .findComplaintIdByTrackingCode(
                trackingCode.trim()
            );

        if (complaintId == null)
        {
            throw new IllegalArgumentException(
                "Complaint not found or expired"
            );
        }

        return complaintId;
    }
    @Transactional(readOnly = true)
public int countAdminMessages(String trackingCode)
{
    Long complaintId = getComplaintId(trackingCode);

    return messageRepository.countAdminMessages(
        complaintId
    );
}
}