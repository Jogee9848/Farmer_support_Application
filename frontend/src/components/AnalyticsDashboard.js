import React from 'react';
import { useTranslation } from 'react-i18next';
import { BarChart, Bar, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid, ResponsiveContainer } from 'recharts';

const yieldData = [
  { season: 'Kharif 22', yieldKg: 6200 }, { season: 'Rabi 22', yieldKg: 5400 },
  { season: 'Kharif 23', yieldKg: 7100 }, { season: 'Rabi 23', yieldKg: 6800 },
];
const incomeData = [
  { month: 'Jan', income: 12000 }, { month: 'Feb', income: 8000 },
  { month: 'Mar', income: 15000 }, { month: 'Apr', income: 21000 },
];

export default function AnalyticsDashboard() {
  const { t } = useTranslation();
  return (
    <div className="card">
      <h3>📊 {t('analytics.title')}</h3>
      <p style={{ fontSize: '0.85rem', color: '#555' }}>Yield by Season (kg)</p>
      <ResponsiveContainer width="100%" height={180}>
        <BarChart data={yieldData}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="season" fontSize={11} />
          <YAxis fontSize={11} />
          <Tooltip />
          <Bar dataKey="yieldKg" fill="#2e7d32" radius={[6, 6, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
      <p style={{ fontSize: '0.85rem', color: '#555', marginTop: 10 }}>Monthly Income (₹)</p>
      <ResponsiveContainer width="100%" height={180}>
        <LineChart data={incomeData}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="month" fontSize={11} />
          <YAxis fontSize={11} />
          <Tooltip />
          <Line type="monotone" dataKey="income" stroke="#f9a825" strokeWidth={3} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
