package com.community.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceTest
{
    private JavaMailSender mailSender;
    private ObjectProvider<JavaMailSender> mailProvider;
    private EmailService emailService;

    private final String sender = "system@example.com";
    private final String recipient = "resident@example.com";

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp()
    {
        mailSender = mock(JavaMailSender.class);

        mailProvider = mock(ObjectProvider.class);

        when(mailProvider.getIfAvailable())
            .thenReturn(mailSender);

        emailService = new EmailService(
            mailProvider,
            sender
        );
    }

    @Test
    void testStatusUpdateEmail()
    {
        boolean result = emailService.sendStatusUpdate(
            recipient,
            "RESOLVED"
        );

        assertTrue(result);

        ArgumentCaptor<SimpleMailMessage> captor =
            ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(sender, message.getFrom());
        assertEquals(recipient, message.getTo()[0]);

        assertEquals(
            "Community Complaint Status Update",
            message.getSubject()
        );

        assertTrue(message.getText().contains("RESOLVED"));
    }

    @Test
    void testNewMessageNotification()
    {
        boolean result =
            emailService.sendNewMessageNotification(
                recipient
            );

        assertTrue(result);

        ArgumentCaptor<SimpleMailMessage> captor =
            ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(recipient, message.getTo()[0]);

        assertEquals(
            "New Community Complaint Message",
            message.getSubject()
        );

        assertTrue(
            message.getText().contains(
                "The administration has sent you a message"
            )
        );
    }

    @Test
    void testConfirmationContainsTrackingCode()
    {
        String trackingCode = "private-test-code";

        boolean result =
            emailService.sendComplaintConfirmation(
                recipient,
                trackingCode
            );

        assertTrue(result);

        ArgumentCaptor<SimpleMailMessage> captor =
            ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(recipient, message.getTo()[0]);

        assertEquals(
            "Complaint Submission Confirmation",
            message.getSubject()
        );

        assertTrue(
            message.getText().contains(trackingCode)
        );

        assertTrue(
            message.getText().contains("PENDING")
        );
    }

    @Test
    void testMissingEmail()
    {
        assertFalse(
            emailService.sendStatusUpdate(null, "RESOLVED")
        );

        assertFalse(
            emailService.sendNewMessageNotification(null)
        );

        assertFalse(
            emailService.sendComplaintConfirmation(
                null,
                "test-code"
            )
        );

        verifyNoInteractions(mailSender);
    }

    @Test
    void testBlankEmail()
    {
        assertFalse(
            emailService.sendStatusUpdate(" ", "RESOLVED")
        );

        assertFalse(
            emailService.sendNewMessageNotification(" ")
        );

        assertFalse(
            emailService.sendComplaintConfirmation(
                " ",
                "test-code"
            )
        );

        verifyNoInteractions(mailSender);
    }

    @Test
    void testUnavailableMailServer()
    {
        when(mailProvider.getIfAvailable())
            .thenReturn(null);

        assertFalse(
            emailService.sendStatusUpdate(
                recipient,
                "RESOLVED"
            )
        );

        assertFalse(
            emailService.sendNewMessageNotification(
                recipient
            )
        );

        assertFalse(
            emailService.sendComplaintConfirmation(
                recipient,
                "test-code"
            )
        );

        verifyNoInteractions(mailSender);
    }

    @Test
    void testEmailDeliveryFailure()
    {
        doThrow(new MailSendException("Simulated failure"))
            .when(mailSender)
            .send(any(SimpleMailMessage.class));

        assertFalse(
            emailService.sendStatusUpdate(
                recipient,
                "RESOLVED"
            )
        );

        assertFalse(
            emailService.sendNewMessageNotification(
                recipient
            )
        );

        assertFalse(
            emailService.sendComplaintConfirmation(
                recipient,
                "test-code"
            )
        );

        verify(mailSender, times(3))
            .send(any(SimpleMailMessage.class));
    }
}
