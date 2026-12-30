import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { authApi } from '../api/apiClient';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [company, setCompany] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  const fetchCurrentUser = useCallback(async () => {
    try {
      const data = await authApi.getMe();
      if (data && data.user) {
        setUser(data.user);
        setCompany(data.company || null);
      } else {
        setUser(null);
        setCompany(null);
      }
    } catch (err) {
      setUser(null);
      setCompany(null);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchCurrentUser();
  }, [fetchCurrentUser]);

  const login = async (username, password) => {
    setIsLoading(true);
    try {
      const data = await authApi.login(username, password);
      setUser(data.user);
      setCompany(data.company || null);
      return data;
    } finally {
      setIsLoading(false);
    }
  };

  const register = async (registerData) => {
    setIsLoading(true);
    try {
      const data = await authApi.register(registerData);
      setUser(data.user);
      setCompany(data.company || null);
      return data;
    } finally {
      setIsLoading(false);
    }
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch (err) {
      // Continue cleanup on frontend
    } finally {
      setUser(null);
      setCompany(null);
    }
  };

  const isSuperAdmin = () => user?.role === 'SUPER_ADMIN';
  const isAdmin = () => user?.role === 'ADMIN' || user?.role === 'OWNER';
  const isEmployee = () => user?.role === 'EMPLOYEE' || user?.role === 'STAFF';

  const hasModule = (moduleName) => {
    if (isSuperAdmin()) return true;
    if (!company?.enabledModules) return false;
    return company.enabledModules.includes(moduleName);
  };

  const hasPermission = (permission) => {
    if (isSuperAdmin() || isAdmin()) return true;
    if (!user?.permissions) return false;
    return user.permissions.includes(permission);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        company,
        isAuthenticated: !!user,
        isLoading,
        login,
        register,
        logout,
        refreshMe: fetchCurrentUser,
        isSuperAdmin,
        isAdmin,
        isEmployee,
        hasModule,
        hasPermission,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
