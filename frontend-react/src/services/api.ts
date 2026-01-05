import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080'; // API Gateway

export const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Add token to requests if available
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// User Service APIs
export const userAPI = {
    register: (data: any) => api.post('/api/users/register', data),
    login: (data: any) => api.post('/api/users/login', data),
    getUser: (id: number) => api.get(`/api/users/${id}`),
    updatePreferences: (id: number, data: any) => api.put(`/api/users/${id}/preferences`, data),
    getPreferences: (id: number) => api.get(`/api/users/${id}/preferences`),
};

// Restaurant Service APIs
export const restaurantAPI = {
    getAll: () => api.get('/api/restaurants'),
    getById: (id: number) => api.get(`/api/restaurants/${id}`),
    getNearby: (lat: number, lng: number, radius: number = 10) =>
        api.get(`/api/restaurants/nearby?latitude=${lat}&longitude=${lng}&radiusKm=${radius}`),
    getMenu: (id: number) => api.get(`/api/restaurants/${id}/menu`),
};

// Order Service APIs
export const orderAPI = {
    // Cart management (backed by Redis in Order Service)
    getCart: (userId: number) => api.get(`/api/orders/cart/${userId}`),
    addToCart: (userId: number, item: any) => api.post(`/api/orders/cart/${userId}`, item),
    clearCart: (userId: number) => api.delete(`/api/orders/cart/${userId}`),

    // Checkout
    placeOrder: (userId: number, data: any) => api.post(`/api/orders/${userId}`, data),
    getById: (id: number) => api.get(`/api/orders/${id}`),
    getUserOrders: (userId: number) => api.get(`/api/orders/user/${userId}`),
};

// Payment Service APIs
export const paymentAPI = {
    process: (data: any) => api.post('/api/payments/process', data),
    getByOrderId: (orderId: number) => api.get(`/api/payments/order/${orderId}`),
    getUserPayments: (userId: number) => api.get(`/api/payments/user/${userId}`),
};

// Delivery Service APIs
export const deliveryAPI = {
    getById: (id: number) => api.get(`/api/deliveries/${id}`),
    getByOrderId: (orderId: number) => api.get(`/api/deliveries/order/${orderId}`),
    updateStatus: (id: number, status: string) => api.patch(`/api/deliveries/${id}/status?status=${status}`),
    updateLocation: (driverId: number, data: any) => api.patch(`/api/deliveries/driver/${driverId}/location`, data),
};

// AI Service APIs (Planned Java ML implementation)
export const aiAPI = {
    getRecommendations: (userId: number) => api.get(`/ai/recommendations/${userId}`),
    getEta: (restaurantLat: number, restaurantLng: number, userLat: number, userLng: number) =>
        api.get(`/ai/eta?restaurantLat=${restaurantLat}&restaurantLng=${restaurantLng}&userLat=${userLat}&userLng=${userLng}`),
    getOffers: (userId: number) => api.get(`/ai/offers/${userId}`),
};

export default api;
