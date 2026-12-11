import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

export default function PaymentLink({ farmerId }) {
  const { t } = useTranslation();
  const [amount, setAmount] = useState('');
  const [qr, setQr] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (farmerId) {
      api.get('/payment/history', { params: { farmerId } }).then((res) => setHistory(res.data.data));
    }
  }, [farmerId]);

  const generateQr = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data } = await api.get('/payment/qr', { params: { amount, farmerId, purpose: 'Govt Store Order' } });
      setQr(data.data);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>💳 {t('payment.title')}</h3>
      <form onSubmit={generateQr}>
        <div className="form-group">
          <label>{t('payment.amount')} (₹)</label>
          <input type="number" min="1" value={amount} onChange={(e) => setAmount(e.target.value)} required />
        </div>
        <button className="btn-primary" disabled={loading}>{t('payment.generateQr')}</button>
      </form>

      {qr && (
        <div style={{ textAlign: 'center', marginTop: 14 }}>
          <img src={qr.qrCodeBase64} alt="UPI QR Code" style={{ width: 180, height: 180 }} />
          <p><a href={qr.upiLink}>Open in UPI app</a></p>
          <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
            <a href={qr.phonePeLink} style={{ flex: 1 }}>
              <button type="button" className="btn-secondary" style={{ fontSize: '0.85rem' }}>Pay with PhonePe</button>
            </a>
            <a href={qr.googlePayLink} style={{ flex: 1 }}>
              <button type="button" className="btn-secondary" style={{ fontSize: '0.85rem' }}>Pay with Google Pay</button>
            </a>
          </div>
          <p style={{ fontSize: '0.75rem', color: '#888', marginTop: 6 }}>
            App buttons only work when opened on a phone with that app installed.
          </p>
        </div>
      )}

      <h4 style={{ marginTop: 18 }}>{t('payment.history')}</h4>
      <table style={{ width: '100%', fontSize: '0.85rem', borderCollapse: 'collapse' }}>
        <tbody>
          {history.map((tx) => (
            <tr key={tx.transactionId} style={{ borderBottom: '1px solid #eee' }}>
              <td style={{ padding: '6px 0' }}>{tx.receiptNumber}</td>
              <td>₹{tx.amount}</td>
              <td><span className={`badge ${tx.status === 'SUCCESS' ? 'badge-success' : 'badge-warning'}`}>{tx.status}</span></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
