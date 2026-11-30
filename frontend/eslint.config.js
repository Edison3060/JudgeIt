import { defineConfig } from "eslint/config"
import tseslint from 'typescript-eslint'

export default defineConfig({
  files: ['src/**/*.{ts,tsx}', 'vite.config.ts'],
  extends: [tseslint.configs.recommended],
})
