import React, { useState, useEffect } from 'react';
import { superAdminApi } from '../../api/apiClient';
import { StatCard } from '../../components/common/StatCard';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Building2, CheckCircle2, AlertOctagon, DollarSign, Layers } from 'lucide-react';

export const SuperAdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      setIsLoading(true);
      const data = await superAdminApi.getDashboard();
      setStats(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load platform metrics');
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner size="lg" message="Loading Super Admin metrics..." />;
  }

  if (error) {
    return (
      <div className="bg-rose-50 border border-rose-200 text-rose-700 p-4 rounded-xl">
        {error}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-gray-900">Platform Overview</h2>
        <p className="text-sm text-gray-500">Cross-tenant multi-tenant analytics and subscription statistics</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title="Total Businesses"
          value={stats?.totalTenants ?? 0}
          icon={Building2}
          color="indigo"
          subtitle="Registered tenants"
        />
        <StatCard
          title="Active Tenants"
          value={stats?.activeTenants ?? 0}
          icon={CheckCircle2}
          color="emerald"
          subtitle="In good standing"
        />
        <StatCard
          title="Suspended Tenants"
          value={stats?.suspendedTenants ?? 0}
          icon={AlertOctagon}
          color="rose"
          subtitle="Access blocked"
        />
        <StatCard
          title="Platform MRR"
          value={`₹${(stats?.totalMonthlyRecurringRevenue ?? 0).toLocaleString()}`}
          icon={DollarSign}
          color="blue"
          subtitle="Active subscriptions"
        />
      </div>

      {/* Plan Distribution */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center space-x-2">
          <Layers className="w-5 h-5 text-indigo-600" />
          <span>Tenant Plan Distribution</span>
        </h3>

        {stats?.tenantsByPlan && Object.keys(stats.tenantsByPlan).length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {Object.entries(stats.tenantsByPlan).map(([plan, count]) => (
              <div key={plan} className="border border-gray-100 bg-gray-50 rounded-xl p-4 flex justify-between items-center">
                <div>
                  <p className="text-sm font-semibold text-gray-700 uppercase">{plan}</p>
                  <p className="text-xs text-gray-500">Subscribed Businesses</p>
                </div>
                <span className="text-2xl font-bold text-indigo-600">{count}</span>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-sm text-gray-500">No plan distribution data available yet.</p>
        )}
      </div>
    </div>
  );
};
