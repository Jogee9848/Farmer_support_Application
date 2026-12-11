import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

export default function CropCalculator() {
  const { t } = useTranslation();
  const [crops, setCrops] = useState(['Paddy']);
  const [cropType, setCropType] = useState('Paddy');
  const [acreage, setAcreage] = useState('');
  const [soilType, setSoilType] = useState('alluvial');
  const [season, setSeason] = useState('kharif');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api.get('/crop/list').then((res) => {
      if (res.data.data && res.data.data.length > 0) setCrops(res.data.data);
    });
  }, []);

  const calculate = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data } = await api.post('/crop/calculate', { acreage, cropType, soilType, season });
      setResult(data.data);
    } catch {
      setResult(null);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>🌱 {t('crop.title')}</h3>
      <form onSubmit={calculate}>
        <div className="form-group">
          <label>Crop</label>
          <select value={cropType} onChange={(e) => setCropType(e.target.value)}>
            {crops.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div className="form-group">
          <label>{t('crop.acreage')}</label>
          <input type="number" step="0.1" min="0.1" value={acreage}
                 onChange={(e) => setAcreage(e.target.value)} required />
        </div>
        <div className="form-group">
          <label>{t('crop.soilType')}</label>
          <select value={soilType} onChange={(e) => setSoilType(e.target.value)}>
            <option value="alluvial">Alluvial</option>
            <option value="clay">Clay</option>
            <option value="loamy">Loamy</option>
            <option value="sandy">Sandy</option>
          </select>
        </div>
        <div className="form-group">
          <label>{t('crop.season')}</label>
          <select value={season} onChange={(e) => setSeason(e.target.value)}>
            <option value="kharif">Kharif</option>
            <option value="rabi">Rabi</option>
          </select>
        </div>
        <button className="btn-primary" disabled={loading}>{t('crop.calculate')}</button>
      </form>

      {result && (
        <div style={{ marginTop: 14 }}>
          <p><strong>Crop:</strong> {result.cropType}</p>
          <p><strong>{t('crop.estimatedYield')}:</strong> {result.estimatedYieldKg} kg</p>
          <p><strong>{t('crop.estimatedBags')}:</strong> {result.estimatedBags75kg}</p>
          {result.usedFallbackEstimate && (
            <p style={{ fontSize: '0.75rem', color: '#888' }}>
              (General estimate - exact data for this crop/soil/season combo isn't in our database yet)
            </p>
          )}
        </div>
      )}
    </div>
  );
}
