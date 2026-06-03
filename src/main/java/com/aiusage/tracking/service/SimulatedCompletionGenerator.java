package com.aiusage.tracking.service;

import com.aiusage.tracking.util.TokenCounter;
import java.util.Locale;

/**
 * Produces human-readable assistant text for the playground simulate endpoint.
 * Responses are deterministic and sized from the prompt; token counts use {@link TokenCounter}.
 */
public final class SimulatedCompletionGenerator {

    private SimulatedCompletionGenerator() {}

    public record GeneratedCompletion(String text, long completionTokens) {}

    public static GeneratedCompletion generate(String prompt, String model, long maxCompletionTokens) {
        String normalizedPrompt = prompt == null ? "" : prompt.strip();
        String modelLabel = model == null || model.isBlank() ? "simulated" : model.strip();
        String body = composeBody(normalizedPrompt, modelLabel);
        String truncated = truncateToTokenBudget(body, maxCompletionTokens);
        long tokens = TokenCounter.estimateTokens(truncated);
        return new GeneratedCompletion(truncated, tokens);
    }

    private static String composeBody(String prompt, String model) {
        String snippet = excerpt(prompt, 120);
        String provider = providerFromModel(model);
        String opener = switch (provider) {
            case "anthropic" -> "I can help with that. ";
            case "google" -> "Here’s a clear take: ";
            case "meta", "mistral" -> "Sure — ";
            default -> "";
        };

        if (prompt.isBlank()) {
            return "I didn’t receive any text in your message. Try asking a question or describing a task.";
        }

        String lower = prompt.toLowerCase(Locale.ROOT);

        if (matchesGreeting(lower)) {
            return opener
                    + "Hello! I’m running in simulation mode on model `"
                    + model
                    + "` — your usage is still logged with realistic token estimates. "
                    + "Ask me anything and I’ll respond in a conversational way for testing dashboards and quotas.";
        }

        if (matchesTokenCountQuestion(lower)) {
            return answerTokenCount(prompt, model);
        }

        if (lower.contains("```") || lower.contains("code") || lower.contains("function") || lower.contains("implement")) {
            return opener
                    + "For your request"
                    + (snippet.isEmpty() ? "" : " (“" + snippet + "”)")
                    + ", here’s a concise example:\n\n"
                    + "```\n"
                    + "// Pulse AI simulate — not executed, for metering demo only\n"
                    + "public String handleRequest(String input) {\n"
                    + "    return input == null ? \"\" : input.strip();\n"
                    + "}\n"
                    + "```\n\n"
                    + "Adjust types and error handling for your stack. "
                    + "In production you’d call `"
                    + model
                    + "` via your provider’s API; this endpoint only records token usage.";
        }

        if (lower.startsWith("what") || lower.startsWith("how") || lower.startsWith("why") || lower.contains("?")) {
            return opener
                    + "Regarding “"
                    + snippet
                    + "”:\n\n"
                    + "1. Summary — Treat this as a focused explanation tailored to your question.\n"
                    + "2. Detail — Real deployments would stream tokens from `"
                    + model
                    + "`; here we generate plausible text so prompt and completion sizes match what gets stored.\n"
                    + "3. Next step — Refine the prompt or lower maxCompletionTokens to see quota impact in Overview and History.\n\n"
                    + "This reply is simulated; numbers below reflect estimated tokens for metering.";
        }

        if (lower.contains("summarize") || lower.contains("summary") || lower.contains("tldr")) {
            return opener
                    + "Summary of your input"
                    + (snippet.isEmpty() ? "" : " (“" + snippet + "”)")
                    + ":\n\n"
                    + "- Main idea: the content centers on the topic you provided.\n"
                    + "- Length: ~"
                    + TokenCounter.estimateTokens(prompt)
                    + " estimated prompt tokens.\n"
                    + "- Use History and Overview to confirm this request was recorded under `"
                    + model
                    + "`.";
        }

        return opener
                + "Thanks for your message"
                + (snippet.isEmpty() ? "." : " about \"" + snippet + "\".")
                + "\n\n"
                + "Here’s a direct response: "
                + expandOnPrompt(prompt)
                + "\n\n"
                + "(Simulated assistant on `"
                + model
                + "` — token counts use ~4 characters per token, similar to common API billing heuristics.)";
    }

    private static String expandOnPrompt(String prompt) {
        int words = prompt.trim().split("\\s+").length;
        if (words <= 3) {
            return "Could you add a bit more context? Short prompts still count toward your quota when you send them.";
        }
        if (words < 20) {
            return "Based on what you wrote, I’d focus on clarity, measurable outcomes, and iterating on feedback — "
                    + "the same patterns teams use when shipping AI features behind an usage-tracking API.";
        }
        return "You’ve given enough detail to shape a structured answer: break the problem into requirements, "
                + "an implementation path, and how you’ll observe cost via token logs. "
                + "Pulse AI is capturing this exchange so you can validate dashboards before wiring a real model provider.";
    }

    private static boolean matchesTokenCountQuestion(String lower) {
        return lower.contains("how many token")
                || lower.contains("number of token")
                || lower.contains("count token")
                || lower.contains("token count")
                || lower.contains("tokens does")
                || lower.contains("tokens in")
                || lower.contains("tokens are")
                || (lower.contains("token") && (lower.contains("this message") || lower.contains("this question")
                        || lower.contains("my message") || lower.contains("my prompt") || lower.contains("my question")));
    }

    private static String answerTokenCount(String prompt, String model) {
        long promptTokens = TokenCounter.estimateTokens(prompt);
        String oneLine = prompt.replace('\n', ' ').replaceAll("\\s+", " ").strip();
        int chars = oneLine.length();
        int codePoints = oneLine.codePointCount(0, oneLine.length());

        return "Your message uses an estimated " + promptTokens + " prompt tokens for billing in Pulse AI.\n\n"
                + "Breakdown:\n"
                + "- Characters: " + chars + "\n"
                + "- Unicode code points: " + codePoints + "\n"
                + "- Estimate rule: ~4 characters per token (same heuristic as `TokenCounter` in this API)\n\n"
                + "Quoted text:\n\""
                + excerpt(prompt, 200)
                + "\"\n\n"
                + "After this reply is logged under `"
                + model
                + "`, check the line under the message for prompt + completion + total. "
                + "Only the prompt side is "
                + promptTokens
                + " tokens; the assistant reply adds separate completion tokens.";
    }

    private static boolean matchesGreeting(String lower) {
        return lower.equals("hi")
                || lower.equals("hello")
                || lower.equals("hey")
                || lower.startsWith("hi ")
                || lower.startsWith("hello ")
                || lower.startsWith("good morning")
                || lower.startsWith("good afternoon");
    }

    private static String providerFromModel(String model) {
        String m = model.toLowerCase(Locale.ROOT);
        if (m.startsWith("claude")) return "anthropic";
        if (m.startsWith("gemini")) return "google";
        if (m.startsWith("llama")) return "meta";
        if (m.startsWith("mistral")) return "mistral";
        return "openai";
    }

    private static String excerpt(String text, int maxLen) {
        String oneLine = text.replace('\n', ' ').replaceAll("\\s+", " ").strip();
        if (oneLine.length() <= maxLen) return oneLine;
        return oneLine.substring(0, maxLen - 1) + "…";
    }

    static String truncateToTokenBudget(String text, long maxTokens) {
        if (maxTokens <= 0 || TokenCounter.estimateTokens(text) <= maxTokens) {
            return text;
        }
        int maxChars = (int) Math.min(text.length(), maxTokens * 4L);
        String cut = text.substring(0, Math.max(0, maxChars)).strip();
        while (!cut.isEmpty() && TokenCounter.estimateTokens(cut) > maxTokens) {
            cut = cut.substring(0, cut.length() - 4).strip();
        }
        return cut + "…";
    }
}
