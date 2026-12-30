import React from 'react';

export const StatCard = ({ title, value, icon: Icon, change, changeType = 'positive', subtitle, color = 'indigo' }) => {
  const colorMap = {
    indigo: 'bg-indigo-50 text-indigo-600',
    emerald: 'bg-emerald-50 text-emerald-600',
    amber: 'bg-amber-50 text-amber-600',
    blue: 'bg-blue-50 text-blue-600',
    rose: 'bg-rose-50 text-rose-600',
    purple: 'bg-purple-50 text-purple-600',
  };

  const iconClasses = colorMap[color] || colorMap.indigo;

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 flex items-start justify-between">
      <div className="space-y-1">
        <p className="text-sm font-medium text-gray-500">{title}</p>
        <p className="text-2xl font-bold text-gray-900">{value !== undefined && value !== null ? value : '-'}</p>
        {subtitle && <p className="text-xs text-gray-400 mt-1">{subtitle}</p>}
        {change && (
          <p
            className={`text-xs font-medium mt-1 ${
              changeType === 'positive' ? 'text-emerald-600' : 'text-rose-600'
            }`}
          >
            {change}
          </p>
        )}
      </div>
      {Icon && (
        <div className={`p-3 rounded-lg ${iconClasses}`}>
          <Icon className="w-6 h-6" />
        </div>
      )}
    </div>
  );
};
