import { inventoryApi } from '../utils/axios'

export const categoryService = {
  async getAll() {
    const response = await inventoryApi.get('/api/categories')
    return response.data.data || []
  },

  async getByName(name) {
    const response = await inventoryApi.get(`/api/categories/${name}`)
    return response.data.data
  },
}

