import React, { useState } from 'react';
import api from '../services/api';

export default function SeasonalRecommendation() {
  const [season, setSeason] = useState('kharif');
  const [rainfallLevel, setRainfallLevel] = useState('LOW');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const getRecommendation = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/crop/recommend', { params: { season, rainfallLevel } });
      setResult(data);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>🌦️ Seasonal Crop Recommendation</h3>
      <p style={{ fontSize: '0.85rem', color: '#555' }}>
        e.g. "Paddy is suitable in November this year because rainfall is expected to be less and soil conditions are favorable."
      </p>

      <div className="form-group">
        <label>Season</label>
        <select value={season} onChange={(e) => setSeason(e.target.value)}>
          <option value="kharif">Kharif (Jun-Oct)</option>
          <option value="rabi">Rabi (Nov-Mar)</option>
        </select>
      </div>
      <div className="form-group">
        <label>Expected Rainfall This Year</label>
        <select value={rainfallLevel} onChange={(e) => setRainfallLevel(e.target.value)}>
          <option value="LOW">Less than usual</option>
          <option value="MEDIUM">Normal</option>
          <option value="HIGH">More than usual</option>
        </select>
      </div>
      <button className="btn-primary" disabled={loading} onClick={getRecommendation}>
        {loading ? 'Checking...' : 'Get Recommendation'}
      </button>

      {result && (
        <div style={{ marginTop: 14 }}>
          <p style={{ fontSize: '0.85rem', color: '#555' }}>💡 {result.message}</p>
          {result.data.recommendations.map((r, i) => (
            <div key={i} style={{
              background: i === 0 ? '#e6f4ea' : '#f4f7f2',
              borderRadius: 10, padding: 10, marginBottom: 8
            }}>
              <strong>{i === 0 ? '⭐ ' : ''}{r.crop_name}</strong> ({r.soil_type} soil)
              <p style={{ margin: '4px 0 0', fontSize: '0.8rem', color: '#555' }}>
                Needs ~{r.avg_rainfall_needed}mm rainfall · Expected yield: {r.yield_per_acre_kg} kg/acre
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
