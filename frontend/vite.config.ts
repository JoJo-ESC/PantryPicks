import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// In development, send /api to the Spring Boot app so the browser sees one
// origin. That keeps the session cookie and CSRF setup simple later on.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': process.env.API_PROXY_TARGET ?? 'http://localhost:8080',
    },
  },
})
