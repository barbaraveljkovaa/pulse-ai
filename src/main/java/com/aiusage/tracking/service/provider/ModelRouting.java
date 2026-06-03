package com.aiusage.tracking.service.provider;

import java.util.Locale;

public final class ModelRouting {

    private ModelRouting() {}

    public static LlmProvider providerFor(String model) {
        if (model == null || model.isBlank()) {
            return LlmProvider.UNSUPPORTED;
        }
        String m = model.toLowerCase(Locale.ROOT);
        if (m.startsWith("gpt-") && liveOpenAiModel(m)) {
            return LlmProvider.OPENAI;
        }
        if (m.startsWith("claude-")) {
            return LlmProvider.ANTHROPIC;
        }
        return LlmProvider.UNSUPPORTED;
    }

    /** Reasoning models use different API parameters; keep on simulate for now. */
    private static boolean liveOpenAiModel(String model) {
        return !model.startsWith("o1") && !model.startsWith("o3");
    }

    public static boolean canUseLiveProvider(LlmProvider provider, String openaiKey, String anthropicKey) {
        return switch (provider) {
            case OPENAI -> openaiKey != null && !openaiKey.isBlank();
            case ANTHROPIC -> anthropicKey != null && !anthropicKey.isBlank();
            case UNSUPPORTED -> false;
        };
    }
}
