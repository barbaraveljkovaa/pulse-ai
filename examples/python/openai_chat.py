#!/usr/bin/env python3
"""
Example: OpenAI chat completion → log real usage to Pulse AI.

  export OPENAI_API_KEY=sk-...
  export PULSE_API_KEY=auk_...
  pip install openai   # optional, only for this demo
  python examples/python/openai_chat.py "Explain JWT briefly"
"""

from __future__ import annotations

import os
import sys

from pulse_usage import log_usage


def main() -> None:
    message = sys.argv[1] if len(sys.argv) > 1 else "Say hello in one sentence."
    openai_key = os.environ.get("OPENAI_API_KEY")
    if not openai_key:
        print("Set OPENAI_API_KEY", file=sys.stderr)
        sys.exit(1)

    try:
        from openai import OpenAI
    except ImportError:
        print("Install openai: pip install openai", file=sys.stderr)
        sys.exit(1)

    client = OpenAI(api_key=openai_key)
    model = "gpt-4o-mini"
    response = client.chat.completions.create(
        model=model,
        messages=[{"role": "user", "content": message}],
    )

    text = response.choices[0].message.content or ""
    usage = response.usage
    print("Assistant:", text)
    print("OpenAI usage:", usage)

    logged = log_usage(
        model=model,
        prompt_tokens=usage.prompt_tokens or 0,
        completion_tokens=usage.completion_tokens or 0,
        external_request_id=response.id,
        metadata={"source": "examples/python/openai_chat.py"},
    )
    print("Logged to Pulse AI:", logged)


if __name__ == "__main__":
    main()
