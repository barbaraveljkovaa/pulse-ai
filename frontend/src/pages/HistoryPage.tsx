import { ChevronLeft, ChevronRight, RefreshCw } from 'lucide-react';
import { UsageHistoryTable } from '../components/history/UsageHistoryTable';
import { PageHeader } from '../components/shared/PageHeader';
import { Button } from '../components/ui/button';
import { useUsageLogs } from '../hooks/useUsageLogs';

export function HistoryPage() {
  const { logs, totalElements, page, setPage, loading, error, refresh } = useUsageLogs(25);

  return (
    <div className="space-y-6">
      <PageHeader
        title="Usage logs"
        description="Complete audit trail of token events for your application."
        actions={
          <Button variant="outline" size="sm" onClick={() => void refresh()}>
            <RefreshCw className="h-4 w-4" />
            Refresh
          </Button>
        }
      />

      {error && (
        <div className="rounded-xl border border-amber-500/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-200">
          {error}
        </div>
      )}

      <UsageHistoryTable logs={logs} loading={loading} />

      {totalElements > 25 && (
        <div className="flex items-center justify-between text-sm text-muted-foreground">
          <span>
            Page {page + 1} · {totalElements.toLocaleString()} events
          </span>
          <div className="flex gap-2">
            <Button variant="outline" size="sm" disabled={page === 0} onClick={() => setPage((p) => Math.max(0, p - 1))}>
              <ChevronLeft className="h-4 w-4" />
              Previous
            </Button>
            <Button variant="outline" size="sm" disabled={logs.length < 25} onClick={() => setPage((p) => p + 1)}>
              Next
              <ChevronRight className="h-4 w-4" />
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
