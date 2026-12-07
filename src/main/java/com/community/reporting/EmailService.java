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
            System.out.println("SMTP: No recipient email provided.");
            return false;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null)
        {
            System.err.println("SMTP ERROR: JavaMailSender is unavailable.");
            return false;
        }

        if (senderEmail.isBlank())
        {
            System.err.println("SMTP ERROR: Sender email is not configured.");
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

            System.out.println("SMTP: Sending status update.");

            sender.send(message);

            System.out.println("SMTP: Status update submitted successfully.");

            return true;
        }
        catch (MailException e)
        {
            System.err.println("SMTP ERROR: Status update failed.");
            System.err.println("Error type: " + e.getClass().getSimpleName());

            return false;
        }
    }

    public boolean sendNewMessageNotification(String email)
    {
        if (email == null || email.isBlank())
        {
            System.out.println("SMTP: No recipient email provided.");
            return false;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null)
        {
            System.err.println("SMTP ERROR: JavaMailSender is unavailable.");
            return false;
        }

        if (senderEmail.isBlank())
        {
            System.err.println("SMTP ERROR: Sender email is not configured.");
            return false;
        }

        try
        {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(email);
            message.setSubject("New Community Complaint Message");

            message.setText(
                "Hello,\n\n" +
                "The administration has sent you a message " +
                "regarding your complaint.\n\n" +
                "Please use your private tracking code on " +
                "our website to view the conversation " +
                "and respond.\n\n" +
                "Thank you,\n" +
                "Community Reporting Team"
            );

            System.out.println("SMTP: Sending message notification.");

            sender.send(message);

            System.out.println("SMTP: Message notification submitted successfully.");

            return true;
        }
        catch (MailException e)
        {
            System.err.println("SMTP ERROR: Message notification failed.");
            System.err.println("Error type: " + e.getClass().getSimpleName());

            return false;
        }
    }

    public boolean sendComplaintConfirmation(
        String email,
        String trackingCode)
    {
        if (email == null || email.isBlank())
        {
            System.out.println("SMTP: No recipient email provided.");
            return false;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null)
        {
            System.err.println("SMTP ERROR: JavaMailSender is unavailable.");
            return false;
        }

        if (senderEmail.isBlank())
        {
            System.err.println("SMTP ERROR: Sender email is not configured.");
            return false;
        }

        try
        {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(email);
            message.setSubject("Complaint Submission Confirmation");

            message.setText(
                "Hello,\n\n" +
                "Your complaint has been successfully submitted.\n\n" +
                "Your private tracking code is:\n" +
                trackingCode + "\n\n" +
                "Current Status: PENDING\n\n" +
                "You can use this tracking code to check your " +
                "complaint status and communicate with the administration.\n\n" +
                "Please keep this tracking code confidential.\n\n" +
                "Thank you,\n" +
                "Community Reporting Team"
            );

            System.out.println("SMTP: Sending complaint confirmation.");

            sender.send(message);

            System.out.println("SMTP: Complaint confirmation submitted successfully.");

            return true;
        }
        catch (MailException e)
        {
            System.err.println("SMTP ERROR: Confirmation email failed.");
            System.err.println("Error type: " + e.getClass().getSimpleName());

            return false;
        }
    }
}