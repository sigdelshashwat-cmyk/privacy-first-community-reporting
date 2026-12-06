package com.community.reporting;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;

@Service
public class EmailService
{
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String senderEmail;

    public EmailService(
        ObjectProvider<JavaMailSender> mailSender,
        @Value("${spring.mail.username:}") String senderEmail)
    {
        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    public boolean sendStatusUpdate(String email, String status)
    {
        if (email == null || email.isBlank())
        {
            return false;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null || senderEmail.isBlank())
        {
            return false;
        }

        try
        {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(email);
            message.setSubject("Community Complaint Status Update");

            message.setText(
                "Hello,\n\n" +
                "Your complaint status has been updated to: " +
                status + "\n\n" +
                "You can check your complaint using your private " +
                "tracking code on our website.\n\n" +
                "Thank you,\n" +
                "Community Reporting Team"
            );

            sender.send(message);
            return true;
        }
        catch (MailException e)
        {
            System.err.println("Email notification failed.");
            return false;
        }
    }
}