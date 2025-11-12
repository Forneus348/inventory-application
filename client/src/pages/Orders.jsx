import React, { useState, useEffect } from 'react'
import {
  Container,
  Typography,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Box,
  Chip,
  IconButton,
  FormControl,
  InputLabel,
  Select,
  MenuItem
} from '@mui/material'
import { Add as AddIcon, Check as CheckIcon, Cancel as CancelIcon } from '@mui/icons-material'
import axios from 'axios'

const Orders = () => {
  const [orders, setOrders] = useState([])
  const [open, setOpen] = useState(false)
  const [formData, setFormData] = useState({
    customer: '',
    items: [{ productId: '', quantity: 1 }]
  })

  useEffect(() => {
    fetchOrders()
  }, [])

  const fetchOrders = async () => {
    try {
      const response = await axios.get('/api/orders/orders')
      setOrders(response.data.data || [])
    } catch (error) {
      console.error('Error fetching orders:', error)
    }
  }

  const handleOpen = () => {
    setFormData({
      customer: '',
      items: [{ productId: '', quantity: 1 }]
    })
    setOpen(true)
  }

  const handleClose = () => {
    setOpen(false)
  }

  const handleSubmit = async () => {
    try {
      await axios.post('/api/orders/orders', formData)
      fetchOrders()
      handleClose()
    } catch (error) {
      console.error('Error creating order:', error)
    }
  }

  const handleCompleteOrder = async (id) => {
    try {
      await axios.put(`/api/orders/orders/${id}/complete`)
      fetchOrders()
    } catch (error) {
      console.error('Error completing order:', error)
    }
  }

  const handleCancelOrder = async (id) => {
    try {
      await axios.put(`/api/orders/orders/${id}/cancel`)
      fetchOrders()
    } catch (error) {
      console.error('Error cancelling order:', error)
    }
  }

  const getStatusColor = (status) => {
    switch (status) {
      case 'CREATED': return 'info'
      case 'RESERVED': return 'primary'
      case 'COMPLETED': return 'success'
      case 'CANCELLED': return 'error'
      default: return 'default'
    }
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4" component="h1">
          Orders
        </Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleOpen}
        >
          Create Order
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Order Number</TableCell>
              <TableCell>Customer</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Items</TableCell>
              <TableCell>Created At</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {orders.map((order) => (
              <TableRow key={order.id}>
                <TableCell>{order.orderNumber}</TableCell>
                <TableCell>{order.customer}</TableCell>
                <TableCell>
                  <Chip
                    label={order.status}
                    color={getStatusColor(order.status)}
                    size="small"
                  />
                </TableCell>
                <TableCell>{order.items?.length || 0}</TableCell>
                <TableCell>{new Date(order.createdAt).toLocaleDateString()}</TableCell>
                <TableCell>
                  {order.status === 'RESERVED' && (
                    <IconButton onClick={() => handleCompleteOrder(order.id)}>
                      <CheckIcon />
                    </IconButton>
                  )}
                  {(order.status === 'CREATED' || order.status === 'RESERVED') && (
                    <IconButton onClick={() => handleCancelOrder(order.id)}>
                      <CancelIcon />
                    </IconButton>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
        <DialogTitle>Create Order</DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            label="Customer"
            fullWidth
            variant="outlined"
            value={formData.customer}
            onChange={(e) => setFormData({ ...formData, customer: e.target.value })}
          />
          <Typography variant="h6" sx={{ mt: 2, mb: 1 }}>
            Order Items
          </Typography>
          {formData.items.map((item, index) => (
            <Box key={index} sx={{ display: 'flex', gap: 1, mb: 1 }}>
              <TextField
                label="Product ID"
                type="number"
                value={item.productId}
                onChange={(e) => {
                  const newItems = [...formData.items]
                  newItems[index].productId = e.target.value
                  setFormData({ ...formData, items: newItems })
                }}
              />
              <TextField
                label="Quantity"
                type="number"
                value={item.quantity}
                onChange={(e) => {
                  const newItems = [...formData.items]
                  newItems[index].quantity = parseInt(e.target.value)
                  setFormData({ ...formData, items: newItems })
                }}
              />
            </Box>
          ))}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleClose}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            Create Order
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  )
}

export default Orders