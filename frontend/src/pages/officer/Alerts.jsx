import React, { useState, useEffect } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { fetchAlerts } from '../../services/api';
import { getTimeLeft } from '../../utils/countdown';

/**
 * Compliance Officer Alert Queue:
 * Displays active and resolved alerts with filter tabs and live countdown timers.
 */
export default function Alerts() {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialStatus = searchParams.get('status') || 'ALL';

  const [alerts, setAlerts] = useState([]);
  const [statusFilter, setStatusFilter] = useState(initialStatus);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [, setTick] = useState(0);

  useEffect(() => {
    loadAlerts(statusFilter, page);
  }, [statusFilter, page]);

  // Live 1-second timer for countdowns
  useEffect(() => {
    const timer = setInterval(() => {
      setTick((t) => t + 1);
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  const loadAlerts = async (status, pageNum) => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchAlerts(status, pageNum, 10);
      setAlerts(data?.content || []);
      setTotalPages(data?.totalPages || 1);
    } catch (err) {
      setError('Failed to load compliance alerts.');
    } finally {
      setLoading(false);
    }
  };

  const handleStatusFilterChange = (newStatus) => {
    setStatusFilter(newStatus);
    setSearchParams(newStatus === 'ALL' ? {} : { status: newStatus });
    setPage(0);
  };

  return (
    <div className="container">
      <div className="page-header" style={{ marginBottom: '20px', alignItems: 'center' }}>
        <div>
          <h1 className="page-title" style={{ margin: 0, fontSize: '20px' }}>
            Alerts Queue
          </h1>
        </div>
        <button onClick={() => loadAlerts(statusFilter, page)} className="btn btn-secondary btn-sm" disabled={loading}>
          Refresh
        </button>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Filter Tabs - ALL 5 STATUSES: OPEN, UNDER_REVIEW, EXPIRED, CLEARED, ESCALATED */}
      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {['ALL', 'OPEN', 'UNDER_REVIEW', 'EXPIRED', 'CLEARED', 'ESCALATED'].map((st) => (
          <button
            key={st}
            onClick={() => handleStatusFilterChange(st)}
            className={`btn btn-sm ${statusFilter === st ? 'btn-primary' : 'btn-outline'}`}
            style={{
              background: statusFilter === st && st === 'EXPIRED' ? '#7f1d1d' : undefined,
              borderColor: statusFilter === st && st === 'EXPIRED' ? '#7f1d1d' : undefined
            }}
          >
            {st.replace('_', ' ')}
          </button>
        ))}
      </div>

      <div className="panel" style={{ padding: '0px', overflow: 'hidden' }}>
        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Alert ID</th>
                <th>Customer / Account</th>
                <th>Amount (Rs)</th>
                <th>Risk Score</th>
                <th>Risk Level</th>
                <th>Rule Reasons</th>
                <th>Status &amp; Countdown</th>
                <th style={{ textAlign: 'right' }}>Action</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="8" style={{ textAlign: 'center', padding: '30px', color: '#64748b' }}>
                    Loading alerts queue...
                  </td>
                </tr>
              ) : alerts.length > 0 ? (
                alerts.map((a) => {
                  const isExpiredStatus = a.status === 'EXPIRED';
                  const isActive = a.status === 'OPEN' || a.status === 'UNDER_REVIEW';
                  const countdown = getTimeLeft(a.deadline);
                  const isExtended = a.extensionCount === 1;

                  return (
                    <tr key={a.id} style={{ background: isExpiredStatus ? '#fff5f5' : undefined }}>
                      <td><strong>#{a.id}</strong></td>
                      <td>
                        <div><strong>{a.customerName}</strong></div>
                        <div style={{ fontSize: '11px', color: '#64748b' }}>{a.accountNumber}</div>
                      </td>
                      <td>
                        <strong>Rs {Number(a.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</strong>
                      </td>
                      <td>
                        <strong>{a.riskScore} / 100</strong>
                      </td>
                      <td>
                        <span className={`badge ${
                          a.riskLevel === 'HIGH' ? 'badge-high' : a.riskLevel === 'MEDIUM' ? 'badge-medium' : 'badge-low'
                        }`}>
                          {a.riskLevel}
                        </span>
                      </td>
                      <td style={{ fontSize: '12px', maxWidth: '240px' }}>
                        {a.flagReason}
                      </td>
                      <td>
                        <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                          <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                            <span className={`badge ${
                              a.status === 'OPEN' ? 'badge-open' :
                              a.status === 'UNDER_REVIEW' ? 'badge-under-review' :
                              a.status === 'EXPIRED' ? 'badge-expired' :
                              a.status === 'CLEARED' ? 'badge-cleared' : 'badge-escalated'
                            }`}>
                              {a.status}
                            </span>

                            {/* Live Countdown for active alerts */}
                            {isActive && (
                              <span
                                className="countdown-badge"
                                style={{
                                  color: countdown.color,
                                  backgroundColor: countdown.isExpired ? '#fee2e2' : '#f8fafc',
                                  border: `1px solid ${countdown.isExpired ? '#fca5a5' : '#e2e8f0'}`
                                }}
                              >
                                {countdown.text}
                              </span>
                            )}
                          </div>

                          {/* Extended by Admin note */}
                          {isExtended && (
                            <div style={{ fontSize: '11px', color: '#92400e', background: '#fef3c7', padding: '2px 6px', borderRadius: '4px', fontWeight: 600 }}>
                              Extended by Admin: {a.extensionReason || '24h extension'}
                            </div>
                          )}

                          {a.assignedAt && (
                            <span style={{ fontSize: '11px', color: '#64748b' }}>
                              Assigned: {new Date(a.assignedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                            </span>
                          )}
                        </div>
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        <Link to={`/officer/alerts/${a.id}`} className="btn btn-secondary btn-sm">
                          Review
                        </Link>
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan="8" style={{ textAlign: 'center', padding: '30px', color: '#64748b' }}>
                    No alerts found for the selected status.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination Controls */}
        {totalPages > 1 && (
          <div className="pagination" style={{ margin: '16px' }}>
            <button
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={page === 0}
              className="btn btn-sm btn-outline"
            >
              Previous
            </button>
            <span style={{ fontSize: '13px', color: '#64748b', alignSelf: 'center' }}>
              Page {page + 1} of {totalPages}
            </span>
            <button
              onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
              disabled={page >= totalPages - 1}
              className="btn btn-sm btn-outline"
            >
              Next
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
