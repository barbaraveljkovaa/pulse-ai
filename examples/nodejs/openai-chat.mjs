/**
 * Example: OpenAI chat completion → log real usage to Pulse AI.
 *
 *   export OPENAI_API_KEY=sk-...
 *   export PULSE_API_KEY=auk_...
 *   node examples/nodejs/openai-chat.mjs "Explain JWT in one paragraph"
 */

import { logUsage } from './pulseUsage.mjs';

const openaiKey = process.env.OPENAI_API_KEY;
const userMessage = process.argv[2] ?? 'Say hello in one sentence.';

if (!openaiKey) {
  console.error('Set OPENAI_API_KEY');
  process.exit(1);
}

const model = 'gpt-4o-mini';

const openaiRes = await fetch('https://api.openai.com/v1/chat/completions', {
  method: 'POST',
  headers: {
    Authorization: `Bearer ${openaiKey}`,
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    model,
    messages: [{ role: 'user', content: userMessage }],
  }),
});

if (!openaiRes.ok) {
  console.error('OpenAI error:', await openaiRes.text());
  process.exit(1);
}

const completion = await openaiRes.json();
const text = completion.choices?.[0]?.message?.content ?? '';
const usage = completion.usage ?? {};

console.log('Assistant:', text);
console.log('OpenAI usage:', usage);

const logged = await logUsage({
  model,
  operation: 'chat.completion',
  promptTokens: usage.prompt_tokens ?? 0,
  completionTokens: usage.completion_tokens ?? 0,
  externalRequestId: completion.id,
  metadata: { source: 'examples/nodejs/openai-chat.mjs' },
});

console.log('Logged to Pulse AI:', logged);
