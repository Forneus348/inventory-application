import { orderApi } from '../utils/axios'
import { API_CONFIG } from '../config/api'
import axios from 'axios'

export const userService = {
  // Note: This is a placeholder. In a real app, you would need:
  // 1. Backend endpoint to get current user info, OR
  // 2. Include userId in JWT token, OR  
  // 3. Extract userId from authenticated user in backend
  async getCurrentUser() {
    // For now, we'll extract username from token
    // In production, call an endpoint like: GET /api/users/me
    try {
      const token = localStorage.getItem('accessToken')
      if (token) {
        const payload = JSON.parse(atob(token.split('.')[1]))
        return {
          username: payload.sub,
          // userId would need to come from backend endpoint
        }
      }
    } catch (error) {
      console.error('Error extracting user from token:', error)
    }
    return null
  },
}

