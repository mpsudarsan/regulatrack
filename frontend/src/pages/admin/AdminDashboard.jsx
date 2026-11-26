import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { fetchDashboard, fetchExpiredAlertsSummary, getStoredUser } from '../../services/api';

/**
 * Administrator Dashboard:
 * Overview of platform user accounts, expired review alerts, and recent audit events.
 */
export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [expiredSummary, setExpiredSummary] = useState([]);
  const [loading, setLoading] = useState(true);

  const user = getStoredUser();

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      const [res, expiredList] = await Promise.all([
        fetchDashboard(),
        fetchExpiredAlertsSummary().catch(() => [])
      ]);
      setData(res);
      setExpiredSummary(expiredList || []);
    } catch (err) {
      console.error('Failed to load dashboard:', err);
    } finally {
      setLoading(false);
    }
  };

  const totalExpiredCount = expiredSummary.reduce((acc, curr) => acc + (Number(curr.expiredCount) || 0), 0);

  if (loading) {
    return (
      <div className="container" style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
        Loading Admin Dashboard...
      </div>
    );
  }

  return (
    <div className="container">
      {/* 1. Heading with logged-in user on right */}
      <div className="page-header" style={{ marginBottom: '20px', alignItems: 'center' }}>
        <h1 className="page-title" style={{ margin: 0, fontSize: '20px' }}>
          Admin Dashboard
        </h1>
        <div style={{ color: '#64748b', fontSize: '13px' }}>
          Logged in as: <strong style={{ color: '#0f172a' }}>{user?.fullName || user?.username || 'admin'}</strong>
        </div>
      </div>

      {/* 2. Row of 3 small cards: numbers only */}
      <div className="stat-grid-3">
        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Total Users</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#1e3a8a', margin: '6px 0 0 0' }}>
            {data?.totalUsers ?? 0}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Expired Alerts</div>
          <div className="stat-number" style={{ fontSize: '26px', color: totalExpiredCount > 0 ? '#991b1b' : '#0f172a', margin: '6px 0 0 0' }}>
            {totalExpiredCount}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Risk Rules</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#1e3a8a', margin: '6px 0 0 0' }}>
            {data?.totalRules ?? 0}
          </div>
        </div>
      </div>

      {/* 3. Simple Panels */}
      {/* Panel 1: Expired Alerts Workload */}
      <div className="panel" style={{ marginBottom: '20px' }}>
        <div className="panel-header">
          <h2 className="panel-title" style={{ margin: 0 }}>Expired Alerts Workload</h2>
          <Link to="/admin/expired-alerts" style={{ fontSize: '12px', color: '#1e3a8a', textDecoration: 'none', fontWeight: 600 }}>
            Manage Expired Alerts
          </Link>
        </div>

        {expiredSummary.length === 0 ? (
          <div style={{ padding: '20px', textAlign: 'center', color: '#166534', background: '#f0fdf4', borderRadius: '4px' }}>
            All compliance reviews are up to date. No expired alerts.
          </div>
        ) : (
          <div className="table-responsive">
            <table className="styled-table">
              <thead>
                <tr>
                  <th>Compliance Officer</th>
                  <th>Username</th>
                  <th>Expired Alerts</th>
                  <th>SLA Status</th>
                  <th style={{ textAlign: 'right' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {expiredSummary.map((item, idx) => (
                  <tr key={idx}>
                    <td style={{ fontWeight: 600 }}>{item.fullName}</td>
                    <td><code>{item.username}</code></td>
                    <td style={{ fontWeight: 700, color: '#991b1b' }}>
                      {item.expiredCount}
                    </td>
                    <td>
                      <span className="badge badge-expired">
                        EXPIRED
                      </span>
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <Link to="/admin/expired-alerts" className="btn btn-sm btn-primary" style={{ padding: '4px 10px', fontSize: '12px' }}>
                        Give 1 More Day
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Panel 2: Recent Audit Trail */}
      <div className="panel">
        <div className="panel-header">
          <h2 className="panel-title" style={{ margin: 0 }}>Recent System Audit Trail</h2>
          <Link to="/admin/audit-logs" style={{ fontSize: '12px', color: '#1e3a8a', textDecoration: 'none', fontWeight: 600 }}>
            View All Logs
          </Link>
        </div>

        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Timestamp</th>
                <th>Username</th>
                <th>Action</th>
                <th>Details</th>
              </tr>
            </thead>
            <tbody>
              {data?.recentAuditLogs?.length > 0 ? (
                data.recentAuditLogs.map((log) => (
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
                  <td colSpan="4" style={{ textAlign: 'center', color: '#64748b', padding: '20px' }}>
                    No audit logs available.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
