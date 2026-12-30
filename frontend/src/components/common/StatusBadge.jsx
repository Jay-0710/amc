import React from 'react';

const STATUS_COLORS = {
  // Common states
  ACTIVE: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  INACTIVE: 'bg-gray-100 text-gray-800 border-gray-200',
  SUSPENDED: 'bg-rose-100 text-rose-800 border-rose-200',
  PENDING: 'bg-amber-100 text-amber-800 border-amber-200',

  // Service Request & Visit states
  OPEN: 'bg-blue-100 text-blue-800 border-blue-200',
  ASSIGNED: 'bg-purple-100 text-purple-800 border-purple-200',
  SCHEDULED: 'bg-cyan-100 text-cyan-800 border-cyan-200',
  IN_PROGRESS: 'bg-indigo-100 text-indigo-800 border-indigo-200',
  ON_HOLD: 'bg-yellow-100 text-yellow-800 border-yellow-200',
  RESOLVED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  COMPLETED: 'bg-green-100 text-green-800 border-green-200',
  CANCELLED: 'bg-red-100 text-red-800 border-red-200',
  CLOSED: 'bg-slate-100 text-slate-800 border-slate-200',

  // Priority
  LOW: 'bg-gray-100 text-gray-700 border-gray-200',
  MEDIUM: 'bg-blue-100 text-blue-700 border-blue-200',
  HIGH: 'bg-amber-100 text-amber-800 border-amber-200',
  URGENT: 'bg-red-100 text-red-800 border-red-200',
  EMERGENCY: 'bg-rose-200 text-rose-900 border-rose-300 font-bold',

  // Order & Delivery states
  RECEIVED: 'bg-blue-100 text-blue-800 border-blue-200',
  PROCESSING: 'bg-indigo-100 text-indigo-800 border-indigo-200',
  READY_FOR_PICKUP: 'bg-teal-100 text-teal-800 border-teal-200',
  OUT_FOR_DELIVERY: 'bg-amber-100 text-amber-800 border-amber-200',
  DELIVERED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  FAILED: 'bg-red-100 text-red-800 border-red-200',

  // Payment states
  PAID: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  PARTIAL: 'bg-amber-100 text-amber-800 border-amber-200',
  UNPAID: 'bg-rose-100 text-rose-800 border-rose-200',
};

export const StatusBadge = ({ status, className = '' }) => {
  if (!status) return null;
  const colorClass = STATUS_COLORS[status.toUpperCase()] || 'bg-gray-100 text-gray-800 border-gray-200';

  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${colorClass} ${className}`}
    >
      {status.replace(/_/g, ' ')}
    </span>
  );
};
