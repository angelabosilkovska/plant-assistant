import { defineConfig } from 'vite';

// The app is built with pageOrigin=http://localhost:5173 to load this page, so the port must not change silently.
export default defineConfig({
  server: { host: '127.0.0.1', port: 5173, strictPort: true },
});
