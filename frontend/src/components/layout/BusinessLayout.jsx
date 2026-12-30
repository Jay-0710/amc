import React from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  LayoutDashboard,
  Users,
  Wrench,
  FileText,
  CalendarCheck,
  Settings,
  Package,
  ShoppingCart,
  Droplets,
  Truck,
  RotateCcw,
  CreditCard,
  UserCheck,
  LogOut,
  Building,
  Sliders,
  Layers,
  Repeat,
  Box,
} from 'lucide-react';

export const BusinessLayout = () => {
  const { user, company, logout, hasModule, hasPermission, isEmployee } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const hasService = hasModule('SERVICE_AMC');
  const hasOrder = hasModule('ORDER_DELIVERY');

  return (
    <div className="min-h-screen bg-gray-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-slate-900 text-slate-100 flex flex-col fixed inset-y-0 z-30 shadow-lg">
        <div className="h-16 px-6 flex items-center space-x-3 border-b border-slate-800 bg-slate-950">
          <Building className="w-6 h-6 text-indigo-400 flex-shrink-0" />
          <div className="truncate">
            <h2 className="font-bold text-sm text-white truncate">{company?.name || 'LocalBiz Platform'}</h2>
            <p className="text-xs text-indigo-300 truncate">ID: {company?.id || '-'}</p>
          </div>
        </div>

        <nav className="flex-1 px-3 py-4 space-y-6 overflow-y-auto">
          {/* General Section */}
          <div className="space-y-1">
            <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-500">General Overview</p>
            <NavLink
              to="/app/dashboard"
              className={({ isActive }) =>
                `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                  isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                }`
              }
            >
              <LayoutDashboard className="w-4 h-4" />
              <span>Dashboard</span>
            </NavLink>
            <NavLink
              to="/app/customers"
              className={({ isActive }) =>
                `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                  isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                }`
              }
            >
              <Users className="w-4 h-4" />
              <span>Customers</span>
            </NavLink>
            {hasPermission('CUSTOMER_VIEW') && (
              <NavLink
                to="/app/billing"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <CreditCard className="w-4 h-4" />
                <span>Financial Ledger</span>
              </NavLink>
            )}
          </div>

          {/* PRIMARY ENGINE 1: Service & AMC Management */}
          {hasService && (
            <div className="space-y-1">
              <div className="px-3 py-1">
                <p className="text-xs font-bold uppercase tracking-wider text-indigo-400">
                  Service & AMC Management
                </p>
                <p className="text-[10px] text-slate-500">Primary Business Engine</p>
              </div>
              <NavLink
                to="/app/equipment"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Wrench className="w-4 h-4" />
                <span>Customer Equipment</span>
              </NavLink>
              <NavLink
                to="/app/service-requests"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <FileText className="w-4 h-4" />
                <span>Service Requests</span>
              </NavLink>
              <NavLink
                to="/app/amc-contracts"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <CalendarCheck className="w-4 h-4" />
                <span>AMC Contracts</span>
              </NavLink>
              {!isEmployee() && (
                <NavLink
                  to="/app/service-master"
                  className={({ isActive }) =>
                    `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                      isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                    }`
                  }
                >
                  <Sliders className="w-4 h-4" />
                  <span>Service Master</span>
                </NavLink>
              )}
            </div>
          )}

          {/* PRIMARY ENGINE 2: Order & Delivery Management */}
          {hasOrder && (
            <div className="space-y-1">
              <div className="px-3 py-1">
                <p className="text-xs font-bold uppercase tracking-wider text-emerald-400">
                  Order & Delivery Management
                </p>
                <p className="text-[10px] text-slate-500">Primary Business Engine (Multi-Tenant)</p>
              </div>

              <NavLink
                to="/app/products"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Package className="w-4 h-4" />
                <span>Product Catalog</span>
              </NavLink>

              <NavLink
                to="/app/orders"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <ShoppingCart className="w-4 h-4" />
                <span>Orders</span>
              </NavLink>

              <NavLink
                to="/app/fulfillments"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Truck className="w-4 h-4" />
                <span>Fulfillments & Delivery</span>
              </NavLink>

              <NavLink
                to="/app/subscriptions"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Repeat className="w-4 h-4" />
                <span>Recurring Subscriptions</span>
              </NavLink>

              <NavLink
                to="/app/returnables"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Box className="w-4 h-4" />
                <span>Returnable Containers</span>
              </NavLink>

              {!isEmployee() && (
                <NavLink
                  to="/app/business-types"
                  className={({ isActive }) =>
                    `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                      isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                    }`
                  }
                >
                  <Layers className="w-4 h-4" />
                  <span>Business Types</span>
                </NavLink>
              )}
            </div>
          )}

          {/* Administration */}
          {!isEmployee() && (
            <div className="space-y-1">
              <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-500">Administration</p>
              <NavLink
                to="/app/employees"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <UserCheck className="w-4 h-4" />
                <span>Employees & Roles</span>
              </NavLink>
              <NavLink
                to="/app/settings"
                className={({ isActive }) =>
                  `flex items-center space-x-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                    isActive ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white hover:bg-slate-800'
                  }`
                }
              >
                <Settings className="w-4 h-4" />
                <span>Company Settings</span>
              </NavLink>
            </div>
          )}
        </nav>

        {/* Footer profile info */}
        <div className="p-4 border-t border-slate-800 bg-slate-950">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2 truncate">
              <div className="w-8 h-8 rounded-full bg-indigo-600 text-white flex items-center justify-center font-bold text-sm">
                {user?.name ? user.name.charAt(0).toUpperCase() : 'U'}
              </div>
              <div className="truncate">
                <p className="text-sm font-medium text-white truncate">{user?.name}</p>
                <p className="text-xs text-indigo-300 truncate">
                  {user?.role} {isEmployee() ? '(Staff)' : '(Admin)'}
                </p>
              </div>
            </div>
            <button
              onClick={handleLogout}
              title="Logout"
              className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-slate-800 transition-colors"
            >
              <LogOut className="w-5 h-5" />
            </button>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 ml-64 flex flex-col min-h-screen">
        <header className="h-16 bg-white border-b border-gray-200 px-8 flex items-center justify-between sticky top-0 z-20 shadow-sm">
          <div className="flex items-center space-x-3">
            <span className="font-semibold text-gray-800">{company?.name || 'LocalBiz'}</span>
            <span className="text-gray-300">/</span>
            <span className="text-sm text-gray-500">Workspace</span>
          </div>
          <div className="flex items-center space-x-2">
            {company?.enabledModules?.map((mod) => (
              <span
                key={mod}
                className="inline-flex items-center px-2.5 py-1 rounded text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-150"
              >
                {mod === 'SERVICE_AMC' ? 'Service & AMC Management' : 'Order & Delivery Management'}
              </span>
            ))}
          </div>
        </header>

        <main className="flex-1 p-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
