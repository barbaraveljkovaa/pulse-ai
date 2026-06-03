package com.aiusage.tracking.service.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModelRoutingTest {

    @Test
    void providerFor_openAiModels() {
        assertEquals(LlmProvider.OPENAI, ModelRouting.providerFor("gpt-4o"));
        assertEquals(LlmProvider.OPENAI, ModelRouting.providerFor("gpt-4o-mini"));
    }

    @Test
    void providerFor_reasoningModelsUnsupported() {
        assertEquals(LlmProvider.UNSUPPORTED, ModelRouting.providerFor("o1-preview"));
    }

    @Test
    void providerFor_anthropicModels() {
        assertEquals(LlmProvider.ANTHROPIC, ModelRouting.providerFor("claude-3-5-sonnet-20241022"));
    }

    @Test
    void providerFor_otherModelsUnsupported() {
        assertEquals(LlmProvider.UNSUPPORTED, ModelRouting.providerFor("gemini-1.5-pro"));
        assertEquals(LlmProvider.UNSUPPORTED, ModelRouting.providerFor("simulated"));
    }

    @Test
    void canUseLiveProvider_requiresMatchingKey() {
        assertTrue(ModelRouting.canUseLiveProvider(LlmProvider.OPENAI, "sk-test", null));
        assertFalse(ModelRouting.canUseLiveProvider(LlmProvider.OPENAI, null, null));
        assertTrue(ModelRouting.canUseLiveProvider(LlmProvider.ANTHROPIC, null, "sk-ant-test"));
    }
}
