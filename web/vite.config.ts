import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The build lands in the Spring Boot static folder, so one jar serves the API and the UI.
export default defineConfig({
  plugins: [react()],
  build: {
    outDir: '../api/src/main/resources/static',
    emptyOutDir: true,
  },
  server: {
    port: 5173,
    // During `npm run dev` the API calls are proxied to the Spring Boot app.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
