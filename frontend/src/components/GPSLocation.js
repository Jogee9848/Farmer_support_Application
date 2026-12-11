import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

export default function GPSLocation({ farmerId }) {
  const { t } = useTranslation();
  const [location, setLocation] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!farmerId) { setLoading(false); return; }
    api.get('/gps/location', { params: { farmerId } })
      .then((res) => setLocation(res.data.data))
      .finally(() => setLoading(false));
  }, [farmerId]);

  const shareLiveLocation = () => {
    if (!navigator.geolocation) return;
    navigator.geolocation.getCurrentPosition((pos) => {
      api.post('/gps/location', {
        farmerId, latitude: pos.coords.latitude, longitude: pos.coords.longitude
      }).then(() => window.location.reload());
    });
  };

  return (
    <div className="card">
      <h3>📍 {t('gps.title')}</h3>
      {loading ? <p>{t('gps.detecting')}</p> : (
        <>
          {location ? (
            <>
              <p>Lat: {location.latitude}, Lng: {location.longitude}</p>
              <p>Nearest center: <strong>{location.nearestProcurementCenter}</strong></p>
              <a href={location.googleMapsNavLink} target="_blank" rel="noreferrer">
                <button className="btn-primary">🧭 {t('gps.navigate')}</button>
              </a>
            </>
          ) : <p>No location saved yet.</p>}
          <button className="btn-secondary" onClick={shareLiveLocation}>Update Live Location</button>
        </>
      )}
    </div>
  );
}
