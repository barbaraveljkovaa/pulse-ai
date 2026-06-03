import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { apiClient, setApiKey } from '../api/client';

const STORAGE_KEY = 'ai_usage_api_key';
const BASE_URL_KEY = 'ai_usage_api_base_url';
const OPENAI_KEY = 'ai_usage_openai_key';
const ANTHROPIC_KEY = 'ai_usage_anthropic_key';

interface ApiKeyContextValue {
  apiKey: string;
  baseUrl: string;
  openaiApiKey: string;
  anthropicApiKey: string;
  setCredentials: (apiKey: string, baseUrl: string, openaiApiKey?: string, anthropicApiKey?: string) => void;
  clearCredentials: () => void;
  hasApiKey: boolean;
  hasOpenAiKey: boolean;
  hasAnthropicKey: boolean;
}

const ApiKeyContext = createContext<ApiKeyContextValue | null>(null);

export function ApiKeyProvider({ children }: { children: ReactNode }) {
  const [apiKey, setApiKeyState] = useState(
    () => (localStorage.getItem(STORAGE_KEY) ?? '').trim(),
  );
  const [baseUrl, setBaseUrlState] = useState(
    () =>
      (localStorage.getItem(BASE_URL_KEY) ?? import.meta.env.VITE_API_BASE_URL ?? '').trim(),
  );
  const [openaiApiKey, setOpenaiApiKeyState] = useState(
    () => (localStorage.getItem(OPENAI_KEY) ?? '').trim(),
  );
  const [anthropicApiKey, setAnthropicApiKeyState] = useState(
    () => (localStorage.getItem(ANTHROPIC_KEY) ?? '').trim(),
  );

  useEffect(() => {
    setApiKey(apiKey || null);
    apiClient.defaults.baseURL = baseUrl;
  }, [apiKey, baseUrl]);

  const setCredentials = useCallback(
    (key: string, url: string, openai = openaiApiKey, anthropic = anthropicApiKey) => {
      const trimmedKey = key.trim();
      const trimmedUrl = url.trim();
      const trimmedOpenai = openai.trim();
      const trimmedAnthropic = anthropic.trim();
      setApiKeyState(trimmedKey);
      setBaseUrlState(trimmedUrl);
      setOpenaiApiKeyState(trimmedOpenai);
      setAnthropicApiKeyState(trimmedAnthropic);
      localStorage.setItem(STORAGE_KEY, trimmedKey);
      localStorage.setItem(BASE_URL_KEY, trimmedUrl);
      localStorage.setItem(OPENAI_KEY, trimmedOpenai);
      localStorage.setItem(ANTHROPIC_KEY, trimmedAnthropic);
    },
    [openaiApiKey, anthropicApiKey],
  );

  const clearCredentials = useCallback(() => {
    setApiKeyState('');
    setBaseUrlState('');
    setOpenaiApiKeyState('');
    setAnthropicApiKeyState('');
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem(BASE_URL_KEY);
    localStorage.removeItem(OPENAI_KEY);
    localStorage.removeItem(ANTHROPIC_KEY);
  }, []);

  const value = useMemo(
    () => ({
      apiKey,
      baseUrl,
      openaiApiKey,
      anthropicApiKey,
      setCredentials,
      clearCredentials,
      hasApiKey: apiKey.length > 0,
      hasOpenAiKey: openaiApiKey.length > 0,
      hasAnthropicKey: anthropicApiKey.length > 0,
    }),
    [apiKey, baseUrl, openaiApiKey, anthropicApiKey, setCredentials, clearCredentials],
  );

  return <ApiKeyContext.Provider value={value}>{children}</ApiKeyContext.Provider>;
}

export function useApiKey() {
  const ctx = useContext(ApiKeyContext);
  if (!ctx) throw new Error('useApiKey must be used within ApiKeyProvider');
  return ctx;
}
