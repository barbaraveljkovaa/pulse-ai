import { useCallback, useEffect, useState } from 'react';
import { fetchUsageLogs } from '../api/usageApi';
import { getApiErrorMessage } from '../api/client';
import type { UsageLogResponse } from '../api/types';
import { useApiKey } from '../context/ApiKeyContext';

export function useUsageLogs(pageSize = 50) {
  const { hasApiKey } = useApiKey();
  const [logs, setLogs] = useState<UsageLogResponse[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!hasApiKey) {
      setLogs([]);
      setError('Configure your API key in Settings');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const data = await fetchUsageLogs(page, pageSize);
      setLogs(data.content);
      setTotalElements(data.totalElements);
    } catch (e) {
      setError(getApiErrorMessage(e));
      setLogs([]);
    } finally {
      setLoading(false);
    }
  }, [hasApiKey, page, pageSize]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  return { logs, totalElements, page, setPage, loading, error, refresh };
}
