import { useCallback, useEffect, useRef, useState } from 'react';
import type { LiveAnalyticsEvent } from '../api/types';
import { useApiKey } from '../context/ApiKeyContext';

function wsBaseUrl(baseUrl: string): string {
  if (baseUrl) {
    const url = new URL(baseUrl);
    url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';
    return url.origin;
  }
  const proto = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
  return `${proto}//${window.location.host}`;
}

export function useLiveAnalytics(enabled: boolean) {
  const { apiKey, baseUrl } = useApiKey();
  const [lastEvent, setLastEvent] = useState<LiveAnalyticsEvent | null>(null);
  const [connected, setConnected] = useState(false);
  const socketRef = useRef<WebSocket | null>(null);

  const connect = useCallback(() => {
    if (!enabled || !apiKey) return;
    const origin = wsBaseUrl(baseUrl);
    const url = `${origin}/ws/analytics?apiKey=${encodeURIComponent(apiKey)}`;
    const ws = new WebSocket(url);
    socketRef.current = ws;
    ws.onopen = () => setConnected(true);
    ws.onclose = () => setConnected(false);
    ws.onmessage = (msg) => {
      try {
        const data = JSON.parse(msg.data as string) as LiveAnalyticsEvent;
        if (data.type === 'USAGE') setLastEvent(data);
      } catch {
        /* ignore */
      }
    };
    ws.onerror = () => setConnected(false);
  }, [apiKey, baseUrl, enabled]);

  useEffect(() => {
    connect();
    return () => {
      socketRef.current?.close();
      socketRef.current = null;
    };
  }, [connect]);

  return { lastEvent, connected };
}
