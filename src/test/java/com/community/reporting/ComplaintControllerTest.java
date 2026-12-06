package com.community.reporting;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ComplaintControllerTest
{
    private final MockMvc mockMvc =
        MockMvcBuilders.standaloneSetup(
            new ComplaintController(new ComplaintService())
        ).build();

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
}