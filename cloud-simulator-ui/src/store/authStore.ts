import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthState, User, LoginCredentials, UserRole } from '../types';
import { STORAGE_KEYS } from '../utils/constants';
import { authService } from '../services/api';

interface AuthStore extends AuthState {
  login: (credentials: LoginCredentials) => Promise<void>;
  logout: () => void;
  setUser: (user: User | null) => void;
  setToken: (token: string | null) => void;
  checkAuth: () => boolean;
}

/**
 * Authentication store with persistence
 * Manages user authentication state and JWT tokens
 */
export const useAuthStore = create<AuthStore>()(
  persist(
    (set, get) => ({
      user: null,
      token: null,
      isAuthenticated: false,

      /**
       * Login user with credentials
       */
      login: async (credentials: LoginCredentials) => {
        try {
          const response = await authService.login(credentials);
          
          // Extract primary role and convert from uppercase to title case
          // Backend: ADMIN, TESTER, VIEWER -> Frontend: Admin, Tester, Viewer
          const primaryRole = response.roles && response.roles.length > 0
            ? (response.roles[0].charAt(0).toUpperCase() + response.roles[0].slice(1).toLowerCase()) as UserRole
            : 'Viewer' as UserRole;
          
          set({
            user: {
              id: response.id?.toString() || response.username,
              username: response.username,
              email: response.email,
              role: primaryRole,
              roles: response.roles,
              fullName: response.username,
              createdAt: new Date().toISOString()
            },
            token: response.token,
            isAuthenticated: true,
          });
        } catch (error) {
          set({ user: null, token: null, isAuthenticated: false });
          throw error;
        }
      },

      /**
       * Logout user and clear state
       */
      logout: () => {
        authService.logout();
        set({
          user: null,
          token: null,
          isAuthenticated: false,
        });
      },

      /**
       * Set current user
       */
      setUser: (user: User | null) => {
        set({ user, isAuthenticated: !!user });
      },

      /**
       * Set authentication token
       */
      setToken: (token: string | null) => {
        set({ token });
      },

      /**
       * Check if user is authenticated
       */
      checkAuth: () => {
        const { token, user } = get();
        return !!(token && user);
      },
    }),
    {
      name: STORAGE_KEYS.AUTH_TOKEN,
      partialize: (state) => ({
        user: state.user,
        token: state.token,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);
