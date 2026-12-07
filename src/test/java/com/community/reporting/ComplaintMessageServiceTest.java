package com.community.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintMessageServiceTest
{
    @TempDir
    Path tempDir;

    private ComplaintRepository complaintRepository;
    private ComplaintMessageRepository messageRepository;
    private ComplaintMessageService messageService;

    private Long complaintId;
    private final String trackingCode = "test-tracking-code";

    @BeforeEach
    void setUp()
    {
        DriverManagerDataSource dataSource =
            new DriverManagerDataSource();

        dataSource.setDriverClassName("org.sqlite.JDBC");

        dataSource.setUrl(
            "jdbc:sqlite:" +
            tempDir.resolve("test.db") +
            "?foreign_keys=on"
        );

        ResourceDatabasePopulator populator =
            new ResourceDatabasePopulator(
                new ClassPathResource("schema.sql")
            );

        populator.execute(dataSource);

        JdbcTemplate jdbcTemplate =
            new JdbcTemplate(dataSource);

        complaintRepository =
            new ComplaintRepository(jdbcTemplate);

        messageRepository =
            new ComplaintMessageRepository(jdbcTemplate);

        messageService =
            new ComplaintMessageService(
                messageRepository,
                complaintRepository
            );

        Complaint complaint = new Complaint(
            "Streetlight",
            "Main Street",
            "Streetlight not working"
        );

        complaintRepository.save(complaint);

        complaintId = complaint.getId();

        complaintRepository.saveTrackingInformation(
            complaintId,
            trackingCode,
            null
        );
    }

    @Test
    void testAdminSendsMessage()
    {
        messageService.sendAdminMessage(
            complaintId,
            "Please provide more information"
        );

        List<ComplaintMessage> messages =
            messageService.getAdminMessages(complaintId);

        assertEquals(1, messages.size());
        assertEquals("ADMIN", messages.get(0).getSender());

        assertEquals(
            "Please provide more information",
            messages.get(0).getMessage()
        );
    }

    @Test
    void testResidentSendsReply()
    {
        messageService.sendResidentMessage(
            trackingCode,
            "Near the bus stop"
        );

        List<ComplaintMessage> messages =
            messageService.getResidentMessages(trackingCode);

        assertEquals(1, messages.size());

        assertEquals(
            "RESIDENT",
            messages.get(0).getSender()
        );

        assertEquals(
            "Near the bus stop",
            messages.get(0).getMessage()
        );
    }

    @Test
    void testInvalidTrackingCode()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.getResidentMessages(
                "invalid-code"
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.sendResidentMessage(
                "invalid-code",
                "Unauthorized message"
            )
        );
    }

    @Test
    void testEmptyMessageRejected()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.sendAdminMessage(
                complaintId,
                " "
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.sendResidentMessage(
                trackingCode,
                ""
            )
        );
    }

    @Test
    void testLongMessageRejected()
    {
        String longMessage = "A".repeat(1001);

        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.sendAdminMessage(
                complaintId,
                longMessage
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.sendResidentMessage(
                trackingCode,
                longMessage
            )
        );
    }

    @Test
    void testNoMessages()
    {
        assertEquals(
            0,
            messageService.countAdminMessages(trackingCode)
        );
    }

    @Test
    void testAdminMessageCount()
    {
        messageService.sendAdminMessage(
            complaintId,
            "First message"
        );

        messageService.sendAdminMessage(
            complaintId,
            "Second message"
        );

        assertEquals(
            2,
            messageService.countAdminMessages(trackingCode)
        );
    }

    @Test
    void testResidentReplyDoesNotIncreaseAdminCount()
    {
        messageService.sendAdminMessage(
            complaintId,
            "Please provide the location"
        );

        messageService.sendResidentMessage(
            trackingCode,
            "Near Main Street"
        );

        assertEquals(
            1,
            messageService.countAdminMessages(trackingCode)
        );

        assertEquals(
            2,
            messageService.getResidentMessages(
                trackingCode
            ).size()
        );
    }

    @Test
    void testConversationIsolation()
    {
        Complaint secondComplaint = new Complaint(
            "Garbage",
            "Queen Street",
            "Garbage not collected"
        );

        complaintRepository.save(secondComplaint);

        complaintRepository.saveTrackingInformation(
            secondComplaint.getId(),
            "second-tracking-code",
            null
        );

        messageService.sendAdminMessage(
            complaintId,
            "First complaint message"
        );

        messageService.sendAdminMessage(
            secondComplaint.getId(),
            "Second complaint message"
        );

        List<ComplaintMessage> messages =
            messageService.getResidentMessages(trackingCode);

        assertEquals(1, messages.size());

        assertEquals(
            "First complaint message",
            messages.get(0).getMessage()
        );
    }

    @Test
    void testMessagesDeletedWithExpiredComplaint()
    {
        messageService.sendAdminMessage(
            complaintId,
            "Complaint has been resolved"
        );

        messageService.sendResidentMessage(
            trackingCode,
            "Thank you"
        );

        complaintRepository.updateStatus(
            complaintId,
            "RESOLVED",
            LocalDateTime.now().minusDays(31)
        );

        int deleted =
            complaintRepository.deleteExpiredComplaints(
                LocalDateTime.now().minusDays(30)
            );

        assertEquals(1, deleted);

        assertTrue(
            messageRepository.findByComplaintId(
                complaintId
            ).isEmpty()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> messageService.getResidentMessages(
                trackingCode
            )
        );
    }
}