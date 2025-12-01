import { inventoryApi } from '../utils/axios'

export const productService = {
  async getAll() {
    const response = await inventoryApi.get('/api/products')
    return response.data.data || []
  },

  async getById(id) {
    const response = await inventoryApi.get(`/api/products/${id}`)
    return response.data.data
  },

  async searchByName(name) {
    const response = await inventoryApi.get(`/api/products/search/${encodeURIComponent(name)}`)
    return response.data.data || []
  },

  async getByCategory(category) {
    const response = await inventoryApi.get(`/api/products/category/${category}`)
    return response.data.data || []
  },

  async getBySku(sku) {
    const response = await inventoryApi.get(`/api/products/sku/${sku}`)
    return response.data.data
  },

  async create(product) {
    const response = await inventoryApi.post('/api/products', product)
    return response.data.data
  },

  async update(id, product) {
    const response = await inventoryApi.put(`/api/products/${id}`, product)
    return response.data.data
  },

  async delete(id) {
    const response = await inventoryApi.delete(`/api/products/${id}`)
    return response.data.data
  },

  async validateProductIds(productIds) {
    const response = await inventoryApi.post('/api/products/validate', productIds)
    return response.data.data
  },
}

