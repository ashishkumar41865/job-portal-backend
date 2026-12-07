package com.jobportal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class JobPortalApplicationTests {
    @Autowired MockMvc mvc;

    @Test
    void publicJobListWorks() throws Exception {
        mvc.perform(get("/api/jobs")).andExpect(status().isOk())
           .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void searchFiltersResults() throws Exception {
        mvc.perform(get("/api/jobs").param("keyword", "devops")).andExpect(status().isOk())
           .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void protectedEndpointNeedsToken() throws Exception {
        mvc.perform(get("/api/employer/jobs")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginReturnsToken() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"employer@demo.com\",\"password\":\"Password@123\"}"))
           .andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());
    }
}
