import React from 'react';
import { usePermission } from '../hooks/usePermissions';

interface ProtectedProps {
  children: React.ReactNode;
  permission: string;
  fallback?: React.ReactNode;
}

/**
 * Protected component that only renders children if user has permission
 * Use this to conditionally show UI elements based on RBAC
 */
export const Protected: React.FC<ProtectedProps> = ({ 
  children, 
  permission, 
  fallback = null 
}) => {
  const hasAccess = usePermission(permission);
  
  return hasAccess ? <>{children}</> : <>{fallback}</>;
};

interface ProtectedAnyProps {
  children: React.ReactNode;
  permissions: string[];
  fallback?: React.ReactNode;
}

/**
 * Protected component that renders children if user has ANY of the permissions
 */
export const ProtectedAny: React.FC<ProtectedAnyProps> = ({ 
  children, 
  permissions, 
  fallback = null 
}) => {
  const hasAccess = permissions.some(permission => {
    // eslint-disable-next-line react-hooks/rules-of-hooks
    return usePermission(permission);
  });
  
  return hasAccess ? <>{children}</> : <>{fallback}</>;
};
