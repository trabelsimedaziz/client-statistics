import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173, // the port allowed by CorsConfig in the backend
    strictPort: true, // stop with an error instead of silently using another port
  },
})
