import { defineConfig } from 'vite';

// The Android debug build loads http://localhost:5173, so the port must not change silently.
export default defineConfig({
  server: { host: '127.0.0.1', port: 5173, strictPort: true },
});
