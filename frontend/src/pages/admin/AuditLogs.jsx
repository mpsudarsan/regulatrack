import React, { useState, useEffect } from 'react';
import { fetchAuditLogs } from '../../services/api';

export default function AuditLogs() {
  const [logs, setLogs] = useState([]);
  const [usernameFilter, setUsernameFilter] = useState('');
  const [actionFilter, setActionFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadLogs(page);
  }, [page]);

  const loadLogs = async (pageNum) => {
    setLoading(true);
    try {
      const data = await fetchAuditLogs(usernameFilter, actionFilter, pageNum, 15);
      setLogs(data?.content || []);
      setTotalPages(data?.totalPages || 1);
    } catch (err) {
      setError('Failed to load audit logs.');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    loadLogs(0);
  };

  const handleReset = () => {
    setUsernameFilter('');
    setActionFilter('');
    setPage(0);
    loadLogs(0);
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Statutory Immutable Audit Trail</h1>
          <p className="page-subtitle">Chronological ledger of logins, KYC registrations, transactions, and alert reviews</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}

      {/* Filter Bar */}
      <form onSubmit={handleFilterSubmit} className="filter-bar">
        <div style={{ display: 'flex', gap: '8px', flex: 1 }}>
          <input
            type="text"
            className="form-control"
            placeholder="Filter by Username..."
            value={usernameFilter}
            onChange={(e) => setUsernameFilter(e.target.value)}
          />
          <input
            type="text"
            className="form-control"
            placeholder="Filter by Action (e.g. LOGIN, REVIEW, RECORD)..."
            value={actionFilter}
            onChange={(e) => setActionFilter(e.target.value)}
          />
        </div>
        <button type="submit" className="btn btn-primary">Filter</button>
        <button type="button" onClick={handleReset} className="btn btn-outline">Reset</button>
      </form>

      {/* Audit Log Table */}
      <div className="card">
        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Timestamp</th>
                <th>Operator</th>
                <th>Action Type</th>
                <th>Audit Event Details</th>
              </tr>
            </thead>
            <tbody>
              {logs.length > 0 ? (
                logs.map((log) => (
                  <tr key={log.id}>
                    <td style={{ whiteSpace: 'nowrap', color: '#64748b' }}>
                      {log.timestamp ? new Date(log.timestamp).toLocaleString() : 'N/A'}
                    </td>
                    <td><strong>{log.username}</strong></td>
                    <td>
                      <span className="badge badge-under-review">{log.action}</span>
                    </td>
                    <td>{log.details}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="4" style={{ textAlign: 'center', color: '#94a3b8' }}>
                    No audit records match the selected filters.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        <div className="pagination">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="btn btn-outline btn-sm"
          >
            Previous
          </button>
          <span style={{ fontSize: '12px', color: '#64748b' }}>
            Page {page + 1} of {totalPages}
          </span>
          <button
            onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="btn btn-outline btn-sm"
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}
