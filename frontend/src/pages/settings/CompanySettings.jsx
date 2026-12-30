import React from 'react';
import { useAuth } from '../../context/AuthContext';
import { StatusBadge } from '../../components/common/StatusBadge';
import { Building, ShieldCheck, Mail, Phone, MapPin, Layers } from 'lucide-react';

export const CompanySettings = () => {
  const { company, user } = useAuth();

  return (
    <div className="space-y-6 max-w-4xl">
      <div>
        <h2 className="text-2xl font-bold text-gray-900">Company Profile & Configuration</h2>
        <p className="text-sm text-gray-500">
          Manage tenant identity, subscribed features, and business operating details
        </p>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 space-y-6">
        <div className="flex items-center space-x-4 pb-6 border-b border-gray-100">
          <div className="w-14 h-14 rounded-2xl bg-indigo-600 text-white flex items-center justify-center font-bold text-xl shadow-md">
            {company?.name ? company.name.charAt(0).toUpperCase() : 'B'}
          </div>
          <div>
            <h3 className="text-xl font-bold text-gray-900">{company?.name || 'LocalBiz Business'}</h3>
            <div className="flex items-center space-x-2 mt-1">
              <span className="font-mono text-xs text-gray-500">ID: {company?.id}</span>
              <span className="text-gray-300">•</span>
              <StatusBadge status={company?.state || 'ACTIVE'} />
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 text-sm">
          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Business Type</p>
            <p className="font-semibold text-gray-800">{company?.businessType || 'MULTI_CATEGORY'}</p>
          </div>

          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Subscription Plan</p>
            <p className="font-semibold text-gray-800">{company?.subscriptionPlanId || 'Standard Plan'}</p>
          </div>

          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Contact Email</p>
            <p className="text-gray-700">{company?.email || user?.email || '-'}</p>
          </div>

          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Contact Phone</p>
            <p className="text-gray-700">{company?.phone || '-'}</p>
          </div>

          <div className="md:col-span-2">
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Address</p>
            <p className="text-gray-700">
              {company?.address ? `${company.address}, ${company.city || ''} ${company.state || ''} ${company.pincode || ''}` : 'No physical address configured'}
            </p>
          </div>
        </div>

        <div className="pt-6 border-t border-gray-100">
          <h4 className="text-sm font-bold text-gray-900 mb-3 flex items-center space-x-2">
            <Layers className="w-4 h-4 text-indigo-600" />
            <span>Primary Business Engines</span>
          </h4>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div
              className={`p-4 rounded-xl border ${
                company?.enabledModules?.includes('SERVICE_AMC')
                  ? 'bg-indigo-50/50 border-indigo-200'
                  : 'bg-gray-50 border-gray-200 opacity-60'
              }`}
            >
              <div className="flex justify-between items-center mb-1">
                <span className="font-bold text-sm text-indigo-900">Service & AMC Management</span>
                <span
                  className={`text-xs px-2 py-0.5 rounded font-semibold ${
                    company?.enabledModules?.includes('SERVICE_AMC')
                      ? 'bg-indigo-600 text-white'
                      : 'bg-gray-200 text-gray-600'
                  }`}
                >
                  {company?.enabledModules?.includes('SERVICE_AMC') ? 'ENABLED' : 'DISABLED'}
                </span>
              </div>
              <p className="text-xs text-gray-600">
                Customer equipment tracking, field service requests, technician visits, and non-destructive AMC renewals.
              </p>
            </div>

            <div
              className={`p-4 rounded-xl border ${
                company?.enabledModules?.includes('ORDER_DELIVERY')
                  ? 'bg-emerald-50/50 border-emerald-200'
                  : 'bg-gray-50 border-gray-200 opacity-60'
              }`}
            >
              <div className="flex justify-between items-center mb-1">
                <span className="font-bold text-sm text-emerald-900">Order & Delivery Management</span>
                <span
                  className={`text-xs px-2 py-0.5 rounded font-semibold ${
                    company?.enabledModules?.includes('ORDER_DELIVERY')
                      ? 'bg-emerald-600 text-white'
                      : 'bg-gray-200 text-gray-600'
                  }`}
                >
                  {company?.enabledModules?.includes('ORDER_DELIVERY') ? 'ENABLED' : 'DISABLED'}
                </span>
              </div>
              <p className="text-xs text-gray-600">
                Single engine supporting multiple workflows: Walk-in Laundry Management and Recurring Water Can Delivery.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
