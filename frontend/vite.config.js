import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  test: {
    pool: 'threads',
    maxWorkers: 1,
    minWorkers: 1,
    environment: 'jsdom',
    clearMocks: true,
  },
})