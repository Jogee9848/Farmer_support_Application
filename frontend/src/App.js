import React from 'react';
import { BrowserRouter, Routes, Route, Link, Navigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import './i18n/i18n';
import './styles/App.css';

import RegistrationForm from './components/RegistrationForm';
import Login from './components/Login';
import Dashboard from './components/Dashboard';

function TopNav() {
  const { t, i18n } = useTranslation();
  const isLoggedIn = !!localStorage.getItem('token');

  const logout = () => {
    localStorage.clear();
    window.location.href = '/login';
  };

  return (
    <div className="top-nav">
      <Link to="/" className="brand" style={{ color: 'white', textDecoration: 'none' }}>🌾 {t('appName')}</Link>
      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
        <div className="lang-switcher">
          <select value={i18n.language} onChange={(e) => i18n.changeLanguage(e.target.value)}>
            <option value="en">EN</option>
            <option value="hi">हिं</option>
            <option value="te">తె</option>
          </select>
        </div>
        {isLoggedIn ? (
          <button className="btn-secondary" style={{ width: 'auto', padding: '6px 12px' }} onClick={logout}>Logout</button>
        ) : (
          <Link to="/login" style={{ color: 'white' }}>{t('nav.login')}</Link>
        )}
      </div>
    </div>
  );
}

function PrivateRoute({ children }) {
  return localStorage.getItem('token') ? children : <Navigate to="/login" />;
}

export default function App() {
  return (
    <BrowserRouter>
      <TopNav />
      <Routes>
        <Route path="/" element={<Navigate to="/register" />} />
        <Route path="/register" element={<RegistrationForm />} />
        <Route path="/login" element={<Login />} />
        <Route path="/dashboard" element={<PrivateRoute><Dashboard /></PrivateRoute>} />
      </Routes>
    </BrowserRouter>
  );
}
