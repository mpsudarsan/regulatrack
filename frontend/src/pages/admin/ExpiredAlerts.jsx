import React, { useState, useEffect } from 'react';
import { fetchAlerts, extendAlert } from '../../services/api';

export default function ExpiredAlerts() {
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Reason modal state
  const [activeAlertId, setActiveAlertId] = useState(null);
  const [reason, setReason] = useState('');
  const [extending, setExtending] = useState(false);

  const loadExpiredAlerts = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchAlerts('EXPIRED', 0, 50);
      setAlerts(data?.content || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load expired alerts.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadExpiredAlerts();
  }, []);

  const handleOpenExtend = (id) => {
    setActiveAlertId(id);
    setReason('');
    setError('');
    setSuccess('');
  };

  const handleCloseExtend = () => {
    setActiveAlertId(null);
    setReason('');
  };

  const handleConfirmExtend = async (e) => {
    e.preventDefault();
    if (!reason.trim()) {
      setError('Please provide a specific reason for granting the deadline extension.');
      return;
    }

    setExtending(true);
    setError('');
    setSuccess('');
    try {
      await extendAlert(activeAlertId, reason.trim());
      setSuccess(`Alert #${activeAlertId} successfully granted 1 more day (status reset to OPEN).`);
      handleCloseExtend();
      await loadExpiredAlerts();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to extend alert deadline.');
    } finally {
      setExtending(false);
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Expired Surveillance Alerts</h1>
          <p className="page-subtitle">
            Surveillance alerts that exceeded the 24-hour review window without clearance. Admin can grant a single 24-hour extension.
          </p>
        </div>
        <button onClick={loadExpiredAlerts} className="btn btn-secondary btn-sm" disabled={loading}>
          🔄 Refresh
        </button>
      </div>

      {success && (
        <div className="alert-box alert-success" style={{ background: '#dcfce7', border: '1px solid #86efac', color: '#166534', padding: '12px 16px', borderRadius: '6px', marginBottom: '16px' }}>
          <span>✓ {success}</span>
        </div>
      )}

      {error && (
        <div className="alert-box alert-error">
          <span>⚠️ {error}</span>
        </div>
      )}

      {/* Extension Reason Modal / Form Box */}
      {activeAlertId && (
        <div className="card" style={{ border: '2px solid #2563eb', background: '#f8fafc', marginBottom: '20px' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600, color: '#1e293b', marginBottom: '8px' }}>
            Grant 1 More Day Extension for Alert #{activeAlertId}
          </h3>
          <p style={{ fontSize: '13px', color: '#64748b', marginBottom: '14px' }}>
            Officer requested additional time outside the system. Entering a mandatory audit reason will reset status to OPEN, restart the 24-hour timer, and record the extension on the immutable audit trail.
          </p>
          <form onSubmit={handleConfirmExtend}>
            <div className="form-group">
              <label className="form-label" style={{ fontWeight: 600 }}>
                Extension Reason (Required) *
              </label>
              <textarea
                className="form-control"
                rows="3"
                required
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                placeholder="E.g. Officer requested 24 hours to obtain foreign remitter KYC documents via SWIFT inquiry..."
              />
            </div>
            <div style={{ display: 'flex', gap: '10px', marginTop: '12px' }}>
              <button type="submit" className="btn btn-primary btn-sm" disabled={extending}>
                {extending ? 'Granting Extension...' : 'Confirm 24-Hour Extension'}
              </button>
              <button type="button" onClick={handleCloseExtend} className="btn btn-outline btn-sm" disabled={extending}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="card">
        {loading ? (
          <div style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
            Loading expired alerts...
          </div>
        ) : alerts.length === 0 ? (
          <div style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
            No expired alerts currently pending admin review. All compliance deadlines are met!
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Alert ID</th>
                  <th>Customer Name</th>
                  <th>Account No</th>
                  <th>Amount</th>
                  <th>Assigned Officer</th>
                  <th>Expired At</th>
                  <th>Extension Used?</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {alerts.map((a) => {
                  const extensionUsed = a.extensionCount > 0;
                  return (
                    <tr key={a.id}>
                      <td style={{ fontWeight: 700 }}>#{a.id}</td>
                      <td>{a.customerName || 'N/A'}</td>
                      <td>{a.accountNumber || 'N/A'}</td>
                      <td style={{ fontWeight: 600, color: '#b91c1c' }}>
                        ₹{Number(a.amount || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </td>
                      <td>
                        <span style={{ fontWeight: 600 }}>{a.assignedToFullName || a.assignedToUsername || 'Unassigned'}</span>
                        {a.assignedToUsername && (
                          <div style={{ fontSize: '11px', color: '#64748b' }}>@{a.assignedToUsername}</div>
                        )}
                      </td>
                      <td style={{ fontSize: '12px', color: '#991b1b', fontWeight: 600 }}>
                        {a.expiredAt ? new Date(a.expiredAt).toLocaleString() : 'Past 24 Hours'}
                      </td>
                      <td>
                        {extensionUsed ? (
                          <span className="badge" style={{ background: '#fef3c7', color: '#92400e', fontWeight: 700 }}>
                            Yes (Used: {a.extensionCount})
                          </span>
                        ) : (
                          <span className="badge" style={{ background: '#f1f5f9', color: '#475569' }}>
                            No (Available)
                          </span>
                        )}
                      </td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-sm"
                          style={{
                            background: extensionUsed ? '#e2e8f0' : '#2563eb',
                            color: extensionUsed ? '#94a3b8' : '#ffffff',
                            cursor: extensionUsed ? 'not-allowed' : 'pointer',
                            border: 'none',
                            padding: '6px 12px',
                            borderRadius: '4px',
                            fontWeight: 600
                          }}
                          disabled={extensionUsed}
                          title={extensionUsed ? 'Extension already used once for this alert' : 'Give 1 more day (24h)'}
                          onClick={() => handleOpenExtend(a.id)}
                        >
                          {extensionUsed ? 'Extension Used' : 'Give 1 more day'}
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
