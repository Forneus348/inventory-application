import React, { useState, useEffect } from 'react'
import {
  Container,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  Box
} from '@mui/material'
import axios from 'axios'

const Stock = () => {
  const [stock, setStock] = useState([])

  useEffect(() => {
    fetchStock()
  }, [])

  const fetchStock = async () => {
    try {
      const response = await axios.get('/api/inventory/stock')
      setStock(response.data.data || [])
    } catch (error) {
      console.error('Error fetching stock:', error)
    }
  }

  const getStockStatus = (product) => {
    if (product.available <= product.product.minStockLevel) {
      return { label: 'Low Stock', color: 'error' }
    } else if (product.available <= product.product.minStockLevel * 2) {
      return { label: 'Medium Stock', color: 'warning' }
    } else {
      return { label: 'Good Stock', color: 'success' }
    }
  }

  return (
    <Container maxWidth="lg">
      <Typography variant="h4" component="h1" gutterBottom>
        Stock Management
      </Typography>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Product</TableCell>
              <TableCell>Category</TableCell>
              <TableCell>Total Quantity</TableCell>
              <TableCell>Reserved</TableCell>
              <TableCell>Available</TableCell>
              <TableCell>Location</TableCell>
              <TableCell>Status</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {stock.map((item) => {
              const status = getStockStatus(item)
              return (
                <TableRow key={item.id}>
                  <TableCell>{item.product.name}</TableCell>
                  <TableCell>{item.product.category}</TableCell>
                  <TableCell>{item.quantity}</TableCell>
                  <TableCell>{item.reserved}</TableCell>
                  <TableCell>{item.available}</TableCell>
                  <TableCell>{item.location}</TableCell>
                  <TableCell>
                    <Chip
                      label={status.label}
                      color={status.color}
                      size="small"
                    />
                  </TableCell>
                </TableRow>
              )
            })}
          </TableBody>
        </Table>
      </TableContainer>
    </Container>
  )
}

export default Stock