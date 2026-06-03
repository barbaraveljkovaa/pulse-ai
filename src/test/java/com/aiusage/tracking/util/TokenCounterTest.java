package com.aiusage.tracking.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TokenCounterTest {

    @Test
    void estimateTokens_nullOrBlank_returnsZero() {
        assertEquals(0, TokenCounter.estimateTokens(null));
        assertEquals(0, TokenCounter.estimateTokens(""));
        assertEquals(0, TokenCounter.estimateTokens("   "));
    }

    @Test
    void estimateTokens_shortText_atLeastOne() {
        assertEquals(1, TokenCounter.estimateTokens("hi"));
    }

    @Test
    void estimateTokens_usesFourCharactersPerToken() {
        assertEquals(2, TokenCounter.estimateTokens("hello"));
        assertEquals(10, TokenCounter.estimateTokens("how many tokens does this question have"));
    }

    @Test
    void estimateTokens_unicodeCountsCodePoints() {
        assertEquals(1, TokenCounter.estimateTokens("é"));
    }
}
