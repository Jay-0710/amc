import React, { useState, useEffect } from 'react';
import { employeeApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { StatusBadge } from '../../components/common/StatusBadge';
import { UserCheck, Plus, Shield, Power } from 'lucide-react';

const AVAILABLE_PERMISSIONS = [
  { code: 'CUSTOMER_VIEW', label: 'View Customers' },
  { code: 'CUSTOMER_CREATE', label: 'Create Customers' },
  { code: 'CUSTOMER_UPDATE', label: 'Update Customers' },
  { code: 'EQUIPMENT_VIEW', label: 'View Equipment' },
  { code: 'EQUIPMENT_CREATE', label: 'Create Equipment' },
  { code: 'EQUIPMENT_UPDATE', label: 'Update Equipment' },
  { code: 'SERVICE_REQUEST_VIEW', label: 'View Service Requests' },
  { code: 'SERVICE_REQUEST_CREATE', label: 'Create Service Requests' },
  { code: 'SERVICE_REQUEST_UPDATE', label: 'Update Service Requests' },
  { code: 'AMC_VIEW', label: 'View AMC Contracts' },
  { code: 'AMC_CREATE', label: 'Create AMC Contracts' },
  { code: 'AMC_UPDATE', label: 'Update AMC Contracts' },
  { code: 'ORDER_VIEW', label: 'View Orders' },
  { code: 'ORDER_CREATE', label: 'Create Orders' },
  { code: 'DELIVERY_VIEW', label: 'View Deliveries' },
  { code: 'DELIVERY_EXECUTE', label: 'Execute Deliveries' },
];

export const EmployeeList = () => {
  const [employees, setEmployees] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isPermModalOpen, setIsPermModalOpen] = useState(false);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [selectedPermissions, setSelectedPermissions] = useState([]);

  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    password: '',
    permissions: [
      'CUSTOMER_VIEW',
      'EQUIPMENT_VIEW',
      'SERVICE_REQUEST_VIEW',
      'SERVICE_REQUEST_UPDATE',
      'DELIVERY_VIEW',
      'DELIVERY_EXECUTE',
    ],
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadEmployees();
  }, []);

  const loadEmployees = async () => {
    try {
      setIsLoading(true);
      const data = await employeeApi.getAll();
      setEmployees(data || []);
    } catch (err) {
      console.error('Failed to load employees:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      await employeeApi.create(formData);
      setIsCreateModalOpen(false);
      setFormData({
        firstName: '',
        lastName: '',
        email: '',
        phone: '',
        password: '',
        permissions: [
          'CUSTOMER_VIEW',
          'EQUIPMENT_VIEW',
          'SERVICE_REQUEST_VIEW',
          'SERVICE_REQUEST_UPDATE',
          'DELIVERY_VIEW',
          'DELIVERY_EXECUTE',
        ],
      });
      await loadEmployees();
    } catch (err) {
      alert('Failed to create employee: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openPermModal = (emp) => {
    setSelectedEmployee(emp);
    setSelectedPermissions(emp.permissions || []);
    setIsPermModalOpen(true);
  };

  const togglePermission = (perm) => {
    if (selectedPermissions.includes(perm)) {
      setSelectedPermissions(selectedPermissions.filter((p) => p !== perm));
    } else {
      setSelectedPermissions([...selectedPermissions, perm]);
    }
  };

  const savePermissions = async () => {
    if (!selectedEmployee) return;
    try {
      setIsSubmitting(true);
      await employeeApi.updatePermissions(selectedEmployee.id, selectedPermissions);
      setIsPermModalOpen(false);
      await loadEmployees();
    } catch (err) {
      alert('Failed to update permissions: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const toggleActiveStatus = async (emp) => {
    const newStatus = !emp.active;
    if (!window.confirm(`Are you sure you want to ${newStatus ? 'activate' : 'deactivate'} ${emp.name}?`))
      return;
    try {
      await employeeApi.toggleActive(emp.id, newStatus);
      await loadEmployees();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Employees & Technicians</h2>
          <p className="text-sm text-gray-500">
            Manage staff accounts, task assignments, and fine-grained operational permissions
          </p>
        </div>
        <button
          onClick={() => setIsCreateModalOpen(true)}
          className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
        >
          <Plus className="w-4 h-4" />
          <span>Add Employee</span>
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading employees..." />
        ) : employees.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No employees added yet.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Employee</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Role</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Permissions</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {employees.map((emp) => (
                  <tr key={emp.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-3">
                        <div className="w-9 h-9 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center text-sm">
                          {emp.name?.charAt(0).toUpperCase()}
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-gray-900">{emp.name}</p>
                          <p className="text-xs text-gray-500">{emp.email} • {emp.phone || '-'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="px-2.5 py-0.5 rounded-full text-xs font-medium bg-slate-100 text-slate-800">
                        {emp.role}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={emp.active ? 'ACTIVE' : 'INACTIVE'} />
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-wrap gap-1 max-w-md">
                        {emp.role === 'ADMIN' ? (
                          <span className="px-2 py-0.5 rounded text-xs font-medium bg-emerald-100 text-emerald-800">
                            Full Admin Access
                          </span>
                        ) : emp.permissions && emp.permissions.length > 0 ? (
                          emp.permissions.map((p) => (
                            <span
                              key={p}
                              className="px-2 py-0.5 rounded text-xs font-medium bg-indigo-50 text-indigo-700 border border-indigo-100"
                            >
                              {p}
                            </span>
                          ))
                        ) : (
                          <span className="text-xs text-gray-400">No permissions</span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      {emp.role !== 'ADMIN' && (
                        <>
                          <button
                            onClick={() => openPermModal(emp)}
                            title="Manage Permissions"
                            className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                          >
                            <Shield className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => toggleActiveStatus(emp)}
                            title={emp.active ? 'Deactivate' : 'Activate'}
                            className={`p-1.5 rounded-lg ${
                              emp.active ? 'text-rose-600 hover:bg-rose-50' : 'text-emerald-600 hover:bg-emerald-50'
                            }`}
                          >
                            <Power className="w-4 h-4" />
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Add Employee Modal */}
      <Modal isOpen={isCreateModalOpen} onClose={() => setIsCreateModalOpen(false)} title="Add New Employee" maxWidth="max-w-xl">
        <form onSubmit={handleCreate} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">First Name *</label>
              <input
                type="text"
                required
                value={formData.firstName}
                onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
                placeholder="Rahul"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Last Name</label>
              <input
                type="text"
                value={formData.lastName}
                onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
                placeholder="Verma"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Email Address *</label>
              <input
                type="email"
                required
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                placeholder="rahul@business.com"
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
                placeholder="+91 9811223344"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Initial Password *</label>
            <input
              type="password"
              required
              minLength={6}
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              placeholder="Min 6 characters"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase mb-2">Assign Permissions</label>
            <div className="grid grid-cols-2 gap-2 max-h-48 overflow-y-auto p-2 border rounded-lg bg-gray-50">
              {AVAILABLE_PERMISSIONS.map((perm) => (
                <label key={perm.code} className="flex items-center space-x-2 text-xs text-gray-700 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={formData.permissions.includes(perm.code)}
                    onChange={() => {
                      const updated = formData.permissions.includes(perm.code)
                        ? formData.permissions.filter((p) => p !== perm.code)
                        : [...formData.permissions, perm.code];
                      setFormData({ ...formData, permissions: updated });
                    }}
                    className="w-3.5 h-3.5 text-indigo-600 rounded"
                  />
                  <span>{perm.label}</span>
                </label>
              ))}
            </div>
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
              {isSubmitting ? 'Creating...' : 'Create Employee'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Edit Permissions Modal */}
      <Modal
        isOpen={isPermModalOpen}
        onClose={() => setIsPermModalOpen(false)}
        title={`Update Permissions: ${selectedEmployee?.name}`}
        maxWidth="max-w-xl"
      >
        <div className="space-y-4">
          <p className="text-sm text-gray-600">Select fine-grained access rights for this employee:</p>

          <div className="grid grid-cols-2 gap-2 max-h-60 overflow-y-auto p-3 border rounded-lg bg-gray-50">
            {AVAILABLE_PERMISSIONS.map((perm) => (
              <label key={perm.code} className="flex items-center space-x-2 text-xs text-gray-700 cursor-pointer">
                <input
                  type="checkbox"
                  checked={selectedPermissions.includes(perm.code)}
                  onChange={() => togglePermission(perm.code)}
                  className="w-4 h-4 text-indigo-600 rounded"
                />
                <span>{perm.label}</span>
              </label>
            ))}
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsPermModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={savePermissions}
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Saving...' : 'Save Permissions'}
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
