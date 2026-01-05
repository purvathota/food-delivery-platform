import { createSlice, createAsyncThunk, type PayloadAction } from '@reduxjs/toolkit';
import { orderAPI } from '../services/api';

interface OrderItem {
    menuItemId: number;
    menuItemName: string;
    quantity: number;
    price: number;
    subtotal: number;
}

interface Order {
    id: number;
    status: string;
    totalAmount: number;
    items: OrderItem[];
    deliveryAddress: string;
    createdAt: string;
}

interface OrderState {
    orders: Order[];
    loading: boolean;
    error: string | null;
}

const initialState: OrderState = {
    orders: [],
    loading: false,
    error: null,
};

export const fetchUserOrders = createAsyncThunk(
    'orders/fetchUserOrders',
    async (userId: number) => {
        const response = await orderAPI.getUserOrders(userId);
        return response.data;
    }
);

export const placeOrder = createAsyncThunk(
    'orders/placeOrder',
    async ({ userId, data }: { userId: number; data: any }) => {
        const response = await orderAPI.placeOrder(userId, data);
        return response.data;
    }
);

const orderSlice = createSlice({
    name: 'orders',
    initialState,
    reducers: {},
    extraReducers: (builder) => {
        builder
            .addCase(fetchUserOrders.pending, (state) => {
                state.loading = true;
            })
            .addCase(fetchUserOrders.fulfilled, (state, action: PayloadAction<Order[]>) => {
                state.loading = false;
                state.orders = action.payload;
            })
            .addCase(fetchUserOrders.rejected, (state, action) => {
                state.loading = false;
                state.error = action.error.message || 'Failed to fetch orders';
            })
            .addCase(placeOrder.fulfilled, (state, action: PayloadAction<Order>) => {
                state.orders.unshift(action.payload);
            });
    },
});

export default orderSlice.reducer;
