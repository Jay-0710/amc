import React, { useState, useEffect } from 'react';
import { waterDeliveryApi, customerApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Truck, RotateCcw, CheckCircle2, XCircle, Calendar } from 'lucide-react';

export const DailyDeliveries = () => {
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
  const [deliveries, setDeliveries] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  // Return Can Modal
  const [isReturnModalOpen, setIsReturnModalOpen] = useState(false);
  const [selectedDelivery, setSelectedDelivery] = useState(null);
  const [emptyCansCollected, setEmptyCansCollected] = useState(1);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadDeliveries();
  }, [selectedDate]);

  const loadDeliveries = async () => {
    try {
      setIsLoading(true);
      const [delRes, custRes] = await Promise.all([
        waterDeliveryApi.getDailyDeliveries(selectedDate),
        customerApi.getAll({ page: 0, size: 100 }),
      ]);
      setDeliveries(delRes || []);
      setCustomers(custRes?.items || []);
    } catch (err) {
      console.error('Failed to load daily deliveries:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleUpdateStatus = async (del, newStatus) => {
    try {
      await waterDeliveryApi.updateDeliveryStatus(del.id, newStatus, `Status updated to ${newStatus}`);
      await loadDeliveries();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    }
  };

  const openReturnModal = (del) => {
    setSelectedDelivery(del);
    setEmptyCansCollected(del.quantity || 1);
    setIsReturnModalOpen(true);
  };

  const handleReturnCans = async (e) => {
    e.preventDefault();
    if (!selectedDelivery) return;
    try {
      setIsSubmitting(true);
      await waterDeliveryApi.recordCanReturn(selectedDelivery.id, Number(emptyCansCollected));
      setIsReturnModalOpen(false);
      await loadDeliveries();
    } catch (err) {
      alert('Failed to record can return: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const getCustomerName = (cId) => {
    const c = customers.find((cust) => cust.id === cId);
    return c ? c.name : cId;
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Daily Delivery Runs</h2>
          <p className="text-sm text-gray-500">
            Execute delivery routes, confirm dropped cans, and collect returned empty bottles
          </p>
        </div>

        <div className="flex items-center space-x-2">
          <Calendar className="w-4 h-4 text-gray-500" />
          <input
            type="date"
            value={selectedDate}
            onChange={(e) => setSelectedDate(e.target.value)}
            className="px-3 py-1.5 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500"
          />
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading delivery schedule..." />
        ) : deliveries.length === 0 ? (
          <div className="text-center py-12 text-gray-500">
            No deliveries scheduled for {selectedDate}.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Address</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Cans to Deliver</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Empty Cans Returned</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Total (₹)</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {deliveries.map((del) => (
                  <tr key={del.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <p className="text-sm font-semibold text-gray-900">{getCustomerName(del.customerId)}</p>
                      <p className="text-xs text-gray-400">Run ID: {del.id?.substring(0, 8)}</p>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600 truncate max-w-xs">
                      {del.deliveryAddress || 'Standard customer address'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-bold text-indigo-600">
                      {del.quantity} cans
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-teal-700">
                      {del.emptyCansCollected || 0} returned
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-bold text-gray-900">
                      ₹{(del.totalAmount || 0).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={del.status || 'SCHEDULED'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      {del.status !== 'DELIVERED' && (
                        <button
                          onClick={() => handleUpdateStatus(del, 'DELIVERED')}
                          title="Mark Delivered"
                          className="p-1.5 rounded-lg text-emerald-600 hover:bg-emerald-50"
                        >
                          <CheckCircle2 className="w-4 h-4" />
                        </button>
                      )}
                      <button
                        onClick={() => openReturnModal(del)}
                        title="Record Empty Cans Return"
                        className="p-1.5 rounded-lg text-teal-600 hover:bg-teal-50"
                      >
                        <RotateCcw className="w-4 h-4" />
                      </button>
                      {del.status !== 'FAILED' && del.status !== 'DELIVERED' && (
                        <button
                          onClick={() => handleUpdateStatus(del, 'FAILED')}
                          title="Mark Failed"
                          className="p-1.5 rounded-lg text-rose-600 hover:bg-rose-50"
                        >
                          <XCircle className="w-4 h-4" />
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Record Empty Can Return Modal */}
      <Modal isOpen={isReturnModalOpen} onClose={() => setIsReturnModalOpen(false)} title="Record Empty Cans Collected">
        <form onSubmit={handleReturnCans} className="space-y-4">
          <p className="text-sm text-gray-600">
            Enter the number of empty 20L jars collected from {getCustomerName(selectedDelivery?.customerId)}. This updates the customer container balance on the ledger.
          </p>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Empty Cans Collected</label>
            <input
              type="number"
              min={0}
              required
              value={emptyCansCollected}
              onChange={(e) => setEmptyCansCollected(e.target.value)}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsReturnModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-teal-600 text-white rounded-lg text-sm font-medium hover:bg-teal-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Recording...' : 'Update Can Ledger'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
