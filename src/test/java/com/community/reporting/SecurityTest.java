package com.community.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite::memory:",
    "app.admin.password=TestPassword123"
})
class SecurityTest
{
    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp()
    {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(context)
            .apply(springSecurity())
            .build();
    }

    @Test
    void testPublicHomepage() throws Exception
    {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk());
    }

    @Test
    void testPublicTrackingPage() throws Exception
    {
        mockMvc.perform(get("/track"))
            .andExpect(status().isOk());
    }

    @Test
    void testUnauthorizedAdminAccess() throws Exception
    {
        mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void testUnauthorizedComplaintAccess() throws Exception
    {
        mockMvc.perform(get("/complaints"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void testUnauthorizedPhotoAccess() throws Exception
    {
        mockMvc.perform(get("/admin/photos/1"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void testAuthorizedAdminAccess() throws Exception
    {
        mockMvc.perform(
            get("/admin")
                .with(user("admin").roles("ADMIN"))
        )
        .andExpect(status().isOk());
    }

    @Test
    void testNonAdminAccess() throws Exception
    {
        mockMvc.perform(
            get("/admin")
                .with(user("resident").roles("USER"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void testSubmissionWithoutCsrf() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .param("category", "Pothole")
            .param("location", "Main Street")
            .param("description", "Damaged road"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testAnonymousSubmissionWithCsrf() throws Exception
    {
        mockMvc.perform(post("/complaints")
            .with(csrf())
            .param("category", "Streetlight")
            .param("location", "Security Test Street")
            .param("description", "Broken streetlight"))
            .andExpect(status().isOk());
    }
}