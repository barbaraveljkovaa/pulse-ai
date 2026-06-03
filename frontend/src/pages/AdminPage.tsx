import { motion } from 'framer-motion';
import { Check, Shield } from 'lucide-react';
import { FormEvent, useState } from 'react';
import { adminLogin, assignPlan, listPlans, setAdminToken, simulateBilling } from '../api/adminApi';
import { getApiErrorMessage } from '../api/client';
import type { BillingSimulationResponse, SubscriptionPlanResponse } from '../api/types';
import { PageHeader } from '../components/shared/PageHeader';
import { Badge } from '../components/ui/badge';
import { Button } from '../components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card';
import { Input } from '../components/ui/input';
import { useApiKey } from '../context/ApiKeyContext';

const ADMIN_TOKEN_KEY = 'ai_usage_admin_token';

export function AdminPage() {
  const { baseUrl } = useApiKey();
  const [email, setEmail] = useState('admin@example.com');
  const [password, setPassword] = useState('');
  const [token, setToken] = useState(() => localStorage.getItem(ADMIN_TOKEN_KEY) ?? '');
  const [plans, setPlans] = useState<SubscriptionPlanResponse[]>([]);
  const [applicationId, setApplicationId] = useState('');
  const [planCode, setPlanCode] = useState('PRO');
  const [invoice, setInvoice] = useState<BillingSimulationResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleLogin(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const res = await adminLogin(email, password, baseUrl);
      setToken(res.accessToken);
      localStorage.setItem(ADMIN_TOKEN_KEY, res.accessToken);
      setAdminToken(res.accessToken, baseUrl);
      setPlans(await listPlans());
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="mx-auto max-w-2xl space-y-8">
      <PageHeader
        title="Enterprise"
        description="JWT admin, subscription plans, and billing simulation."
        badge={
          <Badge variant="default" className="gap-1">
            <Shield className="h-3 w-3" />
            Admin
          </Badge>
        }
      />

      {error && (
        <div className="rounded-xl border border-red-500/30 bg-red-500/10 px-4 py-3 text-sm text-red-300">
          {error}
        </div>
      )}

      <Card>
        <CardHeader>
          <CardTitle>Admin sign in</CardTitle>
          <CardDescription>Default: admin@example.com / change-me-admin</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleLogin} className="space-y-3">
            <Input type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            <Input
              type="password"
              placeholder="Password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
            <Button type="submit" variant="gradient" disabled={loading}>
              {token ? 'Refresh session' : 'Sign in'}
            </Button>
          </form>
        </CardContent>
      </Card>

      {token && (
        <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Plans</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button variant="outline" size="sm" onClick={() => void listPlans().then(setPlans)}>
                Reload plans
              </Button>
              <ul className="divide-y divide-white/[0.06]">
                {plans.map((p) => (
                  <li key={p.id} className="flex justify-between py-3 text-sm">
                    <span className="font-mono text-violet-400">{p.code}</span>
                    <span className="text-muted-foreground">
                      ${(p.basePriceCents / 100).toFixed(0)}/mo · {p.monthlyTokenQuota.toLocaleString()} tok
                    </span>
                  </li>
                ))}
              </ul>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Billing & plans</CardTitle>
            </CardHeader>
            <CardContent className="space-y-3">
              <Input
                className="font-mono text-xs"
                placeholder="Application UUID"
                value={applicationId}
                onChange={(e) => setApplicationId(e.target.value)}
              />
              <select
                className="flex h-10 w-full rounded-lg border border-border bg-white/[0.03] px-3 text-sm"
                value={planCode}
                onChange={(e) => setPlanCode(e.target.value)}
              >
                {plans.map((p) => (
                  <option key={p.code} value={p.code}>
                    {p.code}
                  </option>
                ))}
              </select>
              <div className="flex gap-2">
                <Button
                  variant="gradient"
                  disabled={loading}
                  onClick={async () => {
                    setLoading(true);
                    setAdminToken(token, baseUrl);
                    try {
                      await assignPlan(applicationId, planCode);
                      setPlans(await listPlans());
                    } catch (err) {
                      setError(getApiErrorMessage(err));
                    } finally {
                      setLoading(false);
                    }
                  }}
                >
                  Assign plan
                </Button>
                <Button
                  variant="outline"
                  disabled={loading}
                  onClick={async () => {
                    setLoading(true);
                    setAdminToken(token, baseUrl);
                    try {
                      setInvoice(await simulateBilling(applicationId));
                    } catch (err) {
                      setError(getApiErrorMessage(err));
                    } finally {
                      setLoading(false);
                    }
                  }}
                >
                  Simulate invoice
                </Button>
              </div>
            </CardContent>
          </Card>

          {invoice && (
            <Card>
              <CardContent className="space-y-2 p-6 text-sm">
                <p className="flex items-center gap-2 font-medium">
                  <Check className="h-4 w-4 text-emerald-400" />
                  Invoice {invoice.status}
                </p>
                <p className="text-muted-foreground">
                  {invoice.planCode} · {invoice.tokensBilled.toLocaleString()} tokens · $
                  {(invoice.amountCents / 100).toFixed(2)}
                </p>
              </CardContent>
            </Card>
          )}
        </motion.div>
      )}
    </div>
  );
}
