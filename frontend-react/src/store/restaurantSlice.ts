import { createSlice, createAsyncThunk, type PayloadAction } from '@reduxjs/toolkit';
import { restaurantAPI } from '../services/api';

interface MenuItem {
    id: number;
    name: string;
    description: string;
    price: number;
    imageUrl: string;
    available: boolean;
}

interface Restaurant {
    id: number;
    name: string;
    description: string;
    address: string;
    rating: number;
    imageUrl: string;
    cuisineType: string;
    menuItems: MenuItem[];
}

interface RestaurantState {
    restaurants: Restaurant[];
    selectedRestaurant: Restaurant | null;
    loading: boolean;
    error: string | null;
}

const initialState: RestaurantState = {
    restaurants: [],
    selectedRestaurant: null,
    loading: false,
    error: null,
};

export const fetchRestaurants = createAsyncThunk(
    'restaurants/fetchAll',
    async () => {
        const response = await restaurantAPI.getAll();
        return response.data;
    }
);

export const fetchRestaurantById = createAsyncThunk(
    'restaurants/fetchById',
    async (id: number) => {
        const response = await restaurantAPI.getById(id);
        return response.data;
    }
);

const restaurantSlice = createSlice({
    name: 'restaurants',
    initialState,
    reducers: {},
    extraReducers: (builder) => {
        builder
            .addCase(fetchRestaurants.pending, (state) => {
                state.loading = true;
                state.error = null;
            })
            .addCase(fetchRestaurants.fulfilled, (state, action: PayloadAction<Restaurant[]>) => {
                state.loading = false;
                state.restaurants = action.payload;
            })
            .addCase(fetchRestaurants.rejected, (state, action) => {
                state.loading = false;
                state.error = action.error.message || 'Failed to fetch restaurants';
            })
            .addCase(fetchRestaurantById.fulfilled, (state, action: PayloadAction<Restaurant>) => {
                state.selectedRestaurant = action.payload;
            });
    },
});

export default restaurantSlice.reducer;
