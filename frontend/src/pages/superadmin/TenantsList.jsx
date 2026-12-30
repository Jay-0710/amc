import React, { useState, useEffect } from 'react';
import { superAdminApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Building2, Search, Sliders, Shield, Power, Layers } from 'lucide-react';

export const TenantsList = () => {
  const [tenants, setTenants] = useState([]);
  const [plans, setPlans] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedTenant, setSelectedTenant] = useState(null);
  const [isModuleModalOpen, setIsModuleModalOpen] = useState(false);
  const [isPlanModalOpen, setIsPlanModalOpen] = useState(false);
  const [modulesToUpdate, setModulesToUpdate] = useState([]);
  const [selectedPlanId, setSelectedPlanId] = useState('');
  const [isUpdating, setIsUpdating] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [tenantsRes, plansRes] = await Promise.all([
        superAdminApi.getTenants({ page: 0, size: 50 }),
        superAdminApi.getPlans(),
      ]);
      setTenants(tenantsRes?.items || []);
      setPlans(plansRes || []);
    } catch (err) {
      console.error('Failed to load tenants or plans:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleToggleState = async (tenant) => {
    const newState = tenant.state === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    const confirmMsg = `Are you sure you want to ${newState.toLowerCase()} business "${tenant.name}"?`;
    if (!window.confirm(confirmMsg)) return;

    try {
      await superAdminApi.updateTenantState(tenant.id, newState);
      await loadData();
    } catch (err) {
      alert('Failed to update tenant state: ' + (err.response?.data?.message || err.message));
    }
  };

  const openModuleModal = (tenant) => {
    setSelectedTenant(tenant);
    setModulesToUpdate(tenant.enabledModules || ['SERVICE_AMC']);
    setIsModuleModalOpen(true);
  };

  const handleModuleToggle = (mod) => {
    if (modulesToUpdate.includes(mod)) {
      if (modulesToUpdate.length === 1) {
        alert('A tenant must have at least one active module.');
        return;
      }
      setModulesToUpdate(modulesToUpdate.filter((m) => m !== mod));
    } else {
      setModulesToUpdate([...modulesToUpdate, mod]);
    }
  };

  const saveModules = async () => {
    if (!selectedTenant) return;
    try {
      setIsUpdating(true);
      await superAdminApi.updateTenantModules(selectedTenant.id, modulesToUpdate);
      setIsModuleModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to update modules: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsUpdating(false);
    }
  };

  const openPlanModal = (tenant) => {
    setSelectedTenant(tenant);
    setSelectedPlanId(tenant.subscriptionPlanId || (plans[0]?.id || ''));
    setIsPlanModalOpen(true);
  };

  const savePlan = async () => {
    if (!selectedTenant || !selectedPlanId) return;
    try {
      setIsUpdating(true);
      await superAdminApi.assignTenantPlan(selectedTenant.id, selectedPlanId);
      setIsPlanModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to assign plan: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsUpdating(false);
    }
  };

  const filteredTenants = tenants.filter(
    (t) =>
      t.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      t.id?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      t.email?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Registered Businesses</h2>
          <p className="text-sm text-gray-500">Manage tenant isolation, entitlements, and lifecycle state</p>
        </div>

        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search businesses..."
            className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading businesses..." />
        ) : filteredTenants.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No businesses found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Business</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Tenant ID</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Enabled Modules</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Plan</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredTenants.map((t) => (
                  <tr key={t.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-3">
                        <div className="w-9 h-9 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold">
                          {t.name?.charAt(0).toUpperCase()}
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-gray-900">{t.name}</p>
                          <p className="text-xs text-gray-500">{t.email || t.phone || 'No contact'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs font-mono text-gray-600">{t.id}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={t.state || 'ACTIVE'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex flex-wrap gap-1">
                        {t.enabledModules?.map((m) => (
                          <span
                            key={m}
                            className={`px-2.5 py-0.5 rounded text-xs font-semibold ${
                              m === 'SERVICE_AMC'
                                ? 'bg-indigo-100 text-indigo-800'
                                : 'bg-emerald-100 text-emerald-800'
                            }`}
                          >
                            {m === 'SERVICE_AMC' ? 'Service & AMC' : 'Order & Delivery'}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                      <span className="font-medium">{t.subscriptionPlanId || 'Default'}</span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      <button
                        onClick={() => openModuleModal(t)}
                        title="Configure Modules"
                        className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                      >
                        <Sliders className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => openPlanModal(t)}
                        title="Change Plan"
                        className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                      >
                        <Layers className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleToggleState(t)}
                        title={t.state === 'ACTIVE' ? 'Suspend Business' : 'Activate Business'}
                        className={`p-1.5 rounded-lg ${
                          t.state === 'ACTIVE'
                            ? 'text-rose-600 hover:bg-rose-50'
                            : 'text-emerald-600 hover:bg-emerald-50'
                        }`}
                      >
                        <Power className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Module Configuration Modal */}
      <Modal
        isOpen={isModuleModalOpen}
        onClose={() => setIsModuleModalOpen(false)}
        title={`Configure Modules: ${selectedTenant?.name}`}
      >
        <div className="space-y-4">
          <p className="text-sm text-gray-600">
            Select the engines to be enabled for this business tenant. Disabling a module hides its navigation and endpoints from tenant users.
          </p>

          <div className="space-y-3">
            <label className="flex items-center space-x-3 p-3 border rounded-lg hover:bg-gray-50 cursor-pointer">
              <input
                type="checkbox"
                checked={modulesToUpdate.includes('SERVICE_AMC')}
                onChange={() => handleModuleToggle('SERVICE_AMC')}
                className="w-4 h-4 text-indigo-600 rounded"
              />
              <div>
                <p className="text-sm font-semibold text-gray-900">Service & AMC Management</p>
                <p className="text-xs text-gray-500">Equipment tracking, visits, AMC contracts, preventive maintenance</p>
              </div>
            </label>

            <label className="flex items-center space-x-3 p-3 border rounded-lg hover:bg-gray-50 cursor-pointer">
              <input
                type="checkbox"
                checked={modulesToUpdate.includes('ORDER_DELIVERY')}
                onChange={() => handleModuleToggle('ORDER_DELIVERY')}
                className="w-4 h-4 text-indigo-600 rounded"
              />
              <div>
                <p className="text-sm font-semibold text-gray-900">Order & Delivery Management</p>
                <p className="text-xs text-gray-500">Single engine with workflows: Laundry walk-in orders & recurring water delivery</p>
              </div>
            </label>
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              onClick={() => setIsModuleModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              onClick={saveModules}
              disabled={isUpdating}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isUpdating ? 'Saving...' : 'Save Modules'}
            </button>
          </div>
        </div>
      </Modal>

      {/* Plan Assignment Modal */}
      <Modal
        isOpen={isPlanModalOpen}
        onClose={() => setIsPlanModalOpen(false)}
        title={`Assign Subscription Plan: ${selectedTenant?.name}`}
      >
        <div className="space-y-4">
          <p className="text-sm text-gray-600">Choose a platform subscription plan for this tenant:</p>

          <select
            value={selectedPlanId}
            onChange={(e) => setSelectedPlanId(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          >
            {plans.map((p) => (
              <option key={p.id} value={p.id}>
                {p.name} ({p.code}) - ₹{p.monthlyPrice}/mo
              </option>
            ))}
          </select>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              onClick={() => setIsPlanModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              onClick={savePlan}
              disabled={isUpdating}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isUpdating ? 'Assigning...' : 'Assign Plan'}
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
