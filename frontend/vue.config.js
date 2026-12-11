const { defineConfig } = require('@vue/cli-service')
const gateway = process.env.GATEWAY_URL || 'http://localhost:8090'
const roots = { orders: 'order', trades: 'trading', reviews: 'review', auctions: 'auction', notifications: 'notification' }
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 3000,
    proxy: {
      '/api': {
        target: gateway,
        changeOrigin: true,
        timeout: 280000,
        proxyTimeout: 280000,
        pathRewrite(path) {
          return path.replace(/^\/api\/([^/?]+)(?=\/|\?|$)/, (_, root) =>
            '/api/' + (roots[root] || root) + '/' + root)
        }
      }
    }
  }
})
