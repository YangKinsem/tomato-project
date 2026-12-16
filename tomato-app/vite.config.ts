import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  base: './',
  server: {
    port: 5173,
    host: '0.0.0.0',
    proxy: {
      '/v1': {
        target: 'http://8.140.200.186:8088',
        changeOrigin: true,
      },
      '/ai': {
        target: 'http://8.140.200.186:8080',
        changeOrigin: true,
      },
    },
  },
})
