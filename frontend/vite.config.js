import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Vite configuration.
// The dev server proxies /api to the gateway, so in development the browser talks
// to a single origin, exactly as it does behind nginx in Docker.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: process.env.VITE_API_TARGET || 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: true
  }
})
