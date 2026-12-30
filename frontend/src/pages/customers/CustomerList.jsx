import React, { useState, useEffect } from 'react';
import { customerApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Users,
  Plus,
  Search,
  Phone,
  Mail,
  MapPin,
  CreditCard,
  FileSpreadsheet,
  Download,
  Upload,
  History,
  Wrench,
  CalendarCheck,
} from 'lucide-react';
import { Link } from 'react-router-dom';

export const CustomerList = () => {
  const [customers, setCustomers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isImportModalOpen, setIsImportModalOpen] = useState(false);
  const [isHistoryModalOpen, setIsHistoryModalOpen] = useState(false);
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [customerHistory, setCustomerHistory] = useState(null);
  const [historyLoading, setHistoryLoading] = useState(false);

  const [formData, setFormData] = useState({
    name: '',
    phone: '',
    alternatePhone: '',
    email: '',
    address: '',
    city: '',
    state: '',
    pincode: '',
    notes: '',
  });

  const [importFile, setImportFile] = useState(null);
  const [importResult, setImportResult] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadCustomers();
  }, []);

  const loadCustomers = async () => {
    try {
      setIsLoading(true);
      const data = await customerApi.getAll({ page: 0, size: 100 });
      setCustomers(data?.items || []);
    } catch (err) {
      console.error('Failed to load customers:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      await customerApi.create(formData);
      setIsModalOpen(false);
      setFormData({
        name: '',
        phone: '',
        alternatePhone: '',
        email: '',
        address: '',
        city: '',
        state: '',
        pincode: '',
        notes: '',
      });
      await loadCustomers();
    } catch (err) {
      alert('Failed to create customer: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDownloadTemplate = async () => {
    try {
      await customerApi.downloadTemplate();
    } catch (err) {
      alert('Failed to download template: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleImportExcel = async (e) => {
    e.preventDefault();
    if (!importFile) {
      alert('Please select an Excel file (.xlsx) to import');
      return;
    }
    try {
      setIsSubmitting(true);
      const result = await customerApi.importExcel(importFile);
      setImportResult(result);
      await loadCustomers();
    } catch (err) {
      alert('Failed to import Excel: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openHistoryModal = async (c) => {
    setSelectedCustomer(c);
    setIsHistoryModalOpen(true);
    setHistoryLoading(true);
    try {
      const hist = await customerApi.getHistory(c.id);
      setCustomerHistory(hist);
    } catch (err) {
      console.error('Failed to load customer history:', err);
      setCustomerHistory(null);
    } finally {
      setHistoryLoading(false);
    }
  };

  const filtered = customers.filter(
    (c) =>
      c.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.phone?.includes(searchTerm) ||
      c.email?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Customers</h2>
          <p className="text-sm text-gray-500">Manage client directory, bulk Excel onboarding, and service histories</p>
        </div>

        <div className="flex flex-wrap items-center gap-2 w-full sm:w-auto">
          <div className="relative flex-1 sm:w-64">
            <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search customers..."
              className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>

          <button
            onClick={handleDownloadTemplate}
            title="Download Excel Import Template"
            className="flex items-center space-x-1.5 px-3 py-2 border border-gray-300 bg-white text-gray-700 rounded-lg text-sm font-medium hover:bg-gray-50 transition"
          >
            <Download className="w-4 h-4 text-gray-500" />
            <span className="hidden md:inline">Template</span>
          </button>

          <button
            onClick={() => {
              setImportFile(null);
              setImportResult(null);
              setIsImportModalOpen(true);
            }}
            title="Import Customers from Excel (.xlsx)"
            className="flex items-center space-x-1.5 px-3 py-2 border border-emerald-300 bg-emerald-50 text-emerald-800 rounded-lg text-sm font-medium hover:bg-emerald-100 transition"
          >
            <Upload className="w-4 h-4 text-emerald-600" />
            <span>Import Excel</span>
          </button>

          <button
            onClick={() => setIsModalOpen(true)}
            className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
          >
            <Plus className="w-4 h-4" />
            <span>Add Customer</span>
          </button>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading customer directory..." />
        ) : filtered.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No customers found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Name</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Contact</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Location</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Notes</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filtered.map((c) => (
                  <tr key={c.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-3">
                        <div className="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center text-xs">
                          {c.name?.charAt(0).toUpperCase()}
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-gray-900">{c.name}</p>
                          <p className="text-xs text-gray-400">ID: {c.id}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-xs text-gray-700 space-y-0.5">
                        <div className="flex items-center space-x-1">
                          <Phone className="w-3.5 h-3.5 text-gray-400" />
                          <span>{c.phone}</span>
                        </div>
                        {c.email && (
                          <div className="flex items-center space-x-1">
                            <Mail className="w-3.5 h-3.5 text-gray-400" />
                            <span>{c.email}</span>
                          </div>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      <div className="flex items-center space-x-1">
                        <MapPin className="w-3.5 h-3.5 text-gray-400 flex-shrink-0" />
                        <span className="truncate max-w-xs">{c.address ? `${c.address}, ${c.city || ''}` : c.city || '-'}</span>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-500 truncate max-w-xs">
                      {c.notes || '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      <button
                        onClick={() => openHistoryModal(c)}
                        title="View Equipment & Service History"
                        className="p-1.5 inline-block text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded"
                      >
                        <History className="w-4 h-4" />
                      </button>
                      <Link
                        to={`/app/billing?customerId=${c.id}`}
                        title="View Financial Ledger"
                        className="p-1.5 inline-block text-indigo-600 hover:bg-indigo-50 rounded"
                      >
                        <CreditCard className="w-4 h-4" />
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Add Customer Modal */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Add New Customer">
        <form onSubmit={handleCreate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Customer Name *</label>
              <input
                type="text"
                required
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="Ramesh Sharma"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Phone Number *</label>
              <input
                type="tel"
                required
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                placeholder="+91 9876543210"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Alternate Phone</label>
              <input
                type="tel"
                value={formData.alternatePhone}
                onChange={(e) => setFormData({ ...formData, alternatePhone: e.target.value })}
                placeholder="+91 9123456780"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Email Address</label>
              <input
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                placeholder="ramesh@example.com"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Address / Street</label>
            <input
              type="text"
              value={formData.address}
              onChange={(e) => setFormData({ ...formData, address: e.target.value })}
              placeholder="Flat 402, Sunshine Apts"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="grid grid-cols-3 gap-2">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">City</label>
              <input
                type="text"
                value={formData.city}
                onChange={(e) => setFormData({ ...formData, city: e.target.value })}
                placeholder="Pune"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">State</label>
              <input
                type="text"
                value={formData.state}
                onChange={(e) => setFormData({ ...formData, state: e.target.value })}
                placeholder="Maharashtra"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Pincode</label>
              <input
                type="text"
                value={formData.pincode}
                onChange={(e) => setFormData({ ...formData, pincode: e.target.value })}
                placeholder="411001"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Customer Notes</label>
            <textarea
              rows={2}
              value={formData.notes}
              onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
              placeholder="Prefers morning visits, ring bell twice"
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
              {isSubmitting ? 'Saving...' : 'Add Customer'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Import Excel Modal */}
      <Modal isOpen={isImportModalOpen} onClose={() => setIsImportModalOpen(false)} title="Import Customers from Excel">
        <form onSubmit={handleImportExcel} className="space-y-4">
          <p className="text-sm text-gray-600">
            Upload a spreadsheet (.xlsx) with columns: <strong>Name, Phone, Email, Address, City, State, Pincode, Notes</strong>.
          </p>

          <div className="border-2 border-dashed border-gray-300 rounded-xl p-6 text-center hover:border-emerald-500 transition">
            <FileSpreadsheet className="w-10 h-10 text-emerald-600 mx-auto mb-2" />
            <input
              type="file"
              accept=".xlsx,.xls"
              required
              onChange={(e) => setImportFile(e.target.files[0])}
              className="text-sm text-gray-600 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-semibold file:bg-emerald-50 file:text-emerald-700 hover:file:bg-emerald-100"
            />
            {importFile && (
              <p className="text-xs text-gray-500 mt-2 font-mono">{importFile.name} ({(importFile.size / 1024).toFixed(1)} KB)</p>
            )}
          </div>

          {importResult && (
            <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-lg text-xs space-y-1 text-emerald-900">
              <p className="font-bold">Import Results:</p>
              <p>Total Processed: {importResult.totalRows ?? 0}</p>
              <p>Successfully Created: {importResult.successCount ?? 0}</p>
              {importResult.failedCount > 0 && (
                <p className="text-rose-700 font-semibold">Errors: {importResult.failedCount}</p>
              )}
            </div>
          )}

          <div className="flex justify-between items-center pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={handleDownloadTemplate}
              className="text-xs text-indigo-600 font-semibold hover:underline inline-flex items-center"
            >
              <Download className="w-3.5 h-3.5 mr-1" /> Download Sample Template
            </button>
            <div className="flex space-x-2">
              <button
                type="button"
                onClick={() => setIsImportModalOpen(false)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
              >
                Close
              </button>
              <button
                type="submit"
                disabled={isSubmitting || !importFile}
                className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 disabled:opacity-50"
              >
                {isSubmitting ? 'Importing...' : 'Upload & Import'}
              </button>
            </div>
          </div>
        </form>
      </Modal>

      {/* Customer Equipment & History Modal */}
      <Modal isOpen={isHistoryModalOpen} onClose={() => setIsHistoryModalOpen(false)} title={`Customer Equipment History: ${selectedCustomer?.name}`}>
        <div className="space-y-4 max-h-[75vh] overflow-y-auto pr-1">
          {historyLoading ? (
            <LoadingSpinner message="Fetching equipment history..." />
          ) : !customerHistory ? (
            <p className="text-sm text-gray-500 py-4">No records found for this customer.</p>
          ) : (
            <div className="space-y-4">
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-xs flex justify-between">
                <div>
                  <p className="font-bold text-gray-800">{selectedCustomer?.name}</p>
                  <p className="text-gray-500">{selectedCustomer?.phone}</p>
                </div>
                <div className="text-right">
                  <p className="text-gray-500">Total Equipment: {customerHistory?.equipment?.length || 0}</p>
                </div>
              </div>

              {customerHistory?.equipment && customerHistory.equipment.length > 0 ? (
                <div className="space-y-3">
                  <h4 className="text-xs font-bold uppercase text-gray-700">Registered Equipment</h4>
                  {customerHistory.equipment.map((eq) => (
                    <div key={eq.id} className="p-3 rounded-lg border border-gray-200 bg-white space-y-1 text-xs">
                      <div className="flex justify-between font-semibold text-gray-900">
                        <span>{eq.brand} {eq.model} ({eq.category})</span>
                        <span className="font-mono text-gray-500">{eq.serialNumber || 'No S/N'}</span>
                      </div>
                      <p className="text-gray-500">Location: {eq.location || 'Default'}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-xs text-gray-400">No equipment currently assigned to this customer.</p>
              )}
            </div>
          )}

          <div className="flex justify-end pt-4 border-t border-gray-100">
            <button
              onClick={() => setIsHistoryModalOpen(false)}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700"
            >
              Done
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
