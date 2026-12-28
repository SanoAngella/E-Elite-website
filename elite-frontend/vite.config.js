import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Match the backend's allowed development origins.
  server: { port: 5173, strictPort: true },
})
