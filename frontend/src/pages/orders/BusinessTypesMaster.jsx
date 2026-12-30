import React, { useState, useEffect } from 'react';
import { businessTypeApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Layers, Plus, CheckCircle, RefreshCw, Box, Repeat } from 'lucide-react';

export const BusinessTypesMaster = () => {
  const [businessTypes, setBusinessTypes] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const [formData, setFormData] = useState({
    code: '',
    displayName: '',
    description: '',
    defaultFulfillmentMode: 'DELIVERY',
    supportsReturnableContainers: false,
    supportsRecurringSubscription: false,
  });

  useEffect(() => {
    loadBusinessTypes();
  }, []);

  const loadBusinessTypes = async () => {
    try {
      setIsLoading(true);
      const data = await businessTypeApi.getAll();
      setBusinessTypes(data || []);
    } catch (err) {
      console.error('Failed to load business types:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      await businessTypeApi.create({
        ...formData,
        code: formData.code.toUpperCase().replace(/\s+/g, '_'),
      });
      setIsModalOpen(false);
      setFormData({
        code: '',
        displayName: '',
        description: '',
        defaultFulfillmentMode: 'DELIVERY',
        supportsReturnableContainers: false,
        supportsRecurringSubscription: false,
      });
      await loadBusinessTypes();
    } catch (err) {
      alert('Failed to create business type: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Order & Delivery Business Types</h2>
          <p className="text-sm text-gray-500">
            Dynamically configured business models supported by the generic engine (supports 50+ categories)
          </p>
        </div>

        <button
          onClick={() => setIsModalOpen(true)}
          className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
        >
          <Plus className="w-4 h-4" />
          <span>Add Business Type</span>
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading business types..." />
        ) : businessTypes.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No business types configured.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Code</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Display Name</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Default Mode</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Capabilities</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {businessTypes.map((b) => (
                  <tr key={b.id || b.code} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="font-mono text-xs font-semibold px-2 py-1 rounded bg-slate-100 text-slate-800">
                        {b.code}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-bold text-gray-900">{b.displayName}</p>
                        <p className="text-xs text-gray-500">{b.description || '-'}</p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      {b.defaultFulfillmentMode || 'DELIVERY'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-2 text-xs">
                        {b.supportsReturnableContainers && (
                          <span className="inline-flex items-center px-2 py-0.5 rounded text-[11px] font-medium bg-amber-50 text-amber-700 border border-amber-200">
                            <Box className="w-3 h-3 mr-1" />
                            Returnable Containers
                          </span>
                        )}
                        {b.supportsRecurringSubscription && (
                          <span className="inline-flex items-center px-2 py-0.5 rounded text-[11px] font-medium bg-blue-50 text-blue-700 border border-blue-200">
                            <Repeat className="w-3 h-3 mr-1" />
                            Recurring Subscription
                          </span>
                        )}
                        {!b.supportsReturnableContainers && !b.supportsRecurringSubscription && (
                          <span className="text-gray-400">Standard Orders</span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={b.active ? 'ACTIVE' : 'INACTIVE'} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Register New Business Type">
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Business Type Code *</label>
            <input
              type="text"
              required
              value={formData.code}
              onChange={(e) => setFormData({ ...formData, code: e.target.value })}
              placeholder="e.g. MILK_DELIVERY, TIFFIN_DELIVERY, DRY_CLEANING"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm uppercase font-mono"
            />
            <p className="text-[11px] text-gray-500 mt-0.5">Unique identifier used for tagging products and orders</p>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Display Name *</label>
            <input
              type="text"
              required
              value={formData.displayName}
              onChange={(e) => setFormData({ ...formData, displayName: e.target.value })}
              placeholder="e.g. Farm Fresh Milk Delivery, Daily Tiffin Service"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Default Fulfillment Mode</label>
            <select
              value={formData.defaultFulfillmentMode}
              onChange={(e) => setFormData({ ...formData, defaultFulfillmentMode: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            >
              <option value="DELIVERY">DELIVERY (Doorstep Delivery)</option>
              <option value="CUSTOMER_COLLECTION">CUSTOMER_COLLECTION (Walk-in / In-store Pickup)</option>
              <option value="CUSTOMER_PICKUP">CUSTOMER_PICKUP (Self Pickup)</option>
            </select>
          </div>

          <div className="space-y-2 pt-2 border-t border-gray-100">
            <label className="flex items-center space-x-2 text-sm text-gray-700 cursor-pointer">
              <input
                type="checkbox"
                checked={formData.supportsReturnableContainers}
                onChange={(e) => setFormData({ ...formData, supportsReturnableContainers: e.target.checked })}
                className="rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
              />
              <span className="font-medium">Supports Returnable Containers / Reusable Assets</span>
            </label>
            <p className="text-[11px] text-gray-500 pl-6">
              Track outstanding cans, crates, glass bottles, or tiffin containers per customer
            </p>

            <label className="flex items-center space-x-2 text-sm text-gray-700 cursor-pointer pt-2">
              <input
                type="checkbox"
                checked={formData.supportsRecurringSubscription}
                onChange={(e) => setFormData({ ...formData, supportsRecurringSubscription: e.target.checked })}
                className="rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
              />
              <span className="font-medium">Supports Recurring Customer Subscriptions</span>
            </label>
            <p className="text-[11px] text-gray-500 pl-6">
              Allows daily, weekly, or alternate-day automatic order generation
            </p>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Description</label>
            <textarea
              rows={2}
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              placeholder="Brief summary of this business model"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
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
              {isSubmitting ? 'Registering...' : 'Register Business Type'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
