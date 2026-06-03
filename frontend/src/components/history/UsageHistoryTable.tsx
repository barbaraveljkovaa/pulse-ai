import { motion } from 'framer-motion';
import { FileText } from 'lucide-react';
import type { UsageLogResponse } from '../../api/types';
import { formatDate, formatNumber, formatUsd } from '../../utils/format';
import { EmptyState } from '../shared/EmptyState';
import { Card } from '../ui/card';
import { Skeleton } from '../ui/skeleton';
import { cn } from '../../lib/utils';

interface UsageHistoryTableProps {
  logs: UsageLogResponse[];
  loading: boolean;
}

export function UsageHistoryTable({ logs, loading }: UsageHistoryTableProps) {
  if (loading) {
    return (
      <Card className="p-6">
        <div className="space-y-3">
          {[1, 2, 3, 4, 5].map((i) => (
            <Skeleton key={i} className="h-12 w-full" />
          ))}
        </div>
      </Card>
    );
  }

  if (logs.length === 0) {
    return (
      <EmptyState
        icon={FileText}
        title="No usage logs"
        description="Events appear here after you run the playground or ingest usage via the API."
        action={{ label: 'Go to playground', onClick: () => { window.location.href = '/playground'; } }}
      />
    );
  }

  return (
    <Card className="overflow-hidden p-0">
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b border-white/[0.06] bg-white/[0.02] text-xs uppercase tracking-wider text-muted-foreground">
              <th className="px-5 py-3.5 font-medium">Recorded</th>
              <th className="px-5 py-3.5 font-medium">Model</th>
              <th className="px-5 py-3.5 font-medium">Operation</th>
              <th className="px-5 py-3.5 font-medium text-right">Prompt</th>
              <th className="px-5 py-3.5 font-medium text-right">Completion</th>
              <th className="px-5 py-3.5 font-medium text-right">Total</th>
              <th className="px-5 py-3.5 font-medium text-right">Est. cost</th>
            </tr>
          </thead>
          <tbody>
            {logs.map((log, i) => (
              <motion.tr
                key={log.id}
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: i * 0.02 }}
                className="border-b border-white/[0.04] transition hover:bg-white/[0.03]"
              >
                <td className="whitespace-nowrap px-5 py-3.5 text-muted-foreground">
                  {formatDate(log.recordedAt)}
                </td>
                <td className="px-5 py-3.5">
                  <span className="rounded-md bg-white/[0.06] px-2 py-0.5 font-mono text-xs">
                    {log.model ?? '—'}
                  </span>
                </td>
                <td className="px-5 py-3.5 text-muted-foreground">{log.operation ?? '—'}</td>
                <td className="px-5 py-3.5 text-right font-mono">{formatNumber(log.promptTokens)}</td>
                <td className="px-5 py-3.5 text-right font-mono">{formatNumber(log.completionTokens)}</td>
                <td className={cn('px-5 py-3.5 text-right font-mono font-medium text-violet-400')}>
                  {formatNumber(log.totalTokens)}
                </td>
                <td className="px-5 py-3.5 text-right font-mono text-emerald-400/90">
                  ≈ {formatUsd(log.estimatedCostUsd ?? 0)}
                </td>
              </motion.tr>
            ))}
          </tbody>
        </table>
      </div>
    </Card>
  );
}
