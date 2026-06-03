import { motion } from 'framer-motion';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { BarChart2 } from 'lucide-react';
import type { UsageLogResponse } from '../../api/types';
import { formatShortDate } from '../../utils/format';
import { EmptyState } from '../shared/EmptyState';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';

interface UsageChartsProps {
  logs: UsageLogResponse[];
}

function groupByDay(logs: UsageLogResponse[]) {
  const map = new Map<string, { date: string; tokens: number; requests: number }>();
  for (const log of logs) {
    const day = log.recordedAt.slice(0, 10);
    const entry = map.get(day) ?? { date: day, tokens: 0, requests: 0 };
    entry.tokens += log.totalTokens;
    entry.requests += 1;
    map.set(day, entry);
  }
  return [...map.values()].sort((a, b) => a.date.localeCompare(b.date));
}

function groupByModel(logs: UsageLogResponse[]) {
  const map = new Map<string, number>();
  for (const log of logs) {
    const model = log.model ?? 'unknown';
    map.set(model, (map.get(model) ?? 0) + log.totalTokens);
  }
  return [...map.entries()]
    .map(([model, tokens]) => ({ model, tokens }))
    .sort((a, b) => b.tokens - a.tokens)
    .slice(0, 8);
}

const tooltipStyle = {
  contentStyle: {
    background: 'hsl(240 10% 8%)',
    border: '1px solid hsl(240 4% 20%)',
    borderRadius: '12px',
    fontSize: '12px',
    boxShadow: '0 8px 32px rgba(0,0,0,0.4)',
  },
};

export function UsageCharts({ logs }: UsageChartsProps) {
  const daily = groupByDay(logs).map((d) => ({ ...d, label: formatShortDate(d.date) }));
  const byModel = groupByModel(logs);

  if (logs.length === 0) {
    return (
      <div className="col-span-full">
        <EmptyState
          icon={BarChart2}
          title="No analytics yet"
          description="Send a prompt in the playground or ingest usage events to populate your charts."
          action={{ label: 'Open playground', onClick: () => { window.location.href = '/playground'; } }}
        />
      </div>
    );
  }

  return (
    <>
      <motion.div
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="lg:col-span-2"
      >
        <Card>
          <CardHeader>
            <CardTitle>Token velocity</CardTitle>
            <CardDescription>Daily consumption across your workspace</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="h-[300px] w-full">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={daily}>
                  <defs>
                    <linearGradient id="fillTokens" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="hsl(262 83% 58%)" stopOpacity={0.35} />
                      <stop offset="100%" stopColor="hsl(262 83% 58%)" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="hsl(240 4% 16%)" vertical={false} />
                  <XAxis dataKey="label" tick={{ fill: 'hsl(240 5% 55%)', fontSize: 11 }} axisLine={false} tickLine={false} />
                  <YAxis tick={{ fill: 'hsl(240 5% 55%)', fontSize: 11 }} axisLine={false} tickLine={false} />
                  <Tooltip {...tooltipStyle} />
                  <Area
                    type="monotone"
                    dataKey="tokens"
                    name="Tokens"
                    stroke="hsl(262 83% 58%)"
                    strokeWidth={2}
                    fill="url(#fillTokens)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      <motion.div
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>By model</CardTitle>
            <CardDescription>Token distribution</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="h-[300px] w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={byModel} layout="vertical" margin={{ left: 4, right: 16 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="hsl(240 4% 16%)" horizontal={false} />
                  <XAxis type="number" tick={{ fill: 'hsl(240 5% 55%)', fontSize: 11 }} axisLine={false} tickLine={false} />
                  <YAxis
                    type="category"
                    dataKey="model"
                    width={88}
                    tick={{ fill: 'hsl(240 5% 64%)', fontSize: 11 }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <Tooltip {...tooltipStyle} />
                  <Bar dataKey="tokens" name="Tokens" fill="hsl(189 94% 43%)" radius={[0, 6, 6, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </>
  );
}
