import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import farmerBg from '../assets/farmer-bg.jpg';

export default function RegistrationForm() {
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '', phoneNumber: '', aadhaarNumber: '', password: '',
    village: '', district: '', state: '', pincode: '',
    latitude: '', longitude: '', preferredLang: i18n.language || 'en'
  });
  const [status, setStatus] = useState({ loading: false, error: '', success: false });

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const detectLocation = () => {
    if (!navigator.geolocation) {
      setStatus((s) => ({ ...s, error: 'Geolocation not supported on this device' }));
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => setForm((f) => ({
        ...f,
        latitude: pos.coords.latitude.toFixed(6),
        longitude: pos.coords.longitude.toFixed(6)
      })),
      () => setStatus((s) => ({ ...s, error: 'Unable to fetch location. Enable GPS permissions.' }))
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ loading: true, error: '', success: false });
    try {
      await api.post('/auth/register', form);
      setStatus({ loading: false, error: '', success: true });
      setTimeout(() => navigate('/login'), 1200);
    } catch (err) {
      setStatus({ loading: false, error: err.response?.data?.message || 'Registration failed', success: false });
    }
  };

  const changeLang = (lang) => {
    i18n.changeLanguage(lang);
    setForm((f) => ({ ...f, preferredLang: lang }));
  };

  return (
    <div className="hero-bg" style={{
      backgroundImage: `linear-gradient(rgba(27,94,32,0.55), rgba(27,94,32,0.75)), url(${farmerBg})`,
      backgroundSize: 'cover', backgroundPosition: 'center'
    }}>
      <div className="hero-card">
        <div className="lang-switcher" style={{ textAlign: 'right', marginBottom: 8 }}>
          <select value={i18n.language} onChange={(e) => changeLang(e.target.value)}>
            <option value="en">English</option>
            <option value="hi">हिंदी</option>
            <option value="te">తెలుగు</option>
          </select>
        </div>

        <h1 className="hero-title">🌾 {t('appName')}</h1>
        <p className="hero-tagline">{t('tagline')}</p>
        <h2 style={{ fontSize: '1.1rem', color: '#333' }}>{t('register.title')}</h2>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>{t('register.fullName')}</label>
            <input name="fullName" value={form.fullName} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>{t('register.phone')}</label>
            <input name="phoneNumber" value={form.phoneNumber} onChange={handleChange}
                   pattern="[0-9]{10}" maxLength={10} required />
          </div>
          <div className="form-group">
            <label>{t('register.aadhaar')}</label>
            <input name="aadhaarNumber" value={form.aadhaarNumber} onChange={handleChange}
                   pattern="[0-9]{12}" maxLength={12} required />
          </div>
          <div className="form-group">
            <label>{t('register.password')}</label>
            <input type="password" name="password" value={form.password} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>{t('register.village')}</label>
            <input name="village" value={form.village} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>{t('register.district')}</label>
            <input name="district" value={form.district} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>{t('register.state')}</label>
            <input name="state" value={form.state} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>{t('register.pincode')}</label>
            <input name="pincode" value={form.pincode} onChange={handleChange} />
          </div>

          <button type="button" className="btn-secondary" onClick={detectLocation}>
            📍 {t('register.useMyLocation')}
          </button>
          {form.latitude && (
            <p style={{ fontSize: '0.8rem', color: '#2e7d32' }}>📍 {form.latitude}, {form.longitude}</p>
          )}

          {status.error && <p style={{ color: 'crimson' }}>{status.error}</p>}
          {status.success && <p style={{ color: 'green' }}>{t('register.success')}</p>}

          <button type="submit" className="btn-primary" disabled={status.loading} style={{ marginTop: 10 }}>
            {status.loading ? t('common.loading') : t('register.submit')}
          </button>
        </form>
        <p style={{ textAlign: 'center', marginTop: 12 }}>
          <a href="/login">{t('register.haveAccount')}</a>
        </p>
      </div>
    </div>
  );
}
