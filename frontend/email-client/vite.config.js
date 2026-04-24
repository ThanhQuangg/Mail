import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  const config = {
    plugins: [react()],
    base: mode === 'production' ? '/mail/' : '/',
    build: {
      outDir: 'dist',
      assetsDir: 'assets'
    },
  };

  // Chỉ thêm proxy khi dev
  if (mode === 'development') {
    config.server = {
      proxy: {
        "/api": {
          target: "http://localhost:9090",
          changeOrigin: true,
          secure: false,
        },
      },
    };
  }

  return config;
});