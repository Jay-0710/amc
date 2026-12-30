import React, { useState, useEffect } from 'react';
import { fulfillmentApi, businessTypeApi, employeeApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Truck, CheckCircle2, XCircle, UserCheck, Calendar, Filter, Box } from 'lucide-react';

const FULFILLMENT_STATUSES = [
  'ALL',
  'SCHEDULED',
  'OUT_FOR_DELIVERY',
  'READY_FOR_PICKUP',
  'COMPLETED',
  'FAILED',
  'CANCELLED',
];

export const FulfillmentList = () => {
  const [fulfillments, setFulfillments] = useState([]);
  const [businessTypes, setBusinessTypes] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  // Filters
  const [selectedBusinessType, setSelectedBusinessType] = useState('ALL');
  const [selectedStatus, setSelectedStatus] = useState('ALL');

  // Modals
  const [isStatusModalOpen, setIsStatusModalOpen] = useState(false);
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [selectedFulfillment, setSelectedFulfillment] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Forms
  const [statusForm, setStatusForm] = useState({
    status: 'COMPLETED',
    returnableItemsCollected: 0,
    failureReason: '',
    notes: '',
  });

  const [assignedEmployeeId, setAssignedEmployeeId] = useState('');

  useEffect(() => {
    loadMetadata();
  }, []);

  useEffect(() => {
    loadFulfillments();
  }, [selectedBusinessType, selectedStatus]);

  const loadMetadata = async () => {
    try {
      const [btData, empData] = await Promise.all([
        businessTypeApi.getAll(),
        employeeApi.getAll().catch(() => []),
      ]);
      setBusinessTypes(btData || []);
      setEmployees(empData || []);
    } catch (err) {
      console.error('Failed to load metadata:', err);
    }
  };

  const loadFulfillments = async () => {
    try {
      setIsLoading(true);
      const params = { page: 0, size: 50 };
      if (selectedBusinessType !== 'ALL') params.businessTypeCode = selectedBusinessType;
      if (selectedStatus !== 'ALL') params.status = selectedStatus;

      const data = await fulfillmentApi.getAll(params);
      setFulfillments(data?.items || []);
    } catch (err) {
      console.error('Failed to load fulfillments:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const openStatusModal = (f) => {
    setSelectedFulfillment(f);
    setStatusForm({
      status: f.fulfillmentMode === 'DELIVERY' ? 'COMPLETED' : 'READY_FOR_PICKUP',
      returnableItemsCollected: 0,
      failureReason: '',
      notes: '',
    });
    setIsStatusModalOpen(true);
  };

  const handleUpdateStatus = async (e) => {
    e.preventDefault();
    if (!selectedFulfillment) return;
    try {
      setIsSubmitting(true);
      await fulfillmentApi.updateStatus(
        selectedFulfillment.id,
        statusForm.status,
        statusForm.failureReason || null,
        Number(statusForm.returnableItemsCollected) || null,
        statusForm.notes || null
      );
      setIsStatusModalOpen(false);
      await loadFulfillments();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openAssignModal = (f) => {
    setSelectedFulfillment(f);
    setAssignedEmployeeId(f.assignedUserId || '');
    setIsAssignModalOpen(true);
  };

  const handleAssignEmployee = async (e) => {
    e.preventDefault();
    if (!selectedFulfillment || !assignedEmployeeId) return;
    try {
      setIsSubmitting(true);
      await fulfillmentApi.assignEmployee(selectedFulfillment.id, assignedEmployeeId);
      setIsAssignModalOpen(false);
      await loadFulfillments();
    } catch (err) {
      alert('Failed to assign employee: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Fulfillments & Deliveries</h2>
          <p className="text-sm text-gray-500">
            Track order fulfillment lifecycle: walk-in pickups, routes, dispatch, and container collection
          </p>
        </div>
      </div>

      {/* Filter Toolbar */}
      <div className="bg-white p-4 rounded-xl border border-gray-100 shadow-sm flex flex-wrap gap-4 items-center">
        <div className="flex items-center space-x-2">
          <Filter className="w-4 h-4 text-gray-400" />
          <span className="text-xs font-semibold text-gray-600 uppercase">Business Type:</span>
          <select
            value={selectedBusinessType}
            onChange={(e) => setSelectedBusinessType(e.target.value)}
            className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm bg-gray-50 font-medium"
          >
            <option value="ALL">All Business Types</option>
            {businessTypes.map((bt) => (
              <option key={bt.code} value={bt.code}>
                {bt.displayName} ({bt.code})
              </option>
            ))}
          </select>
        </div>

        <div className="flex items-center space-x-2">
          <span className="text-xs font-semibold text-gray-600 uppercase">Status:</span>
          <select
            value={selectedStatus}
            onChange={(e) => setSelectedStatus(e.target.value)}
            className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm bg-gray-50 font-medium"
          >
            {FULFILLMENT_STATUSES.map((st) => (
              <option key={st} value={st}>
                {st}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading fulfillments..." />
        ) : fulfillments.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No fulfillment records found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Order / Business</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Mode</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer & Address</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Assigned To</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {fulfillments.map((f) => (
                  <tr key={f.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <span className="text-sm font-bold text-gray-900 font-mono">{f.orderNumber || f.orderId}</span>
                        <div className="mt-0.5">
                          <span className="text-[10px] font-medium uppercase px-2 py-0.5 rounded bg-indigo-50 text-indigo-700">
                            {f.businessTypeCode || 'ORDER_DELIVERY'}
                          </span>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="text-xs font-semibold text-slate-700">
                        {f.fulfillmentMode}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-medium text-gray-900">{f.customerId}</p>
                        <p className="text-xs text-gray-500 max-w-xs truncate">{f.deliveryAddress || 'Self Pickup / Counter'}</p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      {f.assignedUserId ? (
                        <span className="inline-flex items-center text-emerald-700 font-medium">
                          <UserCheck className="w-3.5 h-3.5 mr-1 text-emerald-600" />
                          {f.assignedUserId}
                        </span>
                      ) : (
                        <span className="text-amber-600 italic">Unassigned</span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={f.status} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      <button
                        onClick={() => openAssignModal(f)}
                        className="px-2.5 py-1 border border-gray-300 rounded text-xs font-medium text-gray-700 hover:bg-gray-100"
                      >
                        Assign
                      </button>
                      <button
                        onClick={() => openStatusModal(f)}
                        className="px-2.5 py-1 bg-indigo-50 text-indigo-700 rounded text-xs font-semibold hover:bg-indigo-100"
                      >
                        Update
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Update Status Modal */}
      <Modal isOpen={isStatusModalOpen} onClose={() => setIsStatusModalOpen(false)} title="Update Fulfillment Status">
        <form onSubmit={handleUpdateStatus} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Target Status *</label>
            <select
              value={statusForm.status}
              onChange={(e) => setStatusForm({ ...statusForm, status: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-medium"
            >
              <option value="SCHEDULED">SCHEDULED</option>
              <option value="OUT_FOR_DELIVERY">OUT_FOR_DELIVERY</option>
              <option value="READY_FOR_PICKUP">READY_FOR_PICKUP</option>
              <option value="COMPLETED">COMPLETED</option>
              <option value="FAILED">FAILED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>
          </div>

          {statusForm.status === 'COMPLETED' && (
            <div className="p-3 bg-amber-50 rounded-lg border border-amber-200">
              <label className="block text-xs font-bold text-amber-900 uppercase">
                Returnable Containers / Items Collected
              </label>
              <input
                type="number"
                min={0}
                value={statusForm.returnableItemsCollected}
                onChange={(e) => setStatusForm({ ...statusForm, returnableItemsCollected: e.target.value })}
                placeholder="e.g. 2 cans, 1 crate"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm bg-white"
              />
              <p className="text-[11px] text-amber-800 mt-1">
                Any empty cans or crates collected will automatically credit the customer's returnable asset ledger.
              </p>
            </div>
          )}

          {statusForm.status === 'FAILED' && (
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Failure Reason</label>
              <input
                type="text"
                required
                value={statusForm.failureReason}
                onChange={(e) => setStatusForm({ ...statusForm, failureReason: e.target.value })}
                placeholder="Customer unavailable, gate locked, etc."
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          )}

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Notes</label>
            <textarea
              rows={2}
              value={statusForm.notes}
              onChange={(e) => setStatusForm({ ...statusForm, notes: e.target.value })}
              placeholder="Fulfillment or delivery notes"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsStatusModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Updating...' : 'Update Status'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Assign Employee Modal */}
      <Modal isOpen={isAssignModalOpen} onClose={() => setIsAssignModalOpen(false)} title="Assign Technician / Delivery Driver">
        <form onSubmit={handleAssignEmployee} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Select Employee *</label>
            <select
              required
              value={assignedEmployeeId}
              onChange={(e) => setAssignedEmployeeId(e.target.value)}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-medium"
            >
              <option value="">-- Choose Staff Member --</option>
              {employees.map((emp) => (
                <option key={emp.id} value={emp.id}>
                  {emp.firstName} {emp.lastName} ({emp.role})
                </option>
              ))}
            </select>
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsAssignModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting || !assignedEmployeeId}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Assigning...' : 'Assign Staff'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
