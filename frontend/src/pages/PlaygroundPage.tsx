import { useState } from 'react';
import { ChatPlayground } from '../components/playground/ChatPlayground';
import { CompareModels } from '../components/playground/CompareModels';
import { PageHeader } from '../components/shared/PageHeader';
import { cn } from '../lib/utils';

export function PlaygroundPage() {
  const [tab, setTab] = useState<'chat' | 'compare'>('chat');

  return (
    <div className="space-y-6">
      <PageHeader
        title="Playground"
        description="Chat with live or simulated models, or compare 2–3 models on the same prompt with estimated cost."
      />
      <div className="flex gap-2">
        {(['chat', 'compare'] as const).map((t) => (
          <button
            key={t}
            type="button"
            onClick={() => setTab(t)}
            className={cn(
              'rounded-lg px-4 py-2 text-sm font-medium transition',
              tab === t
                ? 'bg-white/[0.08] text-foreground ring-1 ring-white/10'
                : 'text-muted-foreground hover:text-foreground',
            )}
          >
            {t === 'chat' ? 'Chat' : 'Compare models'}
          </button>
        ))}
      </div>
      {tab === 'chat' ? <ChatPlayground /> : <CompareModels />}
    </div>
  );
}
