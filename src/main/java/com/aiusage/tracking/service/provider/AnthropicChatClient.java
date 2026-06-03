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
public class AnthropicChatClient {

    private static final String URL = "https://api.anthropic.com/v1/messages";
    private static final String ANTHROPIC_VERSION = "2023-06-01";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AnthropicChatClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public LlmChatResult chat(String apiKey, String model, String prompt, int maxCompletionTokens) {
        try {
            String raw = restClient
                    .post()
                    .uri(URL)
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", ANTHROPIC_VERSION)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model",
                            model,
                            "max_tokens",
                            maxCompletionTokens,
                            "messages",
                            List.of(Map.of("role", "user", "content", prompt))))
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(raw);
            JsonNode usage = root.path("usage");
            String text = "";
            for (JsonNode block : root.path("content")) {
                if ("text".equals(block.path("type").asText())) {
                    text = block.path("text").asText("");
                    break;
                }
            }
            String id = root.path("id").asText(null);
            long promptTokens = usage.path("input_tokens").asLong(0);
            long completionTokens = usage.path("output_tokens").asLong(0);
            if (promptTokens == 0 && completionTokens == 0) {
                throw new ProviderException("Anthropic response did not include token usage");
            }
            return new LlmChatResult(text, promptTokens, completionTokens, id);
        } catch (RestClientResponseException ex) {
            throw new ProviderException("Anthropic API error: " + extractError(ex.getResponseBodyAsString()), ex);
        } catch (ProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ProviderException("Failed to call Anthropic: " + ex.getMessage(), ex);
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
