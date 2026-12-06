package com.community.reporting;

import java.time.LocalDateTime;

public class Complaint 
{
    private Long id;
    private String category;
    private String location;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    // Constructor
    public Complaint(String category, String location, String description)
    {
        this.category = category;
        this.location = location;
        this.description = description;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
        this.resolvedAt = null;
    }
    public Complaint(Long id, String category,
                 String location, String description,
                 String status, LocalDateTime createdAt,
                 LocalDateTime resolvedAt)
    {
    this.id = id;
    this.category = category;
    this.location = location;
    this.description = description;
    this.status = status;
    this.createdAt = createdAt;
    this.resolvedAt = resolvedAt;
    }

    // Getters
    public Long getId()
    {
        return id;
    }

    public String getCategory()
    {
        return category;
    }

    public String getLocation()
    {
        return location;
    }

    public String getDescription()
    {
        return description;
    }

    public String getStatus()
    {
        return status;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }

    public LocalDateTime getResolvedAt()
    {
        return resolvedAt;
    }

    // Setters
    public void setId(Long id)
    {
        this.id = id;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public void setResolvedAt(LocalDateTime resolvedAt)
    {
        this.resolvedAt = resolvedAt;
    }
}
