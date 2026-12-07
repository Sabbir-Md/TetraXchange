const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,

  devServer: {
    port: 3000,

    proxy: {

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
      }

    }
  }
})