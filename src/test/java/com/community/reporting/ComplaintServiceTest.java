package com.community.reporting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintServiceTest
{
    @TempDir
    Path tempDir;

    private ComplaintService service;

    @BeforeEach
    void setUp()
    {
        DriverManagerDataSource dataSource =
            new DriverManagerDataSource();

        dataSource.setDriverClassName("org.sqlite.JDBC");

        dataSource.setUrl(
            "jdbc:sqlite:" + tempDir.resolve("test.db")
        );

        ResourceDatabasePopulator populator =
            new ResourceDatabasePopulator(
                new ClassPathResource("schema.sql")
            );

        populator.execute(dataSource);

        JdbcTemplate jdbcTemplate =
            new JdbcTemplate(dataSource);

        ComplaintRepository repository =
            new ComplaintRepository(jdbcTemplate);

        service = new ComplaintService(repository);
    }

    @Test
    void testSubmitComplaint()
    {
        Complaint complaint = service.submitComplaint(
            "Pothole", "Main Street", "Large pothole"
        );

        assertEquals(1L, complaint.getId());
        assertEquals("PENDING", complaint.getStatus());
        assertEquals(1, service.getAllComplaints().size());
    }

    @Test
    void testUniqueComplaintIds()
    {
        Complaint first = service.submitComplaint(
            "Pothole", "Main Street", "Damaged road"
        );

        Complaint second = service.submitComplaint(
            "Streetlight", "Queen Street", "Broken light"
        );

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());
        assertEquals(2, service.getAllComplaints().size());
    }
        @Test
    void testResolutionDatePreserved()
    {
        Complaint complaint = service.submitComplaint(
            "Pothole", "Main Street", "Damaged road"
        );

        service.updateComplaintStatus(
            complaint.getId(), "RESOLVED"
        );

        var firstResolutionDate = service.getAllComplaints()
            .get(0).getResolvedAt();

        assertNotNull(firstResolutionDate);

        service.updateComplaintStatus(
            complaint.getId(), "RESOLVED"
        );

        var secondResolutionDate = service.getAllComplaints()
            .get(0).getResolvedAt();

        assertEquals(firstResolutionDate, secondResolutionDate);
    }
}