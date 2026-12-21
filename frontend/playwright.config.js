import { defineConfig } from '@playwright/test'

// The UI tests supply their own HTTP responses and need only the Vite server.
export default defineConfig({
  testDir: './tests',
  use: {
    baseURL: 'http://127.0.0.1:5182',
    channel: process.env.PLAYWRIGHT_CHANNEL
  },
  webServer: {
    command: 'npm run dev -- --host 127.0.0.1 --port 5182 --strictPort',
    url: 'http://127.0.0.1:5182'
  }
})
