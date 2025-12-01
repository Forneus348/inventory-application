import { inventoryApi } from '../utils/axios'

export const stockService = {
  async getAll() {
    const response = await inventoryApi.get('/api/stocks')
    return response.data.data || []
  },

  async getById(id) {
    const response = await inventoryApi.get(`/api/stocks/${id}`)
    return response.data.data
  },

  async getByProductId(productId) {
    const response = await inventoryApi.get(`/api/stocks/product/${productId}`)
    return response.data.data
  },

  async getByProductSku(sku) {
    const response = await inventoryApi.get(`/api/stocks/sku/${sku}`)
    return response.data.data
  },

  async getByQuantityGreaterThan(minQuantity) {
    const response = await inventoryApi.get(`/api/stocks/quantity-greater-than/${minQuantity}`)
    return response.data.data || []
  },

  async create(stock) {
    const response = await inventoryApi.post('/api/stocks', stock)
    return response.data.data
  },

  async createForProduct(productId, initialQuantity = 0) {
    const response = await inventoryApi.post(
      `/api/stocks/create-for-product/${productId}?initialQuantity=${initialQuantity}`
    )
    return response.data.data
  },

  async updateQuantity(productId, quantity) {
    const response = await inventoryApi.put(
      `/api/stocks/quantity/${productId}?quantity=${quantity}`
    )
    return response.data.data
  },

  async deleteByProductId(productId) {
    const response = await inventoryApi.delete(`/api/stocks/product/${productId}`)
    return response.data.data
  },
}

