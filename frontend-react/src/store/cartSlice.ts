import { createSlice, createAsyncThunk, type PayloadAction } from '@reduxjs/toolkit';
import { orderAPI } from '../services/api';

interface CartItem {
    menuItemId: number;
    menuItemName: string;
    quantity: number;
    price: number;
    subtotal: number;
}

interface Cart {
    restaurantId: number;
    items: CartItem[];
    totalAmount: number;
}

interface CartState {
    cart: Cart | null;
    loading: boolean;
    error: string | null;
}

const initialState: CartState = {
    cart: null,
    loading: false,
    error: null,
};

export const fetchCart = createAsyncThunk(
    'cart/fetch',
    async (userId: number) => {
        const response = await orderAPI.getCart(userId);
        return response.data;
    }
);

export const addToCart = createAsyncThunk(
    'cart/add',
    async ({ userId, item }: { userId: number; item: any }) => {
        const response = await orderAPI.addToCart(userId, item);
        return response.data;
    }
);

export const clearCart = createAsyncThunk(
    'cart/clear',
    async (userId: number) => {
        await orderAPI.clearCart(userId);
        return null;
    }
);

const cartSlice = createSlice({
    name: 'cart',
    initialState,
    reducers: {
        resetCart: (state) => {
            state.cart = null;
        }
    },
    extraReducers: (builder) => {
        builder
            .addCase(fetchCart.fulfilled, (state, action: PayloadAction<Cart>) => {
                state.cart = action.payload;
            })
            .addCase(addToCart.fulfilled, (state, action: PayloadAction<Cart>) => {
                state.cart = action.payload;
            })
            .addCase(clearCart.fulfilled, (state) => {
                state.cart = null;
            });
    },
});

export const { resetCart } = cartSlice.actions;
export default cartSlice.reducer;
