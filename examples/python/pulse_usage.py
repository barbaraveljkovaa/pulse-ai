"""Log real LLM usage to Pulse AI from any Python app."""

from __future__ import annotations

import json
import os
import urllib.error
import urllib.request
from typing import Any


def log_usage(
    *,
    prompt_tokens: int,
    completion_tokens: int,
    model: str = "unknown",
    operation: str = "chat.completion",
    external_request_id: str | None = None,
    metadata: dict[str, Any] | None = None,
    base_url: str | None = None,
    api_key: str | None = None,
) -> dict[str, Any]:
    """POST /api/v1/usage/events with provider token counts."""
    base = (base_url or os.environ.get("PULSE_API_BASE_URL") or "http://localhost:8080").rstrip("/")
    key = api_key or os.environ.get("PULSE_API_KEY")
    if not key:
        raise ValueError("Set PULSE_API_KEY (auk_...)")

    body: dict[str, Any] = {
        "model": model,
        "operation": operation,
        "promptTokens": prompt_tokens,
        "completionTokens": completion_tokens,
    }
    if external_request_id:
        body["externalRequestId"] = external_request_id
    if metadata:
        body["metadata"] = metadata

    req = urllib.request.Request(
        f"{base}/api/v1/usage/events",
        data=json.dumps(body).encode("utf-8"),
        headers={"Content-Type": "application/json", "X-API-Key": key},
        method="POST",
    )
    try:
        with urllib.request.urlopen(req) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Pulse usage ingest failed ({e.code}): {detail}") from e
