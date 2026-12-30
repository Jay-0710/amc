import React, { useState, useEffect } from 'react';
import {
  serviceRequestApi,
  serviceVisitApi,
  customerApi,
  equipmentApi,
  employeeApi,
} from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  FileText,
  Plus,
  Search,
  UserCheck,
  CheckCircle,
  Calendar,
  AlertCircle,
  Clock,
  Briefcase,
} from 'lucide-react';

const STATUSES = ['ALL', 'OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CANCELLED'];
const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

export const ServiceRequestList = () => {
  const [requests, setRequests] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [equipmentList, setEquipmentList] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');

  // Modals
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isStatusModalOpen, setIsStatusModalOpen] = useState(false);
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [isVisitModalOpen, setIsVisitModalOpen] = useState(false);

  const [selectedRequest, setSelectedRequest] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Form states
  const [createForm, setCreateForm] = useState({
    customerId: '',
    equipmentId: '',
    serviceType: 'Breakdown Repair',
    issueDescription: '',
    servicePriority: 'MEDIUM',
    preferredVisitDate: '',
    estimatedCost: '',
  });

  const [statusForm, setStatusForm] = useState({
    status: 'IN_PROGRESS',
    notes: '',
    resolutionCode: '',
  });

  const [assignForm, setAssignForm] = useState({
    employeeId: '',
  });

  const [visitForm, setVisitForm] = useState({
    scheduledDate: '',
    visitType: 'ROUTINE',
    technicianNotes: '',
    partsReplaced: '',
    laborCost: 0,
    partsCost: 0,
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [srRes, custRes, eqRes, empRes] = await Promise.all([
        serviceRequestApi.getAll({ page: 0, size: 50 }),
        customerApi.getAll({ page: 0, size: 100 }),
        equipmentApi.getAll({ page: 0, size: 100 }),
        employeeApi.getAll(),
      ]);
      setRequests(srRes?.items || []);
      setCustomers(custRes?.items || []);
      setEquipmentList(eqRes?.items || []);
      setEmployees(empRes || []);
    } catch (err) {
      console.error('Failed to load service requests or metadata:', err);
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
        preferredVisitDate: createForm.preferredVisitDate
          ? new Date(createForm.preferredVisitDate)
          : null,
        estimatedCost: createForm.estimatedCost ? Number(createForm.estimatedCost) : null,
      };
      await serviceRequestApi.create(payload);
      setIsCreateModalOpen(false);
      setCreateForm({
        customerId: '',
        equipmentId: '',
        serviceType: 'Breakdown Repair',
        issueDescription: '',
        servicePriority: 'MEDIUM',
        preferredVisitDate: '',
        estimatedCost: '',
      });
      await loadData();
    } catch (err) {
      alert('Failed to create service request: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openStatusModal = (req) => {
    setSelectedRequest(req);
    setStatusForm({
      status: req.status || 'IN_PROGRESS',
      notes: '',
      resolutionCode: '',
    });
    setIsStatusModalOpen(true);
  };

  const handleUpdateStatus = async (e) => {
    e.preventDefault();
    if (!selectedRequest) return;
    try {
      setIsSubmitting(true);
      await serviceRequestApi.updateStatus(
        selectedRequest.id,
        statusForm.status,
        statusForm.notes,
        statusForm.resolutionCode
      );
      setIsStatusModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openAssignModal = (req) => {
    setSelectedRequest(req);
    setAssignForm({ employeeId: req.assignedUserId || (employees[0]?.id || '') });
    setIsAssignModalOpen(true);
  };

  const handleAssign = async (e) => {
    e.preventDefault();
    if (!selectedRequest || !assignForm.employeeId) return;
    try {
      setIsSubmitting(true);
      await serviceRequestApi.assign(selectedRequest.id, assignForm.employeeId);
      setIsAssignModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to assign technician: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openVisitModal = (req) => {
    setSelectedRequest(req);
    const now = new Date().toISOString().substring(0, 16);
    setVisitForm({
      scheduledDate: now,
      visitType: 'ROUTINE',
      technicianNotes: '',
      partsReplaced: '',
      laborCost: 0,
      partsCost: 0,
    });
    setIsVisitModalOpen(true);
  };

  const handleLogVisit = async (e) => {
    e.preventDefault();
    if (!selectedRequest) return;
    try {
      setIsSubmitting(true);
      await serviceVisitApi.create({
        serviceRequestId: selectedRequest.id,
        customerId: selectedRequest.customerId,
        assignedUserId: selectedRequest.assignedUserId || employees[0]?.id,
        scheduledDate: new Date(visitForm.scheduledDate),
        visitType: visitForm.visitType,
        technicianNotes: visitForm.technicianNotes,
        partsReplaced: visitForm.partsReplaced ? visitForm.partsReplaced.split(',').map((p) => p.trim()) : [],
        laborCost: Number(visitForm.laborCost),
        partsCost: Number(visitForm.partsCost),
      });
      setIsVisitModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to record visit: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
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

  const getEmployeeName = (empId) => {
    if (!empId) return 'Unassigned';
    const emp = employees.find((e) => e.id === empId);
    return emp ? emp.name : empId;
  };

  const customerEquipments = equipmentList.filter(
    (eq) => !createForm.customerId || eq.customerId === createForm.customerId
  );

  const filtered = requests.filter((r) => {
    const matchStatus = statusFilter === 'ALL' || r.status === statusFilter;
    const matchSearch =
      r.issueDescription?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      r.serviceType?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      r.ticketNumber?.toLowerCase().includes(searchTerm.toLowerCase());
    return matchStatus && matchSearch;
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Service Requests & Visits</h2>
          <p className="text-sm text-gray-500">
            Dispatch technicians, track repair lifecycle, and log maintenance visits
          </p>
        </div>

        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <div className="relative flex-1 sm:w-64">
            <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search requests..."
              className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
          <button
            onClick={() => setIsCreateModalOpen(true)}
            className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
          >
            <Plus className="w-4 h-4" />
            <span>New Request</span>
          </button>
        </div>
      </div>

      {/* Status filter tabs */}
      <div className="flex space-x-2 border-b border-gray-200 pb-2 overflow-x-auto">
        {STATUSES.map((st) => (
          <button
            key={st}
            onClick={() => setStatusFilter(st)}
            className={`px-3 py-1.5 rounded-lg text-xs font-semibold whitespace-nowrap transition-colors ${
              statusFilter === st
                ? 'bg-indigo-600 text-white'
                : 'text-gray-600 hover:bg-gray-100'
            }`}
          >
            {st.replace(/_/g, ' ')}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading service requests..." />
        ) : filtered.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No service requests found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Ticket & Issue</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer & Equipment</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Priority</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Technician</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filtered.map((req) => (
                  <tr key={req.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4">
                      <div className="space-y-1">
                        <div className="flex items-center space-x-2">
                          <span className="font-mono text-xs font-bold text-indigo-600">
                            {req.ticketNumber || req.id?.substring(0, 8)}
                          </span>
                          <span className="text-xs px-2 py-0.5 rounded bg-gray-100 text-gray-700">
                            {req.serviceType}
                          </span>
                        </div>
                        <p className="text-sm font-medium text-gray-900 line-clamp-2">
                          {req.issueDescription}
                        </p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <p className="text-sm font-semibold text-gray-900">{getCustomerName(req.customerId)}</p>
                      <p className="text-xs text-gray-500">{getEquipmentName(req.equipmentId)}</p>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={req.servicePriority || 'MEDIUM'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={req.status || 'OPEN'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="text-xs font-medium text-gray-800">
                        {getEmployeeName(req.assignedUserId)}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      <button
                        onClick={() => openAssignModal(req)}
                        title="Assign Technician"
                        className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                      >
                        <UserCheck className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => openStatusModal(req)}
                        title="Update Status"
                        className="p-1.5 rounded-lg text-gray-600 hover:text-indigo-600 hover:bg-indigo-50"
                      >
                        <CheckCircle className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => openVisitModal(req)}
                        title="Log Service Visit"
                        className="p-1.5 rounded-lg text-indigo-600 hover:bg-indigo-50"
                      >
                        <Clock className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Create Request Modal */}
      <Modal isOpen={isCreateModalOpen} onClose={() => setIsCreateModalOpen(false)} title="New Service Request" maxWidth="max-w-xl">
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
                <option value="">Select appliance</option>
                {customerEquipments.map((eq) => (
                  <option key={eq.id} value={eq.id}>
                    {eq.category} - {eq.brand} {eq.model} ({eq.serialNumber || 'No SN'})
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Service Type</label>
              <input
                type="text"
                required
                value={createForm.serviceType}
                onChange={(e) => setCreateForm({ ...createForm, serviceType: e.target.value })}
                placeholder="Breakdown / Filter Replacement / Routine"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Priority</label>
              <select
                value={createForm.servicePriority}
                onChange={(e) => setCreateForm({ ...createForm, servicePriority: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                {PRIORITIES.map((p) => (
                  <option key={p} value={p}>
                    {p}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Issue Description *</label>
            <textarea
              required
              rows={3}
              value={createForm.issueDescription}
              onChange={(e) => setCreateForm({ ...createForm, issueDescription: e.target.value })}
              placeholder="e.g. AC blowing warm air, outdoor fan making humming sound"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Preferred Visit Date</label>
              <input
                type="datetime-local"
                value={createForm.preferredVisitDate}
                onChange={(e) => setCreateForm({ ...createForm, preferredVisitDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Estimated Cost (₹)</label>
              <input
                type="number"
                min={0}
                value={createForm.estimatedCost}
                onChange={(e) => setCreateForm({ ...createForm, estimatedCost: e.target.value })}
                placeholder="500"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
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
              {isSubmitting ? 'Creating...' : 'Create Ticket'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Update Status Modal */}
      <Modal isOpen={isStatusModalOpen} onClose={() => setIsStatusModalOpen(false)} title="Update Ticket Status">
        <form onSubmit={handleUpdateStatus} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Status</label>
            <select
              value={statusForm.status}
              onChange={(e) => setStatusForm({ ...statusForm, status: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            >
              <option value="OPEN">OPEN</option>
              <option value="ASSIGNED">ASSIGNED</option>
              <option value="IN_PROGRESS">IN_PROGRESS</option>
              <option value="ON_HOLD">ON_HOLD</option>
              <option value="RESOLVED">RESOLVED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Resolution Code / Reason</label>
            <input
              type="text"
              value={statusForm.resolutionCode}
              onChange={(e) => setStatusForm({ ...statusForm, resolutionCode: e.target.value })}
              placeholder="e.g. CAPACITOR_REPLACED or REPAIRED_ON_SITE"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Technician / Closure Notes</label>
            <textarea
              rows={2}
              value={statusForm.notes}
              onChange={(e) => setStatusForm({ ...statusForm, notes: e.target.value })}
              placeholder="Replaced 35uF dual run capacitor, tested cooling delta 12 deg C."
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

      {/* Assign Technician Modal */}
      <Modal isOpen={isAssignModalOpen} onClose={() => setIsAssignModalOpen(false)} title="Assign Technician">
        <form onSubmit={handleAssign} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Technician</label>
            <select
              value={assignForm.employeeId}
              onChange={(e) => setAssignForm({ employeeId: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            >
              <option value="">Select technician</option>
              {employees.map((emp) => (
                <option key={emp.id} value={emp.id}>
                  {emp.name} ({emp.phone || emp.email})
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
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Assigning...' : 'Assign'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Log Visit Modal */}
      <Modal isOpen={isVisitModalOpen} onClose={() => setIsVisitModalOpen(false)} title="Log Service Visit Report">
        <form onSubmit={handleLogVisit} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Visit Date & Time</label>
              <input
                type="datetime-local"
                required
                value={visitForm.scheduledDate}
                onChange={(e) => setVisitForm({ ...visitForm, scheduledDate: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Visit Type</label>
              <select
                value={visitForm.visitType}
                onChange={(e) => setVisitForm({ ...visitForm, visitType: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="ROUTINE">Routine Maintenance</option>
                <option value="BREAKDOWN">Breakdown Repair</option>
                <option value="AMC_SERVICE">AMC Contract Visit</option>
                <option value="INSTALLATION">Installation / Commissioning</option>
              </select>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Parts Replaced (comma-separated)</label>
            <input
              type="text"
              value={visitForm.partsReplaced}
              onChange={(e) => setVisitForm({ ...visitForm, partsReplaced: e.target.value })}
              placeholder="e.g. Copper filter, O-ring, 35uF Capacitor"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Labor Cost (₹)</label>
              <input
                type="number"
                min={0}
                value={visitForm.laborCost}
                onChange={(e) => setVisitForm({ ...visitForm, laborCost: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Parts Cost (₹)</label>
              <input
                type="number"
                min={0}
                value={visitForm.partsCost}
                onChange={(e) => setVisitForm({ ...visitForm, partsCost: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Technician Notes</label>
            <textarea
              rows={2}
              value={visitForm.technicianNotes}
              onChange={(e) => setVisitForm({ ...visitForm, technicianNotes: e.target.value })}
              placeholder="Customer signature received, machine running quietly."
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-100">
            <button
              type="button"
              onClick={() => setIsVisitModalOpen(false)}
              className="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting ? 'Recording...' : 'Log Visit'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
