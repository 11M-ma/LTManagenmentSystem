import { defineConfig, Plugin } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// 通过环境变量 APP_MODE 切换：admin(默认) / company
const mode = process.env.APP_MODE || 'admin'
const isCompany = mode === 'company'

function companyEntryPlugin(): Plugin {
  if (!isCompany) return { name: 'noop' }
  return {
    name: 'company-entry',
    transformIndexHtml(html) {
      return html
        .replace('管理端', '运输公司端')
        .replace('/src/main.ts', '/src/main-company.ts')
    }
  }
}

export default defineConfig({
  plugins: [vue(), companyEntryPlugin()],
  resolve: {
    alias: { '@': resolve(__dirname, 'src') }
  },
  server: {
    port: isCompany ? 5173 : 5172,
    proxy: {
      '/api': {
        target: 'http://localhost:8082',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: isCompany ? 'dist-company' : 'dist-admin'
  }
})
