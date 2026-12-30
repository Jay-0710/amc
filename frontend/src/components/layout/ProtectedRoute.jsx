import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { LoadingSpinner } from '../common/LoadingSpinner';

export const ProtectedRoute = ({
  children,
  allowedRoles,
  requiredPermission,
  requiredModule,
}) => {
  const { user, company, isAuthenticated, isLoading, hasModule, hasPermission } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <LoadingSpinner size="lg" message="Checking authentication..." />
      </div>
    );
  }

  if (!isAuthenticated || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    // If super admin went to business app or business went to super admin
    if (user.role === 'SUPER_ADMIN') {
      return <Navigate to="/super-admin" replace />;
    }
    return <Navigate to="/app/dashboard" replace />;
  }

  if (requiredModule && !hasModule(requiredModule)) {
    return <Navigate to="/app/dashboard" replace />;
  }

  if (requiredPermission && !hasPermission(requiredPermission)) {
    return (
      <div className="p-8 text-center">
        <h2 className="text-xl font-bold text-gray-800">Access Denied</h2>
        <p className="text-gray-600 mt-2">You do not have permission to access this resource.</p>
      </div>
    );
  }

  return children;
};
