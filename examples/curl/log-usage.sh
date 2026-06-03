#!/usr/bin/env bash
# Log a single usage event to Pulse AI (real provider token counts).
set -euo pipefail

BASE_URL="${PULSE_API_BASE_URL:-http://localhost:8080}"
API_KEY="${PULSE_API_KEY:?Set PULSE_API_KEY to your auk_... key}"

PROMPT_TOKENS="${1:-10}"
COMPLETION_TOKENS="${2:-25}"
MODEL="${3:-gpt-4o}"

curl -s -X POST "${BASE_URL}/api/v1/usage/events" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: ${API_KEY}" \
  -d "$(jq -n \
    --arg model "$MODEL" \
    --argjson prompt "$PROMPT_TOKENS" \
    --argjson completion "$COMPLETION_TOKENS" \
    '{
      model: $model,
      operation: "chat.completion",
      promptTokens: $prompt,
      completionTokens: $completion,
      externalRequestId: ("curl-" + (now | tostring))
    }')" | jq .
