import { motion } from 'framer-motion';
import {
  BarChart3,
  ChevronLeft,
  History,
  LayoutDashboard,
  MessageSquare,
  Settings,
  Shield,
  Sparkles,
} from 'lucide-react';
import { useState } from 'react';
import { NavLink } from 'react-router-dom';
import { cn } from '../../lib/utils';
import { useApiKey } from '../../context/ApiKeyContext';
import { Badge } from '../ui/badge';

const nav = [
  { to: '/dashboard', label: 'Overview', icon: LayoutDashboard },
  { to: '/playground', label: 'Playground', icon: MessageSquare },
  { to: '/history', label: 'Usage logs', icon: History },
  { to: '/settings', label: 'Settings', icon: Settings },
  { to: '/admin', label: 'Enterprise', icon: Shield },
];

export function Sidebar() {
  const { hasApiKey } = useApiKey();
  const [collapsed, setCollapsed] = useState(false);

  return (
    <motion.aside
      initial={false}
      animate={{ width: collapsed ? 72 : 260 }}
      className="relative flex h-screen shrink-0 flex-col border-r border-white/[0.06] bg-black/40 backdrop-blur-xl"
    >
      <div className="flex h-16 items-center gap-3 border-b border-white/[0.06] px-4">
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-violet-600 to-cyan-500 shadow-lg shadow-violet-500/20">
          <Sparkles className="h-4 w-4 text-white" />
        </div>
        {!collapsed && (
          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="min-w-0">
            <p className="truncate text-sm font-semibold tracking-tight">Pulse AI</p>
            <p className="truncate text-[11px] text-muted-foreground">Usage platform</p>
          </motion.div>
        )}
      </div>

      <nav className="flex-1 space-y-1 p-3">
        {nav.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) =>
              cn(
                'group flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-all',
                isActive
                  ? 'bg-white/[0.08] text-foreground shadow-sm ring-1 ring-white/10'
                  : 'text-muted-foreground hover:bg-white/[0.04] hover:text-foreground',
              )
            }
          >
            <item.icon className="h-4 w-4 shrink-0 opacity-80" />
            {!collapsed && <span>{item.label}</span>}
          </NavLink>
        ))}
      </nav>

      <div className="border-t border-white/[0.06] p-3">
        {!collapsed && (
          <div className="mb-3 rounded-lg bg-white/[0.03] p-3 ring-1 ring-white/[0.06]">
            <div className="flex items-center gap-2">
              <BarChart3 className="h-4 w-4 text-violet-400" />
              <span className="text-xs font-medium">API status</span>
            </div>
            <Badge variant={hasApiKey ? 'live' : 'warning'} className="mt-2">
              {hasApiKey ? 'Connected' : 'No API key'}
            </Badge>
          </div>
        )}
        <button
          type="button"
          onClick={() => setCollapsed((c) => !c)}
          className="flex w-full items-center justify-center rounded-lg py-2 text-muted-foreground transition hover:bg-white/[0.04] hover:text-foreground"
          aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
        >
          <ChevronLeft className={cn('h-4 w-4 transition', collapsed && 'rotate-180')} />
        </button>
      </div>
    </motion.aside>
  );
}
