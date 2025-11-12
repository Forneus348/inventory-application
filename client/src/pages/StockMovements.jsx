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

const StockMovements = () => {
  const [movements, setMovements] = useState([])

  useEffect(() => {
    fetchMovements()
  }, [])

  const fetchMovements = async () => {
    try {
      const response = await axios.get('/api/inventory/stock-movements')
      setMovements(response.data.data || [])
    } catch (error) {
      console.error('Error fetching movements:', error)
    }
  }

  const getMovementColor = (type) => {
    switch (type) {
      case 'IN': return 'success'
      case 'OUT': return 'error'
      case 'RESERVED': return 'warning'
      case 'RELEASED': return 'info'
      default: return 'default'
    }
  }

  return (
    <Container maxWidth="lg">
      <Typography variant="h4" component="h1" gutterBottom>
        Stock Movements
      </Typography>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Product</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Quantity</TableCell>
              <TableCell>Order ID</TableCell>
              <TableCell>Reason</TableCell>
              <TableCell>Date</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {movements.map((movement) => (
              <TableRow key={movement.id}>
                <TableCell>{movement.product.name}</TableCell>
                <TableCell>
                  <Chip
                    label={movement.type}
                    color={getMovementColor(movement.type)}
                    size="small"
                  />
                </TableCell>
                <TableCell>{movement.quantity}</TableCell>
                <TableCell>{movement.orderId || '-'}</TableCell>
                <TableCell>{movement.reason}</TableCell>
                <TableCell>{new Date(movement.createdAt).toLocaleString()}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </Container>
  )
}

export default StockMovements