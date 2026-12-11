import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

export default function WeatherForecast() {
  const { t } = useTranslation();
  const [forecast, setForecast] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = (lat, lng) => {
      Promise.all([
        api.get('/weather/forecast', { params: { lat, lng } }),
        api.get('/weather/alerts', { params: { lat, lng } })
      ]).then(([f, a]) => {
        setForecast(f.data.data.forecast);
        setAlerts(a.data.data.alerts);
      }).finally(() => setLoading(false));
    };
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => load(pos.coords.latitude, pos.coords.longitude),
        () => load(17.385, 78.4867)
      );
    } else {
      load(17.385, 78.4867);
    }
  }, []);

  return (
    <div className="card">
      <h3>☁️ {t('weather.title')}</h3>
      {alerts.length > 0 && alerts.map((a, i) => (
        <p key={i} className="badge badge-warning" style={{ display: 'block', marginBottom: 8 }}>⚠️ {a.message}</p>
      ))}
      {loading ? <p>{t('weather.loading')}</p> : (
        <div style={{ display: 'flex', overflowX: 'auto', gap: 10 }}>
          {forecast.map((d, i) => (
            <div key={i} style={{ minWidth: 90, textAlign: 'center', background: '#f4f7f2', borderRadius: 10, padding: 10 }}>
              <strong>{d.day}</strong>
              <p style={{ margin: '4px 0' }}>{d.condition}</p>
              <p style={{ margin: 0 }}>{d.maxTempC}° / {d.minTempC}°</p>
              <small>{t('weather.rainChance')}: {d.rainChancePercent}%</small>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
