import { Menu, Search } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useApiKey } from '../../context/ApiKeyContext';
import { Avatar, AvatarFallback } from '../ui/avatar';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Input } from '../ui/input';

interface TopNavbarProps {
  onMenuClick?: () => void;
}

export function TopNavbar({ onMenuClick }: TopNavbarProps) {
  const { hasApiKey } = useApiKey();

  return (
    <header className="sticky top-0 z-40 flex h-16 items-center gap-4 border-b border-white/[0.06] bg-background/80 px-4 backdrop-blur-xl sm:px-6">
      <Button variant="ghost" size="icon" className="lg:hidden" onClick={onMenuClick} aria-label="Menu">
        <Menu className="h-5 w-5" />
      </Button>

      <div className="relative hidden max-w-md flex-1 md:block">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
        <Input placeholder="Search logs, models, operations…" className="pl-9 bg-white/[0.03]" disabled />
      </div>

      <div className="ml-auto flex items-center gap-3">
        <Badge variant={hasApiKey ? 'success' : 'warning'} className="hidden sm:inline-flex">
          {hasApiKey ? 'Live' : 'Setup required'}
        </Badge>
        <Link to="/settings">
          <Button variant="ghost" className="gap-2 pl-2 pr-3">
            <Avatar className="h-8 w-8">
              <AvatarFallback>PA</AvatarFallback>
            </Avatar>
            <span className="hidden text-sm font-medium sm:inline">Workspace</span>
          </Button>
        </Link>
      </div>
    </header>
  );
}
