import type { UserRole } from '../types';
import { ROLE_PERMISSIONS } from '../utils/constants';

/**
 * Check if a role has a specific permission
 */
export function hasPermission(role: UserRole, permission: string): boolean {
  const permissions = ROLE_PERMISSIONS[role];
  if (!permissions) {
    console.warn(`No permissions found for role: ${role}`);
    return false;
  }
  return permissions.includes(permission);
}

/**
 * Check if a role has any of the specified permissions
 */
export function hasAnyPermission(role: UserRole, permissions: string[]): boolean {
  return permissions.some(permission => hasPermission(role, permission));
}

/**
 * Check if a role has all of the specified permissions
 */
export function hasAllPermissions(role: UserRole, permissions: string[]): boolean {
  return permissions.every(permission => hasPermission(role, permission));
}

/**
 * Check if role can access a specific route
 */
export function canAccessRoute(role: UserRole, routePermission: string): boolean {
  return hasPermission(role, routePermission);
}

/**
 * Get all permissions for a role
 */
export function getRolePermissions(role: UserRole): string[] {
  return ROLE_PERMISSIONS[role] || [];
}

/**
 * Check if user is admin
 */
export function isAdmin(role: UserRole): boolean {
  return role === 'Admin';
}

/**
 * Check if user is tester or admin
 */
export function isTesterOrAdmin(role: UserRole): boolean {
  return role === 'Admin' || role === 'Tester';
}

/**
 * Check if user is viewer only
 */
export function isViewerOnly(role: UserRole): boolean {
  return role === 'Viewer';
}
