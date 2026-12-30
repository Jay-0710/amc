import React, { useState, useEffect } from 'react';
import { amcApi, customerApi, equipmentApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  CalendarCheck,
  Plus,
  Search,
  RotateCw,
  History,
  CheckCircle2,
  AlertTriangle,
} from 'lucide-react';

const CONTRACT_TYPES = ['COMPREHENSIVE', 'NON_COMPREHENSIVE', 'LABOR_ONLY'];

export const AmcContractList = () => {
  const [contracts, setContracts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [equipmentList, setEquipmentList] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  // Modals
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isRenewModalOpen, setIsRenewModalOpen] = useState(false);
  const [isHistoryModalOpen, setIsHistoryModalOpen] = useState(false);
  const [selectedContract, setSelectedContract] = useState(null);
  const [renewalHistory, setRenewalHistory] = useState([]);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Form states
  const [createForm, setCreateForm] = useState({
    customerId: '',
    equipmentId: '',
    contractType: 'COMPREHENSIVE',
    startDate: '',
    endDate: '',
    amount: 3500,
    numberOfVisits: 4,
    coverageDetails: 'All spare parts, compressor repair, quarterly cleaning',
    exclusions: 'Plastic body parts, physical breakage',
    notes: '',
  });

  const [renewForm, setRenewForm] = useState({
    startDate: '',
    endDate: '',
    amount: 3800,
    contractType: 'COMPREHENSIVE',
    notes: 'Annual renewal',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [amcRes, custRes, eqRes] = await Promise.all([
        amcApi.getAll({ page: 0, size: 50 }),
        customerApi.getAll({ page: 0, size: 100 }),
        equipmentApi.getAll({ page: 0, size: 100 }),
      ]);
      setContracts(amcRes?.items || []);
      setCustomers(custRes?.items || []);
      setEquipmentList(eqRes?.items || []);
    } catch (err) {
      console.error('Failed to load AMC contracts:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!createForm.customerId || !createForm.equipmentId) {
      alert('Please select both Customer and Equipment');
      return;
    }
    try {
      setIsSubmitting(true);
      const payload = {
        ...createForm,
        startDate: new Date(createForm.startDate),
        endDate: new Date(createForm.endDate),
        amount: Number(createForm.amount),
        numberOfVisits: Number(createForm.numberOfVisits),
      };
      await amcApi.create(payload);
      setIsCreateModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to create AMC: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openRenewModal = (c) => {
    setSelectedContract(c);
    // Suggest start date as the day after old contract ends
    const oldEnd = c.endDate ? new Date(c.endDate) : new Date();
    const newStart = new Date(oldEnd);
    newStart.setDate(newStart.getDate() + 1);

    const newEnd = new Date(newStart);
    newEnd.setFullYear(newEnd.getFullYear() + 1);

    setRenewForm({
      startDate: newStart.toISOString().split('T')[0],
      endDate: newEnd.toISOString().split('T')[0],
      amount: c.amount || 3500,
      contractType: c.contractType || 'COMPREHENSIVE',
      notes: `Renewal of contract ${c.contractNumber || c.id}`,
    });
    setIsRenewModalOpen(true);
  };

  const handleRenew = async (e) => {
    e.preventDefault();
    if (!selectedContract) return;
    try {
      setIsSubmitting(true);
      await amcApi.renew(selectedContract.id, {
        startDate: new Date(renewForm.startDate),
        endDate: new Date(renewForm.endDate),
        amount: Number(renewForm.amount),
        contractType: renewForm.contractType,
        notes: renewForm.notes,
      });
      setIsRenewModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to renew AMC: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openHistoryModal = async (c) => {
    setSelectedContract(c);
    try {
      const history = await amcApi.getRenewals(c.id);
      setRenewalHistory(history || []);
      setIsHistoryModalOpen(true);
    } catch (err) {
      alert('Failed to fetch renewal chain: ' + (err.response?.data?.message || err.message));
    }
  };

  const getCustomerName = (cId) => {
    const c = customers.find((cust) => cust.id === cId);
    return c ? c.name : cId;
  };

  const getEquipmentName = (eqId) => {
    const eq = equipmentList.find((e) => e.id === eqId);
    return eq ? `${eq.category} - ${eq.brand || ''} ${eq.model || ''}` : eqId;
  };

  const filtered = contracts.filter(
    (c) =>
      c.contractNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.contractType?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.id?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Annual Maintenance Contracts (AMC)</h2>
          <p className="text-sm text-gray-500">
            Manage recurring service agreements, scheduled visits, and non-destructive renewal chains
          </p>
        </div>

        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <div className="relative flex-1 sm:w-64">
            <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search contracts..."
              className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
          <button
            onClick={() => setIsCreateModalOpen(true)}
            className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
          >
            <Plus className="w-4 h-4" />
            <span>Create AMC</span>
          </button>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading AMC contracts..." />
        ) : filtered.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No AMC contracts found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Contract No</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer & Equipment</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Period</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Visits</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Amount</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filtered.map((c) => (
                  <tr key={c.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-2">
                        <span className="font-mono text-sm font-bold text-indigo-600">
                          {c.contractNumber || c.id?.substring(0, 8)}
                        </span>
                        {c.previousContractId && (
                          <span className="text-xs px-1.5 py-0.5 rounded bg-amber-50 text-amber-700 border border-amber-200">
                            Renewed
                          </span>
                        )}
                      </div>
                      <p className="text-xs text-gray-500">{c.contractType}</p>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <p className="text-sm font-semibold text-gray-900">{getCustomerName(c.customerId)}</p>
                      <p className="text-xs text-gray-500">{getEquipmentName(c.equipmentId)}</p>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      <div>
                        {c.startDate ? new Date(c.startDate).toLocaleDateString() : '-'} to{' '}
                        {c.endDate ? new Date(c.endDate).toLocaleDateString() : '-'}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-700">
                      <span className="font-semibold text-indigo-600">
                        {c.completedVisits || 0}
                      </span>{' '}
                      / {c.numberOfVisits || 4} done
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-bold text-gray-900">
                      ₹{(c.amount || 0).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={c.status || 'ACTIVE'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      <button
                        onClick={() => openRenewModal(c)}
                        title="Renew Contract (Non-destructive)"
                        className="p-1.5 rounded-lg text-emerald-600 hover:bg-emerald-50"
                      >
                        <RotateCw className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => openHistoryModal(c)}
                        title="View Renewal Chain"
                        className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                      >
                        <History className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Create AMC Modal */}
      <Modal isOpen={isCreateModalOpen} onClose={() => setIsCreateModalOpen(false)} title="New AMC Contract" maxWidth="max-w-xl">
        <form onSubmit={handleCreate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Customer *</label>
              <select
                required
                value={createForm.customerId}
                onChange={(e) => setCreateForm({ ...createForm, customerId: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="">Select customer</option>
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.phone})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Equipment *</label>
              <select
                required
                value={createForm.equipmentId}
                onChange={(e) => setCreateForm({ ...createForm, equipmentId: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="">Select equipment</option>
                {equipmentList.map((eq) => (
                  <option key={eq.id} value={eq.id}>
                    {eq.category} - {eq.brand} {eq.model}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Contract Type</label>
              <select
                value={createForm.contractType}
                onChange={(e) => setCreateForm({ ...createForm, contractType: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                {CONTRACT_TYPES.map((t) => (
                  <option key={t} value={t}>
                    {t.replace(/_/g, ' ')}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Number of Free Visits</label>
              <input
                type="number"
                min={1}
                required
                value={createForm.numberOfVisits}
                onChange={(e) => setCreateForm({ ...createForm, numberOfVisits: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Start Date *</label>
              <input
                type="date"
                required
                value={createForm.startDate}
                onChange={(e) => setCreateForm({ ...createForm, startDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">End Date *</label>
              <input
                type="date"
                required
                value={createForm.endDate}
                onChange={(e) => setCreateForm({ ...createForm, endDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Contract Amount (₹) *</label>
            <input
              type="number"
              min={1}
              required
              value={createForm.amount}
              onChange={(e) => setCreateForm({ ...createForm, amount: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Coverage Scope</label>
            <textarea
              rows={2}
              value={createForm.coverageDetails}
              onChange={(e) => setCreateForm({ ...createForm, coverageDetails: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsCreateModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Saving...' : 'Create Contract'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Renew AMC Modal */}
      <Modal isOpen={isRenewModalOpen} onClose={() => setIsRenewModalOpen(false)} title="Renew AMC Contract (Non-destructive)">
        <form onSubmit={handleRenew} className="space-y-4">
          <p className="text-sm text-gray-600">
            Renewing preserves the previous contract record and creates a chained successor contract with full audit traceability.
          </p>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">New Start Date</label>
              <input
                type="date"
                required
                value={renewForm.startDate}
                onChange={(e) => setRenewForm({ ...renewForm, startDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">New End Date</label>
              <input
                type="date"
                required
                value={renewForm.endDate}
                onChange={(e) => setRenewForm({ ...renewForm, endDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">New Contract Amount (₹)</label>
            <input
              type="number"
              min={1}
              required
              value={renewForm.amount}
              onChange={(e) => setRenewForm({ ...renewForm, amount: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Renewal Notes</label>
            <textarea
              rows={2}
              value={renewForm.notes}
              onChange={(e) => setRenewForm({ ...renewForm, notes: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsRenewModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Renewing...' : 'Confirm Renewal'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Renewal History Modal */}
      <Modal isOpen={isHistoryModalOpen} onClose={() => setIsHistoryModalOpen(false)} title="Renewal Contract Chain">
        <div className="space-y-4">
          <p className="text-sm text-gray-600">
            Complete lineage for contract {selectedContract?.contractNumber || selectedContract?.id}:
          </p>

          <div className="space-y-3">
            {renewalHistory.length === 0 ? (
              <p className="text-sm text-gray-400">No renewals chained to this contract.</p>
            ) : (
              renewalHistory.map((item, idx) => (
                <div key={item.id} className="p-3 border rounded-lg bg-gray-50 flex items-center justify-between">
                  <div>
                    <span className="font-mono text-xs font-bold text-indigo-600">
                      {item.contractNumber || item.id}
                    </span>
                    <p className="text-xs text-gray-500">
                      {new Date(item.startDate).toLocaleDateString()} - {new Date(item.endDate).toLocaleDateString()}
                    </p>
                  </div>
                  <span className="text-sm font-bold text-gray-900">₹{(item.amount || 0).toLocaleString()}</span>
                </div>
              ))
            )}
          </div>

          <div className="flex justify-end pt-4 border-t border-gray-100">
            <button
              onClick={() => setIsHistoryModalOpen(false)}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700"
            >
              Close
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
