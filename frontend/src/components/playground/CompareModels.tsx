import { Loader2, Scale } from 'lucide-react';
import { useState } from 'react';
import { getApiErrorMessage } from '../../api/client';
import { compareModels } from '../../api/usageApi';
import { useApiKey } from '../../context/ApiKeyContext';
import { cn } from '../../lib/utils';
import { formatNumber, formatUsd } from '../../utils/format';
import { Button } from '../ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Input } from '../ui/input';
import { PLAYGROUND_MODELS } from './models';

const DEFAULT_COMPARE = ['gpt-4o-mini', 'claude-3-haiku-20240307', 'gpt-4o'];

export function CompareModels() {
  const { hasApiKey, openaiApiKey, anthropicApiKey, hasOpenAiKey, hasAnthropicKey } = useApiKey();
  const [prompt, setPrompt] = useState('');
  const [selected, setSelected] = useState<string[]>(DEFAULT_COMPARE);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<Awaited<ReturnType<typeof compareModels>> | null>(null);

  const compareOptions = PLAYGROUND_MODELS.filter((m) => m.id !== 'simulated');

  function toggleModel(id: string) {
    setSelected((prev) => {
      if (prev.includes(id)) {
        return prev.filter((m) => m !== id);
      }
      if (prev.length >= 3) return prev;
      return [...prev, id];
    });
  }

  async function runCompare() {
    const text = prompt.trim();
    if (!text || selected.length < 2 || loading) return;
    if (!hasApiKey) {
      setError('Add your Pulse API key in Settings.');
      return;
    }
    setError(null);
    setLoading(true);
    try {
      const res = await compareModels({
        prompt: text,
        models: selected,
        maxCompletionTokens: 512,
        openaiApiKey: hasOpenAiKey ? openaiApiKey : undefined,
        anthropicApiKey: hasAnthropicKey ? anthropicApiKey : undefined,
      });
      setResult(res);
    } catch (e) {
      setError(getApiErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <Scale className="h-4 w-4 text-violet-400" />
          Compare models
        </CardTitle>
        <CardDescription>
          Same prompt on 2–3 models. Sorted by estimated cost (plan {result?.planCode ?? '…'} · $
          {((result?.overageCentsPerMillionTokens ?? 0) / 100).toFixed(2)}/1M tokens).
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div>
          <label className="mb-2 block text-xs font-medium text-muted-foreground">Prompt</label>
          <Input
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
            placeholder="e.g. Summarize token metering in 2 sentences"
            disabled={loading}
          />
        </div>
        <div>
          <p className="mb-2 text-xs font-medium text-muted-foreground">Models (pick 2–3)</p>
          <div className="flex flex-wrap gap-2">
            {compareOptions.map((m) => (
              <button
                key={m.id}
                type="button"
                disabled={loading || (!selected.includes(m.id) && selected.length >= 3)}
                onClick={() => toggleModel(m.id)}
                className={cn(
                  'rounded-lg border px-3 py-1.5 text-xs font-medium transition',
                  selected.includes(m.id)
                    ? 'border-violet-500/50 bg-violet-600/20 text-foreground'
                    : 'border-white/10 bg-white/[0.03] text-muted-foreground hover:border-white/20',
                )}
              >
                {m.label}
              </button>
            ))}
          </div>
        </div>
        <Button
          variant="gradient"
          disabled={loading || selected.length < 2 || !prompt.trim()}
          onClick={() => void runCompare()}
        >
          {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : 'Compare'}
        </Button>
        {error && (
          <p className="rounded-lg border border-red-500/30 bg-red-500/10 px-3 py-2 text-sm text-red-300">
            {error}
          </p>
        )}
        {result && (
          <div className="overflow-x-auto rounded-xl border border-white/[0.06]">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-white/[0.06] bg-white/[0.02] text-xs uppercase text-muted-foreground">
                  <th className="px-4 py-3">Model</th>
                  <th className="px-4 py-3">Mode</th>
                  <th className="px-4 py-3 text-right">In</th>
                  <th className="px-4 py-3 text-right">Out</th>
                  <th className="px-4 py-3 text-right">Total</th>
                  <th className="px-4 py-3 text-right">Est. cost</th>
                </tr>
              </thead>
              <tbody>
                {result.results.map((row) => (
                  <tr
                    key={row.model}
                    className={cn(
                      'border-b border-white/[0.04]',
                      row.model === result.cheapestModel && 'bg-emerald-500/5',
                    )}
                  >
                    <td className="px-4 py-3 font-mono text-xs">
                      {row.model}
                      {row.model === result.cheapestModel && (
                        <span className="ml-2 text-emerald-400">cheapest</span>
                      )}
                    </td>
                    <td className="px-4 py-3 text-muted-foreground">{row.mode}</td>
                    <td className="px-4 py-3 text-right font-mono">{formatNumber(row.promptTokens)}</td>
                    <td className="px-4 py-3 text-right font-mono">{formatNumber(row.completionTokens)}</td>
                    <td className="px-4 py-3 text-right font-mono text-violet-400">
                      {formatNumber(row.totalTokens)}
                    </td>
                    <td className="px-4 py-3 text-right font-mono text-emerald-400">
                      ≈ {formatUsd(row.estimatedCostUsd)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <p className="border-t border-white/[0.06] px-4 py-2 text-xs text-muted-foreground">
              Preview snippets logged to History. Assign a paid plan in Enterprise for non-zero overage rates.
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
