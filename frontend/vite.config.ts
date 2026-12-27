import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

export default defineConfig({
  plugins: [react()],
  // The BFF's CORS config only allows http://localhost:5173.
  server: { port: 5173, strictPort: true },
});
