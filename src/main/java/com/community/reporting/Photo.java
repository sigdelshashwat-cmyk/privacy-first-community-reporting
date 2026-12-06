package com.community.reporting;

public class Photo
{
    private Long id;
    private Long complaintId;
    private byte[] imageData;
    private String contentType;

    public Photo(Long id, Long complaintId,
                 byte[] imageData, String contentType)
    {
        this.id = id;
        this.complaintId = complaintId;
        this.imageData = imageData;
        this.contentType = contentType;
    }

    public Long getId()
    {
        return id;
    }

    public Long getComplaintId()
    {
        return complaintId;
    }

    public byte[] getImageData()
    {
        return imageData;
    }

    public String getContentType()
    {
        return contentType;
    }
}
