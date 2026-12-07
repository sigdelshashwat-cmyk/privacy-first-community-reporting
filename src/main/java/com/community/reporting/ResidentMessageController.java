package com.community.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ResidentMessageController
{
    private final ComplaintMessageService messageService;
    private final ComplaintService complaintService;

    public ResidentMessageController(
        ComplaintMessageService messageService,
        ComplaintService complaintService)
    {
        this.messageService = messageService;
        this.complaintService = complaintService;
    }

    @PostMapping("/track/conversation")
    public String viewConversation(
        @RequestParam String trackingCode,
        Model model,
        HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        try
        {
            model.addAttribute(
                "messages",
                messageService.getResidentMessages(trackingCode)
            );

            model.addAttribute(
                "trackingCode", trackingCode.trim()
            );

            model.addAttribute(
                "status",
                complaintService.trackComplaint(
                    trackingCode.trim()
                )
            );

            return "conversation";
        }
        catch (IllegalArgumentException e)
        {
            model.addAttribute("error", e.getMessage());

            return "track";
        }
    }

    @PostMapping("/track/messages")
    public String sendMessage(
        @RequestParam String trackingCode,
        @RequestParam String message,
        Model model,
        HttpServletResponse response)
    {
        response.setHeader("Cache-Control", "no-store");

        try
        {
            messageService.sendResidentMessage(
                trackingCode, message
            );

            model.addAttribute(
                "messageSuccess",
                "Your message has been sent successfully"
            );
        }
        catch (IllegalArgumentException e)
        {
            model.addAttribute(
                "messageError", e.getMessage()
            );
        }

        return viewConversation(
            trackingCode, model, response
        );
    }
}
