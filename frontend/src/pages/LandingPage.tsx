import { motion } from 'framer-motion';
import { ArrowRight, BarChart3, Bot, Shield, Zap } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Button } from '../components/ui/button';

const features = [
  {
    icon: BarChart3,
    title: 'Real-time analytics',
    description: 'WebSocket-powered live token streams and quota dashboards for every application.',
  },
  {
    icon: Bot,
    title: 'AI-native metering',
    description: 'Simulate completions, ingest usage events, and track models with portfolio-grade precision.',
  },
  {
    icon: Shield,
    title: 'Enterprise controls',
    description: 'JWT admin auth, subscription plans, Redis caching, and billing simulation built in.',
  },
];

const fade = {
  initial: { opacity: 0, y: 24 },
  animate: { opacity: 1, y: 0 },
};

export function LandingPage() {
  return (
    <div className="relative min-h-screen overflow-hidden bg-background">
      <div className="pointer-events-none fixed inset-0 bg-mesh" />
      <div className="pointer-events-none absolute left-1/2 top-0 h-[500px] w-[800px] -translate-x-1/2 rounded-full bg-violet-600/20 blur-[120px]" />

      <nav className="relative z-10 mx-auto flex max-w-6xl items-center justify-between px-6 py-6">
        <Link to="/" className="flex items-center gap-2">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-violet-600 to-cyan-500">
            <Zap className="h-4 w-4 text-white" />
          </div>
          <span className="text-lg font-semibold tracking-tight">Pulse AI</span>
        </Link>
        <div className="flex items-center gap-3">
          <Link to="/dashboard">
            <Button variant="ghost" size="sm">
              Sign in
            </Button>
          </Link>
          <Link to="/dashboard">
            <Button variant="gradient" size="sm">
              Open dashboard
              <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      </nav>

      <section className="relative z-10 mx-auto max-w-6xl px-6 pb-24 pt-16 text-center sm:pt-24">
        <motion.div {...fade} transition={{ duration: 0.5 }}>
          <h1 className="mx-auto max-w-4xl text-4xl font-semibold tracking-tight sm:text-6xl sm:leading-[1.1]">
            Ship AI products with{' '}
            <span className="gradient-text">confidence in every token</span>
          </h1>
          <p className="mx-auto mt-6 max-w-2xl text-lg text-muted-foreground">
            Pulse AI is a modern usage platform for metering, quotas, and analytics — inspired by the
            polish of OpenAI, Vercel, and Linear.
          </p>
          <div className="mt-10 flex flex-wrap items-center justify-center gap-4">
            <Link to="/dashboard">
              <Button variant="gradient" size="lg">
                Get started free
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
            <Link to="/playground">
              <Button variant="outline" size="lg">
                Try playground
              </Button>
            </Link>
          </div>
        </motion.div>

        <motion.div
          initial={{ opacity: 0, y: 40 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2, duration: 0.6 }}
          className="mx-auto mt-16 max-w-4xl rounded-2xl border border-white/10 bg-white/[0.03] p-2 shadow-2xl shadow-violet-500/10 backdrop-blur-xl"
        >
          <div className="rounded-xl bg-gradient-to-br from-white/[0.06] to-transparent p-8 text-left">
            <div className="grid gap-4 sm:grid-cols-3">
              {['2.4M', '98.2%', '12ms'].map((val, i) => (
                <div key={val} className="rounded-lg bg-black/30 p-4 ring-1 ring-white/10">
                  <p className="text-2xl font-semibold gradient-text">{val}</p>
                  <p className="mt-1 text-xs text-muted-foreground">
                    {['Tokens tracked', 'Quota accuracy', 'P99 ingest'][i]}
                  </p>
                </div>
              ))}
            </div>
          </div>
        </motion.div>
      </section>

      <section className="relative z-10 mx-auto max-w-6xl px-6 pb-32">
        <div className="grid gap-6 md:grid-cols-3">
          {features.map((f, i) => (
            <motion.div
              key={f.title}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.1 }}
              className="glass rounded-2xl p-6 transition hover:border-white/15"
            >
              <div className="mb-4 flex h-11 w-11 items-center justify-center rounded-xl bg-violet-500/15 ring-1 ring-violet-500/30">
                <f.icon className="h-5 w-5 text-violet-400" />
              </div>
              <h3 className="font-semibold">{f.title}</h3>
              <p className="mt-2 text-sm text-muted-foreground">{f.description}</p>
            </motion.div>
          ))}
        </div>
      </section>
    </div>
  );
}
