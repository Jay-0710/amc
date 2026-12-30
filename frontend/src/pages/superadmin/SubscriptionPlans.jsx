import React, { useState, useEffect } from 'react';
import { superAdminApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { CreditCard, Plus, Check } from 'lucide-react';

export const SubscriptionPlans = () => {
  const [plans, setPlans] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [formData, setFormData] = useState({
    code: '',
    name: '',
    description: '',
    monthlyPrice: 999,
    annualPrice: 9990,
    maxUsers: 5,
    maxCustomers: 500,
    supportedModules: ['SERVICE_AMC'],
    features: ['Service Management', 'AMC Tracking'],
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadPlans();
  }, []);

  const loadPlans = async () => {
    try {
      setIsLoading(true);
      const data = await superAdminApi.getPlans();
      setPlans(data || []);
    } catch (err) {
      console.error('Failed to load plans:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      await superAdminApi.createPlan(formData);
      setIsModalOpen(false);
      await loadPlans();
    } catch (err) {
      alert('Failed to create plan: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Subscription Plans</h2>
          <p className="text-sm text-gray-500">Manage SaaS pricing tiers, limits, and module entitlements</p>
        </div>
        <button
          onClick={() => setIsModalOpen(true)}
          className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
        >
          <Plus className="w-4 h-4" />
          <span>Create Plan</span>
        </button>
      </div>

      {isLoading ? (
        <LoadingSpinner message="Loading subscription plans..." />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {plans.map((p) => (
            <div
              key={p.id}
              className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 flex flex-col justify-between"
            >
              <div>
                <div className="flex justify-between items-start mb-2">
                  <span className="text-xs font-mono font-semibold px-2.5 py-0.5 rounded bg-indigo-50 text-indigo-700">
                    {p.code}
                  </span>
                  <StatusBadge status={p.active ? 'ACTIVE' : 'INACTIVE'} />
                </div>
                <h3 className="text-xl font-bold text-gray-900 mt-2">{p.name}</h3>
                <p className="text-sm text-gray-500 mt-1">{p.description}</p>

                <div className="mt-4 pt-4 border-t border-gray-100">
                  <div className="flex items-baseline">
                    <span className="text-3xl font-extrabold text-gray-900">₹{p.priceMonthly ?? p.monthlyPrice ?? 0}</span>
                    <span className="text-sm text-gray-500 ml-1">/month</span>
                  </div>
                  <p className="text-xs text-gray-400 mt-1">₹{p.priceAnnual ?? p.annualPrice ?? 0} / year</p>
                </div>

                <div className="mt-4 space-y-2 text-sm text-gray-600">
                  <div className="flex justify-between">
                    <span>Max Employees:</span>
                    <span className="font-semibold text-gray-800">{p.maxEmployees ?? p.maxUsers ?? 10}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>Max Customers:</span>
                    <span className="font-semibold text-gray-800">{p.maxCustomers ?? 1000}</span>
                  </div>
                </div>

                <div className="mt-4 pt-4 border-t border-gray-100">
                  <p className="text-xs font-semibold uppercase tracking-wider text-gray-500 mb-2">Modules</p>
                  <div className="flex flex-wrap gap-1">
                    {(p.includedModules || p.supportedModules || ['SERVICE_AMC', 'ORDER_DELIVERY']).map((mod) => (
                      <span
                        key={mod}
                        className="px-2 py-0.5 rounded text-xs font-medium bg-slate-100 text-slate-700"
                      >
                        {mod === 'SERVICE_AMC' ? 'Service & AMC' : 'Order & Delivery'}
                      </span>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create Plan Modal */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Create New Subscription Plan">
        <form onSubmit={handleCreate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Plan Code</label>
              <input
                type="text"
                required
                value={formData.code}
                onChange={(e) => setFormData({ ...formData, code: e.target.value.toUpperCase() })}
                placeholder="PRO_ENTERPRISE"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Plan Name</label>
              <input
                type="text"
                required
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="Enterprise All-in-One"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Description</label>
            <textarea
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              rows={2}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Monthly Price (₹)</label>
              <input
                type="number"
                min={0}
                required
                value={formData.monthlyPrice}
                onChange={(e) => setFormData({ ...formData, monthlyPrice: Number(e.target.value) })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Annual Price (₹)</label>
              <input
                type="number"
                min={0}
                required
                value={formData.annualPrice}
                onChange={(e) => setFormData({ ...formData, annualPrice: Number(e.target.value) })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Max Users</label>
              <input
                type="number"
                min={1}
                required
                value={formData.maxUsers}
                onChange={(e) => setFormData({ ...formData, maxUsers: Number(e.target.value) })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Max Customers</label>
              <input
                type="number"
                min={1}
                required
                value={formData.maxCustomers}
                onChange={(e) => setFormData({ ...formData, maxCustomers: Number(e.target.value) })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Creating...' : 'Create Plan'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
