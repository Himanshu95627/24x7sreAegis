import { Moon, Sun } from 'lucide-react';
import { useState } from 'react';

type Theme = 'light' | 'dark';

/** index.html sets the starting theme before the first paint, so there is no flash. */
export function ThemeToggle() {
  const [theme, setTheme] = useState(document.documentElement.dataset.theme as Theme);
  const next: Theme = theme === 'dark' ? 'light' : 'dark';

  function toggle() {
    document.documentElement.dataset.theme = next;
    try {
      localStorage.setItem('aegis.theme', next);
    } catch {
      // Storage blocked: the choice still applies to this visit.
    }
    setTheme(next);
  }

  return (
    <button className="icon-btn theme-toggle" onClick={toggle} aria-label={`Switch to ${next} theme`} title={`Switch to ${next} theme`}>
      {theme === 'dark' ? <Sun size={19} /> : <Moon size={19} />}
    </button>
  );
}
