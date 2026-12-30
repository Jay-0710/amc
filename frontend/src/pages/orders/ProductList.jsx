import React, { useState, useEffect } from 'react';
import { productApi, businessTypeApi } from '../../api/apiClient';
import { Modal } from '../../components/common/Modal';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Package, Plus, Search, Power, Box, Filter } from 'lucide-react';

export const ProductList = () => {
  const [products, setProducts] = useState([]);
  const [businessTypes, setBusinessTypes] = useState([]);
  const [selectedBusinessTypeFilter, setSelectedBusinessTypeFilter] = useState('ALL');
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);

  const [formData, setFormData] = useState({
    productName: '',
    businessTypeCode: 'LAUNDRY',
    productCategory: 'LAUNDRY',
    description: '',
    unit: 'PIECE',
    sellingPrice: 100,
    isReturnableAsset: false,
    returnableAssetType: '20L_WATER_CAN',
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [prodRes, btRes] = await Promise.all([
        productApi.getAll({ page: 0, size: 200 }),
        businessTypeApi.getAll().catch(() => []),
      ]);
      setProducts(prodRes?.items || []);
      setBusinessTypes(btRes || []);
    } catch (err) {
      console.error('Failed to load products:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setIsSubmitting(true);
      await productApi.create({
        ...formData,
        sellingPrice: Number(formData.sellingPrice),
      });
      setIsModalOpen(false);
      setFormData({
        productName: '',
        businessTypeCode: 'LAUNDRY',
        productCategory: 'LAUNDRY',
        description: '',
        unit: 'PIECE',
        sellingPrice: 100,
        isReturnableAsset: false,
        returnableAssetType: '20L_WATER_CAN',
      });
      await loadData();
    } catch (err) {
      alert('Failed to save product: ' + (err.response?.data?.message || err.message));
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleToggle = async (item) => {
    try {
      await productApi.toggleActive(item.id, !item.active);
      await loadData();
    } catch (err) {
      alert('Failed to toggle status: ' + (err.response?.data?.message || err.message));
    }
  };

  const filtered = products.filter((p) => {
    const matchesSearch =
      p.productName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      p.productCategory?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      p.businessTypeCode?.toLowerCase().includes(searchTerm.toLowerCase());

    const matchesType =
      selectedBusinessTypeFilter === 'ALL' ||
      p.businessTypeCode === selectedBusinessTypeFilter ||
      p.productCategory === selectedBusinessTypeFilter;

    return matchesSearch && matchesType;
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Products & Catalog Master</h2>
          <p className="text-sm text-gray-500">
            Define items, packages, units, and rates across any Order & Delivery business type
          </p>
        </div>

        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <div className="relative flex-1 sm:w-64">
            <Search className="w-4 h-4 absolute left-3 top-3 text-gray-400" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search catalog..."
              className="w-full pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
          <button
            onClick={() => setIsModalOpen(true)}
            className="flex items-center space-x-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
          >
            <Plus className="w-4 h-4" />
            <span>Add Item</span>
          </button>
        </div>
      </div>

      {/* Business Type Filter Tabs */}
      <div className="flex flex-wrap gap-2 items-center bg-white p-3 rounded-xl border border-gray-100 shadow-sm">
        <span className="text-xs font-bold text-gray-500 uppercase px-2 flex items-center">
          <Filter className="w-3.5 h-3.5 mr-1" />
          Business Type:
        </span>
        <button
          onClick={() => setSelectedBusinessTypeFilter('ALL')}
          className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
            selectedBusinessTypeFilter === 'ALL'
              ? 'bg-indigo-600 text-white'
              : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
          }`}
        >
          All Types ({products.length})
        </button>
        {businessTypes.map((bt) => {
          const count = products.filter((p) => p.businessTypeCode === bt.code).length;
          return (
            <button
              key={bt.code}
              onClick={() => setSelectedBusinessTypeFilter(bt.code)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                selectedBusinessTypeFilter === bt.code
                  ? 'bg-indigo-600 text-white'
                  : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
              }`}
            >
              {bt.displayName} {count > 0 && `(${count})`}
            </button>
          );
        })}
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <LoadingSpinner message="Loading catalog..." />
        ) : filtered.length === 0 ? (
          <div className="text-center py-12 text-gray-500">No products configured yet for this business filter.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Product</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Business Type</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Unit</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Price (₹)</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Returnable Container</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filtered.map((item) => (
                  <tr key={item.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center space-x-3">
                        <div className="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold">
                          <Package className="w-4 h-4" />
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-gray-900">{item.productName}</p>
                          <p className="text-xs text-gray-500">{item.description || '-'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="px-2 py-0.5 rounded text-xs font-semibold bg-indigo-50 text-indigo-700">
                        {item.businessTypeCode || item.productCategory || 'STANDARD'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-600 font-medium">
                      {item.unit || 'PIECE'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-bold text-gray-900">
                      ₹{(item.sellingPrice || 0).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {item.isReturnableAsset ? (
                        <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-amber-50 text-amber-700 border border-amber-200">
                          <Box className="w-3 h-3 mr-1" />
                          {item.returnableAssetType || 'RETURNABLE_CAN'}
                        </span>
                      ) : (
                        <span className="text-xs text-gray-400">Standard / Consumable</span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <StatusBadge status={item.active ? 'ACTIVE' : 'INACTIVE'} />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
                      <button
                        onClick={() => handleToggle(item)}
                        title={item.active ? 'Deactivate' : 'Activate'}
                        className={`p-1.5 rounded-lg ${
                          item.active ? 'text-rose-600 hover:bg-rose-50' : 'text-emerald-600 hover:bg-emerald-50'
                        }`}
                      >
                        <Power className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Add Item Modal */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Add Product or Catalog Item">
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Product / Service Name *</label>
            <input
              type="text"
              required
              value={formData.productName}
              onChange={(e) => setFormData({ ...formData, productName: e.target.value })}
              placeholder="e.g. Dry Clean - Suit (2 Pcs), 20L Water Can, Cow Milk 1L, Lunch Meal"
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Business Type *</label>
              <select
                value={formData.businessTypeCode}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    businessTypeCode: e.target.value,
                    productCategory: e.target.value,
                  })
                }
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-semibold"
              >
                {businessTypes.map((bt) => (
                  <option key={bt.code} value={bt.code}>
                    {bt.displayName} ({bt.code})
                  </option>
                ))}
                {businessTypes.length === 0 && (
                  <>
                    <option value="LAUNDRY">Laundry Management</option>
                    <option value="WATER_DELIVERY">Water Delivery</option>
                    <option value="MILK_DELIVERY">Milk Delivery</option>
                    <option value="TIFFIN_DELIVERY">Tiffin Delivery</option>
                    <option value="GROCERY_DELIVERY">Grocery Delivery</option>
                    <option value="OTHER">Other</option>
                  </>
                )}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 uppercase">Unit of Measure</label>
              <input
                type="text"
                value={formData.unit}
                onChange={(e) => setFormData({ ...formData, unit: e.target.value })}
                placeholder="PIECE / CAN / LITRE / KG / MEAL / MONTH"
                className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-mono"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Selling Price (₹) *</label>
            <input
              type="number"
              min={0}
              required
              value={formData.sellingPrice}
              onChange={(e) => setFormData({ ...formData, sellingPrice: e.target.value })}
              className="mt-1 w-full px-3 py-2 border rounded-lg text-sm font-bold text-gray-900"
            />
          </div>

          {/* Returnable Asset Options */}
          <div className="p-3 bg-amber-50 rounded-lg border border-amber-200 space-y-2">
            <label className="flex items-center space-x-2 text-xs font-bold text-amber-900 cursor-pointer">
              <input
                type="checkbox"
                checked={formData.isReturnableAsset}
                onChange={(e) => setFormData({ ...formData, isReturnableAsset: e.target.checked })}
                className="rounded border-amber-300 text-amber-600 focus:ring-amber-500"
              />
              <span>Product Includes Returnable Container / Asset</span>
            </label>
            <p className="text-[11px] text-amber-800">
              When enabled, selling this product will automatically record an asset debit against the customer's returnable ledger.
            </p>

            {formData.isReturnableAsset && (
              <div className="pt-2">
                <label className="block text-xs font-semibold text-amber-900 uppercase">Asset Identifier Code</label>
                <input
                  type="text"
                  value={formData.returnableAssetType}
                  onChange={(e) => setFormData({ ...formData, returnableAssetType: e.target.value })}
                  placeholder="e.g. 20L_WATER_CAN, GLASS_MILK_BOTTLE, TIFFIN_BOX_3_TIER"
                  className="mt-1 w-full px-3 py-1.5 border rounded-lg text-xs font-mono uppercase bg-white"
                />
              </div>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 uppercase">Description</label>
            <textarea
              rows={2}
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              placeholder="Brief details or service specs"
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
              {isSubmitting ? 'Saving...' : 'Save Product'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
