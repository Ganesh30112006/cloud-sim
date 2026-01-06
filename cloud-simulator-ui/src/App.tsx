import { useEffect } from 'react';
import { RouterProvider } from 'react-router-dom';
import { router } from './routes';
import { useThemeStore } from './store/themeStore';

/**
 * Main Application Component
 * Sets up routing and theme initialization
 */
function App() {
  const { theme } = useThemeStore();

  // Initialize theme on mount
  useEffect(() => {
    document.documentElement.classList.toggle('dark', theme === 'dark');
  }, [theme]);

  return (
    <RouterProvider router={router} />
  );
}

export default App;
