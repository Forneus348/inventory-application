// In development, Vite proxy will handle these
// In production, use full URLs
export const API_CONFIG = {
  INVENTORY_SERVICE: import.meta.env.PROD ? 'http://localhost:9080' : '',
  ORDER_SERVICE: import.meta.env.PROD ? 'http://localhost:9081' : '',
}

