import { useCallback, useEffect, useState } from 'react';
import { fetchQuota } from '../api/usageApi';
import { getApiErrorMessage } from '../api/client';
import type { QuotaResponse } from '../api/types';
import { useApiKey } from '../context/ApiKeyContext';

export function useQuota() {
  const { hasApiKey } = useApiKey();
  const [quota, setQuota] = useState<QuotaResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!hasApiKey) {
      setQuota(null);
      setError('Configure your API key in Settings');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      setQuota(await fetchQuota());
    } catch (e) {
      setError(getApiErrorMessage(e));
      setQuota(null);
    } finally {
      setLoading(false);
    }
  }, [hasApiKey]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  return { quota, loading, error, refresh };
}
