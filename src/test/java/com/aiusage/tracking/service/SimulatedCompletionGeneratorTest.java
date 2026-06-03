package com.aiusage.tracking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aiusage.tracking.util.TokenCounter;
import org.junit.jupiter.api.Test;

class SimulatedCompletionGeneratorTest {

    @Test
    void generate_tokenCountQuestion_answersWithPromptTokenEstimate() {
        String prompt = "how many tokens does this question have";
        long expectedPromptTokens = TokenCounter.estimateTokens(prompt);

        SimulatedCompletionGenerator.GeneratedCompletion result =
                SimulatedCompletionGenerator.generate(prompt, "gpt-4o", 512);

        assertTrue(result.text().contains(expectedPromptTokens + " prompt tokens"));
        assertTrue(result.text().contains("Breakdown:"));
        assertEquals(TokenCounter.estimateTokens(result.text()), result.completionTokens());
    }

    @Test
    void generate_greeting_doesNotUseGenericQuestionTemplate() {
        SimulatedCompletionGenerator.GeneratedCompletion result =
                SimulatedCompletionGenerator.generate("hello", "gpt-4o", 512);

        assertTrue(result.text().toLowerCase().contains("simulation mode"));
        assertTrue(!result.text().contains("1. Summary —"));
    }

    @Test
    void truncateToTokenBudget_limitsLongText() {
        String longText = "word ".repeat(500);
        String truncated = SimulatedCompletionGenerator.truncateToTokenBudget(longText, 20);

        assertTrue(truncated.endsWith("…"));
        assertTrue(TokenCounter.estimateTokens(truncated) <= 20);
    }
}
