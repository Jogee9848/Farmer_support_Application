import React, { useState } from 'react';
import api from '../services/api';

export default function AccountSettings({ farmerId }) {
  const [tab, setTab] = useState('password'); // 'password' | 'phone'

  // Change password
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [pwStatus, setPwStatus] = useState({ error: '', success: '', loading: false });

  const changePassword = async (e) => {
    e.preventDefault();
    setPwStatus({ error: '', success: '', loading: true });
    try {
      await api.post('/auth/change-password', { farmerId, oldPassword, newPassword });
      setPwStatus({ error: '', success: 'Password changed successfully.', loading: false });
      setOldPassword(''); setNewPassword('');
    } catch (err) {
      setPwStatus({ error: err.response?.data?.message || 'Failed to change password', success: '', loading: false });
    }
  };

  // Change phone number
  const [newPhone, setNewPhone] = useState('');
  const [otp, setOtp] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [devOtp, setDevOtp] = useState('');
  const [phStatus, setPhStatus] = useState({ error: '', success: '', loading: false });

  const sendPhoneOtp = async () => {
    setPhStatus({ error: '', success: '', loading: true });
    try {
      const { data } = await api.post('/auth/send-otp', { phoneNumber: newPhone, purpose: 'CHANGE_PHONE' });
      setOtpSent(true);
      setDevOtp(data.data.devOtp || '');
      setPhStatus({ error: '', success: 'OTP sent to the new number.', loading: false });
    } catch (err) {
      setPhStatus({ error: err.response?.data?.message || 'Could not send OTP', success: '', loading: false });
    }
  };

  const confirmPhoneChange = async (e) => {
    e.preventDefault();
    setPhStatus({ error: '', success: '', loading: true });
    try {
      await api.post('/auth/change-phone', { farmerId, newPhoneNumber: newPhone, otp });
      setPhStatus({ error: '', success: 'Phone number updated! Use it next time you log in.', loading: false });
      setNewPhone(''); setOtp(''); setOtpSent(false);
    } catch (err) {
      setPhStatus({ error: err.response?.data?.message || 'Failed to update phone number', success: '', loading: false });
    }
  };

  return (
    <div className="card">
      <h3>⚙️ Account Settings</h3>
      <div style={{ display: 'flex', gap: 8, marginBottom: 14 }}>
        <button className={tab === 'password' ? 'btn-primary' : 'btn-secondary'} style={{ flex: 1 }} onClick={() => setTab('password')}>
          Change Password
        </button>
        <button className={tab === 'phone' ? 'btn-primary' : 'btn-secondary'} style={{ flex: 1 }} onClick={() => setTab('phone')}>
          Change Phone Number
        </button>
      </div>

      {tab === 'password' && (
        <form onSubmit={changePassword}>
          <div className="form-group">
            <label>Current Password</label>
            <input type="password" value={oldPassword} onChange={(e) => setOldPassword(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>New Password</label>
            <input type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />
          </div>
          {pwStatus.error && <p style={{ color: 'crimson' }}>{pwStatus.error}</p>}
          {pwStatus.success && <p style={{ color: 'green' }}>{pwStatus.success}</p>}
          <button className="btn-primary" disabled={pwStatus.loading}>
            {pwStatus.loading ? 'Updating...' : 'Update Password'}
          </button>
        </form>
      )}

      {tab === 'phone' && (
        <form onSubmit={confirmPhoneChange}>
          <div className="form-group">
            <label>New Phone Number</label>
            <input value={newPhone} onChange={(e) => setNewPhone(e.target.value)} maxLength={10} required />
          </div>
          {!otpSent ? (
            <button type="button" className="btn-secondary" disabled={phStatus.loading || !newPhone} onClick={sendPhoneOtp}>
              {phStatus.loading ? 'Sending...' : 'Send OTP to New Number'}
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
              <button className="btn-primary" disabled={phStatus.loading}>
                {phStatus.loading ? 'Updating...' : 'Confirm New Number'}
              </button>
            </>
          )}
          {phStatus.error && <p style={{ color: 'crimson' }}>{phStatus.error}</p>}
          {phStatus.success && <p style={{ color: 'green' }}>{phStatus.success}</p>}
        </form>
      )}
    </div>
  );
}
