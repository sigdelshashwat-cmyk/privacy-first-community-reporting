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

    public ReportingPageController(
        ComplaintController complaintController,
        ComplaintSubmissionService submissionService)
    {
        this.complaintController = complaintController;
        this.submissionService = submissionService;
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

        var result =
            complaintController.trackComplaint(trackingCode);

        if (result.getStatusCode().is2xxSuccessful())
        {
            model.addAttribute("status", result.getBody());
        }
        else
        {
            model.addAttribute("error", result.getBody());
        }

        return "track";
    }
}
