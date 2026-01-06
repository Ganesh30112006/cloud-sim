import axios from 'axios';
import type { LoginRequest, RegisterRequest, AuthResponse } from '../types/api.types';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
  timeout: 10000,
});

// Add auth token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('authToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle auth errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error('API Error:', error);
    if (error.response?.status === 401) {
      localStorage.removeItem('authToken');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    // Provide better error messages
    if (error.code === 'ERR_NETWORK') {
      throw new Error('Cannot connect to server. Please ensure the backend is running on port 8081.');
    }
    if (error.response?.data?.message) {
      throw new Error(error.response.data.message);
    }
    return Promise.reject(error);
  }
);

export const authService = {
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/login', credentials);
    const authData = response.data;
    
    // Transform backend roles array to frontend format
    // Backend returns: ADMIN, TESTER, VIEWER (uppercase)
    // Frontend expects: Admin, Tester, Viewer (title case)
    const primaryRole = authData.roles && authData.roles.length > 0 
      ? authData.roles[0].charAt(0).toUpperCase() + authData.roles[0].slice(1).toLowerCase()
      : 'Viewer';
    
    // Store token and user data
    localStorage.setItem('authToken', authData.token);
    localStorage.setItem('user', JSON.stringify({
      id: authData.id || authData.username,
      username: authData.username,
      email: authData.email,
      role: primaryRole as 'Admin' | 'Tester' | 'Viewer',
      roles: authData.roles
    }));
    
    return authData;
  },

  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/register', data);
    const authData = response.data;
    
    // Transform backend roles array to frontend format
    // Backend returns: ADMIN, TESTER, VIEWER (uppercase)
    // Frontend expects: Admin, Tester, Viewer (title case)
    const primaryRole = authData.roles && authData.roles.length > 0 
      ? authData.roles[0].charAt(0).toUpperCase() + authData.roles[0].slice(1).toLowerCase()
      : 'Viewer';
    
    // Store token and user data
    localStorage.setItem('authToken', authData.token);
    localStorage.setItem('user', JSON.stringify({
      id: authData.id || authData.username,
      username: authData.username,
      email: authData.email,
      role: primaryRole as 'Admin' | 'Tester' | 'Viewer',
      roles: authData.roles
    }));
    
    return authData;
  },

  logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
    window.location.href = '/login';
  },

  getCurrentUser() {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  },

  isAuthenticated(): boolean {
    return !!localStorage.getItem('authToken');
  },

  hasRole(role: string): boolean {
    const user = this.getCurrentUser();
    return user?.roles?.includes(role) || false;
  }
};

export default api;
