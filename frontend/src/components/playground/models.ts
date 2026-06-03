export interface ModelOption {
  id: string;
  label: string;
  provider: string;
  /** When set, Playground can call the live provider if the matching API key is in Settings. */
  liveProvider?: 'openai' | 'anthropic';
}

export function modelLiveProvider(modelId: string): 'openai' | 'anthropic' | null {
  const m = modelId.toLowerCase();
  if (m.startsWith('gpt-') && !m.startsWith('o1') && !m.startsWith('o3')) return 'openai';
  if (m.startsWith('claude-')) return 'anthropic';
  return null;
}

export const PLAYGROUND_MODELS: ModelOption[] = [
  { id: 'gpt-4o', label: 'GPT-4o', provider: 'OpenAI', liveProvider: 'openai' },
  { id: 'gpt-4o-mini', label: 'GPT-4o Mini', provider: 'OpenAI', liveProvider: 'openai' },
  { id: 'gpt-4-turbo', label: 'GPT-4 Turbo', provider: 'OpenAI', liveProvider: 'openai' },
  { id: 'gpt-3.5-turbo', label: 'GPT-3.5 Turbo', provider: 'OpenAI', liveProvider: 'openai' },
  { id: 'o1-preview', label: 'o1 Preview (simulate only)', provider: 'OpenAI' },
  { id: 'claude-3-5-sonnet-20241022', label: 'Claude 3.5 Sonnet', provider: 'Anthropic', liveProvider: 'anthropic' },
  { id: 'claude-3-opus-20240229', label: 'Claude 3 Opus', provider: 'Anthropic', liveProvider: 'anthropic' },
  { id: 'claude-3-haiku-20240307', label: 'Claude 3 Haiku', provider: 'Anthropic', liveProvider: 'anthropic' },
  { id: 'gemini-1.5-pro', label: 'Gemini 1.5 Pro', provider: 'Google' },
  { id: 'gemini-1.5-flash', label: 'Gemini 1.5 Flash', provider: 'Google' },
  { id: 'llama-3.1-70b', label: 'Llama 3.1 70B', provider: 'Meta' },
  { id: 'mistral-large', label: 'Mistral Large', provider: 'Mistral' },
  { id: 'simulated', label: 'Simulated (default)', provider: 'Pulse AI' },
];

export const CUSTOM_MODEL_ID = '__custom__';
