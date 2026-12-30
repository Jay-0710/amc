import axios from 'axios';

const api = axios.create({
  baseURL: '/v1',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Response interceptor
api.interceptors.response.use(
  (response) => response,
  (error) => {
    return Promise.reject(error);
  }
);

export const authApi = {
  login: async (username, password) => {
    const params = new URLSearchParams();
    params.append('username', username);
    params.append('password', password);
    const res = await api.post('/auth/login', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return res.data;
  },
  register: async (data) => {
    const res = await api.post('/auth/register', data);
    return res.data;
  },
  getMe: async () => {
    const res = await api.get('/auth/me');
    return res.data;
  },
  getStatus: async () => {
    const res = await api.get('/auth/status');
    return res.data;
  },
  logout: async () => {
    const res = await api.post('/auth/logout');
    return res.data;
  },
};

export const superAdminApi = {
  getDashboard: async () => (await api.get('/super-admin/dashboard')).data,
  getTenants: async (params) => (await api.get('/super-admin/tenants', { params })).data,
  getTenantDetail: async (companyId) => (await api.get(`/super-admin/tenants/${companyId}`)).data,
  updateTenantState: async (companyId, state, active) =>
    (await api.patch(`/super-admin/tenants/${companyId}/status`, null, {
      params: { profileState: state, active: active ?? (state === 'ACTIVE') },
    })).data,
  updateTenantModules: async (companyId, modules) =>
    (await api.put(`/super-admin/tenants/${companyId}/modules`, {
      modules: Array.isArray(modules) ? modules : (modules?.modules || modules?.enabledModules || []),
    })).data,
  assignTenantPlan: async (companyId, planId) =>
    (await api.post(`/super-admin/tenants/${companyId}/plan`, {
      planId: typeof planId === 'object' ? (planId.planId || planId.subscriptionPlanId) : planId,
    })).data,
  getPlans: async () => (await api.get('/super-admin/plans')).data,
  createPlan: async (data) => {
    const payload = {
      code: data.code,
      name: data.name,
      description: data.description || '',
      priceMonthly: Number(data.priceMonthly ?? data.monthlyPrice ?? 0),
      priceAnnual: Number(data.priceAnnual ?? data.annualPrice ?? 0),
      currency: data.currency || 'INR',
      includedModules: data.includedModules || data.supportedModules || ['SERVICE_AMC', 'ORDER_DELIVERY'],
      maxEmployees: Number(data.maxEmployees ?? data.maxUsers ?? 10),
      maxCustomers: Number(data.maxCustomers ?? 1000),
    };
    return (await api.post('/super-admin/plans', payload)).data;
  },
  updatePlan: async (planId, data) => {
    const payload = {
      code: data.code,
      name: data.name,
      description: data.description || '',
      priceMonthly: Number(data.priceMonthly ?? data.monthlyPrice ?? 0),
      priceAnnual: Number(data.priceAnnual ?? data.annualPrice ?? 0),
      currency: data.currency || 'INR',
      includedModules: data.includedModules || data.supportedModules || ['SERVICE_AMC', 'ORDER_DELIVERY'],
      maxEmployees: Number(data.maxEmployees ?? data.maxUsers ?? 10),
      maxCustomers: Number(data.maxCustomers ?? 1000),
    };
    return (await api.put(`/super-admin/plans/${planId}`, payload)).data;
  },
};

export const dashboardApi = {
  getSummary: async () => (await api.get('/dashboard/summary')).data,
  getEmployeeDashboard: async () => (await api.get('/dashboard/employee')).data,
  getExpiringAmcs: async (params) => (await api.get('/dashboard/expiring-amcs', { params })).data,
  getExpiredAmcs: async (params) => (await api.get('/dashboard/expired-amcs', { params })).data,
  getPendingFollowUps: async (params) => (await api.get('/dashboard/pending-followups', { params })).data,
};

export const customerApi = {
  getAll: async (params) => (await api.get('/customers', { params })).data,
  getById: async (id) => (await api.get(`/customers/${id}`)).data,
  create: async (data) => (await api.post('/customers', data)).data,
  update: async (id, data) => (await api.put(`/customers/${id}`, data)).data,
  delete: async (id) => (await api.patch(`/customers/${id}/deactivate`)).data,
  deactivate: async (id) => (await api.patch(`/customers/${id}/deactivate`)).data,
  getHistory: async (id) => (await api.get(`/customers/${id}/history`)).data,
  importExcel: async (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return (await api.post('/customers/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })).data;
  },
  downloadTemplate: async () => {
    const res = await api.get('/customers/import/template', { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'customers_template.xlsx');
    document.body.appendChild(link);
    link.click();
    link.remove();
  },
};

export const employeeApi = {
  getAll: async () => (await api.get('/employees')).data,
  getById: async (id) => (await api.get(`/employees/${id}`)).data,
  create: async (data) => (await api.post('/employees', data)).data,
  update: async (id, data) => (await api.put(`/employees/${id}`, data)).data,
  deactivate: async (id) => (await api.patch(`/employees/${id}/deactivate`)).data,
  updatePermissions: async (id, permissions) => {
    const emp = (await api.get(`/employees/${id}`)).data;
    return (await api.put(`/employees/${id}`, {
      firstName: emp.firstName,
      lastName: emp.lastName,
      phone: emp.phone,
      permissions: permissions,
      active: emp.active,
    })).data;
  },
  toggleActive: async (id, active) => {
    if (!active) {
      return (await api.patch(`/employees/${id}/deactivate`)).data;
    }
    const emp = (await api.get(`/employees/${id}`)).data;
    return (await api.put(`/employees/${id}`, {
      firstName: emp.firstName,
      lastName: emp.lastName,
      phone: emp.phone,
      active: true,
      permissions: emp.permissions,
    })).data;
  },
};

export const equipmentApi = {
  getAll: async (params) => (await api.get('/equipment', { params })).data,
  getById: async (id) => (await api.get(`/equipment/${id}`)).data,
  listByCustomer: async (customerId) => (await api.get(`/equipment/customer/${customerId}`)).data,
  create: async (data) => (await api.post('/equipment', data)).data,
  update: async (id, data) => (await api.put(`/equipment/${id}`, data)).data,
  getAmcHistory: async (id) => (await api.get(`/equipment/${id}/amc-history`)).data,
};

export const serviceRequestApi = {
  getAll: async (params) => (await api.get('/service-requests', { params })).data,
  getById: async (id) => (await api.get(`/service-requests/${id}`)).data,
  create: async (data) => (await api.post('/service-requests', data)).data,
  update: async (id, data) => (await api.put(`/service-requests/${id}`, data)).data,
  assign: async (id, employeeId) =>
    (await api.post(`/service-requests/${id}/assign`, { assignedUserId: employeeId })).data,
  updateStatus: async (id, status, notes) =>
    (await api.patch(`/service-requests/${id}/status`, null, {
      params: { status, notes },
    })).data,
  complete: async (id, data) =>
    (await api.post(`/service-requests/${id}/complete`, data)).data,
  cancel: async (id, reason) =>
    (await api.post(`/service-requests/${id}/cancel`, null, { params: { reason } })).data,
};

export const serviceVisitApi = {
  getAll: async (params) => (await api.get('/service-visits', { params })).data,
  getForRequest: async (serviceRequestId) =>
    (await api.get(`/service-visits/service-request/${serviceRequestId}`)).data,
  create: async (data) => {
    const payload = {
      serviceRequestId: data.serviceRequestId,
      employeeUserId: data.employeeUserId || data.assignedUserId,
      visitDate: data.visitDate || data.scheduledDate || new Date(),
      workDescription: data.workDescription || data.technicianNotes || '',
      actionTaken: data.actionTaken || data.technicianNotes || 'Service completed',
      partsUsed: Array.isArray(data.partsUsed)
        ? data.partsUsed
        : (data.partsReplaced ? data.partsReplaced.split(',').map((p) => p.trim()) : []),
      serviceCharge:
        Number(data.serviceCharge ?? 0) +
        Number(data.laborCost ?? 0) +
        Number(data.partsCost ?? 0),
      visitStatus: data.visitStatus || 'COMPLETED',
      customerRemarks: data.customerRemarks || '',
      internalRemarks: data.internalRemarks || '',
    };
    return (await api.post('/service-visits', payload)).data;
  },
};

export const amcApi = {
  getAll: async (params) => (await api.get('/amc', { params })).data,
  getById: async (id) => (await api.get(`/amc/${id}`)).data,
  create: async (data) => (await api.post('/amc', data)).data,
  update: async (id, data) => (await api.put(`/amc/${id}`, data)).data,
  renew: async (id, data) => (await api.post(`/amc/${id}/renew`, data)).data,
  cancel: async (id) => (await api.post(`/amc/${id}/cancel`)).data,
  getRenewals: async (id) => (await api.get(`/amc/${id}/history`)).data,
  getHistory: async (id) => (await api.get(`/amc/${id}/history`)).data,
  getExpiring: async (withinDays = 30, params) =>
    (await api.get('/amc/expiring', { params: { withinDays, ...params } })).data,
  getExpired: async (params) => (await api.get('/amc/expired', { params })).data,
};

export const serviceMasterApi = {
  getAll: async (type) => (await api.get('/service-master-data', { params: { type } })).data,
  create: async (data) => (await api.post('/service-master-data', data)).data,
  delete: async (id) => (await api.delete(`/service-master-data/${id}`)).data,
  toggleActive: async (id) => (await api.delete(`/service-master-data/${id}`)).data,
};

export const productApi = {
  getAll: async (params) => (await api.get('/products', { params })).data,
  getById: async (id) => (await api.get(`/products/${id}`)).data,
  listByCategory: async (category) => (await api.get(`/products/category/${category}`)).data,
  create: async (data) => (await api.post('/products', data)).data,
  update: async (id, data) => (await api.put(`/products/${id}`, data)).data,
  delete: async (id) => (await api.delete(`/products/${id}`)).data,
  toggleActive: async (id, active) =>
    (await api.put(`/products/${id}`, { active })).data,
};

export const orderApi = {
  getAll: async (params) => (await api.get('/orders', { params })).data,
  getById: async (id) => (await api.get(`/orders/${id}`)).data,
  create: async (data) => (await api.post('/orders', data)).data,
  updateStatus: async (id, status, notes) =>
    (await api.patch(`/orders/${id}/status`, { orderStatus: status, notes })).data,
  recordPayment: async (id, data) => {
    const payload = {
      amount: Number(data.amount),
      paymentMethod: data.paymentMethod || 'CASH',
      paymentReference: data.paymentReference || '',
      notes: data.notes || '',
    };
    return (await api.post(`/orders/${id}/payment`, payload)).data;
  },
};

export const businessTypeApi = {
  getAll: async () => (await api.get('/business-types')).data,
  getByCode: async (code) => (await api.get(`/business-types/${code}`)).data,
  create: async (data) => (await api.post('/business-types', data)).data,
};

export const fulfillmentApi = {
  getAll: async (params) => (await api.get('/fulfillments', { params })).data,
  updateStatus: async (id, status, failureReason, returnableItemsCollected, notes) =>
    (await api.patch(`/fulfillments/${id}/status`, null, {
      params: { status, failureReason, returnableItemsCollected, notes },
    })).data,
  assignEmployee: async (id, employeeId) =>
    (await api.patch(`/fulfillments/${id}/assign`, null, { params: { employeeId } })).data,
};

export const subscriptionApi = {
  getAll: async (params) => (await api.get('/order-subscriptions', { params })).data,
  create: async (data) => (await api.post('/order-subscriptions', data)).data,
  updateStatus: async (id, status) =>
    (await api.patch(`/order-subscriptions/${id}/status`, null, { params: { status } })).data,
  generateOrders: async (targetDate) =>
    (await api.post('/order-subscriptions/generate', null, { params: { targetDate } })).data,
};

export const returnableApi = {
  getBalance: async (customerId, assetType = '20L_WATER_CAN') =>
    (await api.get(`/returnables/balance/${customerId}`, { params: { assetType } })).data,
  getLedger: async (customerId, params) =>
    (await api.get(`/returnables/ledger/${customerId}`, { params })).data,
  recordReturn: async (customerId, assetType, quantity, notes) =>
    (await api.post('/returnables/return', null, {
      params: { customerId, assetType, quantity, notes },
    })).data,
};

export const waterDeliveryApi = {
  getSubscriptions: async (params) => (await api.get('/water-delivery/subscriptions', { params })).data,
  createSubscription: async (data) => (await api.post('/water-delivery/subscriptions', data)).data,
  updateSubscriptionStatus: async (id, status) =>
    (await api.patch(`/water-delivery/subscriptions/${id}/status`, null, { params: { status } })).data,
  getDailyDeliveries: async (deliveryDate) =>
    (await api.get('/water-delivery/orders', { params: { deliveryDate } })).data,
  getOrders: async (params) => (await api.get('/water-delivery/orders', { params })).data,
  createDelivery: async (data) => (await api.post('/orders', data)).data,
  assignOrder: async (id, employeeId) =>
    (await api.post(`/water-delivery/orders/${id}/assign`, null, { params: { employeeId } })).data,
  updateDeliveryStatus: async (id, status, notes) =>
    (await api.patch(`/water-delivery/orders/${id}/status`, null, { params: { status, notes } })).data,
  recordCanReturn: async (id, emptyCansCollected) =>
    (await api.post(`/water-delivery/orders/${id}/complete`, null, { params: { emptyCansCollected } })).data,
  getCanBalance: async (customerId) => (await api.get(`/water-delivery/cans/customer/${customerId}`)).data,
  getCanTransactions: async (customerId) => (await api.get(`/water-delivery/cans/customer/${customerId}`)).data,
};

export const ledgerApi = {
  getCustomerLedger: async (customerId, params) =>
    (await api.get(`/billing/customer/${customerId}/history`, { params })).data,
  getCustomerBalance: async (customerId) =>
    (await api.get(`/billing/customer/${customerId}`)).data,
  recordPayment: async (customerIdOrData, amount, paymentMethod, referenceNumber, notes) => {
    let payload;
    if (typeof customerIdOrData === 'object' && customerIdOrData !== null) {
      payload = {
        customerId: customerIdOrData.customerId,
        amount: Number(customerIdOrData.amount),
        paymentMethod: customerIdOrData.paymentMethod || 'UPI',
        paymentReference: customerIdOrData.paymentReference || customerIdOrData.referenceNumber || '',
        referenceType: customerIdOrData.referenceType || 'MANUAL',
        referenceId: customerIdOrData.referenceId || '',
        description: customerIdOrData.description || customerIdOrData.notes || 'Payment recorded',
      };
    } else {
      payload = {
        customerId: customerIdOrData,
        amount: Number(amount),
        paymentMethod: paymentMethod || 'UPI',
        paymentReference: referenceNumber || '',
        referenceType: 'MANUAL',
        referenceId: '',
        description: notes || 'Payment recorded',
      };
    }
    return (await api.post('/billing/payment', payload)).data;
  },
  createEntry: async (data) => (await api.post('/billing/payment', data)).data,
};

export const reminderApi = {
  getConfig: async () => (await api.get('/reminder/config')).data,
  updateConfig: async (data) => (await api.put('/reminder/config', data)).data,
  getScheduled: async (params) => (await api.get('/reminder/scheduled', { params })).data,
  getHistory: async (params) => (await api.get('/reminder/history', { params })).data,
  retry: async (id) => (await api.post(`/reminder/${id}/retry`)).data,
  sendManual: async (amcId, data) =>
    (await api.post(`/reminder/amc/${amcId}/manual`, data)).data,
};

export const followUpApi = {
  create: async (data) => (await api.post('/follow-up', data)).data,
  update: async (id, data) => (await api.put(`/follow-up/${id}`, data)).data,
  getPending: async (params) => (await api.get('/follow-up/pending', { params })).data,
  search: async (params) => (await api.get('/follow-up', { params })).data,
};

export default api;
