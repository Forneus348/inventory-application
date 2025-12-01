import React from 'react'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  Box,
  Container,
} from '@mui/material'
import { useAuth } from '../contexts/AuthContext'

const Layout = () => {
  const { user, logout, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  if (!isAuthenticated) {
    return <Outlet />
  }

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Система управления складом
          </Typography>
          <Button
            color="inherit"
            onClick={() => navigate('/')}
            sx={{ mr: 2 }}
            variant={location.pathname === '/' ? 'outlined' : 'text'}
          >
            Продукты
          </Button>
          <Button
            color="inherit"
            onClick={() => navigate('/stocks')}
            sx={{ mr: 2 }}
            variant={location.pathname === '/stocks' ? 'outlined' : 'text'}
          >
            Склад
          </Button>
          <Button
            color="inherit"
            onClick={() => navigate('/orders')}
            sx={{ mr: 2 }}
            variant={location.pathname === '/orders' ? 'outlined' : 'text'}
          >
            Заказы
          </Button>
          <Typography variant="body2" sx={{ mr: 2 }}>
            {user?.username}
          </Typography>
          <Button color="inherit" onClick={handleLogout}>
            Выход
          </Button>
        </Toolbar>
      </AppBar>
      <Container maxWidth="xl" sx={{ mt: 4, mb: 4, flex: 1 }}>
        <Outlet />
      </Container>
    </Box>
  )
}

export default Layout

