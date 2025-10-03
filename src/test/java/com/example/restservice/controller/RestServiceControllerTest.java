package com.example.restservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.restservice.response.Greeting;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;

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
        ObjectMapper objectMapper = new ObjectMapper();

        // First call
        String firstResponse = mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Greeting firstGreeting = objectMapper.readValue(firstResponse, Greeting.class);

        // Second call
        String secondResponse = mockMvc.perform(get("/greeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Greeting secondGreeting = objectMapper.readValue(secondResponse, Greeting.class);

        // Verify that the second ID is greater than the first
        assertTrue(secondGreeting.id() > firstGreeting.id(),
                   "Second greeting ID should be greater than first greeting ID");
    }

    @Test
    void greetingWithPathVariableShouldWork() throws Exception {
        mockMvc.perform(get("/greeting/John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello, John!")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void customGreetingShouldSupportMultipleLanguages() throws Exception {
        // Test Spanish
        mockMvc.perform(get("/greeting/custom")
                        .param("name", "Maria")
                        .param("language", "es"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("¡Hola, Maria!")));

        // Test French
        mockMvc.perform(get("/greeting/custom")
                        .param("name", "Pierre")
                        .param("language", "fr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Bonjour, Pierre!")));

        // Test German
        mockMvc.perform(get("/greeting/custom")
                        .param("name", "Hans")
                        .param("language", "de"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Guten Tag, Hans!")));

        // Test default (English)
        mockMvc.perform(get("/greeting/custom")
                        .param("name", "Bob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello, Bob!")));
    }

    @Test
    void createGreetingShouldAcceptRequestBody() throws Exception {
        String requestBody = """
                {
                    "name": "Alice",
                    "age": 30
                }
                """;

        mockMvc.perform(post("/greeting")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello, Alice! You are 30 years old.")))
                .andExpect(jsonPath("$.id").exists());
    }
}

