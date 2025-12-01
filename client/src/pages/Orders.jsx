import React, { useState, useEffect } from 'react'
import {
    Box,
    Button,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Typography,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    Alert,
    CircularProgress,
    MenuItem,
    Select,
    FormControl,
    InputLabel,
} from '@mui/material'
import { Add } from '@mui/icons-material'
import { orderService } from '../services/orderService'
import { stockService } from '../services/stockService'
import { useAuth } from '../contexts/AuthContext'

// Note: This is a temporary solution. 
// In production, you should either:
// 1. Add userId to JWT token in backend
// 2. Create an endpoint to get current user info (e.g., GET /api/users/me)
// 3. Extract userId from authenticated user in backend when creating order
const getUserIdFromToken = () => {
    // For now, using a default userId
    // In a real application, this should come from the backend
    // either via JWT token claims or a user info endpoint
    return 1 // TODO: Replace with actual userId from backend
}

const Orders = () => {
    const { user } = useAuth()
    const [orders, setOrders] = useState([])
    const [stocks, setStocks] = useState([])
    const [loading, setLoading] = useState(true)
    const [openDialog, setOpenDialog] = useState(false)
    const [error, setError] = useState('')
    const [orderItems, setOrderItems] = useState([{ stockId: '', quantity: '' }])

    useEffect(() => {
        loadOrders()
        loadStocks()
    }, [])

    const loadOrders = async () => {
        try {
            setLoading(true)
            const data = await orderService.getAll()
            setOrders(data)
        } catch (err) {
            setError('Ошибка загрузки заказов')
        } finally {
            setLoading(false)
        }
    }

    const loadStocks = async () => {
        try {
            const data = await stockService.getAll()
            setStocks(data)
        } catch (err) {
            console.error('Ошибка загрузки склада:', err)
        }
    }

    const handleOpenDialog = () => {
        setOrderItems([{ stockId: '', quantity: '' }])
        setOpenDialog(true)
    }

    const handleCloseDialog = () => {
        setOpenDialog(false)
        setOrderItems([{ stockId: '', quantity: '' }])
    }

    const handleAddItem = () => {
        setOrderItems([...orderItems, { stockId: '', quantity: '' }])
    }

    const handleRemoveItem = (index) => {
        setOrderItems(orderItems.filter((_, i) => i !== index))
    }

    const handleItemChange = (index, field, value) => {
        const newItems = [...orderItems]
        newItems[index][field] = value
        setOrderItems(newItems)
    }

    const handleCreateOrder = async () => {
        try {
            const items = orderItems
                .filter((item) => item.stockId && item.quantity)
                .map((item) => ({
                    stockId: parseInt(item.stockId),
                    quantity: parseInt(item.quantity),
                }))

            if (items.length === 0) {
                setError('Добавьте хотя бы один товар в заказ')
                return
            }

            // Extract userId from token
            const userId = getUserIdFromToken()

            await orderService.create({
                userId,
                items,
            })

            handleCloseDialog()
            loadOrders()
        } catch (err) {
            setError(err.response?.data?.message || 'Ошибка создания заказа')
        }
    }

    const getProductName = (productId) => {
        const stock = stocks.find((s) => s.product?.id === productId)
        return stock?.product?.name || 'Неизвестно'
    }

    if (loading && orders.length === 0) {
        return (
            <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
                <CircularProgress />
            </Box>
        )
    }

    return (
        <Box>
            <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
                <Typography variant="h4">Заказы</Typography>
                <Button
                    variant="contained"
                    startIcon={<Add />}
                    onClick={handleOpenDialog}
                >
                    Создать заказ
                </Button>
            </Box>

            {error && (
                <Alert severity="error" onClose={() => setError('')} sx={{ mb: 2 }}>
                    {error}
                </Alert>
            )}

            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>ID</TableCell>
                            <TableCell>Пользователь ID</TableCell>
                            <TableCell>Статус</TableCell>
                            <TableCell>Общая сумма</TableCell>
                            <TableCell>Дата создания</TableCell>
                            <TableCell>Товары</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {orders.length === 0 ? (
                            <TableRow>
                                <TableCell colSpan={6} align="center">
                                    Заказы не найдены
                                </TableCell>
                            </TableRow>
                        ) : (
                            orders.map((order) => (
                                <TableRow key={order.id}>
                                    <TableCell>{order.id}</TableCell>
                                    <TableCell>{order.userId}</TableCell>
                                    <TableCell>{order.status || 'PENDING'}</TableCell>
                                    <TableCell>
                                        {order.totalPrice
                                            ? `₽${order.totalPrice.toFixed(2)}`
                                            : 'Не рассчитано'}
                                    </TableCell>
                                    <TableCell>
                                        {order.createdAt
                                            ? new Date(order.createdAt).toLocaleString('ru-RU')
                                            : '-'}
                                    </TableCell>
                                    <TableCell>
                                        {order.items?.length > 0
                                            ? `${order.items.length} товар(ов)`
                                            : 'Нет товаров'}
                                    </TableCell>
                                </TableRow>
                            ))
                        )}
                    </TableBody>
                </Table>
            </TableContainer>

            <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="md" fullWidth>
                <DialogTitle>Создать заказ</DialogTitle>
                <DialogContent>
                    <Box sx={{ pt: 2 }}>
                        {orderItems.map((item, index) => (
                            <Box key={index} display="flex" gap={2} mb={2} alignItems="center">
                                <FormControl fullWidth>
                                    <InputLabel>Товар</InputLabel>
                                    <Select
                                        value={item.stockId}
                                        onChange={(e) =>
                                            handleItemChange(index, 'stockId', e.target.value)
                                        }
                                        label="Товар"
                                    >
                                        {stocks.map((stock) => (
                                            <MenuItem key={stock.id} value={stock.id}>
                                                {stock.product?.name} (SKU: {stock.product?.sku}) - Доступно:{' '}
                                                {stock.quantity - (stock.reservedQuantity || 0)}
                                            </MenuItem>
                                        ))}
                                    </Select>
                                </FormControl>
                                <TextField
                                    label="Количество"
                                    type="number"
                                    value={item.quantity}
                                    onChange={(e) =>
                                        handleItemChange(index, 'quantity', e.target.value)
                                    }
                                    inputProps={{ min: 1 }}
                                    sx={{ width: 150 }}
                                />
                                {orderItems.length > 1 && (
                                    <Button
                                        variant="outlined"
                                        color="error"
                                        onClick={() => handleRemoveItem(index)}
                                    >
                                        Удалить
                                    </Button>
                                )}
                            </Box>
                        ))}
                        <Button
                            variant="outlined"
                            onClick={handleAddItem}
                            startIcon={<Add />}
                            sx={{ mt: 2 }}
                        >
                            Добавить товар
                        </Button>
                    </Box>
                </DialogContent>
                <DialogActions>
                    <Button onClick={handleCloseDialog}>Отмена</Button>
                    <Button onClick={handleCreateOrder} variant="contained">
                        Создать заказ
                    </Button>
                </DialogActions>
            </Dialog>
        </Box>
    )
}

export default Orders

