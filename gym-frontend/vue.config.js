module.exports = {
  devServer: {
    port: 9090,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    },
    client: {
      overlay: {
        errors: true,
        warnings: true,
        runtimeErrors: (error) => {
          // 忽略ResizeObserver loop错误
          if (error.message && error.message.includes('ResizeObserver loop completed with undelivered notifications')) {
            return false;
          }
          return true;
        }
      }
    }
  }
};
