import React, { useState, useEffect } from 'react';
import { returnableApi, customerApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Box, RotateCcw, Search, Eye, AlertCircle, Plus, CheckCircle2 } from 'lucide-react';

const ASSET_TYPES = [
  { code: '20L_WATER_CAN', label: '20L Mineral Water Can' },
  { code: 'GLASS_MILK_BOTTLE', label: 'Glass Milk Bottle / Crate' },
  { code: 'TIFFIN_BOX_3_TIER', label: '3-Tier Stainless Steel Tiffin' },
  { code: 'LAUNDRY_HAMPER', label: 'Heavy-Duty Laundry Hamper' },
];

export const ReturnableTracker = () => {
  const [customers, setCustomers] = useState([]);
  const [balances, setBalances] = useState({});
  const [selectedAssetType, setSelectedAssetType] = useState('20L_WATER_CAN');
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  // Audit modal
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [ledgerEntries, setLedgerEntries] = useState([]);
  const [isLedgerModalOpen, setIsLedgerModalOpen] = useState(false);
  const [isLoadingLedger, setIsLoadingLedger] = useState(false);

  // Return modal
  const [isReturnModalOpen, setIsReturnModalOpen] = useState(false);
  const [returnQuantity, setReturnQuantity] = useState(1);
  const [returnNotes, setReturnNotes] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadLedgerData();
  }, [selectedAssetType]);

  const loadLedgerData = async () => {
    try {
      setIsLoading(true);
      const custRes = await customerApi.getAll({ page: 0, size: 100 });
      const custList = custRes?.items || [];
      setCustomers(custList);

      // Fetch outstanding balances for all customers for selected asset type
      const balMap = {};
      await Promise.all(
        custList.map(async (c) => {
          try {
            const b = await returnableApi.getBalance(c.id, selectedAssetType);
            balMap[c.id] = b?.outstandingBalance || 0;
          } catch (e) {
            balMap[c.id] = 0;
          }
        })
      );
      setBalances(balMap);
    } catch (err) {
      console.error('Failed to load returnable container ledger:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const openCustomerLedger = async (c) => {
    setSelectedCustomer(c);
    setIsLedgerModalOpen(true);
    setIsLoadingLedger(true);
    try {
      const res = await returnableApi.getLedger(c.id, {
        assetType: selectedAssetType,
        page: 0,
        size: 50,
      });
      setLedgerEntries(res?.items || []);
    } catch (err) {
      alert('Failed to load transaction history: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsLoadingLedger(false);
    }
  };

  const openReturnModal = (c) => {
    setSelectedCustomer(c);
    setReturnQuantity(balances[c.id] > 0 ? balances[c.id] : 1);
    setReturnNotes('');
    setIsReturnModalOpen(true);
  };

  const handleRecordReturn = async (e) => {
    e.preventDefault();
    if (!selectedCustomer) return;
    try {
      setIsSubmitting(true);
      await returnableApi.recordReturn(
        selectedCustomer.id,
        selectedAssetType,
        Number(returnQuantity),
        returnNotes || 'Direct customer return logged at counter'
      );
      setIsReturnModalOpen(false);
      await loadLedgerData();
    } catch (err) {
      alert('Failed to record asset return: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const filteredCustomers = customers.filter(
    (c) =>
      c.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.phone?.includes(searchTerm) ||
      c.customerCode?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const totalOutstanding = Object.values(balances).reduce((acc, curr) => acc + (curr || 0), 0);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Returnable Container & Asset Tracker</h2>
          <p className="text-sm text-gray-500">
            Track reusable asset inventory held with customers (water cans, crates, glass bottles, tiffin boxes)
          </p>
        </div>

        {/* Total Outstanding Metric */}
        <div className="bg-amber-50 border border-amber-200 rounded-xl px-4 py-2.5 flex items-center space-x-3">
          <div className="w-10 h-10 rounded-lg bg-amber-100 text-amber-700 flex items-center justify-center">
            <Box className="w-5 h-5" />
          </div>
          <div>
            <p className="text-xs font-semibold text-amber-900 uppercase">Total Assets in Field</p>
            <p className="text-xl font-bold text-amber-950">{totalOutstanding} units</p>
          </div>
        </div>
      </div>

      {/* Toolbar */}
      <div className="bg-white p-4 rounded-xl border border-gray-100 shadow-sm flex flex-col sm:flex-row gap-4 justify-between items-start sm:items-center">
        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <span className="text-xs font-bold text-gray-700 uppercase">Asset Type:</span>
          <select
            value={selectedAssetType}
            onChange={(e) => setSelectedAssetType(e.target.value)}
            className="px-3 py-2 border border-gray-300 rounded-lg text-sm bg-gray-50 font-semibold text-indigo-900"
          >
            {ASSET_TYPES.map((a) => (
              <option key={a.code} value={a.code}>
                {a.label} ({a.code})
              </option>
            ))}
          </select>
        </div>

        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search customer name or phone..."
            className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Calculating asset ledger balances..." />
        ) : filteredCustomers.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No customers found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Phone & Address</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Outstanding Holding</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredCustomers.map((c) => {
                  const bal = balances[c.id] || 0;
                  return (
                    <tr key={c.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center space-x-3">
                          <div className="w-8 h-8 rounded-full bg-slate-100 flex items-center justify-center text-xs font-bold text-slate-700">
                            {c.name?.charAt(0) || 'C'}
                          </div>
                          <div>
                            <p className="text-sm font-semibold text-gray-900">{c.name}</p>
                            <p className="text-xs text-gray-400 font-mono">{c.customerCode || c.id}</p>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <p className="text-sm text-gray-800">{c.phone || '-'}</p>
                        <p className="text-xs text-gray-500 max-w-xs truncate">{c.address || '-'}</p>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        {bal > 0 ? (
                          <span className="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-bold bg-amber-100 text-amber-800 border border-amber-300">
                            <AlertCircle className="w-3.5 h-3.5 mr-1 text-amber-700" />
                            {bal} container(s) pending
                          </span>
                        ) : (
                          <span className="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700 border border-emerald-200">
                            <CheckCircle2 className="w-3.5 h-3.5 mr-1 text-emerald-600" />
                            0 outstanding
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                        <button
                          onClick={() => openReturnModal(c)}
                          className="px-3 py-1 bg-amber-50 text-amber-800 border border-amber-200 rounded text-xs font-semibold hover:bg-amber-100 transition"
                        >
                          Record Return
                        </button>
                        <button
                          onClick={() => openCustomerLedger(c)}
                          className="px-3 py-1 bg-slate-50 text-slate-700 border border-slate-200 rounded text-xs font-medium hover:bg-slate-100 transition inline-flex items-center"
                        >
                          <Eye className="w-3.5 h-3.5 mr-1 text-slate-500" />
                          Ledger
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Record Return Modal */}
      <Modal
        isOpen={isReturnModalOpen}
        onClose={() => setIsReturnModalOpen(false)}
        title={`Record Return: ${selectedCustomer?.name || ''}`}
      >
        <form onSubmit={handleRecordReturn} className="space-y-4">
          <div className="p-3 bg-slate-50 rounded-lg text-sm text-slate-700">
            <p>
              <strong>Asset:</strong> {selectedAssetType}
            </p>
            <p className="mt-1">
              <strong>Current Outstanding Holding:</strong> {balances[selectedCustomer?.id] || 0} units
            </p>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Quantity Returned *</label>
            <input
              type="number"
              min={1}
              required
              value={returnQuantity}
              onChange={(e) => setReturnQuantity(e.target.value)}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-bold text-gray-900"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Notes</label>
            <textarea
              rows={2}
              value={returnNotes}
              onChange={(e) => setReturnNotes(e.target.value)}
              placeholder="Returned in good condition, inspected by staff"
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
              className="px-4 py-2 bg-amber-600 text-white rounded-lg text-sm font-medium hover:bg-amber-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Recording...' : 'Confirm Return'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Customer Asset Ledger Audit Trail Modal */}
      <Modal
        isOpen={isLedgerModalOpen}
        onClose={() => setIsLedgerModalOpen(false)}
        title={`Asset Ledger Trail: ${selectedCustomer?.name || ''}`}
      >
        <div className="space-y-4 max-h-[70vh] overflow-y-auto">
          {isLoadingLedger ? (
            <LoadingSpinner message="Loading asset history..." />
          ) : ledgerEntries.length === 0 ? (
            <div className="text-center py-8 text-gray-500">No transaction records found for this asset type.</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-2 text-left text-xs font-semibold text-gray-500 uppercase">Date</th>
                    <th className="px-4 py-2 text-left text-xs font-semibold text-gray-500 uppercase">Type</th>
                    <th className="px-4 py-2 text-center text-xs font-semibold text-gray-500 uppercase">Issued</th>
                    <th className="px-4 py-2 text-center text-xs font-semibold text-gray-500 uppercase">Returned</th>
                    <th className="px-4 py-2 text-right text-xs font-semibold text-gray-500 uppercase">Balance</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {ledgerEntries.map((tx) => (
                    <tr key={tx.id || tx._id} className="text-xs">
                      <td className="px-4 py-2.5 text-gray-600">
                        {tx.transactionDate ? new Date(tx.transactionDate).toLocaleDateString() : '-'}
                      </td>
                      <td className="px-4 py-2.5">
                        <span
                          className={`px-2 py-0.5 rounded font-bold text-[10px] ${
                            tx.transactionType === 'ISSUED'
                              ? 'bg-amber-100 text-amber-800'
                              : 'bg-emerald-100 text-emerald-800'
                          }`}
                        >
                          {tx.transactionType}
                        </span>
                      </td>
                      <td className="px-4 py-2.5 text-center text-amber-700 font-bold">
                        {tx.quantityIssued > 0 ? `+${tx.quantityIssued}` : '-'}
                      </td>
                      <td className="px-4 py-2.5 text-center text-emerald-700 font-bold">
                        {tx.quantityReturned > 0 ? `-${tx.quantityReturned}` : '-'}
                      </td>
                      <td className="px-4 py-2.5 text-right font-black text-gray-900">{tx.runningBalance}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <div className="flex justify-end pt-3 border-t border-gray-100">
            <button
              onClick={() => setIsLedgerModalOpen(false)}
              className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg text-sm font-medium hover:bg-gray-200"
            >
              Close
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
