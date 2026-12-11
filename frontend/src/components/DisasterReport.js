import React, { useEffect, useState } from 'react';
import api from '../services/api';

const DISASTER_TYPES = ['FLOOD', 'DROUGHT', 'PEST', 'FIRE', 'STORM', 'HAIL', 'TSUNAMI', 'OTHER'];

const STATUS_LABELS = {
  SUBMITTED: { label: 'Submitted - awaiting review', color: 'badge-warning' },
  UNDER_REVIEW: { label: 'Under review', color: 'badge-warning' },
  VERIFIED: { label: 'Verified', color: 'badge-success' },
  REJECTED: { label: 'Rejected', color: 'badge-warning' },
  COMPENSATED: { label: 'Compensation credited', color: 'badge-success' },
};

export default function DisasterReport({ farmerId }) {
  const [form, setForm] = useState({
    disasterType: 'FLOOD', cropType: '', acresAffected: '', quantityLostKg: '',
    aadhaarNumber: '', phoneNumber: '', description: '', latitude: '', longitude: ''
  });
  const [photo, setPhoto] = useState(null);
  const [status, setStatus] = useState({ loading: false, error: '', success: false });
  const [reports, setReports] = useState([]);

  const loadReports = () => {
    if (!farmerId) return;
    api.get('/report/my-reports', { params: { farmerId } }).then((res) => setReports(res.data.data));
  };

  useEffect(() => { loadReports(); }, [farmerId]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const detectLocation = () => {
    if (!navigator.geolocation) return;
    navigator.geolocation.getCurrentPosition((pos) => {
      setForm((f) => ({
        ...f,
        latitude: pos.coords.latitude.toFixed(6),
        longitude: pos.coords.longitude.toFixed(6)
      }));
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.latitude || !form.longitude) {
      setStatus({ loading: false, error: 'Please tap "Use My Location" so the report can be geo-tagged.', success: false });
      return;
    }
    setStatus({ loading: true, error: '', success: false });

    const data = new FormData();
    data.append('farmerId', farmerId);
    data.append('disasterType', form.disasterType);
    if (form.cropType) data.append('cropType', form.cropType);
    if (form.acresAffected) data.append('acresAffected', form.acresAffected);
    if (form.quantityLostKg) data.append('quantityLostKg', form.quantityLostKg);
    if (form.aadhaarNumber) data.append('aadhaarNumber', form.aadhaarNumber);
    if (form.phoneNumber) data.append('phoneNumber', form.phoneNumber);
    if (form.description) data.append('description', form.description);
    data.append('latitude', form.latitude);
    data.append('longitude', form.longitude);
    if (photo) data.append('photo', photo);

    try {
      await api.post('/report/damage', data, { headers: { 'Content-Type': undefined } });
      setStatus({ loading: false, error: '', success: true });
      setForm({
        disasterType: 'FLOOD', cropType: '', acresAffected: '', quantityLostKg: '',
        aadhaarNumber: '', phoneNumber: '', description: '', latitude: '', longitude: ''
      });
      setPhoto(null);
      loadReports();
    } catch (err) {
      setStatus({ loading: false, error: err.response?.data?.message || 'Submission failed', success: false });
    }
  };

  return (
    <div className="card">
      <h3>🌊 Report Crop Damage</h3>
      <p style={{ fontSize: '0.85rem', color: '#555' }}>
        For floods, droughts, storms, tsunamis, pest attacks or other disasters. Submit details and photo
        proof - once a government officer verifies your report, compensation will be credited and you'll
        see it right here in your Notifications.
      </p>

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Disaster Type</label>
          <select name="disasterType" value={form.disasterType} onChange={handleChange}>
            {DISASTER_TYPES.map((d) => <option key={d} value={d}>{d}</option>)}
          </select>
        </div>
        <div className="form-group">
          <label>Crop Type Damaged</label>
          <input name="cropType" value={form.cropType} onChange={handleChange} placeholder="e.g. Paddy" />
        </div>
        <div className="form-group">
          <label>Acres Affected</label>
          <input type="number" step="0.1" min="0" name="acresAffected" value={form.acresAffected} onChange={handleChange} />
        </div>
        <div className="form-group">
          <label>Quantity Lost (kg)</label>
          <input type="number" min="0" name="quantityLostKg" value={form.quantityLostKg} onChange={handleChange} />
        </div>
        <div className="form-group">
          <label>Aadhaar Number</label>
          <input name="aadhaarNumber" value={form.aadhaarNumber} onChange={handleChange} maxLength={12} pattern="[0-9]{12}" />
        </div>
        <div className="form-group">
          <label>Phone Number</label>
          <input name="phoneNumber" value={form.phoneNumber} onChange={handleChange} maxLength={10} pattern="[0-9]{10}" />
        </div>
        <div className="form-group">
          <label>Description (optional)</label>
          <textarea rows={3} name="description" value={form.description} onChange={handleChange} />
        </div>
        <div className="form-group">
          <label>Photo Proof</label>
          <input type="file" accept="image/*" capture="environment" onChange={(e) => setPhoto(e.target.files[0])} />
        </div>

        <button type="button" className="btn-secondary" onClick={detectLocation}>📍 Use My Location</button>
        {form.latitude && (
          <p style={{ fontSize: '0.8rem', color: '#2e7d32' }}>📍 {form.latitude}, {form.longitude}</p>
        )}

        {status.error && <p style={{ color: 'crimson' }}>{status.error}</p>}
        {status.success && <p style={{ color: 'green' }}>✅ Report submitted successfully.</p>}

        <button className="btn-primary" disabled={status.loading} style={{ marginTop: 10 }}>
          {status.loading ? 'Submitting...' : 'Submit Damage Report'}
        </button>
      </form>

      {reports.length > 0 && (
        <div style={{ marginTop: 18 }}>
          <h4>Your Past Reports</h4>
          {reports.map((r) => {
            const st = STATUS_LABELS[r.status] || { label: r.status, color: 'badge-warning' };
            return (
              <div key={r.report_id} style={{ background: '#f4f7f2', borderRadius: 10, padding: 10, marginBottom: 8 }}>
                <strong>#{r.report_id} - {r.disaster_type}</strong>
                {r.crop_type && <span> · {r.crop_type}</span>}
                <span className={`badge ${st.color}`} style={{ marginLeft: 8 }}>{st.label}</span>
                {r.status === 'COMPENSATED' && (
                  <p style={{ margin: '6px 0 0', color: '#1b5e20', fontWeight: 600 }}>
                    💰 ₹{r.compensation_amount} has been credited to your account!
                  </p>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
