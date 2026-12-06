package com.community.reporting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ComplaintControllerTest
{
    @TempDir
    Path tempDir;

    private MockMvc mockMvc;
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

        mockMvc = MockMvcBuilders.standaloneSetup(
            new ComplaintController(service)
        ).build();
    }

    @Test
    void testGetComplaints() throws Exception
    {
        mockMvc.perform(get("/complaints"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    void testSubmitComplaint() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Large pothole"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.complaintId").value(1))
            .andExpect(jsonPath("$.trackingCode").isNotEmpty())
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testUpdateStatus() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Large pothole"))
            .andExpect(status().isOk());

        mockMvc.perform(patch("/complaints/1/status")
            .param("status", "RESOLVED"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/complaints"))
            .andExpect(jsonPath("$[0].status").value("RESOLVED"))
            .andExpect(jsonPath("$[0].resolvedAt").isNotEmpty());
    }

    @Test
    void testInvalidStatus() throws Exception
    {
        mockMvc.perform(patch("/complaints/1/status")
            .param("status", "INVALID"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testComplaintNotFound() throws Exception
    {
        mockMvc.perform(patch("/complaints/999/status")
            .param("status", "RESOLVED"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testEmptyCategory() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "")
            .param("location", "Main Street")
            .param("description", "Damaged road"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testEmptyLocation() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "")
            .param("description", "Damaged road"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testEmptyDescription() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", ""))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testExcessiveDescriptionLength() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "A".repeat(1001)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testDuplicateComplaint() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road"))
            .andExpect(status().isOk());

        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/complaints"))
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testCaseInsensitiveDuplicate() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road"))
            .andExpect(status().isOk());

        mockMvc.perform(post("/complaints")
            .param("category", "POTHOLE")
            .param("location", "MAIN STREET")
            .param("description", "DAMAGED ROAD"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testHoneypotSpamPrevention() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road")
            .param("website", "spam-example.com"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/complaints"))
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testTrackComplaint() throws Exception
    {
        ComplaintReceipt receipt = service.submitTrackedComplaint(
            "Pothole",
            "Main Street",
            "Damaged road",
            null
        );

        mockMvc.perform(post("/track")
            .param("trackingCode", receipt.trackingCode()))
            .andExpect(status().isOk())
            .andExpect(content().string("PENDING"));
    }

    @Test
    void testInvalidTrackingCode() throws Exception
    {
        mockMvc.perform(post("/track")
            .param("trackingCode", "invalid-code"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testInvalidEmail() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road")
            .param("email", "invalid-email"))
            .andExpect(status().isBadRequest());
    }
}