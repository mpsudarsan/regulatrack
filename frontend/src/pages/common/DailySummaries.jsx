import React, { useState, useEffect } from 'react';
import { fetchDailySummaries } from '../../services/api';

export default function DailySummaries() {
  const [summaries, setSummaries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadSummaries = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchDailySummaries();
      setSummaries(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load daily compliance summaries.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSummaries();
  }, []);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Daily Compliance Summaries</h1>
          <p className="page-subtitle">
            Automated statutory EOD surveillance audit records (Last 30 Days) under PMLA guidelines
          </p>
        </div>
        <button onClick={loadSummaries} className="btn btn-secondary btn-sm" disabled={loading}>
          🔄 Refresh Summaries
        </button>
      </div>

      {error && (
        <div className="alert-box alert-error">
          <span>⚠️ {error}</span>
        </div>
      )}

      <div className="card">
        {loading ? (
          <div style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
            Loading statutory daily summaries...
          </div>
        ) : summaries.length === 0 ? (
          <div style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
            No daily compliance summaries recorded yet.
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Summary Date</th>
                  <th>Status</th>
                  <th>Total Flagged</th>
                  <th>High Risk</th>
                  <th>Medium Risk</th>
                  <th>Flagged Volume</th>
                  <th>Open Alerts</th>
                  <th>Expired Alerts</th>
                  <th>Summary Audit Message</th>
                </tr>
              </thead>
              <tbody>
                {summaries.map((s) => (
                  <tr key={s.id || s.summaryDate}>
                    <td style={{ fontWeight: 600 }}>{s.summaryDate}</td>
                    <td>
                      {s.nilReport ? (
                        <span className="badge badge-low" style={{ background: '#dcfce7', color: '#166534', fontWeight: 700 }}>
                          ✓ NIL REPORT
                        </span>
                      ) : (
                        <span className="badge badge-high" style={{ background: '#fee2e2', color: '#991b1b', fontWeight: 700 }}>
                          FLAGGED
                        </span>
                      )}
                    </td>
                    <td style={{ fontWeight: 600 }}>{s.totalFlagged}</td>
                    <td style={{ color: s.highCount > 0 ? '#b91c1c' : '#475569', fontWeight: s.highCount > 0 ? 700 : 400 }}>
                      {s.highCount}
                    </td>
                    <td style={{ color: s.mediumCount > 0 ? '#d97706' : '#475569', fontWeight: s.mediumCount > 0 ? 600 : 400 }}>
                      {s.mediumCount}
                    </td>
                    <td style={{ fontWeight: 600 }}>
                      ₹{Number(s.totalFlaggedAmount || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                    </td>
                    <td>
                      <span className="badge badge-medium">{s.alertsOpen} Open</span>
                    </td>
                    <td>
                      {s.alertsExpired > 0 ? (
                        <span className="badge" style={{ background: '#7f1d1d', color: '#ffffff', fontWeight: 700 }}>
                          {s.alertsExpired} Expired
                        </span>
                      ) : (
                        <span style={{ color: '#64748b' }}>0</span>
                      )}
                    </td>
                    <td style={{ fontSize: '13px', color: '#334155' }}>{s.message}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
