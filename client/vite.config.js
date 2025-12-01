import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:9080',
        changeOrigin: true,
      },
      '/orders': {
        target: 'http://localhost:9081',
        changeOrigin: true,
      },
      '/registration': {
        target: 'http://localhost:9081',
        changeOrigin: true,
      },
      '/login': {
        target: 'http://localhost:9081',
        changeOrigin: true,
      },
      '/refresh_token': {
        target: 'http://localhost:9081',
        changeOrigin: true,
      }
    }
  }
})

