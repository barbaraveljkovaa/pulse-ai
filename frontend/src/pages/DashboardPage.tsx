import { motion } from 'framer-motion';
import { RefreshCw, Radio } from 'lucide-react';
import { StatCards } from '../components/dashboard/StatCards';
import { UsageCharts } from '../components/dashboard/UsageCharts';
import { PageHeader } from '../components/shared/PageHeader';
import { Badge } from '../components/ui/badge';
import { Button } from '../components/ui/button';
import { Card, CardContent } from '../components/ui/card';
import { Progress } from '../components/ui/progress';
import { Skeleton } from '../components/ui/skeleton';
import { useApiKey } from '../context/ApiKeyContext';
import { useLiveAnalytics } from '../hooks/useLiveAnalytics';
import { useQuota } from '../hooks/useQuota';
import { useUsageLogs } from '../hooks/useUsageLogs';
import { formatUsd } from '../utils/format';
import { cn } from '../lib/utils';

export function DashboardPage() {
  const { hasApiKey } = useApiKey();
  const { quota, loading: quotaLoading, error: quotaError, refresh: refreshQuota } = useQuota();
  const { logs, loading: logsLoading, error: logsError, refresh: refreshLogs } = useUsageLogs(100);
  const { lastEvent, connected } = useLiveAnalytics(true);

  const liveLabel = !hasApiKey ? 'Live stream off' : connected ? 'Live' : 'Offline';

  const totalTokensFromLogs = logs.reduce((sum, l) => sum + l.totalTokens, 0);
  const lastLog = logs[0];
  const statsLoading = quotaLoading && logsLoading;
  const chartsLoading = logsLoading;
  const pct =
    quota && !quota.unlimited && quota.monthlyTokenQuota > 0
      ? Math.min(100, (quota.tokensConsumedInPeriod / quota.monthlyTokenQuota) * 100)
      : 0;

  return (
    <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="space-y-8">
      <PageHeader
        title="Overview"
        description="Monitor token consumption, quotas, and model-level usage. Charts refresh on load; the badge is the real-time WebSocket feed."
        badge={
          <Badge
            variant={connected ? 'live' : 'outline'}
            className="gap-1.5"
            title={
              !hasApiKey
                ? 'Add your API key in Settings to enable live usage events.'
                : connected
                  ? 'Connected to /ws/analytics — new usage appears without refreshing.'
                  : 'WebSocket not connected. Check that the API is running and your API key is valid.'
            }
          >
            <Radio className={cn('h-3 w-3', connected && 'animate-pulse')} />
            {liveLabel}
          </Badge>
        }
        actions={
          <Button
            variant="outline"
            size="sm"
            onClick={() => {
              void refreshQuota();
              void refreshLogs();
            }}
          >
            <RefreshCw className="h-4 w-4" />
            Refresh
          </Button>
        }
      />

      {(quotaError || logsError) && (
        <div className="rounded-xl border border-amber-500/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-200">
          {quotaError ?? logsError}
        </div>
      )}

      {lastEvent && (
        <motion.div
          initial={{ opacity: 0, scale: 0.98 }}
          animate={{ opacity: 1, scale: 1 }}
          className="rounded-xl border border-emerald-500/20 bg-emerald-500/5 px-4 py-3 text-sm text-emerald-300/90"
        >
          Latest event: <span className="font-mono">+{lastEvent.eventTokens}</span> tokens ·{' '}
          {lastEvent.model ?? 'unknown model'}
          {lastLog && (
            <>
              {' '}
              · last log ≈ {formatUsd(lastLog.estimatedCostUsd)}
            </>
          )}
        </motion.div>
      )}

      {statsLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {[1, 2, 3, 4].map((i) => (
            <Skeleton key={i} className="h-32 rounded-xl" />
          ))}
        </div>
      ) : (
        <StatCards quota={quota} totalRequests={logs.length} totalTokensFromLogs={totalTokensFromLogs} />
      )}

      {quota && !quota.unlimited && (
        <Card>
          <CardContent className="space-y-3 p-6">
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">Monthly quota</span>
              <span className="font-mono text-foreground">
                {quota.tokensConsumedInPeriod.toLocaleString()} / {quota.monthlyTokenQuota.toLocaleString()}
              </span>
            </div>
            <Progress value={pct} />
          </CardContent>
        </Card>
      )}

      <div className="grid gap-6 lg:grid-cols-3">
        {chartsLoading ? (
          <>
            <Skeleton className="h-80 rounded-xl lg:col-span-2" />
            <Skeleton className="h-80 rounded-xl" />
          </>
        ) : (
          <UsageCharts logs={logs} />
        )}
      </div>
    </motion.div>
  );
}
