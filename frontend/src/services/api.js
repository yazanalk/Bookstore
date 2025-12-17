import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth APIs
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  signup: (userData) => api.post('/auth/signup', userData),
  requestPasswordReset: (email) => api.post('/auth/password-reset/request', { email }),
  resetPassword: (token, newPassword) => api.post('/auth/password-reset/confirm', { token, newPassword }),
};

// User APIs
export const userAPI = {
  getProfile: () => api.get('/users/profile'),
  updateProfile: (profileData) => api.put('/users/profile', profileData),
};

// Book APIs
export const bookAPI = {
  getAllBooks: () => api.get('/books'),
  getAvailableBooks: () => api.get('/books/available'),
  getBookById: (id) => api.get(`/books/${id}/view`),
  searchBooks: (keyword) => api.get('/books/search', { params: { keyword } }),
  getBooksByCategory: (category) => api.get(`/books/category/${category}`),
  getCategories: () => api.get('/books/categories'),
};

// Admin Book APIs
export const adminBookAPI = {
  createBook: (bookData) => api.post('/admin/books', bookData),
  updateBook: (id, bookData) => api.put(`/admin/books/${id}`, bookData),
  deleteBook: (id) => api.delete(`/admin/books/${id}`),
};

// Cart APIs
export const cartAPI = {
  getCart: () => api.get('/cart'),
  addToCart: (bookId, quantity) => api.post('/cart/add', null, { params: { bookId, quantity } }),
  updateCartItem: (cartItemId, quantity) => api.put(`/cart/items/${cartItemId}`, null, { params: { quantity } }),
  removeFromCart: (cartItemId) => api.delete(`/cart/items/${cartItemId}`),
  clearCart: () => api.delete('/cart/clear'),
};

// Order APIs
export const orderAPI = {
  checkout: (checkoutData) => api.post('/orders/checkout', checkoutData),
  getUserOrders: () => api.get('/orders'),
  getOrderById: (orderId) => api.get(`/orders/${orderId}`),
  getAllOrders: () => api.get('/orders/all'),
  updateOrderStatus: (orderId, status) => api.put(`/orders/${orderId}/status`, null, { params: { status } }),
};

export default api;
