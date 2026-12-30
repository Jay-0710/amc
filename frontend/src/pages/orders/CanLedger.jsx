import React, { useState, useEffect } from 'react';
import { waterDeliveryApi, customerApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { RotateCcw, Search, Eye, AlertCircle } from 'lucide-react';

export const CanLedger = () => {
  const [customers, setCustomers] = useState([]);
  const [balances, setBalances] = useState({});
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  // Transactions modal
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isLoadingTx, setIsLoadingTx] = useState(false);

  useEffect(() => {
    loadLedger();
  }, []);

  const loadLedger = async () => {
    try {
      setIsLoading(true);
      const custRes = await customerApi.getAll({ page: 0, size: 100 });
      const custList = custRes?.items || [];
      setCustomers(custList);

      // Fetch balances in parallel for top customers
      const balMap = {};
      await Promise.all(
        custList.map(async (c) => {
          try {
            const b = await waterDeliveryApi.getCanBalance(c.id);
            balMap[c.id] = b || 0;
          } catch (e) {
            balMap[c.id] = 0;
          }
        })
      );
      setBalances(balMap);
    } catch (err) {
      console.error('Failed to load can ledger:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const openCustomerTransactions = async (c) => {
    setSelectedCustomer(c);
    setIsModalOpen(true);
    setIsLoadingTx(true);
    try {
      const data = await waterDeliveryApi.getCanTransactions(c.id);
      setTransactions(data || []);
    } catch (err) {
      alert('Failed to load transaction history: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsLoadingTx(false);
    }
  };

  const filtered = customers.filter(
    (c) =>
      c.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.phone?.includes(searchTerm)
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Empty Can Container Ledger</h2>
          <p className="text-sm text-gray-500">
            Strict container accounting: track circulating 20L jars, customer holdings, and audit logs
          </p>
        </div>

        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search customers..."
            className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading container accounts..." />
        ) : filtered.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No customer container accounts found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Contact</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Outstanding Cans</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filtered.map((c) => {
                  const bal = balances[c.id] || 0;
                  return (
                    <tr key={c.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center space-x-3">
                          <div className="w-8 h-8 rounded-lg bg-teal-50 text-teal-700 flex items-center justify-center font-bold">
                            <RotateCcw className="w-4 h-4" />
                          </div>
                          <div>
                            <p className="text-sm font-semibold text-gray-900">{c.name}</p>
                            <p className="text-xs text-gray-400">ID: {c.id}</p>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                        {c.phone || c.email || '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span
                          className={`text-base font-bold ${
                            bal > 5 ? 'text-rose-600' : bal > 0 ? 'text-amber-600' : 'text-emerald-600'
                          }`}
                        >
                          {bal} cans
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        {bal > 5 ? (
                          <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-rose-100 text-rose-800 border border-rose-200">
                            High Overdue Cans
                          </span>
                        ) : bal > 0 ? (
                          <span className="px-2.5 py-0.5 rounded-full text-xs font-medium bg-amber-100 text-amber-800 border border-amber-200">
                            Active Bottles Held
                          </span>
                        ) : (
                          <span className="px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-800 border border-emerald-200">
                            All Cans Returned
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
                        <button
                          onClick={() => openCustomerTransactions(c)}
                          title="View Can Audit Trail"
                          className="p-1.5 rounded-lg text-teal-600 hover:bg-teal-50"
                        >
                          <Eye className="w-4 h-4" />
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

      {/* Customer Can Transactions Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={`Can Inventory History: ${selectedCustomer?.name}`}
        maxWidth="max-w-xl"
      >
        <div className="space-y-4">
          {isLoadingTx ? (
            <LoadingSpinner message="Loading audit history..." />
          ) : transactions.length === 0 ? (
            <p className="text-sm text-gray-500 text-center py-6">No bottle transactions logged for this client.</p>
          ) : (
            <div className="border rounded-lg overflow-hidden max-h-72 overflow-y-auto">
              <table className="min-w-full divide-y divide-gray-200 text-xs">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-3 py-2 text-left font-semibold text-gray-500">Date</th>
                    <th className="px-3 py-2 text-left font-semibold text-gray-500">Type</th>
                    <th className="px-3 py-2 text-right font-semibold text-gray-500">Delivered</th>
                    <th className="px-3 py-2 text-right font-semibold text-gray-500">Returned</th>
                    <th className="px-3 py-2 text-right font-semibold text-gray-500">Balance</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {transactions.map((tx) => (
                    <tr key={tx.id}>
                      <td className="px-3 py-2 text-gray-600">
                        {tx.transactionDate ? new Date(tx.transactionDate).toLocaleDateString() : '-'}
                      </td>
                      <td className="px-3 py-2 font-medium text-gray-800">{tx.transactionType}</td>
                      <td className="px-3 py-2 text-right text-indigo-600 font-semibold">
                        {tx.cansDelivered || 0}
                      </td>
                      <td className="px-3 py-2 text-right text-teal-600 font-semibold">
                        {tx.cansReturned || 0}
                      </td>
                      <td className="px-3 py-2 text-right font-bold text-gray-900">
                        {tx.runningBalance || 0}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <div className="flex justify-end pt-4 border-t border-gray-100">
            <button
              onClick={() => setIsModalOpen(false)}
              className="px-4 py-2 bg-teal-600 text-white rounded-lg text-sm font-medium hover:bg-teal-700"
            >
              Close
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
