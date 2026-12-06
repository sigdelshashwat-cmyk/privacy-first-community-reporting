package com.community.reporting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintRepositoryTest
{
    @TempDir
    Path tempDir;

    private ComplaintRepository repository;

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

        repository = new ComplaintRepository(
            new JdbcTemplate(dataSource)
        );
    }

    @Test
    void testDeleteExpiredComplaint()
    {
        Complaint complaint = new Complaint(
            "Pothole", "Main Street", "Damaged road"
        );

        repository.save(complaint);

        LocalDateTime now = LocalDateTime.now();

        repository.updateStatus(
            complaint.getId(),
            "RESOLVED",
            now.minusDays(31)
        );

        int deleted = repository.deleteExpiredComplaints(
            now.minusDays(30)
        );

        assertEquals(1, deleted);
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void testRetainRecentResolvedComplaint()
    {
        Complaint complaint = new Complaint(
            "Streetlight", "Queen Street", "Broken light"
        );

        repository.save(complaint);

        LocalDateTime now = LocalDateTime.now();

        repository.updateStatus(
            complaint.getId(),
            "RESOLVED",
            now.minusDays(10)
        );

        int deleted = repository.deleteExpiredComplaints(
            now.minusDays(30)
        );

        assertEquals(0, deleted);
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testRetainUnresolvedComplaint()
    {
        Complaint complaint = new Complaint(
            null,
            "Pothole",
            "Main Street",
            "Damaged road",
            "PENDING",
            LocalDateTime.now().minusDays(60),
            null
        );

        repository.save(complaint);

        int deleted = repository.deleteExpiredComplaints(
            LocalDateTime.now().minusDays(30)
        );

        assertEquals(0, deleted);
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDeleteAtThirtyDayBoundary()
    {
        Complaint complaint = new Complaint(
            "Pothole", "Main Street", "Damaged road"
        );

        repository.save(complaint);

        LocalDateTime cutoff =
            LocalDateTime.of(2026, 11, 6, 12, 0);

        repository.updateStatus(
            complaint.getId(), "RESOLVED", cutoff
        );

        assertEquals(
            1, repository.deleteExpiredComplaints(cutoff)
        );
    }
        @Test
    void testRenewOldUnresolvedComplaint()
    {
        LocalDateTime now = LocalDateTime.now();

        Complaint complaint = new Complaint(
            null,
            "Pothole",
            "Main Street",
            "Damaged road",
            "PENDING",
            now.minusDays(31),
            null
        );

        repository.save(complaint);

        int renewed = repository.renewUnresolvedComplaints(now);

        assertEquals(1, renewed);
        assertEquals(1, repository.findAll().size());
        assertEquals(
            complaint.getId(),
            repository.findAll().get(0).getId()
        );
    }

    @Test
    void testPreventDuplicateRenewal()
    {
        LocalDateTime now = LocalDateTime.now();

        Complaint complaint = new Complaint(
            null,
            "Streetlight",
            "Queen Street",
            "Broken light",
            "PENDING",
            now.minusDays(31),
            null
        );

        repository.save(complaint);

        assertEquals(
            1, repository.renewUnresolvedComplaints(now)
        );

        assertEquals(
            0, repository.renewUnresolvedComplaints(now)
        );

        assertEquals(
            1, repository.renewUnresolvedComplaints(
                now.plusDays(30)
            )
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDoNotRenewResolvedComplaint()
    {
        LocalDateTime now = LocalDateTime.now();

        Complaint complaint = new Complaint(
            null,
            "Pothole",
            "Main Street",
            "Damaged road",
            "RESOLVED",
            now.minusDays(60),
            now.minusDays(10)
        );

        repository.save(complaint);

        repository.updateStatus(
            complaint.getId(),
            "RESOLVED",
            now.minusDays(10)
        );

        assertEquals(
            0, repository.renewUnresolvedComplaints(now)
        );
    }
}