import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/layout/ProtectedRoute';
import { SuperAdminLayout } from './components/layout/SuperAdminLayout';
import { BusinessLayout } from './components/layout/BusinessLayout';

// Pages
import { Login } from './pages/auth/Login';
import { Register } from './pages/auth/Register';
import { SuperAdminDashboard } from './pages/superadmin/SuperAdminDashboard';
import { TenantsList } from './pages/superadmin/TenantsList';
import { SubscriptionPlans } from './pages/superadmin/SubscriptionPlans';

import { BusinessDashboard } from './pages/dashboard/BusinessDashboard';
import { CustomerList } from './pages/customers/CustomerList';
import { EmployeeList } from './pages/employees/EmployeeList';
import { BillingLedger } from './pages/billing/BillingLedger';
import { CompanySettings } from './pages/settings/CompanySettings';

// Service & AMC
import { EquipmentList } from './pages/service/EquipmentList';
import { ServiceRequestList } from './pages/service/ServiceRequestList';
import { AmcContractList } from './pages/service/AmcContractList';
import { ServiceMasterData } from './pages/service/ServiceMasterData';

// Order & Delivery
import { ProductList } from './pages/orders/ProductList';
import { OrderList } from './pages/orders/OrderList';
import { FulfillmentList } from './pages/orders/FulfillmentList';
import { SubscriptionList } from './pages/orders/SubscriptionList';
import { ReturnableTracker } from './pages/orders/ReturnableTracker';
import { BusinessTypesMaster } from './pages/orders/BusinessTypesMaster';

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          {/* Public Auth Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Super Admin Routes */}
          <Route
            path="/super-admin"
            element={
              <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
                <SuperAdminLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<SuperAdminDashboard />} />
            <Route path="tenants" element={<TenantsList />} />
            <Route path="plans" element={<SubscriptionPlans />} />
          </Route>

          {/* Business Tenant Routes */}
          <Route
            path="/app"
            element={
              <ProtectedRoute allowedRoles={['ADMIN', 'OWNER', 'EMPLOYEE', 'STAFF']}>
                <BusinessLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<Navigate to="/app/dashboard" replace />} />
            <Route path="dashboard" element={<BusinessDashboard />} />
            <Route path="customers" element={<CustomerList />} />
            <Route path="employees" element={<EmployeeList />} />
            <Route path="billing" element={<BillingLedger />} />
            <Route path="settings" element={<CompanySettings />} />

            {/* Engine 1: Service & AMC */}
            <Route
              path="equipment"
              element={
                <ProtectedRoute requiredModule="SERVICE_AMC">
                  <EquipmentList />
                </ProtectedRoute>
              }
            />
            <Route
              path="service-requests"
              element={
                <ProtectedRoute requiredModule="SERVICE_AMC">
                  <ServiceRequestList />
                </ProtectedRoute>
              }
            />
            <Route
              path="amc-contracts"
              element={
                <ProtectedRoute requiredModule="SERVICE_AMC">
                  <AmcContractList />
                </ProtectedRoute>
              }
            />
            <Route
              path="service-master"
              element={
                <ProtectedRoute requiredModule="SERVICE_AMC">
                  <ServiceMasterData />
                </ProtectedRoute>
              }
            />

            {/* Engine 2: Order & Delivery */}
            <Route
              path="products"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <ProductList />
                </ProtectedRoute>
              }
            />
            <Route
              path="orders"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <OrderList />
                </ProtectedRoute>
              }
            />
            <Route
              path="fulfillments"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <FulfillmentList />
                </ProtectedRoute>
              }
            />
            <Route
              path="subscriptions"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <SubscriptionList />
                </ProtectedRoute>
              }
            />
            <Route
              path="returnables"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <ReturnableTracker />
                </ProtectedRoute>
              }
            />
            <Route
              path="business-types"
              element={
                <ProtectedRoute requiredModule="ORDER_DELIVERY">
                  <BusinessTypesMaster />
                </ProtectedRoute>
              }
            />

            {/* Backward compatibility aliases */}
            <Route path="water/subscriptions" element={<Navigate to="/app/subscriptions" replace />} />
            <Route path="water/deliveries" element={<Navigate to="/app/fulfillments" replace />} />
            <Route path="water/can-ledger" element={<Navigate to="/app/returnables" replace />} />
          </Route>

          {/* Default Redirect */}
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
