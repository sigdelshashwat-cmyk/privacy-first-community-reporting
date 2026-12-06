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

        ComplaintService service =
            new ComplaintService(repository);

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
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.category").value("Pothole"))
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
}