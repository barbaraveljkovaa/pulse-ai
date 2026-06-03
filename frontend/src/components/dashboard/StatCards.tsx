import { motion } from 'framer-motion';
import { Activity, Coins, Layers, TrendingUp } from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import type { QuotaResponse } from '../../api/types';
import { formatNumber, formatUsd, percentUsed } from '../../utils/format';
import { Card, CardContent } from '../ui/card';

interface StatCardsProps {
  quota: QuotaResponse | null;
  totalRequests: number;
  totalTokensFromLogs: number;
}

function estimateCost(totalTokens: number, overageCentsPerMillion: number): number {
  if (totalTokens <= 0 || overageCentsPerMillion <= 0) return 0;
  return (totalTokens / 1_000_000) * overageCentsPerMillion / 100;
}

const icons: LucideIcon[] = [Coins, TrendingUp, Activity, Layers];
const gradients = [
  'from-violet-500/20 to-violet-500/5',
  'from-emerald-500/20 to-emerald-500/5',
  'from-amber-500/20 to-amber-500/5',
  'from-cyan-500/20 to-cyan-500/5',
];

export function StatCards({ quota, totalRequests, totalTokensFromLogs }: StatCardsProps) {
  const consumed = quota?.tokensConsumedInPeriod ?? 0;
  const remaining = quota?.unlimited ? null : (quota?.tokensRemaining ?? 0);
  const pct = quota ? percentUsed(consumed, quota.monthlyTokenQuota, quota.unlimited) : 0;

  const periodCost = quota?.estimatedPeriodCostUsd ?? 0;
  const loadedWindowCost = estimateCost(totalTokensFromLogs, quota?.overageCentsPerMillionTokens ?? 0);

  const cards = [
    {
      label: 'Est. period cost',
      value: formatUsd(periodCost),
      sub: quota ? `Plan ${quota.planCode} · overage pricing` : '—',
    },
    {
      label: 'Tokens consumed',
      value: formatNumber(consumed),
      sub: quota?.unlimited ? 'Unlimited plan' : `${pct}% of monthly quota`,
    },
    {
      label: 'Tokens remaining',
      value: quota?.unlimited ? '∞' : formatNumber(remaining ?? 0),
      sub: quota ? `Resets ${new Date(quota.periodEnd).toLocaleDateString()}` : '—',
    },
    {
      label: 'API requests',
      value: formatNumber(totalRequests),
      sub: totalRequests > 0 ? `Loaded window ≈ ${formatUsd(loadedWindowCost)}` : 'In loaded window',
    },
  ];

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      {cards.map((card, i) => {
        const Icon = icons[i];
        return (
          <motion.div
            key={card.label}
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.06 }}
          >
            <Card className="overflow-hidden">
              <CardContent className="p-5 pt-5">
                <div className="flex items-start justify-between">
                  <div>
                    <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground">
                      {card.label}
                    </p>
                    <p className="mt-2 text-3xl font-semibold tracking-tight">{card.value}</p>
                    <p className="mt-1 text-xs text-muted-foreground">{card.sub}</p>
                  </div>
                  <div
                    className={`flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br ${gradients[i]} ring-1 ring-white/10`}
                  >
                    <Icon className="h-5 w-5 text-foreground/80" />
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        );
      })}
    </div>
  );
}
