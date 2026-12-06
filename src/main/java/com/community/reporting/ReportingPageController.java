package com.community.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ReportingPageController
{
    private final ComplaintController complaintController;

    public ReportingPageController(
        ComplaintController complaintController)
    {
        this.complaintController = complaintController;
    }

    @PostMapping("/report")
    public String submitReport(
        @RequestParam String category,
        @RequestParam String location,
        @RequestParam String description,
        @RequestParam(defaultValue = "") String website,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String otherCategory,
        Model model,
        HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        var result = complaintController.submitComplaint(
            category, location, description,
            website, email, otherCategory
        );

        if (result.getStatusCode().is2xxSuccessful())
        {
            model.addAttribute("receipt", result.getBody());
            return "receipt";
        }

        model.addAttribute("error", result.getBody());

        return "index";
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

        var result = complaintController.trackComplaint(
            trackingCode
        );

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
