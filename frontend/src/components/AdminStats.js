import React, { useEffect, useState } from 'react';
import api from '../services/api';

export default function AdminStats() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/admin/stats').then((res) => setStats(res.data.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="card"><h3>📈 Platform Statistics</h3><p>Loading...</p></div>;
  if (!stats) return null;

  const items = [
    { label: 'Registered Farmers', value: stats.totalRegisteredFarmers },
    { label: 'Sold to Govt (count)', value: stats.totalSoldToGovtCount },
    { label: 'Quantity Sold to Govt (kg)', value: stats.totalQuantitySoldToGovtKg },
    { label: 'Total Govt Payout (₹)', value: stats.totalGovtPayoutAmount },
    { label: 'Store Orders Placed', value: stats.totalOrdersFromGovtStore },
    { label: 'Quantity Bought from Store', value: stats.totalQuantityPurchasedFromGovtStore },
    { label: 'Spent at Govt Store (₹)', value: stats.totalSpentAtGovtStore },
    { label: 'Open Market Listings', value: stats.totalOpenMarketListings },
    { label: 'Disaster Reports Filed', value: stats.totalDisasterReports },
    { label: 'Compensation Paid (₹)', value: stats.totalCompensationPaid },
  ];

  return (
    <div className="card">
      <h3>📈 Platform Statistics</h3>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: 10, marginTop: 10 }}>
        {items.map((item) => (
          <div key={item.label} style={{ background: '#f4f7f2', borderRadius: 10, padding: 10, textAlign: 'center' }}>
            <div style={{ fontSize: '1.3rem', fontWeight: 700, color: '#1b5e20' }}>{item.value}</div>
            <div style={{ fontSize: '0.75rem', color: '#555', marginTop: 4 }}>{item.label}</div>
          </div>
        ))}
      </div>
      <p style={{ fontSize: '0.75rem', color: '#888', marginTop: 10 }}>
        Live figures from the database - updates automatically as farmers register, sell, and order.
      </p>
    </div>
  );
}
