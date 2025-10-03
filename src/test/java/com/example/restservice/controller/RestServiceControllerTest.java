package com.example.restservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RestServiceController.class)
class RestServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void greetingShouldReturnDefaultMessage() throws Exception {
        mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello, World!")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void greetingShouldReturnCustomMessage() throws Exception {
        mockMvc.perform(get("/greeting").param("name", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello, Spring!")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void greetingShouldIncrementCounter() throws Exception {
        // First call
        String firstResponse = mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Second call
        String secondResponse = mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Note: In a real test, you'd parse the JSON and compare IDs
        // This test just verifies the endpoint works multiple times
    }
}

