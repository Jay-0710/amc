import React, { useState, useEffect } from 'react';
import { orderApi, customerApi, productApi, businessTypeApi } from '../../api/apiClient';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { ShoppingCart, Plus, Search, Trash2, CheckCircle2, Filter, Clock, CreditCard, Truck } from 'lucide-react';

const ORDER_STATUSES = [
  'ALL',
  'CREATED',
  'PROCESSING',
  'READY_FOR_PICKUP',
  'COMPLETED',
  'DELIVERED',
  'CANCELLED',
];

export const OrderList = () => {
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [businessTypes, setBusinessTypes] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [businessTypeFilter, setBusinessTypeFilter] = useState('ALL');

  // Modals
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [isStatusModalOpen, setIsStatusModalOpen] = useState(false);
  const [isPaymentModalOpen, setIsPaymentModalOpen] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Forms
  const [createForm, setCreateForm] = useState({
    customerId: '',
    businessTypeCode: 'LAUNDRY',
    fulfillmentMode: 'CUSTOMER_COLLECTION',
    deliveryAddress: '',
    items: [],
    discount: 0,
    tax: 0,
    paidAmount: 0,
    paymentMethod: 'CASH',
    paymentReference: '',
    notes: '',
  });

  const [statusForm, setStatusForm] = useState({
    status: 'PROCESSING',
    notes: '',
  });

  const [paymentForm, setPaymentForm] = useState({
    amount: 0,
    paymentMethod: 'UPI',
    paymentReference: '',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [ordRes, custRes, prodRes, btRes] = await Promise.all([
        orderApi.getAll({ page: 0, size: 100 }),
        customerApi.getAll({ page: 0, size: 100 }),
        productApi.getAll({ page: 0, size: 100 }),
        businessTypeApi.getAll().catch(() => []),
      ]);
      setOrders(ordRes?.items || []);
      setCustomers(custRes?.items || []);
      setProducts(prodRes?.items || []);
      setBusinessTypes(btRes || []);
    } catch (err) {
      console.error('Failed to load orders:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCustomerSelect = (customerId) => {
    const cust = customers.find((c) => c.id === customerId);
    setCreateForm((prev) => ({
      ...prev,
      customerId,
      deliveryAddress: cust?.address || '',
    }));
  };

  const addItemToOrder = (productId) => {
    const prod = products.find((p) => p.id === productId);
    if (!prod) return;

    setCreateForm((prev) => ({
      ...prev,
      items: [
        ...prev.items,
        {
          productId: prod.id,
          itemName: prod.productName,
          quantity: 1,
          unitPrice: prod.sellingPrice,
        },
      ],
    }));
  };

  const updateItem = (index, field, value) => {
    setCreateForm((prev) => {
      const items = [...prev.items];
      items[index] = { ...items[index], [field]: value };
      return { ...prev, items };
    });
  };

  const removeItem = (index) => {
    setCreateForm((prev) => ({
      ...prev,
      items: prev.items.filter((_, i) => i !== index),
    }));
  };

  const subtotal = createForm.items.reduce(
    (acc, item) => acc + (Number(item.quantity) || 0) * (Number(item.unitPrice) || 0),
    0
  );
  const totalAmount = Math.max(0, subtotal - (Number(createForm.discount) || 0) + (Number(createForm.tax) || 0));

  const handleCreateOrder = async (e) => {
    e.preventDefault();
    if (!createForm.customerId) {
      alert('Please select a customer');
      return;
    }
    if (createForm.items.length === 0) {
      alert('Please add at least one item');
      return;
    }

    try {
      setIsSubmitting(true);
      await orderApi.create({
        customerId: createForm.customerId,
        businessTypeCode: createForm.businessTypeCode,
        fulfillmentMode: createForm.fulfillmentMode,
        deliveryAddress: createForm.deliveryAddress,
        items: createForm.items.map((i) => ({
          productId: i.productId,
          itemName: i.itemName,
          quantity: Number(i.quantity),
          unitPrice: Number(i.unitPrice),
        })),
        discount: Number(createForm.discount) || 0,
        tax: Number(createForm.tax) || 0,
        paidAmount: Number(createForm.paidAmount) || 0,
        paymentMethod: createForm.paymentMethod,
        paymentReference: createForm.paymentReference,
        notes: createForm.notes,
      });

      setIsCreateModalOpen(false);
      setCreateForm({
        customerId: '',
        businessTypeCode: 'LAUNDRY',
        fulfillmentMode: 'CUSTOMER_COLLECTION',
        deliveryAddress: '',
        items: [],
        discount: 0,
        tax: 0,
        paidAmount: 0,
        paymentMethod: 'CASH',
        paymentReference: '',
        notes: '',
      });
      await loadData();
    } catch (err) {
      alert('Failed to create order: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openStatusModal = (order) => {
    setSelectedOrder(order);
    setStatusForm({
      status: order.orderStatus === 'CREATED' ? 'PROCESSING' : order.orderStatus,
      notes: '',
    });
    setIsStatusModalOpen(true);
  };

  const handleUpdateStatus = async (e) => {
    e.preventDefault();
    if (!selectedOrder) return;
    try {
      setIsSubmitting(true);
      await orderApi.updateStatus(selectedOrder.id, statusForm.status, statusForm.notes);
      setIsStatusModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const openPaymentModal = (order) => {
    setSelectedOrder(order);
    setPaymentForm({
      amount: order.pendingAmount > 0 ? order.pendingAmount : 0,
      paymentMethod: 'UPI',
      paymentReference: '',
      notes: '',
    });
    setIsPaymentModalOpen(true);
  };

  const handleRecordPayment = async (e) => {
    e.preventDefault();
    if (!selectedOrder || !paymentForm.amount) return;
    try {
      setIsSubmitting(true);
      await orderApi.recordPayment(selectedOrder.id, {
        amount: Number(paymentForm.amount),
        paymentMethod: paymentForm.paymentMethod,
        paymentReference: paymentForm.paymentReference,
        notes: paymentForm.notes || 'Payment recorded via portal',
      });
      setIsPaymentModalOpen(false);
      await loadData();
    } catch (err) {
      alert('Failed to record payment: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const filteredOrders = orders.filter((o) => {
    const matchesSearch =
      o.orderNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      o.customerName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      o.customerPhone?.includes(searchTerm);

    const matchesStatus = statusFilter === 'ALL' || o.orderStatus === statusFilter;
    const matchesType = businessTypeFilter === 'ALL' || o.businessTypeCode === businessTypeFilter;

    return matchesSearch && matchesStatus && matchesType;
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Orders & Fulfillment</h2>
          <p className="text-sm text-gray-500">
            Unified order management across Laundry, Water Delivery, Milk, Tiffin, and all business types
          </p>
        </div>

        <button
          onClick={() => setIsCreateModalOpen(true)}
          className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
        >
          <Plus className="w-4 h-4" />
          <span>New Order</span>
        </button>
      </div>

      {/* Business Type Filter Tabs */}
      <div className="flex flex-wrap gap-2 items-center bg-white p-3 rounded-xl border border-gray-100 shadow-sm">
        <span className="text-xs font-bold text-gray-500 uppercase px-2 flex items-center">
          <Filter className="w-3.5 h-3.5 mr-1" />
          Business Type:
        </span>
        <button
          onClick={() => setBusinessTypeFilter('ALL')}
          className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
            businessTypeFilter === 'ALL'
              ? 'bg-indigo-600 text-white'
              : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
          }`}
        >
          All ({orders.length})
        </button>
        {businessTypes.map((bt) => {
          const count = orders.filter((o) => o.businessTypeCode === bt.code).length;
          return (
            <button
              key={bt.code}
              onClick={() => setBusinessTypeFilter(bt.code)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                businessTypeFilter === bt.code
                  ? 'bg-indigo-600 text-white'
                  : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
              }`}
            >
              {bt.displayName} {count > 0 && `(${count})`}
            </button>
          );
        })}
      </div>

      {/* Search & Status Toolbar */}
      <div className="bg-white p-4 rounded-xl border border-gray-100 shadow-sm flex flex-col sm:flex-row justify-between gap-4 items-start sm:items-center">
        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search order #, customer, phone..."
            className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>

        <div className="flex items-center space-x-2">
          <span className="text-xs font-semibold text-gray-600 uppercase">Status:</span>
          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm bg-gray-50 font-medium"
          >
            {ORDER_STATUSES.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Orders Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading orders..." />
        ) : filteredOrders.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No orders found matching filter criteria.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Order / Type</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Mode</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Items</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Amount (₹)</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredOrders.map((o) => (
                  <tr key={o.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <span className="font-mono text-sm font-bold text-gray-900">{o.orderNumber}</span>
                        <div className="mt-0.5">
                          <span className="text-[10px] font-semibold uppercase px-2 py-0.5 rounded bg-indigo-50 text-indigo-700">
                            {o.businessTypeCode || 'ORDER_DELIVERY'}
                          </span>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-medium text-gray-900">{o.customerName || o.customerId}</p>
                        <p className="text-xs text-gray-500">{o.customerPhone || '-'}</p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600 font-medium">
                      {o.fulfillmentMode === 'DELIVERY' ? (
                        <span className="inline-flex items-center text-teal-700">
                          <Truck className="w-3.5 h-3.5 mr-1" />
                          Delivery
                        </span>
                      ) : (
                        <span className="text-slate-600">Walk-in Pickup</span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600">
                      {o.orderItems?.length || 0} item(s)
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="text-sm font-bold text-gray-900">₹{(o.totalAmount || 0).toLocaleString()}</p>
                        <p className="text-xs text-gray-500">
                          Paid: ₹{o.paidAmount || 0} |{' '}
                          <span className={o.pendingAmount > 0 ? 'text-amber-600 font-semibold' : 'text-emerald-600'}>
                            Pending: ₹{o.pendingAmount || 0}
                          </span>
                        </p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={o.orderStatus} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm space-x-2">
                      {o.pendingAmount > 0 && (
                        <button
                          onClick={() => openPaymentModal(o)}
                          className="px-2.5 py-1 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded text-xs font-semibold hover:bg-emerald-100"
                        >
                          Record Pay
                        </button>
                      )}
                      <button
                        onClick={() => openStatusModal(o)}
                        className="px-2.5 py-1 bg-slate-100 text-slate-700 rounded text-xs font-semibold hover:bg-slate-200"
                      >
                        Status
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Create Order Modal */}
      <Modal isOpen={isCreateModalOpen} onClose={() => setIsCreateModalOpen(false)} title="Create New Order">
        <form onSubmit={handleCreateOrder} className="space-y-4 max-h-[80vh] overflow-y-auto pr-1">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Customer *</label>
              <select
                required
                value={createForm.customerId}
                onChange={(e) => handleCustomerSelect(e.target.value)}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="">-- Choose Customer --</option>
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.phone})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Business Type *</label>
              <select
                value={createForm.businessTypeCode}
                onChange={(e) => setCreateForm({ ...createForm, businessTypeCode: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-semibold"
              >
                {businessTypes.map((bt) => (
                  <option key={bt.code} value={bt.code}>
                    {bt.displayName}
                  </option>
                ))}
                {businessTypes.length === 0 && (
                  <>
                    <option value="LAUNDRY">Laundry Management</option>
                    <option value="WATER_DELIVERY">Water Delivery</option>
                    <option value="MILK_DELIVERY">Milk Delivery</option>
                    <option value="TIFFIN_DELIVERY">Tiffin Delivery</option>
                    <option value="OTHER">Other</option>
                  </>
                )}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Fulfillment Mode</label>
              <select
                value={createForm.fulfillmentMode}
                onChange={(e) => setCreateForm({ ...createForm, fulfillmentMode: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="CUSTOMER_COLLECTION">Walk-in / In-Store Pickup</option>
                <option value="DELIVERY">Doorstep Delivery</option>
              </select>
            </div>

            {createForm.fulfillmentMode === 'DELIVERY' && (
              <div>
                <label className="block text-xs font-semibold text-gray-700 uppercase">Delivery Address</label>
                <input
                  type="text"
                  value={createForm.deliveryAddress}
                  onChange={(e) => setCreateForm({ ...createForm, deliveryAddress: e.target.value })}
                  placeholder="Delivery address"
                  className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
                />
              </div>
            )}
          </div>

          {/* Add Item Section */}
          <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 space-y-3">
            <div className="flex justify-between items-center">
              <label className="text-xs font-bold text-gray-700 uppercase">Order Items</label>
              <select
                onChange={(e) => {
                  if (e.target.value) {
                    addItemToOrder(e.target.value);
                    e.target.value = '';
                  }
                }}
                className="px-3 py-1.5 border border-gray-300 rounded-lg text-xs font-semibold bg-white"
              >
                <option value="">+ Add Item from Catalog</option>
                {products
                  .filter((p) => p.businessTypeCode === createForm.businessTypeCode || !p.businessTypeCode)
                  .map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.productName} (₹{p.sellingPrice})
                    </option>
                  ))}
              </select>
            </div>

            {createForm.items.length === 0 ? (
              <p className="text-xs text-gray-400 italic py-2">No items added yet. Select from the dropdown above.</p>
            ) : (
              <div className="space-y-2">
                {createForm.items.map((item, idx) => (
                  <div key={idx} className="flex items-center space-x-2 bg-white p-2 rounded border border-gray-100">
                    <span className="text-xs font-semibold text-gray-800 flex-1">{item.itemName}</span>
                    <input
                      type="number"
                      min={1}
                      value={item.quantity}
                      onChange={(e) => updateItem(idx, 'quantity', e.target.value)}
                      className="w-16 px-2 py-1 border rounded text-xs text-center font-bold"
                    />
                    <span className="text-xs text-gray-500">x ₹</span>
                    <input
                      type="number"
                      min={0}
                      value={item.unitPrice}
                      onChange={(e) => updateItem(idx, 'unitPrice', e.target.value)}
                      className="w-20 px-2 py-1 border rounded text-xs font-bold"
                    />
                    <span className="text-xs font-bold text-gray-900 w-16 text-right">
                      ₹{((Number(item.quantity) || 0) * (Number(item.unitPrice) || 0)).toLocaleString()}
                    </span>
                    <button
                      type="button"
                      onClick={() => removeItem(idx)}
                      className="text-rose-500 hover:text-rose-700 p-1"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Pricing calculations */}
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Discount (₹)</label>
              <input
                type="number"
                min={0}
                value={createForm.discount}
                onChange={(e) => setCreateForm({ ...createForm, discount: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Tax (₹)</label>
              <input
                type="number"
                min={0}
                value={createForm.tax}
                onChange={(e) => setCreateForm({ ...createForm, tax: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              />
            </div>
          </div>

          <div className="p-3 bg-indigo-50 rounded-lg flex justify-between items-center text-indigo-950">
            <span className="font-bold text-sm">Total Calculated Order Value:</span>
            <span className="text-xl font-black">₹{totalAmount.toLocaleString()}</span>
          </div>

          {/* Payment collection */}
          <div className="grid grid-cols-3 gap-3">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Upfront Paid (₹)</label>
              <input
                type="number"
                min={0}
                max={totalAmount}
                value={createForm.paidAmount}
                onChange={(e) => setCreateForm({ ...createForm, paidAmount: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-bold"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Payment Method</label>
              <select
                value={createForm.paymentMethod}
                onChange={(e) => setCreateForm({ ...createForm, paymentMethod: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="CASH">Cash</option>
                <option value="UPI">UPI / QR</option>
                <option value="CARD">Card</option>
                <option value="NET_BANKING">Net Banking</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Payment Reference</label>
              <input
                type="text"
                value={createForm.paymentReference}
                onChange={(e) => setCreateForm({ ...createForm, paymentReference: e.target.value })}
                placeholder="UPI Ref / Txn ID"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-mono"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Notes</label>
            <textarea
              rows={2}
              value={createForm.notes}
              onChange={(e) => setCreateForm({ ...createForm, notes: e.target.value })}
              placeholder="Special instructions or customer requests"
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
              {isSubmitting ? 'Creating...' : 'Confirm Order'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Update Status Modal */}
      <Modal isOpen={isStatusModalOpen} onClose={() => setIsStatusModalOpen(false)} title={`Update Status: ${selectedOrder?.orderNumber}`}>
        <form onSubmit={handleUpdateStatus} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Target Status *</label>
            <select
              value={statusForm.status}
              onChange={(e) => setStatusForm({ ...statusForm, status: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-semibold"
            >
              <option value="CREATED">CREATED</option>
              <option value="PROCESSING">PROCESSING</option>
              <option value="READY_FOR_PICKUP">READY_FOR_PICKUP</option>
              <option value="DELIVERED">DELIVERED / COMPLETED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Notes</label>
            <textarea
              rows={2}
              value={statusForm.notes}
              onChange={(e) => setStatusForm({ ...statusForm, notes: e.target.value })}
              placeholder="Reason or update details"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          {/* Status history audit trail preview */}
          {selectedOrder?.statusHistory && selectedOrder.statusHistory.length > 0 && (
            <div className="p-3 bg-gray-50 rounded-lg border border-gray-200">
              <p className="text-xs font-bold text-gray-700 uppercase mb-2">Status Transition History</p>
              <div className="space-y-1.5 text-xs text-gray-600">
                {selectedOrder.statusHistory.map((h, i) => (
                  <div key={i} className="flex justify-between items-center">
                    <span>
                      <strong>{h.newStatus}</strong> ({h.updatedBy || 'Staff'})
                    </span>
                    <span className="text-[11px] text-gray-400">
                      {h.updateTime ? new Date(h.updateTime).toLocaleTimeString() : ''}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}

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
              {isSubmitting ? 'Updating...' : 'Save Status'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Payment Modal */}
      <Modal isOpen={isPaymentModalOpen} onClose={() => setIsPaymentModalOpen(false)} title={`Record Payment: ${selectedOrder?.orderNumber}`}>
        <form onSubmit={handleRecordPayment} className="space-y-4">
          <div className="p-3 bg-emerald-50 rounded-lg border border-emerald-200">
            <p className="text-sm text-emerald-900">
              Customer: <span className="font-bold">{selectedOrder?.customerName}</span>
            </p>
            <p className="text-xs text-emerald-700 mt-1">
              Total Order Amount: ₹{selectedOrder?.totalAmount} | Outstanding Balance: <span className="font-bold text-amber-700">₹{selectedOrder?.pendingAmount}</span>
            </p>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Amount (₹) *</label>
              <input
                type="number"
                step="0.01"
                min="0.01"
                required
                value={paymentForm.amount}
                onChange={(e) => setPaymentForm({ ...paymentForm, amount: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-semibold"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Payment Method *</label>
              <select
                value={paymentForm.paymentMethod}
                onChange={(e) => setPaymentForm({ ...paymentForm, paymentMethod: e.target.value })}
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
              >
                <option value="UPI">UPI</option>
                <option value="CASH">Cash</option>
                <option value="CARD">Card</option>
                <option value="BANK_TRANSFER">Bank Transfer</option>
                <option value="CHEQUE">Cheque</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Transaction / Reference #</label>
            <input
              type="text"
              value={paymentForm.paymentReference}
              onChange={(e) => setPaymentForm({ ...paymentForm, paymentReference: e.target.value })}
              placeholder="UPI Ref / Transaction ID"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Notes</label>
            <input
              type="text"
              value={paymentForm.notes}
              onChange={(e) => setPaymentForm({ ...paymentForm, notes: e.target.value })}
              placeholder="Optional notes"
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
              {isSubmitting ? 'Recording...' : 'Confirm Payment'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
