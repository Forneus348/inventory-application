import React, { useState, useEffect } from 'react'
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  CardActions,
  Button,
  Box
} from '@mui/material'
import {
  Inventory as InventoryIcon,
  ShoppingCart as OrdersIcon,
  TrendingUp as StockIcon,
  History as HistoryIcon
} from '@mui/icons-material'
import { useNavigate } from 'react-router-dom'
import axios from 'axios'

const Dashboard = () => {
  const navigate = useNavigate()
  const [stats, setStats] = useState({
    totalProducts: 0,
    totalOrders: 0,
    lowStockItems: 0,
    totalStockValue: 0
  })

  useEffect(() => {
    fetchStats()
  }, [])

  const fetchStats = async () => {
    try {
      // Fetch products count
      const productsResponse = await axios.get('/api/inventory/products')
      const totalProducts = productsResponse.data.data?.length || 0

      // Fetch orders count
      const ordersResponse = await axios.get('/api/orders/orders')
      const totalOrders = ordersResponse.data.data?.length || 0

      // Fetch low stock items
      const lowStockResponse = await axios.get('/api/inventory/stock/low-stock')
      const lowStockItems = lowStockResponse.data.data?.length || 0

      setStats({
        totalProducts,
        totalOrders,
        lowStockItems,
        totalStockValue: 0 // This would need to be calculated
      })
    } catch (error) {
      console.error('Error fetching stats:', error)
    }
  }

  const statCards = [
    {
      title: 'Total Products',
      value: stats.totalProducts,
      icon: <InventoryIcon sx={{ fontSize: 40 }} />,
      color: '#1976d2',
      path: '/products'
    },
    {
      title: 'Total Orders',
      value: stats.totalOrders,
      icon: <OrdersIcon sx={{ fontSize: 40 }} />,
      color: '#dc004e',
      path: '/orders'
    },
    {
      title: 'Low Stock Items',
      value: stats.lowStockItems,
      icon: <StockIcon sx={{ fontSize: 40 }} />,
      color: '#ed6c02',
      path: '/stock'
    },
    {
      title: 'Stock Movements',
      value: 'Recent',
      icon: <HistoryIcon sx={{ fontSize: 40 }} />,
      color: '#2e7d32',
      path: '/stock-movements'
    }
  ]

  return (
    <Container maxWidth="lg">
      <Typography variant="h4" component="h1" gutterBottom>
        Dashboard
      </Typography>
      <Typography variant="subtitle1" color="text.secondary" gutterBottom>
        Welcome to the Inventory Management System
      </Typography>

      <Grid container spacing={3} sx={{ mt: 2 }}>
        {statCards.map((card, index) => (
          <Grid item xs={12} sm={6} md={3} key={index}>
            <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
              <CardContent sx={{ flexGrow: 1 }}>
                <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                  <Box sx={{ color: card.color, mr: 2 }}>
                    {card.icon}
                  </Box>
                  <Typography variant="h6" component="h2">
                    {card.title}
                  </Typography>
                </Box>
                <Typography variant="h4" component="div" sx={{ color: card.color }}>
                  {card.value}
                </Typography>
              </CardContent>
              <CardActions>
                <Button
                  size="small"
                  onClick={() => navigate(card.path)}
                  sx={{ color: card.color }}
                >
                  View Details
                </Button>
              </CardActions>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Container>
  )
}

export default Dashboard