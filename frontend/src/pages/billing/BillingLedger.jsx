import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ledgerApi, customerApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { CreditCard, Plus, Search, IndianRupee, ArrowDownLeft, ArrowUpRight } from 'lucide-react';

const PAYMENT_METHODS = ['CASH', 'UPI', 'CARD', 'BANK_TRANSFER', 'CHEQUE'];

export const BillingLedger = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialCustomerId = searchParams.get('customerId') || '';

  const [customers, setCustomers] = useState([]);
  const [selectedCustomerId, setSelectedCustomerId] = useState(initialCustomerId);
  const [balance, setBalance] = useState(0);
  const [ledgerEntries, setLedgerEntries] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isPaymentModalOpen, setIsPaymentModalOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const [paymentForm, setPaymentForm] = useState({
    amount: '',
    paymentMethod: 'UPI',
    referenceNumber: '',
    notes: 'Payment received against outstanding ledger balance',
  });

  useEffect(() => {
    loadCustomers();
  }, []);

  useEffect(() => {
    if (selectedCustomerId) {
      loadCustomerLedger(selectedCustomerId);
    }
  }, [selectedCustomerId]);

  const loadCustomers = async () => {
    try {
      setIsLoading(true);
      const res = await customerApi.getAll({ page: 0, size: 100 });
      const custList = res?.items || [];
      setCustomers(custList);
      if (!selectedCustomerId && custList.length > 0) {
        setSelectedCustomerId(custList[0].id);
      }
    } catch (err) {
      console.error('Failed to load customers:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const loadCustomerLedger = async (cId) => {
    try {
      setIsLoading(true);
      const [balRes, entriesRes] = await Promise.all([
        ledgerApi.getCustomerBalance(cId),
        ledgerApi.getCustomerLedger(cId, { page: 0, size: 50 }),
      ]);
      setBalance(balRes || 0);
      setLedgerEntries(entriesRes?.items || []);
    } catch (err) {
      console.error('Failed to load ledger:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleRecordPayment = async (e) => {
    e.preventDefault();
    if (!selectedCustomerId || !paymentForm.amount) return;
    try {
      setIsSubmitting(true);
      await ledgerApi.recordPayment(
        selectedCustomerId,
        Number(paymentForm.amount),
        paymentForm.paymentMethod,
        paymentForm.referenceNumber,
        paymentForm.notes
      );
      setIsPaymentModalOpen(false);
      setPaymentForm({
        amount: '',
        paymentMethod: 'UPI',
        referenceNumber: '',
        notes: '',
      });
      await loadCustomerLedger(selectedCustomerId);
    } catch (err) {
      alert('Failed to record payment: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const selectedCustomer = customers.find((c) => c.id === selectedCustomerId);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Customer Financial Ledger</h2>
          <p className="text-sm text-gray-500">
            Real-time accounts receivable, debits, credits, running balances, and payment receipts
          </p>
        </div>

        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <select
            value={selectedCustomerId}
            onChange={(e) => {
              setSelectedCustomerId(e.target.value);
              setSearchParams({ customerId: e.target.value });
            }}
            className="px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium focus:ring-2 focus:ring-indigo-500 bg-white"
          >
            {customers.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name} ({c.phone})
              </option>
            ))}
          </select>

          <button
            onClick={() => setIsPaymentModalOpen(true)}
            disabled={!selectedCustomerId}
            className="flex items-center space-x-2 px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 disabled:opacity-50 transition"
          >
            <Plus className="w-4 h-4" />
            <span>Record Payment</span>
          </button>
        </div>
      </div>

      {/* Balance Summary Card */}
      {selectedCustomer && (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
          <div>
            <h3 className="text-xl font-bold text-gray-900">{selectedCustomer.name}</h3>
            <p className="text-sm text-gray-500">
              {selectedCustomer.phone} • {selectedCustomer.email || 'No email'} • {selectedCustomer.address || 'No address'}
            </p>
          </div>
          <div className="text-right">
            <p className="text-xs font-semibold uppercase tracking-wider text-gray-500">Outstanding Balance</p>
            <p
              className={`text-3xl font-extrabold ${
                balance > 0 ? 'text-rose-600' : balance < 0 ? 'text-teal-600' : 'text-gray-900'
              }`}
            >
              ₹{Math.abs(balance).toLocaleString()}
              <span className="text-sm font-medium ml-1">
                {balance > 0 ? '(Due / Receivable)' : balance < 0 ? '(Advance Credit)' : '(Settled)'}
              </span>
            </p>
          </div>
        </div>
      )}

      {/* Ledger Entries Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading customer statements..." />
        ) : ledgerEntries.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No transactions recorded for this customer.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Date</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Reference / Source</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Type & Description</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Debit (₹)</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Credit (₹)</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Running Balance (₹)</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {ledgerEntries.map((entry) => (
                  <tr key={entry.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      {entry.entryDate ? new Date(entry.entryDate).toLocaleDateString() : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap font-mono text-xs text-gray-700">
                      {entry.referenceNumber || entry.sourceId || '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-2">
                        {entry.transactionType === 'DEBIT' ? (
                          <span className="p-1 rounded bg-rose-50 text-rose-600">
                            <ArrowUpRight className="w-3.5 h-3.5" />
                          </span>
                        ) : (
                          <span className="p-1 rounded bg-emerald-50 text-emerald-600">
                            <ArrowDownLeft className="w-3.5 h-3.5" />
                          </span>
                        )}
                        <div>
                          <p className="text-sm font-medium text-gray-900">{entry.description || entry.sourceType}</p>
                          <p className="text-xs text-gray-400">{entry.sourceType}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right font-medium text-rose-600 text-sm">
                      {entry.transactionType === 'DEBIT' ? `₹${(entry.amount || 0).toLocaleString()}` : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right font-medium text-emerald-600 text-sm">
                      {entry.transactionType === 'CREDIT' ? `₹${(entry.amount || 0).toLocaleString()}` : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right font-bold text-gray-900 text-sm">
                      ₹{(entry.runningBalance || 0).toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Record Payment Modal */}
      <Modal isOpen={isPaymentModalOpen} onClose={() => setIsPaymentModalOpen(false)} title="Record Customer Payment">
        <form onSubmit={handleRecordPayment} className="space-y-4">
          <p className="text-sm text-gray-600">
            Post an immediate credit entry to {selectedCustomer?.name}'s account statement.
          </p>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Amount (₹) *</label>
              <input
                type="number"
                min={1}
                required
                value={paymentForm.amount}
                onChange={(e) => setPaymentForm({ ...paymentForm, amount: e.target.value })}
                placeholder="1000"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Payment Method</label>
              <select
                value={paymentForm.paymentMethod}
                onChange={(e) => setPaymentForm({ ...paymentForm, paymentMethod: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                {PAYMENT_METHODS.map((pm) => (
                  <option key={pm} value={pm}>
                    {pm}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Reference / Transaction ID</label>
            <input
              type="text"
              value={paymentForm.referenceNumber}
              onChange={(e) => setPaymentForm({ ...paymentForm, referenceNumber: e.target.value })}
              placeholder="UPI/123456789 or Cheque #8872"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Remarks / Notes</label>
            <textarea
              rows={2}
              value={paymentForm.notes}
              onChange={(e) => setPaymentForm({ ...paymentForm, notes: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsPaymentModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Recording...' : 'Post Credit Receipt'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
