import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

const CROP_OPTIONS = ['Paddy', 'Wheat', 'Maize', 'Cotton', 'Groundnut', 'Sugarcane', 'Soybean', 'Jowar'];

export default function MarketplaceGovtSale({ farmerId }) {
  const { t } = useTranslation();
  const [mode, setMode] = useState('govt');
  const [cropType, setCropType] = useState('Paddy');
  const [quantityKg, setQuantityKg] = useState('');
  const [expectedPrice, setExpectedPrice] = useState('');
  const [center, setCenter] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const sellToGovernment = async (e) => {
    e.preventDefault();
    setLoading(true); setError(''); setResult(null);
    try {
      const { data } = await api.post('/marketplace/sell-to-govt', {
        farmerId, cropType, quantityKg, procurementCenter: center || undefined
      });
      setResult(data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Sale failed. Try again.');
    } finally {
      setLoading(false);
    }
  };

  const listOpenMarket = async (e) => {
    e.preventDefault();
    setLoading(true); setError(''); setResult(null);
    try {
      const { data } = await api.post('/marketplace/list', {
        farmerId, cropType, quantityKg, expectedPrice, saleType: 'OPEN_MARKET'
      });
      setResult({ listedOpenMarket: true, listingId: data.data.listingId });
    } catch (err) {
      setError(err.response?.data?.message || 'Listing failed. Try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>🏛️ {t('marketplace.title')}</h3>
      <div style={{ display: 'flex', gap: 8, marginBottom: 14 }}>
        <button className={mode === 'govt' ? 'btn-primary' : 'btn-secondary'} style={{ flex: 1 }} onClick={() => setMode('govt')}>
          {t('marketplace.sellToGovt')}
        </button>
        <button className={mode === 'open' ? 'btn-primary' : 'btn-secondary'} style={{ flex: 1 }} onClick={() => setMode('open')}>
          {t('marketplace.sellOpenMarket')}
        </button>
      </div>

      {mode === 'govt' && <p style={{ fontSize: '0.85rem', color: '#555' }}>💡 {t('marketplace.mspNote')}</p>}
      {mode === 'govt' && (
        <a href="https://gem.gov.in" target="_blank" rel="noreferrer" style={{ display: 'block', marginBottom: 10 }}>
          <button type="button" className="btn-secondary" style={{ fontSize: '0.85rem' }}>
            🔗 Browse Government e-Marketplace (GeM) Portal
          </button>
        </a>
      )}

      <form onSubmit={mode === 'govt' ? sellToGovernment : listOpenMarket}>
        <div className="form-group">
          <label>Crop / Product Type</label>
          <select value={cropType} onChange={(e) => setCropType(e.target.value)}>
            {CROP_OPTIONS.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div className="form-group">
          <label>{t('marketplace.quantity')}</label>
          <input type="number" min="1" value={quantityKg} onChange={(e) => setQuantityKg(e.target.value)} required />
        </div>
        {mode === 'open' && (
          <div className="form-group">
            <label>{t('marketplace.expectedPrice')}</label>
            <input type="number" min="1" value={expectedPrice} onChange={(e) => setExpectedPrice(e.target.value)} required />
          </div>
        )}
        {mode === 'govt' && (
          <div className="form-group">
            <label>Procurement Center (optional)</label>
            <input value={center} onChange={(e) => setCenter(e.target.value)} placeholder="Nearest Mandal Procurement Center" />
          </div>
        )}
        {error && <p style={{ color: 'crimson' }}>{error}</p>}
        <button className="btn-primary" disabled={loading}>
          {loading ? t('common.loading') : (mode === 'govt' ? t('marketplace.confirmSale') : t('common.submit'))}
        </button>
      </form>

      {result && result.listedOpenMarket && (
        <p className="badge badge-success" style={{ display: 'block', marginTop: 12 }}>
          ✅ {cropType} listed on marketplace (ID #{result.listingId})
        </p>
      )}
      {result && result.status === 'SOLD_TO_GOVERNMENT' && (
        <div style={{ marginTop: 14, background: '#e6f4ea', borderRadius: 10, padding: 12 }}>
          <p className="badge badge-success">✅ {result.cropType} {t('marketplace.saleSuccess')}</p>
          <p>MSP Price: ₹{result.mspPricePerKg}/kg</p>
          <p>Quantity: {result.quantityKg} kg</p>
          <p><strong>Estimated Payout: ₹{result.totalPayoutEstimate}</strong></p>
          <p>Procurement Center: {result.procurementCenter}</p>
        </div>
      )}
    </div>
  );
}
