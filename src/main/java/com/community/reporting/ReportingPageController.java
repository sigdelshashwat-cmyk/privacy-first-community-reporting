package com.community.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ReportingPageController
{
    private final ComplaintController complaintController;
    private final ComplaintSubmissionService submissionService;
    private final ComplaintMessageService messageService;
    private final EmailService emailService;

    public ReportingPageController(
        ComplaintController complaintController,
        ComplaintSubmissionService submissionService,
        ComplaintMessageService messageService,
        EmailService emailService)
    {
        this.complaintController = complaintController;
        this.submissionService = submissionService;
        this.messageService = messageService;
        this.emailService = emailService;
    }

    @PostMapping("/report")
    public String submitReport(
        @RequestParam String category,
        @RequestParam String location,
        @RequestParam String description,
        @RequestParam(defaultValue = "") String website,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String otherCategory,
        @RequestParam(required = false) MultipartFile[] photos,
        Model model,
        HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        try
        {
            if (!website.isBlank())
            {
                throw new IllegalArgumentException(
                    "Invalid submission");
            }

            if ("Other".equals(category))
            {
                if (otherCategory == null
                    || otherCategory.isBlank())
                {
                    throw new IllegalArgumentException(
                        "Please specify the issue category");
                }

                category = otherCategory.trim();
            }

            ComplaintReceipt receipt =
                submissionService.submitComplaint(
                    category,
                    location,
                    description,
                    email,
                    photos
                );

            if (email != null && !email.isBlank())
            {
                emailService.sendComplaintConfirmation(
                    email.trim(),
                    receipt.trackingCode()
                );
            }

            model.addAttribute("receipt", receipt);

            return "receipt";
        }
        catch (IllegalArgumentException e)
        {
            model.addAttribute("error", e.getMessage());
            response.setStatus(400);

            return "index";
        }
    }

    @GetMapping("/track")
    public String trackingPage(HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        return "track";
    }

    @PostMapping("/track/status")
    public String checkStatus(
        @RequestParam String trackingCode,
        Model model,
        HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        try
        {
            String code = trackingCode.trim();

            var result =
                complaintController.trackComplaint(code);

            if (result.getStatusCode().is2xxSuccessful())
            {
                int messageCount =
                    messageService.countAdminMessages(code);

                model.addAttribute("status", result.getBody());
                model.addAttribute("messageCount", messageCount);
                model.addAttribute("trackingCode", code);
            }
            else
            {
                model.addAttribute("error", result.getBody());
            }
        }
        catch (IllegalArgumentException e)
        {
            model.addAttribute("error", e.getMessage());
        }

        return "track";
    }
}
