import React, { useState, useEffect } from 'react';
import { subscriptionApi, customerApi, productApi, businessTypeApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Repeat, Plus, Play, Calendar, Filter, CheckCircle2 } from 'lucide-react';

const FREQUENCIES = [
  { value: 'DAILY', label: 'Daily (Every Day)' },
  { value: 'ALTERNATE_DAYS', label: 'Alternate Days (Every 2 Days)' },
  { value: 'WEEKLY', label: 'Weekly' },
  { value: 'MONTHLY', label: 'Monthly' },
];

export const SubscriptionList = () => {
  const [subscriptions, setSubscriptions] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [businessTypes, setBusinessTypes] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  // Filters
  const [selectedBusinessType, setSelectedBusinessType] = useState('ALL');

  // Modals
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isGenerateModalOpen, setIsGenerateModalOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Forms
  const [formData, setFormData] = useState({
    customerId: '',
    productId: '',
    businessTypeCode: 'WATER_DELIVERY',
    quantity: 1,
    unitPrice: 50,
    frequency: 'DAILY',
    startDate: new Date().toISOString().split('T')[0],
    deliveryAddress: '',
    notes: '',
  });

  const [targetDate, setTargetDate] = useState(new Date().toISOString().split('T')[0]);
  const [generateResult, setGenerateResult] = useState(null);

  useEffect(() => {
    loadData();
  }, [selectedBusinessType]);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const params = { page: 0, size: 50 };
      if (selectedBusinessType !== 'ALL') params.businessTypeCode = selectedBusinessType;

      const [subRes, custRes, prodRes, btRes] = await Promise.all([
        subscriptionApi.getAll(params),
        customerApi.getAll({ page: 0, size: 100 }),
        productApi.getAll({ page: 0, size: 100 }),
        businessTypeApi.getAll().catch(() => []),
      ]);

      setSubscriptions(subRes?.items || []);
      setCustomers(custRes?.items || []);
      setProducts(prodRes?.items || []);
      setBusinessTypes(btRes || []);
    } catch (err) {
      console.error('Failed to load subscriptions data:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleProductSelect = (productId) => {
    const prod = products.find((p) => p.id === productId);
    if (!prod) return;
    setFormData((prev) => ({
      ...prev,
      productId,
      unitPrice: prod.sellingPrice || 50,
      businessTypeCode: prod.businessTypeCode || prev.businessTypeCode,
    }));
  };

  const handleCustomerSelect = (customerId) => {
    const cust = customers.find((c) => c.id === customerId);
    setFormData((prev) => ({
      ...prev,
      customerId,
      deliveryAddress: cust?.address || '',
    }));
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!formData.customerId || !formData.productId) {
      alert('Please select a customer and product');
      return;
    }
    try {
      setIsSubmitting(true);
      await subscriptionApi.create({
        ...formData,
        quantity: Number(formData.quantity),
        unitPrice: Number(formData.unitPrice),
      });
      setIsModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to create subscription: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleToggleStatus = async (sub) => {
    const nextStatus = sub.status === 'ACTIVE' ? 'PAUSED' : 'ACTIVE';
    try {
      await subscriptionApi.updateStatus(sub.id, nextStatus);
      await loadData();
    } catch (err) {
      alert('Failed to update subscription status: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleGenerateOrders = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      const res = await subscriptionApi.generateOrders(targetDate);
      setGenerateResult(res);
      await loadData();
    } catch (err) {
      alert('Failed to generate orders: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Recurring Subscriptions</h2>
          <p className="text-sm text-gray-500">
            Automated recurring deliveries for water, milk, tiffin, newspaper, or recurring services
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <button
            onClick={() => {
              setGenerateResult(null);
              setIsGenerateModalOpen(true);
            }}
            className="flex items-center space-x-2 px-4 py-2 border border-emerald-600 text-emerald-700 bg-emerald-50 rounded-lg text-sm font-semibold hover:bg-emerald-100 transition"
          >
            <Play className="w-4 h-4 text-emerald-600" />
            <span>Generate Orders</span>
          </button>
          <button
            onClick={() => setIsModalOpen(true)}
            className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
          >
            <Plus className="w-4 h-4" />
            <span>New Subscription</span>
          </button>
        </div>
      </div>

      {/* Filter toolbar */}
      <div className="bg-white p-4 rounded-xl border border-gray-100 shadow-sm flex items-center space-x-3">
        <Filter className="w-4 h-4 text-gray-400" />
        <span className="text-xs font-semibold text-gray-600 uppercase">Business Type:</span>
        <select
          value={selectedBusinessType}
          onChange={(e) => setSelectedBusinessType(e.target.value)}
          className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm bg-gray-50 font-medium"
        >
          <option value="ALL">All Recurring Business Types</option>
          {businessTypes
            .filter((b) => b.supportsRecurringSubscription || b.code === 'WATER_DELIVERY' || b.code === 'MILK_DELIVERY')
            .map((bt) => (
              <option key={bt.code} value={bt.code}>
                {bt.displayName}
              </option>
            ))}
        </select>
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading subscriptions..." />
        ) : subscriptions.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No active recurring subscriptions found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Product & Model</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Frequency</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Qty & Price</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Action</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {subscriptions.map((s) => (
                  <tr key={s.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-semibold text-gray-900">{s.customerName || s.customerId}</p>
                        <p className="text-xs text-gray-500 truncate max-w-xs">{s.deliveryAddress}</p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-medium text-gray-900">{s.productName || s.productId}</p>
                        <span className="text-[10px] font-semibold uppercase px-2 py-0.5 rounded bg-blue-50 text-blue-700">
                          {s.businessTypeCode || 'WATER_DELIVERY'}
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="px-2 py-1 rounded text-xs font-semibold bg-slate-100 text-slate-800">
                        {s.frequency}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {s.quantity} unit(s) @ ₹{s.unitPrice}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={s.status} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
                      <button
                        onClick={() => handleToggleStatus(s)}
                        className={`px-3 py-1 rounded text-xs font-semibold ${
                          s.status === 'ACTIVE'
                            ? 'text-amber-700 bg-amber-50 hover:bg-amber-100'
                            : 'text-emerald-700 bg-emerald-50 hover:bg-emerald-100'
                        }`}
                      >
                        {s.status === 'ACTIVE' ? 'Pause' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* New Subscription Modal */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Create Recurring Subscription">
        <form onSubmit={handleCreate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Customer *</label>
              <select
                required
                value={formData.customerId}
                onChange={(e) => handleCustomerSelect(e.target.value)}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="">-- Select Customer --</option>
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.phone})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Product *</label>
              <select
                required
                value={formData.productId}
                onChange={(e) => handleProductSelect(e.target.value)}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="">-- Select Product --</option>
                {products.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.productName} (₹{p.sellingPrice})
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Frequency</label>
              <select
                value={formData.frequency}
                onChange={(e) => setFormData({ ...formData, frequency: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                {FREQUENCIES.map((f) => (
                  <option key={f.value} value={f.value}>
                    {f.label}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Quantity / Delivery</label>
              <input
                type="number"
                min={1}
                required
                value={formData.quantity}
                onChange={(e) => setFormData({ ...formData, quantity: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Rate per Unit (₹)</label>
              <input
                type="number"
                min={0}
                required
                value={formData.unitPrice}
                onChange={(e) => setFormData({ ...formData, unitPrice: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Delivery Address</label>
            <input
              type="text"
              value={formData.deliveryAddress}
              onChange={(e) => setFormData({ ...formData, deliveryAddress: e.target.value })}
              placeholder="Door / Flat / Street address"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Special Instructions / Notes</label>
            <textarea
              rows={2}
              value={formData.notes}
              onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
              placeholder="e.g. Leave near doorstep before 7:00 AM"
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
              {isSubmitting ? 'Creating...' : 'Start Subscription'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Generate Orders Modal */}
      <Modal
        isOpen={isGenerateModalOpen}
        onClose={() => setIsGenerateModalOpen(false)}
        title="Generate Scheduled Orders"
      >
        <form onSubmit={handleGenerateOrders} className="space-y-4">
          <p className="text-sm text-gray-600">
            Automatically create orders, fulfillment dispatch tasks, and ledger charges for all active subscriptions
            scheduled for the selected date. This operation is idempotent and will not create duplicate orders.
          </p>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Target Date *</label>
            <input
              type="date"
              required
              value={targetDate}
              onChange={(e) => setTargetDate(e.target.value)}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-medium"
            />
          </div>

          {generateResult && (
            <div className="p-3 bg-emerald-50 rounded-lg border border-emerald-200 flex items-center space-x-2 text-emerald-800 text-sm">
              <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0" />
              <span>
                Successfully processed schedule! Generated {generateResult.ordersGenerated || 0} orders for {targetDate}.
              </span>
            </div>
          )}

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsGenerateModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Close
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Generating...' : 'Run Order Generation'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
