import { orderApi } from '../utils/axios'

export const orderService = {
  async create(orderRequest) {
    const response = await orderApi.post('/orders', orderRequest)
    return response.data
  },

  async getAll() {
    const response = await orderApi.get('/orders')
    return response.data || []
  },

  async getById(id) {
    const response = await orderApi.get(`/orders/${id}`)
    return response.data
  },
}

