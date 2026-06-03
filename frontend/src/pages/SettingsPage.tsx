import { Check, Key, Link2, Sparkles, User } from 'lucide-react';
import { FormEvent, useState } from 'react';
import { PageHeader } from '../components/shared/PageHeader';
import { Avatar, AvatarFallback } from '../components/ui/avatar';
import { Badge } from '../components/ui/badge';
import { Button } from '../components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { Input } from '../components/ui/input';
import { useApiKey } from '../context/ApiKeyContext';

export function SettingsPage() {
  const {
    apiKey,
    baseUrl,
    openaiApiKey,
    anthropicApiKey,
    setCredentials,
    clearCredentials,
    hasApiKey,
    hasOpenAiKey,
    hasAnthropicKey,
  } = useApiKey();
  const [keyInput, setKeyInput] = useState(apiKey);
  const [urlInput, setUrlInput] = useState(baseUrl);
  const [openaiInput, setOpenaiInput] = useState(openaiApiKey);
  const [anthropicInput, setAnthropicInput] = useState(anthropicApiKey);
  const [saved, setSaved] = useState(false);

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setCredentials(keyInput.trim(), urlInput.trim(), openaiInput.trim(), anthropicInput.trim());
    setSaved(true);
    setTimeout(() => setSaved(false), 2000);
  }

  return (
    <div className="mx-auto max-w-2xl space-y-8">
      <PageHeader
        title="Settings"
        description="Pulse API key for metering, plus optional OpenAI/Anthropic keys for live Playground models."
      />

      <Card>
        <CardHeader className="flex flex-row items-center gap-4">
          <Avatar className="h-14 w-14">
            <AvatarFallback className="text-lg">PA</AvatarFallback>
          </Avatar>
          <div>
            <CardTitle>Workspace profile</CardTitle>
            <CardDescription>Pulse AI · Developer sandbox</CardDescription>
          </div>
        </CardHeader>
        <CardContent className="grid gap-4 sm:grid-cols-2">
          <div className="rounded-lg bg-white/[0.03] p-4 ring-1 ring-white/[0.06]">
            <User className="mb-2 h-4 w-4 text-muted-foreground" />
            <p className="text-xs text-muted-foreground">Plan</p>
            <p className="font-medium">Developer</p>
          </div>
          <div className="rounded-lg bg-white/[0.03] p-4 ring-1 ring-white/[0.06]">
            <Key className="mb-2 h-4 w-4 text-muted-foreground" />
            <p className="text-xs text-muted-foreground">Pulse API key</p>
            <p className="font-medium">{hasApiKey ? 'Configured' : 'Not set'}</p>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Link2 className="h-4 w-4" />
            API connection
          </CardTitle>
          <CardDescription>
            Stored locally in your browser. Provider keys are sent to your Pulse API only for live Playground
            requests and are not persisted on the server.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-muted-foreground">Base URL</label>
              <Input
                className="font-mono text-xs"
                placeholder="Empty = Vite proxy"
                value={urlInput}
                onChange={(e) => setUrlInput(e.target.value)}
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-muted-foreground">Pulse X-API-Key</label>
              <Input
                className="font-mono text-xs"
                type="password"
                placeholder="auk_…"
                value={keyInput}
                onChange={(e) => setKeyInput(e.target.value)}
                required
              />
            </div>
            <div className="border-t border-white/[0.06] pt-4">
              <div className="mb-3 flex items-center gap-2">
                <Sparkles className="h-4 w-4 text-violet-400" />
                <p className="text-sm font-medium">Live Playground (optional)</p>
              </div>
              <div className="space-y-3">
                <div>
                  <label className="mb-1.5 flex items-center gap-2 text-xs font-medium text-muted-foreground">
                    OpenAI API key
                    {hasOpenAiKey && <Badge variant="live">GPT models live</Badge>}
                  </label>
                  <Input
                    className="font-mono text-xs"
                    type="password"
                    placeholder="sk-…"
                    value={openaiInput}
                    onChange={(e) => setOpenaiInput(e.target.value)}
                    autoComplete="off"
                  />
                </div>
                <div>
                  <label className="mb-1.5 flex items-center gap-2 text-xs font-medium text-muted-foreground">
                    Anthropic API key
                    {hasAnthropicKey && <Badge variant="live">Claude models live</Badge>}
                  </label>
                  <Input
                    className="font-mono text-xs"
                    type="password"
                    placeholder="sk-ant-…"
                    value={anthropicInput}
                    onChange={(e) => setAnthropicInput(e.target.value)}
                    autoComplete="off"
                  />
                </div>
                <p className="text-xs text-muted-foreground">
                  Without these keys, GPT/Claude models use simulated replies. Gemini, Llama, and Mistral always
                  simulate.
                </p>
              </div>
            </div>
            <div className="flex gap-3 pt-2">
              <Button type="submit" variant="gradient">
                Save credentials
              </Button>
              {hasApiKey && (
                <Button type="button" variant="outline" onClick={clearCredentials}>
                  Clear all
                </Button>
              )}
            </div>
            {saved && (
              <p className="flex items-center gap-2 text-sm text-emerald-400">
                <Check className="h-4 w-4" />
                Saved successfully
              </p>
            )}
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Integrate your AI app</CardTitle>
          <CardDescription>
            After each real LLM call, POST usage with provider token counts (see docs/INTEGRATE_YOUR_APP.md).
          </CardDescription>
        </CardHeader>
        <CardContent>
          <pre className="overflow-x-auto rounded-lg bg-black/40 p-4 font-mono text-[11px] leading-relaxed text-muted-foreground ring-1 ring-white/[0.06]">
{`POST /api/v1/usage/events
X-API-Key: ${hasApiKey ? 'auk_…' : '<your-key>'}

{
  "model": "gpt-4o",
  "operation": "chat.completion",
  "promptTokens": 128,
  "completionTokens": 256
}`}
          </pre>
        </CardContent>
      </Card>
    </div>
  );
}
