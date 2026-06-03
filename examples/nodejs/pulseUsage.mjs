/**
 * Minimal Pulse AI usage logger for Node 18+.
 * Call after each LLM request with provider token counts.
 */

const baseUrl = (process.env.PULSE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '');
const apiKey = process.env.PULSE_API_KEY;

/**
 * @param {object} params
 * @param {string} [params.model]
 * @param {string} [params.operation]
 * @param {number} params.promptTokens
 * @param {number} params.completionTokens
 * @param {string} [params.externalRequestId]
 * @param {Record<string, unknown>} [params.metadata]
 */
export async function logUsage(params) {
  if (!apiKey) {
    throw new Error('Set PULSE_API_KEY (auk_...)');
  }

  const res = await fetch(`${baseUrl}/api/v1/usage/events`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-API-Key': apiKey,
    },
    body: JSON.stringify({
      model: params.model ?? 'unknown',
      operation: params.operation ?? 'chat.completion',
      promptTokens: params.promptTokens,
      completionTokens: params.completionTokens,
      externalRequestId: params.externalRequestId,
      metadata: params.metadata,
    }),
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Pulse usage ingest failed (${res.status}): ${text}`);
  }

  return res.json();
}
