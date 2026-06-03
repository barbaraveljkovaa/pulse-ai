package com.aiusage.tracking.util;

/**
 * Heuristic token estimate for Latin-heavy text (roughly four characters per token),
 * aligned with common GPT-style approximations when a tokenizer is not available.
 */
public final class TokenCounter {

    private TokenCounter() {}

    /**
     * @return estimated tokens; zero for null/blank input; at least one for any non-blank text
     */
    public static long estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        String trimmed = text.strip();
        int codePoints = trimmed.codePointCount(0, trimmed.length());
        return Math.max(1, (codePoints + 3) / 4);
    }
}
