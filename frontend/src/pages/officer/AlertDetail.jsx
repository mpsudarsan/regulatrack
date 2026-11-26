import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { fetchAlertById, fetchAlertHistory, reviewAlert } from '../../services/api';
import { getTimeLeft } from '../../utils/countdown';

/**
 * Compliance Officer Alert Investigation Case Detail:
 * Displays underlying transaction screening, case audit history,
 * review disposition form, and live countdown timer in header.
 */
export default function AlertDetail() {
  const { id } = useParams();
  const [alert, setAlert] = useState(null);
  const [history, setHistory] = useState([]);
  const [status, setStatus] = useState('UNDER_REVIEW');
  const [remarks, setRemarks] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [, setTick] = useState(0);

  useEffect(() => {
    loadAlertData();
  }, [id]);

  // Live 1-second countdown ticker; cleared on unmount
  useEffect(() => {
    const timer = setInterval(() => {
      setTick((t) => t + 1);
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  const loadAlertData = async () => {
    setLoading(true);
    try {
      const [alertData, historyData] = await Promise.all([
        fetchAlertById(id),
        fetchAlertHistory(id),
      ]);
      setAlert(alertData);
      setHistory(historyData);

      // Pre-select next logical status
      if (alertData.status === 'OPEN') {
        setStatus('UNDER_REVIEW');
      } else if (alertData.status === 'UNDER_REVIEW') {
        setStatus('ESCALATED');
      } else if (alertData.status === 'EXPIRED') {
        setStatus('ESCALATED');
      }
    } catch (err) {
      setError('Failed to load alert details.');
    } finally {
      setLoading(false);
    }
  };

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    if (!remarks.trim()) {
      setError('Remarks are mandatory for compliance audit trail.');
      return;
    }

    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      const updated = await reviewAlert(id, status, remarks);
      setSuccess(`Alert updated to ${updated.status} successfully.`);
      setRemarks('');
      loadAlertData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update alert review status.');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="container" style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
        Loading Alert Case #{id}...
      </div>
    );
  }

  if (!alert) {
    return (
      <div className="container" style={{ padding: '40px', textAlign: 'center' }}>
        <p>Alert #{id} not found.</p>
        <Link to="/officer/alerts" className="btn btn-outline" style={{ marginTop: '12px' }}>
          Back to Alerts
        </Link>
      </div>
    );
  }

  const isTerminal = alert.status === 'CLEARED' || alert.status === 'ESCALATED';
  const isActive = alert.status === 'OPEN' || alert.status === 'UNDER_REVIEW';
  const countdown = getTimeLeft(alert.deadline);

  return (
    <div className="container">
      {/* Header with Title, Status Badge, and Countdown Timer */}
      <div className="page-header" style={{ marginBottom: '20px', alignItems: 'center' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
            <h1 className="page-title" style={{ margin: 0, fontSize: '20px' }}>
              Alert Case #{alert.id}
            </h1>
            <span
              className={`badge ${
                alert.status === 'OPEN' ? 'badge-open' :
                alert.status === 'UNDER_REVIEW' ? 'badge-under-review' :
                alert.status === 'EXPIRED' ? 'badge-expired' :
                alert.status === 'CLEARED' ? 'badge-cleared' : 'badge-escalated'
              }`}
              style={{ fontSize: '12px', padding: '3px 8px' }}
            >
              {alert.status}
            </span>

            {/* Live Countdown in Header */}
            {isActive && (
              <span
                className="countdown-badge"
                style={{
                  color: countdown.color,
                  backgroundColor: countdown.isExpired ? '#fee2e2' : '#f8fafc',
                  border: `1px solid ${countdown.isExpired ? '#fca5a5' : '#e2e8f0'}`,
                  fontSize: '12px',
                  padding: '3px 8px'
                }}
              >
                Time Left: {countdown.text}
              </span>
            )}

            {alert.extensionCount === 1 && (
              <span className="badge" style={{ background: '#fef3c7', color: '#92400e', fontWeight: 600 }}>
                Admin Extended (24h)
              </span>
            )}
          </div>
        </div>
        <Link to="/officer/alerts" className="btn btn-outline btn-sm">
          Back to Alert Queue
        </Link>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}
      {success && <div className="alert-box alert-success">{success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr', gap: '20px' }}>
        {/* Left Column: Transaction Details & Case Review Form */}
        <div>
          {/* Transaction Metadata Panel */}
          <div className="panel" style={{ marginBottom: '20px' }}>
            <div className="panel-header">
              <h2 className="panel-title" style={{ margin: 0 }}>Transaction &amp; Customer Information</h2>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', fontSize: '13px' }}>
              <div>
                <span className="stat-label">Customer Name</span>
                <p><strong>{alert.customerName}</strong></p>
              </div>

              <div>
                <span className="stat-label">Account Number</span>
                <p><code>{alert.accountNumber}</code></p>
              </div>

              <div>
                <span className="stat-label">Transaction Amount</span>
                <p style={{ fontSize: '16px', fontWeight: 700, color: '#1e3a8a' }}>
                  Rs {Number(alert.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                </p>
              </div>

              <div>
                <span className="stat-label">Channel / Type</span>
                <p><span className="badge badge-under-review">{alert.transactionType}</span></p>
              </div>

              <div>
                <span className="stat-label">Risk Assessment</span>
                <p>
                  <strong>{alert.riskScore} / 100</strong>{' '}
                  <span className={`badge ${alert.riskLevel === 'HIGH' ? 'badge-high' : 'badge-medium'}`}>
                    {alert.riskLevel}
                  </span>
                </p>
              </div>

              <div>
                <span className="stat-label">Transaction Timestamp</span>
                <p>{alert.transactionDate ? new Date(alert.transactionDate).toLocaleString() : 'N/A'}</p>
              </div>

              <div style={{ gridColumn: 'span 2' }}>
                <span className="stat-label">AML Screening Violation</span>
                <p style={{ color: '#b91c1c', fontWeight: 500, marginTop: '2px' }}>
                  {alert.flagReason}
                </p>
              </div>
            </div>
          </div>

          {/* Review Disposition Form */}
          <div className="panel">
            <div className="panel-header">
              <h2 className="panel-title" style={{ margin: 0 }}>Officer Review Disposition</h2>
            </div>

            {isTerminal ? (
              <div className="alert-box alert-info">
                This alert was reviewed and closed as <strong>{alert.status}</strong> by{' '}
                <strong>{alert.reviewedBy}</strong> on{' '}
                {alert.reviewedAt ? new Date(alert.reviewedAt).toLocaleString() : 'N/A'}.
              </div>
            ) : (
              <form onSubmit={handleReviewSubmit}>
                <div className="form-group">
                  <label className="form-label">Update Case Status *</label>
                  <select
                    className="form-control"
                    value={status}
                    onChange={(e) => setStatus(e.target.value)}
                  >
                    {alert.status === 'OPEN' && (
                      <option value="UNDER_REVIEW">UNDER REVIEW (Investigation in progress)</option>
                    )}
                    <option value="CLEARED">CLEARED (Customer verified, benign activity)</option>
                    <option value="ESCALATED">ESCALATED (Suspicious activity, escalate to FIU)</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Review Remarks / Findings *</label>
                  <textarea
                    className="form-control"
                    rows="3"
                    value={remarks}
                    onChange={(e) => setRemarks(e.target.value)}
                    placeholder="Enter compliance justification and investigation findings..."
                    required
                  />
                </div>

                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  {submitting ? 'Submitting Review...' : 'Submit Disposition'}
                </button>
              </form>
            )}
          </div>
        </div>

        {/* Right Column: Case Audit Timeline */}
        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title" style={{ margin: 0 }}>Case Audit Timeline</h2>
          </div>

          {history.length > 0 ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              {history.map((h, idx) => (
                <div
                  key={h.id || idx}
                  style={{
                    borderLeft: '2px solid #2563eb',
                    paddingLeft: '12px',
                    position: 'relative'
                  }}
                >
                  <div style={{ fontSize: '11px', color: '#64748b' }}>
                    {h.changedAt ? new Date(h.changedAt).toLocaleString() : 'N/A'}
                  </div>
                  <div style={{ fontWeight: 600, fontSize: '13px', margin: '2px 0' }}>
                    Status: <span className="badge badge-under-review">{h.newStatus}</span>
                  </div>
                  <p style={{ fontSize: '12px', color: '#334155', margin: '4px 0' }}>
                    {h.remarks}
                  </p>
                  <div style={{ fontSize: '11px', color: '#94a3b8' }}>
                    By: <strong>{h.changedBy}</strong>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p style={{ color: '#64748b', fontSize: '13px' }}>No audit history recorded yet.</p>
          )}
        </div>
      </div>
    </div>
  );
}
