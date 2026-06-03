package com.aiusage.tracking.service.provider;

import com.aiusage.tracking.domain.exception.ProviderException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class OpenAiChatClient {

    private static final String URL = "https://api.openai.com/v1/chat/completions";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OpenAiChatClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public LlmChatResult chat(String apiKey, String model, String prompt, int maxCompletionTokens) {
        try {
            String raw = restClient
                    .post()
                    .uri(URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model",
                            model,
                            "messages",
                            List.of(Map.of("role", "user", "content", prompt)),
                            "max_tokens",
                            maxCompletionTokens))
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(raw);
            JsonNode usage = root.path("usage");
            String text = root.path("choices").path(0).path("message").path("content").asText("");
            String id = root.path("id").asText(null);
            long promptTokens = usage.path("prompt_tokens").asLong(0);
            long completionTokens = usage.path("completion_tokens").asLong(0);
            if (promptTokens == 0 && completionTokens == 0) {
                throw new ProviderException("OpenAI response did not include token usage");
            }
            return new LlmChatResult(text, promptTokens, completionTokens, id);
        } catch (RestClientResponseException ex) {
            throw new ProviderException("OpenAI API error: " + extractError(ex.getResponseBodyAsString()), ex);
        } catch (ProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ProviderException("Failed to call OpenAI: " + ex.getMessage(), ex);
        }
    }

    private String extractError(String body) {
        if (body == null || body.isBlank()) {
            return "unknown error";
        }
        try {
            JsonNode err = objectMapper.readTree(body).path("error").path("message");
            if (!err.isMissingNode()) {
                return err.asText();
            }
        } catch (Exception ignored) {
            // fall through
        }
        return body.length() > 200 ? body.substring(0, 200) + "…" : body;
    }
}
