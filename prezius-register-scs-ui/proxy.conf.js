/**
 * Proxy config for redirecting relative /ui-api calls to the backend running on port 8690
 *
 * @see https://github.com/chimurai/http-proxy-middleware#options
 */
module.exports = {
  '/prezius-register/ui-api/*': {
    target: 'http://localhost:8690',
    changeOrigin: true,
    secure: false,
    logLevel: 'debug',
  },
};
