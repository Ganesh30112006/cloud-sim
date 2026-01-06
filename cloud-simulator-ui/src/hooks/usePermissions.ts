import { useAuthStore } from '../store/authStore';
import { hasPermission, hasAnyPermission, hasAllPermissions } from '../auth/permissions';
import type { UserRole } from '../types';

/**
 * Hook to check if current user has a specific permission
 */
export function usePermission(permission: string): boolean {
  const user = useAuthStore(state => state.user);
  if (!user) return false;
  return hasPermission(user.role, permission);
}

/**
 * Hook to check if current user has any of the specified permissions
 */
export function useAnyPermission(permissions: string[]): boolean {
  const user = useAuthStore(state => state.user);
  if (!user) return false;
  return hasAnyPermission(user.role, permissions);
}

/**
 * Hook to check if current user has all specified permissions
 */
export function useAllPermissions(permissions: string[]): boolean {
  const user = useAuthStore(state => state.user);
  if (!user) return false;
  return hasAllPermissions(user.role, permissions);
}

/**
 * Hook to get current user's role
 */
export function useUserRole(): UserRole | null {
  const user = useAuthStore(state => state.user);
  return user?.role || null;
}

/**
 * Hook to check if current user is admin
 */
export function useIsAdmin(): boolean {
  const user = useAuthStore(state => state.user);
  return user?.role === 'Admin';
}

/**
 * Hook to check if current user is tester or admin
 */
export function useIsTesterOrAdmin(): boolean {
  const user = useAuthStore(state => state.user);
  return user?.role === 'Admin' || user?.role === 'Tester';
}

/**
 * Hook to check if current user is viewer only
 */
export function useIsViewerOnly(): boolean {
  const user = useAuthStore(state => state.user);
  return user?.role === 'Viewer';
}
