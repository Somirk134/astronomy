import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

function printEntryUrls() {
  return {
    name: 'print-entry-urls',
    configureServer(server) {
      server.httpServer?.once('listening', () => {
        const addr = server.httpServer.address()
        const port = typeof addr === 'object' && addr ? addr.port : 5173
        const host = 'localhost'
        setTimeout(() => {
          console.log('')
          console.log('  Tianwen Astronomy Club')
          console.log(`  Portal: http://${host}:${port}/`)
          console.log(`  Admin:  http://${host}:${port}/admin`)
          console.log(`  Login:  http://${host}:${port}/admin/login`)
          console.log('')
        }, 100)
      })
    }
  }
}

export default defineConfig({
  plugins: [vue(), printEntryUrls()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    strictPort: false,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  preview: {
    port: 4173,
    strictPort: false
  }
})
