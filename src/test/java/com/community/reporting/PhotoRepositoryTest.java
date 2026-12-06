package com.community.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhotoRepositoryTest
{
    @TempDir
    Path tempDir;

    private ComplaintRepository complaintRepository;
    private PhotoRepository photoRepository;

    @BeforeEach
    void setUp()
    {
        DriverManagerDataSource dataSource =
            new DriverManagerDataSource();

        dataSource.setDriverClassName("org.sqlite.JDBC");

        dataSource.setUrl(
            "jdbc:sqlite:" +
            tempDir.resolve("test.db") +
            "?foreign_keys=on"
        );

        ResourceDatabasePopulator populator =
            new ResourceDatabasePopulator(
                new ClassPathResource("schema.sql")
            );

        populator.execute(dataSource);

        JdbcTemplate jdbcTemplate =
            new JdbcTemplate(dataSource);

        complaintRepository =
            new ComplaintRepository(jdbcTemplate);

        photoRepository =
            new PhotoRepository(jdbcTemplate);
    }

    private Complaint createComplaint()
    {
        Complaint complaint = new Complaint(
            "Pothole",
            "Main Street",
            "Large pothole on the road"
        );

        complaintRepository.save(complaint);

        return complaint;
    }

    private void addPhoto(Long complaintId)
    {
        Photo photo = new Photo(
            null,
            complaintId,
            new byte[]{1, 2, 3, 4},
            "image/png"
        );

        photoRepository.save(photo);
    }

    @Test
    void testSaveAndRetrievePhoto()
    {
        Complaint complaint = createComplaint();

        addPhoto(complaint.getId());

        List<Long> ids = photoRepository
            .findIdsByComplaintId(complaint.getId());

        assertEquals(1, ids.size());

        Photo photo = photoRepository.findById(ids.get(0));

        assertNotNull(photo);

        assertEquals(
            complaint.getId(),
            photo.getComplaintId()
        );

        assertArrayEquals(
            new byte[]{1, 2, 3, 4},
            photo.getImageData()
        );
    }

    @Test
    void testMultiplePhotos()
    {
        Complaint complaint = createComplaint();

        addPhoto(complaint.getId());
        addPhoto(complaint.getId());
        addPhoto(complaint.getId());

        assertEquals(
            3,
            photoRepository
                .findIdsByComplaintId(complaint.getId())
                .size()
        );
    }

    @Test
    void testPhotosDeletedWithExpiredComplaint()
    {
        Complaint complaint = createComplaint();

        addPhoto(complaint.getId());
        addPhoto(complaint.getId());

        List<Long> photoIds = photoRepository
            .findIdsByComplaintId(complaint.getId());

        assertEquals(2, photoIds.size());

        complaintRepository.updateStatus(
            complaint.getId(),
            "RESOLVED",
            LocalDateTime.now().minusDays(31)
        );

        int deleted = complaintRepository
            .deleteExpiredComplaints(
                LocalDateTime.now().minusDays(30)
            );

        assertEquals(1, deleted);

        assertTrue(
            photoRepository
                .findIdsByComplaintId(complaint.getId())
                .isEmpty()
        );

        for (Long photoId : photoIds)
        {
            assertNull(photoRepository.findById(photoId));
        }
    }

    @Test
    void testUnresolvedComplaintRetainsPhotos()
    {
        Complaint complaint = createComplaint();

        addPhoto(complaint.getId());

        complaintRepository.deleteExpiredComplaints(
            LocalDateTime.now().minusDays(30)
        );

        assertEquals(
            1,
            photoRepository
                .findIdsByComplaintId(complaint.getId())
                .size()
        );
    }

    @Test
    void testRecentlyResolvedComplaintRetainsPhotos()
    {
        Complaint complaint = createComplaint();

        addPhoto(complaint.getId());

        complaintRepository.updateStatus(
            complaint.getId(),
            "RESOLVED",
            LocalDateTime.now().minusDays(10)
        );

        complaintRepository.deleteExpiredComplaints(
            LocalDateTime.now().minusDays(30)
        );

        assertEquals(
            1,
            photoRepository
                .findIdsByComplaintId(complaint.getId())
                .size()
        );
    }
}