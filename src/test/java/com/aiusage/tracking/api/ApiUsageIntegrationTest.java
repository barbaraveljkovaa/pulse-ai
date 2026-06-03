package com.aiusage.tracking.api;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiUsageIntegrationTest {

    private static final String INTERNAL_SECRET = "test-internal-secret";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String apiKey;

    @BeforeEach
    void provisionApplicationAndKey() throws Exception {
        MvcResult appResult = mockMvc.perform(post("/internal/v1/applications")
                        .header("X-Internal-Secret", INTERNAL_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Test App","description":"Integration test","monthlyTokenQuota":1000000}
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode app = objectMapper.readTree(appResult.getResponse().getContentAsString());
        String applicationId = app.get("id").asText();

        MvcResult keyResult = mockMvc.perform(post("/internal/v1/applications/" + applicationId + "/api-keys")
                        .header("X-Internal-Secret", INTERNAL_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"test-key\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        apiKey = objectMapper.readTree(keyResult.getResponse().getContentAsString()).get("plainApiKey").asText();
    }

    @Test
    void ingestUsage_increasesQuotaConsumed() throws Exception {
        mockMvc.perform(get("/api/v1/quota").header("X-API-Key", apiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokensConsumedInPeriod", is(0)));

        mockMvc.perform(post("/api/v1/usage/events")
                        .header("X-API-Key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "model": "gpt-4o",
                                  "operation": "chat.completion",
                                  "promptTokens": 40,
                                  "completionTokens": 60
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalTokens", is(100)));

        mockMvc.perform(get("/api/v1/quota").header("X-API-Key", apiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokensConsumedInPeriod", is(100)))
                .andExpect(jsonPath("$.tokensRemaining", is(99900)));
    }

    @Test
    void quota_withoutApiKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/quota")).andExpect(status().isUnauthorized());
    }

    @Test
    void quota_withInvalidApiKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/quota").header("X-API-Key", "auk_invalid_key_value_1234567890"))
                .andExpect(status().isUnauthorized());
    }
}
