package com.community.reporting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ComplaintSubmissionService
{
    private final ComplaintService complaintService;
    private final PhotoService photoService;

    public ComplaintSubmissionService(
        ComplaintService complaintService,
        PhotoService photoService)
    {
        this.complaintService = complaintService;
        this.photoService = photoService;
    }

    @Transactional
    public ComplaintReceipt submitComplaint(
        String category,
        String location,
        String description,
        String email,
        MultipartFile[] files)
    {
        List<Photo> photos = photoService.preparePhotos(files);

        ComplaintReceipt receipt =
            complaintService.submitTrackedComplaint(
                category,
                location,
                description,
                email
            );

        photoService.savePhotos(
            receipt.complaintId(),
            photos
        );

        return receipt;
    }
}