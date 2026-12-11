const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,

  devServer: {
    port: 3000,

    proxy: {

      '/api/chat': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        pathRewrite: { '^/api': '' }
      },

      // Identity Service
      '/api/identity': {
        target: 'http://localhost:8073',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      // User Service
      '/api/user': {
        target: 'http://localhost:8071',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      // Product Service
      '/api/product': {
        target: 'http://localhost:8077',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      //Order service
      '/api/orders': {
    target: 'http://localhost:8076',
    changeOrigin: true,
    pathRewrite: {
        '^/api': ''
    }
},

      // Media Service
      '/api/media': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      // Search Service
      '/api/search': {
        target: 'http://localhost:8079',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      // AI Service
      '/api/ai': {
        target: 'http://localhost:8095',
        changeOrigin: true,
        timeout: 280000,
        proxyTimeout: 280000,
        pathRewrite: {
          '^/api': ''
        }
      },

        // Trade service
        '/api/trades': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        pathRewrite: {
            '^/api': ''
        }
      },

      // Review Service
      '/api/reviews': {
        target: 'http://localhost:8078',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      },

      // Auction Service
      '/api/auctions': {
        target: 'http://localhost:8086',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      }

    }
  }
})