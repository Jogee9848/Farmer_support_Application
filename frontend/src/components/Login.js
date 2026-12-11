import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import farmerBg from '../assets/farmer-bg.jpg';

export default function Login() {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const [mode, setMode] = useState('password'); // 'password' | 'otp' | 'forgot'
  const [phoneNumber, setPhoneNumber] = useState('');
  const [password, setPassword] = useState('');
  const [otp, setOtp] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [devOtp, setDevOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [loading, setLoading] = useState(false);

  const loginSuccess = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('farmerId', data.farmerId);
    localStorage.setItem('fullName', data.fullName);
    navigate('/dashboard');
  };

  const handlePasswordLogin = async (e) => {
    e.preventDefault();
    setLoading(true); setError('');
    try {
      const { data } = await api.post('/auth/login', { phoneNumber, password });
      loginSuccess(data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  const sendOtp = async (purpose) => {
    setLoading(true); setError(''); setInfo('');
    try {
      const { data } = await api.post('/auth/send-otp', { phoneNumber, purpose });
      setOtpSent(true);
      setDevOtp(data.data.devOtp || '');
      setInfo('OTP sent. Check your Notifications in-app (no live SMS gateway connected yet).');
    } catch (err) {
      setError(err.response?.data?.message || 'Could not send OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleOtpLogin = async (e) => {
    e.preventDefault();
    setLoading(true); setError('');
    try {
      const { data } = await api.post('/auth/login-otp', { phoneNumber, otp });
      loginSuccess(data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleResetPassword = async (e) => {
    e.preventDefault();
    setLoading(true); setError(''); setInfo('');
    try {
      await api.post('/auth/reset-password', { phoneNumber, otp, newPassword });
      setInfo('Password reset! You can now log in with your new password.');
      setMode('password'); setOtpSent(false); setOtp(''); setNewPassword('');
    } catch (err) {
      setError(err.response?.data?.message || 'Reset failed');
    } finally {
      setLoading(false);
    }
  };

  const switchMode = (m) => {
    setMode(m); setError(''); setInfo(''); setOtpSent(false); setOtp(''); setDevOtp('');
  };

  return (
    <div className="hero-bg" style={{
      backgroundImage: `linear-gradient(rgba(27,94,32,0.55), rgba(27,94,32,0.75)), url(${farmerBg})`,
      backgroundSize: 'cover', backgroundPosition: 'center'
    }}>
      <div className="hero-card">
        <h1 className="hero-title">🌾 {t('appName')}</h1>
        <h2 style={{ fontSize: '1.1rem', color: '#333' }}>
          {mode === 'forgot' ? 'Reset Password' : t('nav.login')}
        </h2>

        <div style={{ display: 'flex', gap: 6, marginBottom: 14 }}>
          <button type="button" className={mode === 'password' ? 'btn-primary' : 'btn-secondary'}
            style={{ fontSize: '0.8rem', padding: '8px' }} onClick={() => switchMode('password')}>
            Password
          </button>
          <button type="button" className={mode === 'otp' ? 'btn-primary' : 'btn-secondary'}
            style={{ fontSize: '0.8rem', padding: '8px' }} onClick={() => switchMode('otp')}>
            Login with OTP
          </button>
        </div>

        {mode === 'password' && (
          <form onSubmit={handlePasswordLogin}>
            <div className="form-group">
              <label>{t('register.phone')}</label>
              <input value={phoneNumber} onChange={(e) => setPhoneNumber(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>{t('register.password')}</label>
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
            {error && <p style={{ color: 'crimson' }}>{error}</p>}
            <button className="btn-primary" disabled={loading}>
              {loading ? t('common.loading') : t('nav.login')}
            </button>
            <p style={{ textAlign: 'center', marginTop: 10 }}>
              <a href="#forgot" onClick={(e) => { e.preventDefault(); switchMode('forgot'); }}>
                Forgot password?
              </a>
            </p>
          </form>
        )}

        {mode === 'otp' && (
          <form onSubmit={handleOtpLogin}>
            <div className="form-group">
              <label>{t('register.phone')}</label>
              <input value={phoneNumber} onChange={(e) => setPhoneNumber(e.target.value)} required />
            </div>
            {!otpSent ? (
              <button type="button" className="btn-secondary" disabled={loading || !phoneNumber}
                onClick={() => sendOtp('LOGIN')}>
                {loading ? 'Sending...' : 'Send OTP'}
              </button>
            ) : (
              <>
                <div className="form-group">
                  <label>Enter OTP</label>
                  <input value={otp} onChange={(e) => setOtp(e.target.value)} maxLength={6} required />
                </div>
                {devOtp && (
                  <p style={{ fontSize: '0.75rem', color: '#888' }}>
                    (Test mode - no SMS gateway connected: your OTP is {devOtp})
                  </p>
                )}
                {info && <p style={{ color: 'green', fontSize: '0.85rem' }}>{info}</p>}
                {error && <p style={{ color: 'crimson' }}>{error}</p>}
                <button className="btn-primary" disabled={loading}>
                  {loading ? t('common.loading') : 'Verify & Login'}
                </button>
              </>
            )}
          </form>
        )}

        {mode === 'forgot' && (
          <form onSubmit={handleResetPassword}>
            <div className="form-group">
              <label>{t('register.phone')}</label>
              <input value={phoneNumber} onChange={(e) => setPhoneNumber(e.target.value)} required />
            </div>
            {!otpSent ? (
              <button type="button" className="btn-secondary" disabled={loading || !phoneNumber}
                onClick={() => sendOtp('RESET_PASSWORD')}>
                {loading ? 'Sending...' : 'Send OTP to Reset Password'}
              </button>
            ) : (
              <>
                <div className="form-group">
                  <label>Enter OTP</label>
                  <input value={otp} onChange={(e) => setOtp(e.target.value)} maxLength={6} required />
                </div>
                {devOtp && (
                  <p style={{ fontSize: '0.75rem', color: '#888' }}>
                    (Test mode - no SMS gateway connected: your OTP is {devOtp})
                  </p>
                )}
                <div className="form-group">
                  <label>New Password</label>
                  <input type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />
                </div>
                {info && <p style={{ color: 'green', fontSize: '0.85rem' }}>{info}</p>}
                {error && <p style={{ color: 'crimson' }}>{error}</p>}
                <button className="btn-primary" disabled={loading}>
                  {loading ? t('common.loading') : 'Reset Password'}
                </button>
              </>
            )}
            <p style={{ textAlign: 'center', marginTop: 10 }}>
              <a href="#back" onClick={(e) => { e.preventDefault(); switchMode('password'); }}>Back to login</a>
            </p>
          </form>
        )}

        <p style={{ textAlign: 'center', marginTop: 12 }}>
          <a href="/register">{t('register.title')}</a>
        </p>
      </div>
    </div>
  );
}
