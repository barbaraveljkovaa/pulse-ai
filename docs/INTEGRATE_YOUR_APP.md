# Log real usage from your AI application

After every LLM call in **your** app, send token counts to Pulse AI. This is the accurate path for “how much does my app use?” — per model, per request, over time.

## Endpoint

```http
POST /api/v1/usage/events
X-API-Key: auk_your_key_here
Content-Type: application/json
```

## Request body

| Field | Required | Description |
|-------|----------|-------------|
| `model` | Recommended | Provider model id, e.g. `gpt-4o`, `claude-3-5-sonnet-20241022` |
| `operation` | Recommended | Your operation name, e.g. `chat.completion`, `embeddings` |
| `promptTokens` | Yes* | From provider `usage.prompt_tokens` |
| `completionTokens` | Yes* | From provider `usage.completion_tokens` |
| `totalTokens` | Optional | If set, overrides prompt + completion |
| `externalRequestId` | Optional | Provider request id (idempotency / support) |
| `metadata` | Optional | JSON object (user id, feature flag, etc.) |
| `recordedAt` | Optional | ISO-8601 instant; defaults to now |

\* At least one of `promptTokens`, `completionTokens`, or `totalTokens` must be provided.

### Example JSON

```json
{
  "model": "gpt-4o",
  "operation": "chat.completion",
  "promptTokens": 128,
  "completionTokens": 256,
  "externalRequestId": "chatcmpl-abc123",
  "metadata": {
    "userId": "user-42",
    "feature": "support-bot"
  }
}
```

### Response (`201 Created`)

```json
{
  "id": "uuid",
  "model": "gpt-4o",
  "operation": "chat.completion",
  "promptTokens": 128,
  "completionTokens": 256,
  "totalTokens": 384,
  "externalRequestId": "chatcmpl-abc123",
  "metadataJson": "{\"userId\":\"user-42\",\"feature\":\"support-bot\"}",
  "recordedAt": "2026-06-03T12:00:00Z"
}
```

Quota and **Overview / History** update automatically.

---

## Where to get token counts (providers)

| Provider | Source |
|----------|--------|
| **OpenAI** | `response.usage.prompt_tokens`, `response.usage.completion_tokens` |
| **Anthropic** | `response.usage.input_tokens`, `response.usage.output_tokens` → map to prompt/completion |
| **Google Gemini** | `usageMetadata.promptTokenCount`, `candidatesTokenCount` |

Always use the **provider’s** numbers when available — do not re-estimate in production.

---

## Flow in your app

```
User message
    → Your backend calls LLM API
    → LLM returns text + usage metadata
    → POST /api/v1/usage/events  (async is fine)
    → Return LLM text to user
```

Logging should **not** block the user response; use a background task or fire-and-forget with error logging.

---

## Examples in this repo

| File | Language |
|------|----------|
| [examples/curl/log-usage.sh](../examples/curl/log-usage.sh) | curl |
| [examples/nodejs/pulseUsage.mjs](../examples/nodejs/pulseUsage.mjs) | Node helper |
| [examples/nodejs/openai-chat.mjs](../examples/nodejs/openai-chat.mjs) | Node + OpenAI |
| [examples/python/pulse_usage.py](../examples/python/pulse_usage.py) | Python helper |
| [examples/python/openai_chat.py](../examples/python/openai_chat.py) | Python + OpenAI |

### Environment variables

```bash
export PULSE_API_BASE_URL=http://localhost:8080   # or empty if same host
export PULSE_API_KEY=auk_...
export OPENAI_API_KEY=sk-...                        # only for OpenAI examples
```

---

## curl one-liner

```bash
curl -s -X POST "$PULSE_API_BASE_URL/api/v1/usage/events" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: $PULSE_API_KEY" \
  -d '{
    "model": "gpt-4o",
    "operation": "chat.completion",
    "promptTokens": 10,
    "completionTokens": 25,
    "externalRequestId": "demo-1"
  }'
```

---

## Errors

| Status | Meaning |
|--------|---------|
| `401` | Missing or invalid `X-API-Key` |
| `402` / `429` | Quota exceeded or rate limit (if configured) |
| `400` | Invalid JSON or validation failed |

---

## Playground vs real logging

| Path | Use case |
|------|----------|
| `POST /api/v1/ai/simulate` | Manual testing, demo replies, estimated tokens |
| `POST /api/v1/usage/events` | **Your production AI app** with real provider token counts |

Both appear in **History** and count toward quota.
