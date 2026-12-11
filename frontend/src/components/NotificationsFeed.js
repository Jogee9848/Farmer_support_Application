import React, { useEffect, useState } from 'react';
import api from '../services/api';

export default function NotificationsFeed({ farmerId }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!farmerId) { setLoading(false); return; }
    api.get('/notifications/my', { params: { farmerId } })
      .then((res) => setNotifications(res.data.data))
      .finally(() => setLoading(false));
  }, [farmerId]);

  return (
    <div className="card">
      <h3>🔔 Notifications</h3>
      {loading ? <p>Loading...</p> : notifications.length === 0 ? (
        <p style={{ fontSize: '0.85rem', color: '#888' }}>No notifications yet.</p>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {notifications.map((n) => (
            <div key={n.notification_id} style={{
              background: n.title === 'Compensation Credited' ? '#e6f4ea' : '#f4f7f2',
              borderRadius: 10, padding: 10
            }}>
              <strong>{n.title === 'Compensation Credited' ? '💰 ' : ''}{n.title}</strong>
              <p style={{ margin: '4px 0 0', fontSize: '0.85rem' }}>{n.message}</p>
              <small style={{ color: '#888' }}>{n.created_at}</small>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
