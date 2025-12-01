import React, { useState, useEffect } from 'react'
import {
  Box,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Alert,
  CircularProgress,
  IconButton,
  MenuItem,
  FormControl,
  InputLabel,
  Select,
} from '@mui/material'
import { Edit, Add, Delete } from '@mui/icons-material'
import { stockService } from '../services/stockService'
import { productService } from '../services/productService'

const Stocks = () => {
  const [stocks, setStocks] = useState([])
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [openDialog, setOpenDialog] = useState(false)
  const [openCreateDialog, setOpenCreateDialog] = useState(false)
  const [editingStock, setEditingStock] = useState(null)
  const [quantity, setQuantity] = useState('')
  const [selectedProductId, setSelectedProductId] = useState('')
  const [initialQuantity, setInitialQuantity] = useState('0')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    loadStocks()
  }, [])

  const loadStocks = async () => {
    try {
      setLoading(true)
      const data = await stockService.getAll()
      setStocks(data)
      // Загружаем продукты после загрузки склада
      await loadProducts(data)
    } catch (err) {
      setError('Ошибка загрузки склада')
    } finally {
      setLoading(false)
    }
  }

  const loadProducts = async (currentStocks = stocks) => {
    try {
      const data = await productService.getAll()
      setProducts(data)
    } catch (err) {
      console.error('Ошибка загрузки продуктов:', err)
    }
  }

  const handleOpenDialog = (stock) => {
    setEditingStock(stock)
    setQuantity(stock.quantity.toString())
    setOpenDialog(true)
  }

  const handleCloseDialog = () => {
    setOpenDialog(false)
    setEditingStock(null)
    setQuantity('')
  }

  const handleOpenCreateDialog = () => {
    setOpenCreateDialog(true)
    setSelectedProductId('')
    setInitialQuantity('0')
  }

  const handleCloseCreateDialog = () => {
    setOpenCreateDialog(false)
    setSelectedProductId('')
    setInitialQuantity('0')
  }

  const handleCreateStock = async () => {
    if (!selectedProductId) {
      setError('Выберите продукт')
      return
    }

    try {
      setError('')
      await stockService.createForProduct(
        parseInt(selectedProductId),
        parseInt(initialQuantity || '0')
      )
      setSuccess('Запись склада успешно создана')
      handleCloseCreateDialog()
      loadStocks()
      loadProducts()
      setTimeout(() => setSuccess(''), 3000)
    } catch (err) {
      setError(
        err.response?.data?.errors?.[0] ||
          'Ошибка создания записи склада. Возможно, запись для этого продукта уже существует.'
      )
    }
  }

  const handleUpdateQuantity = async () => {
    try {
      setError('')
      await stockService.updateQuantity(editingStock.product.id, parseInt(quantity))
      setSuccess('Количество успешно обновлено')
      handleCloseDialog()
      loadStocks()
      setTimeout(() => setSuccess(''), 3000)
    } catch (err) {
      setError('Ошибка обновления количества')
    }
  }

  const handleDelete = async (stock) => {
    if (
      !window.confirm(
        `Вы уверены, что хотите удалить запись склада для продукта "${stock.product?.name}"?`
      )
    ) {
      return
    }

    try {
      setError('')
      await stockService.deleteByProductId(stock.product.id)
      setSuccess('Запись склада успешно удалена')
      loadStocks()
      loadProducts()
      setTimeout(() => setSuccess(''), 3000)
    } catch (err) {
      setError('Ошибка удаления записи склада')
    }
  }

  if (loading && stocks.length === 0) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    )
  }

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h4">Склад</Typography>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={handleOpenCreateDialog}
        >
          Добавить запись склада
        </Button>
      </Box>

      {error && (
        <Alert severity="error" onClose={() => setError('')} sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {success && (
        <Alert severity="success" onClose={() => setSuccess('')} sx={{ mb: 2 }}>
          {success}
        </Alert>
      )}

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>ID</TableCell>
              <TableCell>Продукт</TableCell>
              <TableCell>SKU</TableCell>
              <TableCell>Категория</TableCell>
              <TableCell>Количество</TableCell>
              <TableCell>Зарезервировано</TableCell>
              <TableCell>Доступно</TableCell>
              <TableCell>Действия</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {stocks.length === 0 ? (
              <TableRow>
                <TableCell colSpan={8} align="center">
                  Записи склада не найдены
                </TableCell>
              </TableRow>
            ) : (
              stocks.map((stock) => {
                const available = stock.quantity - (stock.reservedQuantity || 0)
                return (
                  <TableRow key={stock.id}>
                    <TableCell>{stock.id}</TableCell>
                    <TableCell>{stock.product?.name || '-'}</TableCell>
                    <TableCell>{stock.product?.sku || '-'}</TableCell>
                    <TableCell>{stock.product?.category || '-'}</TableCell>
                    <TableCell>{stock.quantity}</TableCell>
                    <TableCell>{stock.reservedQuantity || 0}</TableCell>
                    <TableCell
                      sx={{
                        color: available < 10 ? 'error.main' : 'text.primary',
                        fontWeight: available < 10 ? 'bold' : 'normal',
                      }}
                    >
                      {available}
                    </TableCell>
                    <TableCell>
                      <IconButton
                        size="small"
                        onClick={() => handleOpenDialog(stock)}
                        color="primary"
                        title="Редактировать количество"
                      >
                        <Edit />
                      </IconButton>
                      <IconButton
                        size="small"
                        onClick={() => handleDelete(stock)}
                        color="error"
                        title="Удалить"
                      >
                        <Delete />
                      </IconButton>
                    </TableCell>
                  </TableRow>
                )
              })
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>Обновить количество</DialogTitle>
        <DialogContent>
          <Box sx={{ pt: 2 }}>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              Продукт: {editingStock?.product?.name}
            </Typography>
            <TextField
              fullWidth
              label="Количество"
              type="number"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              margin="normal"
              required
              inputProps={{ min: 0 }}
            />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Отмена</Button>
          <Button onClick={handleUpdateQuantity} variant="contained">
            Обновить
          </Button>
        </DialogActions>
      </Dialog>

      <Dialog
        open={openCreateDialog}
        onClose={handleCloseCreateDialog}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle>Добавить запись склада</DialogTitle>
        <DialogContent>
          <Box sx={{ pt: 2 }}>
            <FormControl fullWidth margin="normal" required>
              <InputLabel>Продукт</InputLabel>
              <Select
                value={selectedProductId}
                onChange={(e) => setSelectedProductId(e.target.value)}
                label="Продукт"
              >
                {products
                  .filter(
                    (product) =>
                      !stocks.some((stock) => stock.product?.id === product.id)
                  )
                  .map((product) => (
                    <MenuItem key={product.id} value={product.id}>
                      {product.name} (SKU: {product.sku})
                    </MenuItem>
                  ))}
              </Select>
            </FormControl>
            {products.filter(
              (product) =>
                !stocks.some((stock) => stock.product?.id === product.id)
            ).length === 0 && (
              <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
                Все продукты уже имеют записи на складе
              </Typography>
            )}
            <TextField
              fullWidth
              label="Начальное количество"
              type="number"
              value={initialQuantity}
              onChange={(e) => setInitialQuantity(e.target.value)}
              margin="normal"
              required
              inputProps={{ min: 0 }}
            />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseCreateDialog}>Отмена</Button>
          <Button
            onClick={handleCreateStock}
            variant="contained"
            disabled={!selectedProductId}
          >
            Создать
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}

export default Stocks

