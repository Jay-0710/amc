import React, { useState, useEffect } from 'react';
import { dashboardApi } from '../../api/apiClient';
import { useAuth } from '../../context/AuthContext';
import { StatCard } from '../../components/common/StatCard';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Link } from 'react-router-dom';
import {
  Users,
  CalendarCheck,
  FileText,
  Truck,
  IndianRupee,
  Wrench,
  ArrowRight,
  ShoppingCart,
  Droplets,
  Package,
} from 'lucide-react';

export const BusinessDashboard = () => {
  const { company, hasModule } = useAuth();
  const [summary, setSummary] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  const hasService = hasModule('SERVICE_AMC');
  const hasOrder = hasModule('ORDER_DELIVERY');

  useEffect(() => {
    loadSummary();
  }, []);

  const loadSummary = async () => {
    try {
      setIsLoading(true);
      const data = await dashboardApi.getSummary();
      setSummary(data);
    } catch (err) {
      console.error('Failed to load dashboard summary:', err);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner size="lg" message="Loading business overview..." />;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Welcome, {company?.name}</h2>
          <p className="text-sm text-gray-500">
            Multi-Tenant Business Operations: Service & AMC Management and Order & Delivery Management
          </p>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title="Total Customers"
          value={summary?.totalCustomers ?? 0}
          icon={Users}
          color="indigo"
          subtitle="Registered clients"
        />

        {hasService && (
          <>
            <StatCard
              title="Active AMC Contracts"
              value={summary?.activeAmcCount ?? 0}
              icon={CalendarCheck}
              color="emerald"
              subtitle="Under maintenance"
            />
            <StatCard
              title="Open Service Requests"
              value={summary?.openServiceRequests ?? 0}
              icon={Wrench}
              color="amber"
              subtitle="Require attention"
            />
          </>
        )}

        {hasOrder && (
          <StatCard
            title="Today's Deliveries"
            value={summary?.todayDeliveriesCount ?? 0}
            icon={Truck}
            color="blue"
            subtitle="Scheduled route drops"
          />
        )}

        <StatCard
          title="Total Revenue Collected"
          value={`₹${(summary?.totalRevenueCollected ?? 0).toLocaleString()}`}
          icon={IndianRupee}
          color="emerald"
          subtitle="Customer receipts"
        />
      </div>

      {/* PRIMARY ENGINE 1: Service & AMC Management */}
      {hasService && (
        <div className="bg-white rounded-xl shadow-sm border border-indigo-100 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center pb-4 border-b border-gray-100">
            <div className="flex items-center space-x-3">
              <div className="p-2.5 rounded-xl bg-indigo-50 text-indigo-600">
                <Wrench className="w-6 h-6" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-gray-900">Engine 1: Service & AMC Management</h3>
                <p className="text-xs text-gray-500">
                  Equipment tracking, breakdown tickets, technician dispatch, visits, and non-destructive AMC renewals
                </p>
              </div>
            </div>
            <span className="mt-2 sm:mt-0 inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold bg-indigo-100 text-indigo-800">
              Primary Engine Active
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 pt-2">
            <Link
              to="/app/service-requests"
              className="p-4 rounded-xl border border-gray-100 hover:border-indigo-300 hover:bg-indigo-50/30 transition flex flex-col justify-between"
            >
              <div>
                <div className="flex justify-between items-center mb-1">
                  <span className="text-sm font-semibold text-gray-800">Service Requests</span>
                  <FileText className="w-4 h-4 text-indigo-600" />
                </div>
                <p className="text-xs text-gray-500">Manage breakdown and routine maintenance tickets.</p>
              </div>
              <span className="text-xs font-semibold text-indigo-600 mt-3 inline-flex items-center">
                Go to Requests <ArrowRight className="w-3.5 h-3.5 ml-1" />
              </span>
            </Link>

            <Link
              to="/app/amc-contracts"
              className="p-4 rounded-xl border border-gray-100 hover:border-indigo-300 hover:bg-indigo-50/30 transition flex flex-col justify-between"
            >
              <div>
                <div className="flex justify-between items-center mb-1">
                  <span className="text-sm font-semibold text-gray-800">AMC Contracts</span>
                  <CalendarCheck className="w-4 h-4 text-indigo-600" />
                </div>
                <p className="text-xs text-gray-500">Track visit quotas and perform chained renewals.</p>
              </div>
              <span className="text-xs font-semibold text-indigo-600 mt-3 inline-flex items-center">
                Go to AMC <ArrowRight className="w-3.5 h-3.5 ml-1" />
              </span>
            </Link>

            <Link
              to="/app/equipment"
              className="p-4 rounded-xl border border-gray-100 hover:border-indigo-300 hover:bg-indigo-50/30 transition flex flex-col justify-between"
            >
              <div>
                <div className="flex justify-between items-center mb-1">
                  <span className="text-sm font-semibold text-gray-800">Customer Equipment</span>
                  <Wrench className="w-4 h-4 text-indigo-600" />
                </div>
                <p className="text-xs text-gray-500">Appliances, serial numbers, locations, and warranties.</p>
              </div>
              <span className="text-xs font-semibold text-indigo-600 mt-3 inline-flex items-center">
                Go to Equipment <ArrowRight className="w-3.5 h-3.5 ml-1" />
              </span>
            </Link>
          </div>
        </div>
      )}

      {/* PRIMARY ENGINE 2: Order & Delivery Management */}
      {hasOrder && (
        <div className="bg-white rounded-xl shadow-sm border border-emerald-100 p-6 space-y-4">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center pb-4 border-b border-gray-100">
            <div className="flex items-center space-x-3">
              <div className="p-2.5 rounded-xl bg-emerald-50 text-emerald-600">
                <Truck className="w-6 h-6" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-gray-900">Engine 2: Order & Delivery Management</h3>
                <p className="text-xs text-gray-500">
                  Single engine supporting multiple workflows: Walk-in Laundry & Recurring Water Delivery
                </p>
              </div>
            </div>
            <span className="mt-2 sm:mt-0 inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold bg-emerald-100 text-emerald-800">
              Primary Engine Active
            </span>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-2">
            {/* Workflow A: Laundry Management */}
            <div className="p-5 rounded-xl border border-emerald-200 bg-emerald-50/20 space-y-3">
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-2">
                  <ShoppingCart className="w-5 h-5 text-emerald-700" />
                  <h4 className="font-bold text-sm text-emerald-950">Workflow A: Laundry Management</h4>
                </div>
                <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-emerald-100 text-emerald-800">
                  Workflow
                </span>
              </div>
              <p className="text-xs text-gray-600">
                Walk-in counter orders, itemized garment billing, processing status, ready-for-collection, and receipts.
              </p>
              <div className="flex space-x-2 pt-2">
                <Link
                  to="/app/orders"
                  className="px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-xs font-semibold hover:bg-emerald-700 transition"
                >
                  Laundry Orders
                </Link>
                <Link
                  to="/app/products"
                  className="px-3 py-1.5 border border-emerald-300 text-emerald-800 bg-white rounded-lg text-xs font-semibold hover:bg-emerald-50 transition"
                >
                  Price Catalog
                </Link>
              </div>
            </div>

            {/* Workflow B: Water Delivery Management */}
            <div className="p-5 rounded-xl border border-teal-200 bg-teal-50/20 space-y-3">
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-2">
                  <Droplets className="w-5 h-5 text-teal-700" />
                  <h4 className="font-bold text-sm text-teal-950">Workflow B: Water Delivery Management</h4>
                </div>
                <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-teal-100 text-teal-800">
                  Workflow
                </span>
              </div>
              <p className="text-xs text-gray-600">
                Recurring delivery schedules, automated daily route stops, delivery confirmations, and empty-can container ledgers.
              </p>
              <div className="flex flex-wrap gap-2 pt-2">
                <Link
                  to="/app/subscriptions"
                  className="px-3 py-1.5 bg-teal-600 text-white rounded-lg text-xs font-semibold hover:bg-teal-700 transition"
                >
                  Subscriptions
                </Link>
                <Link
                  to="/app/fulfillments"
                  className="px-3 py-1.5 bg-teal-700 text-white rounded-lg text-xs font-semibold hover:bg-teal-800 transition"
                >
                  Daily Runs
                </Link>
                <Link
                  to="/app/returnables"
                  className="px-3 py-1.5 border border-teal-300 text-teal-800 bg-white rounded-lg text-xs font-semibold hover:bg-teal-50 transition"
                >
                  Can Ledger
                </Link>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
