import { motion, AnimatePresence } from 'framer-motion';
import { Bot, ChevronDown, Loader2, Send, Settings, Sparkles, User } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/client';
import { chatAi } from '../../api/usageApi';
import { formatUsd } from '../../utils/format';
import { useApiKey } from '../../context/ApiKeyContext';
import { cn } from '../../lib/utils';
import { Button } from '../ui/button';
import { Card } from '../ui/card';
import { Input } from '../ui/input';
import { Badge } from '../ui/badge';
import { CUSTOM_MODEL_ID, modelLiveProvider, PLAYGROUND_MODELS } from './models';

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  meta?: {
    tokens?: number;
    promptTokens?: number;
    completionTokens?: number;
    model?: string;
    mode?: 'live' | 'simulated';
    estimatedCostUsd?: number;
  };
}

export function ChatPlayground() {
  const { hasApiKey, openaiApiKey, anthropicApiKey, hasOpenAiKey, hasAnthropicKey } = useApiKey();
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 'welcome',
      role: 'assistant',
      content:
        'Ask anything — GPT and Claude use live APIs when you add provider keys in Settings; other models stay simulated. Token counts always come from the provider or Pulse estimates.',
    },
  ]);
  const [input, setInput] = useState('');
  const [modelChoice, setModelChoice] = useState('gpt-4o');
  const [customModel, setCustomModel] = useState('');
  const [loading, setLoading] = useState(false);

  const resolvedModel =
    modelChoice === CUSTOM_MODEL_ID ? customModel.trim() || 'simulated' : modelChoice;
  const [error, setError] = useState<string | null>(null);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, loading]);

  async function send() {
    const prompt = input.trim();
    if (!prompt || loading) return;
    if (!hasApiKey) {
      setError('Add your API key in Settings to use the playground.');
      return;
    }
    setError(null);
    setInput('');
    const userMsg: Message = { id: crypto.randomUUID(), role: 'user', content: prompt };
    setMessages((m) => [...m, userMsg]);
    setLoading(true);
    try {
      const live = modelLiveProvider(resolvedModel);
      const res = await chatAi({
        prompt,
        model: resolvedModel,
        maxCompletionTokens: 512,
        openaiApiKey: live === 'openai' && hasOpenAiKey ? openaiApiKey : undefined,
        anthropicApiKey: live === 'anthropic' && hasAnthropicKey ? anthropicApiKey : undefined,
      });
      setMessages((m) => [
        ...m,
        {
          id: crypto.randomUUID(),
          role: 'assistant',
          content: res.completion,
          meta: {
            tokens: res.totalTokens,
            promptTokens: res.promptTokens,
            completionTokens: res.completionTokens,
            model: res.model,
            mode: res.mode,
            estimatedCostUsd: res.estimatedCostUsd,
          },
        },
      ]);
    } catch (e) {
      setError(getApiErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Card className="flex h-[calc(100vh-12rem)] min-h-[520px] flex-col overflow-hidden p-0">
      <div className="flex items-center justify-between border-b border-white/[0.06] px-4 py-3 sm:px-5">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-violet-600 to-cyan-500">
            <Sparkles className="h-4 w-4 text-white" />
          </div>
          <div>
            <p className="text-sm font-medium">Playground</p>
            <p className="text-xs text-muted-foreground">POST /api/v1/ai/chat · live or simulated</p>
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <div className="relative">
            <select
              value={modelChoice}
              onChange={(e) => setModelChoice(e.target.value)}
              className={cn(
                'h-8 appearance-none rounded-lg border border-border bg-white/[0.03] py-1 pl-3 pr-8 text-xs text-foreground',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
              )}
              aria-label="Model"
            >
              {['OpenAI', 'Anthropic', 'Google', 'Meta', 'Mistral', 'Pulse AI'].map((provider) => (
                <optgroup key={provider} label={provider}>
                  {PLAYGROUND_MODELS.filter((m) => m.provider === provider).map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.label}
                    </option>
                  ))}
                </optgroup>
              ))}
              <option value={CUSTOM_MODEL_ID}>Custom model ID…</option>
            </select>
            <ChevronDown className="pointer-events-none absolute right-2 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-muted-foreground" />
          </div>
          {modelChoice === CUSTOM_MODEL_ID && (
            <Input
              value={customModel}
              onChange={(e) => setCustomModel(e.target.value)}
              className="h-8 w-36 font-mono text-xs"
              placeholder="e.g. my-model-v2"
              maxLength={255}
            />
          )}
          {(hasOpenAiKey || hasAnthropicKey) && (
            <Badge variant="live" className="hidden sm:inline-flex">
              Live keys on
            </Badge>
          )}
          {!hasApiKey && (
            <Link to="/settings">
              <Button variant="outline" size="sm">
                <Settings className="h-3.5 w-3.5" />
                Setup
              </Button>
            </Link>
          )}
        </div>
      </div>

      <div className="flex-1 space-y-4 overflow-y-auto px-4 py-5 sm:px-6">
        <AnimatePresence initial={false}>
          {messages.map((msg) => (
            <motion.div
              key={msg.id}
              initial={{ opacity: 0, y: 8 }}
              animate={{ opacity: 1, y: 0 }}
              className={cn('flex gap-3', msg.role === 'user' && 'flex-row-reverse')}
            >
              <div
                className={cn(
                  'flex h-8 w-8 shrink-0 items-center justify-center rounded-lg ring-1 ring-white/10',
                  msg.role === 'user'
                    ? 'bg-white/[0.08]'
                    : 'bg-gradient-to-br from-violet-600/80 to-cyan-600/80',
                )}
              >
                {msg.role === 'user' ? (
                  <User className="h-4 w-4" />
                ) : (
                  <Bot className="h-4 w-4 text-white" />
                )}
              </div>
              <div
                className={cn(
                  'max-w-[85%] rounded-2xl px-4 py-3 text-sm leading-relaxed',
                  msg.role === 'user'
                    ? 'bg-violet-600/20 text-foreground ring-1 ring-violet-500/20'
                    : 'glass text-foreground/90',
                )}
              >
                <p className="whitespace-pre-wrap">{msg.content}</p>
                {msg.meta?.tokens != null && (
                  <p className="mt-2 font-mono text-[10px] text-muted-foreground">
                    {msg.meta.mode === 'live' ? '● live' : '○ simulated'} · {msg.meta.model} ·{' '}
                    {msg.meta.promptTokens ?? '?'} in + {msg.meta.completionTokens ?? '?'} out = {msg.meta.tokens}{' '}
                    total
                    {msg.meta.estimatedCostUsd != null && msg.meta.estimatedCostUsd > 0 && (
                      <> · ≈ {formatUsd(msg.meta.estimatedCostUsd)}</>
                    )}
                  </p>
                )}
              </div>
            </motion.div>
          ))}
        </AnimatePresence>
        {loading && (
          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <Loader2 className="h-4 w-4 animate-spin" />
            Generating…
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {error && (
        <p className="mx-4 mb-2 rounded-lg border border-red-500/30 bg-red-500/10 px-3 py-2 text-sm text-red-300">
          {error}
        </p>
      )}

      <div className="border-t border-white/[0.06] p-4">
        <form
          className="flex gap-2"
          onSubmit={(e) => {
            e.preventDefault();
            void send();
          }}
        >
          <Input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask anything…"
            disabled={loading}
            className="flex-1"
          />
          <Button type="submit" variant="gradient" size="icon" disabled={loading || !input.trim()}>
            <Send className="h-4 w-4" />
          </Button>
        </form>
      </div>
    </Card>
  );
}
