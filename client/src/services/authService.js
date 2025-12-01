import axios from 'axios'
import { API_CONFIG } from '../config/api'

export const authService = {
  async login(username, password) {
    const response = await axios.post(`${API_CONFIG.ORDER_SERVICE}/login`, {
      username,
      password,
    })
    return response.data
  },

  async register(username, email, password) {
    const response = await axios.post(`${API_CONFIG.ORDER_SERVICE}/registration`, {
      username,
      email,
      password,
    })
    return response.data
  },

  async refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken')
    const response = await axios.post(
      `${API_CONFIG.ORDER_SERVICE}/refresh_token`,
      {},
      {
        headers: {
          Authorization: `Bearer ${refreshToken}`,
        },
      }
    )
    return response.data
  },
}

