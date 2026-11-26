import React, { useState, useEffect, useRef } from 'react';
import { Link } from 'react-router-dom';
import { fetchOfficerAlertCounts, fetchLatestDailySummary, getStoredUser } from '../../services/api';
import { getTimeLeft } from '../../utils/countdown';

/**
 * Compliance Officer Dashboard:
 * Clean, distraction-free surveillance desk showing personal open alerts,
 * live statutory countdown timers, and end-of-day statutory summaries.
 */
export default function OfficerDashboard() {
  const [counts, setCounts] = useState(null);
  const [yesterdaySummary, setYesterdaySummary] = useState(null);
  const [serverOffset, setServerOffset] = useState(0);
  const [loading, setLoading] = useState(true);
  const [, setTick] = useState(0);

  const user = getStoredUser();
  const refreshedOnExpiry = useRef(false);

  // Load dashboard counts, active alerts and statutory summaries
  const loadDashboardData = async () => {
    try {
      const [countsData, summaryData] = await Promise.all([
        fetchOfficerAlertCounts().catch(() => null),
        fetchLatestDailySummary().catch(() => null)
      ]);

      if (countsData) {
        setCounts(countsData);
        if (countsData.serverTime) {
          const sTime = new Date(countsData.serverTime).getTime();
          setServerOffset(sTime - Date.now());
        }
      }
      if (summaryData) {
        setYesterdaySummary(summaryData);
      }
    } catch (err) {
      console.error('Failed to load officer dashboard:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboardData();
  }, []);

  // Update live countdown every second; clear on unmount
  useEffect(() => {
    const timer = setInterval(() => {
      setTick((t) => t + 1);
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  // Watch for any alert reaching zero countdown, then trigger one refresh after 60 seconds
  useEffect(() => {
    if (!counts?.myActiveAlerts || counts.myActiveAlerts.length === 0) return;

    const hasAnyExpired = counts.myActiveAlerts.some((a) => {
      const { isExpired } = getTimeLeft(a.deadline, serverOffset);
      return isExpired;
    });

    if (hasAnyExpired && !refreshedOnExpiry.current) {
      refreshedOnExpiry.current = true;
      const timeout = setTimeout(() => {
        loadDashboardData();
      }, 60000);
      return () => clearTimeout(timeout);
    }
  }, [counts, serverOffset]);

  if (loading) {
    return (
      <div className="container" style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
        Loading Compliance Officer Dashboard...
      </div>
    );
  }

  const activeAlerts = counts?.myActiveAlerts || [];

  return (
    <div className="container">
      {/* 1. Header with username on the right */}
      <div className="page-header" style={{ marginBottom: '20px', alignItems: 'center' }}>
        <h1 className="page-title" style={{ margin: 0, fontSize: '20px' }}>
          Compliance Officer Dashboard
        </h1>
        <div style={{ color: '#64748b', fontSize: '13px' }}>
          Logged in as: <strong style={{ color: '#0f172a' }}>{user?.fullName || user?.username || 'officer'}</strong>
        </div>
      </div>

      {/* 2. Row of 3 small cards: My Open Alerts, Expired, Cleared (numbers only) */}
      <div className="stat-grid-3">
        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">My Open Alerts</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#1e3a8a', margin: '6px 0 0 0' }}>
            {counts?.myOpen ?? 0}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Expired</div>
          <div className="stat-number" style={{ fontSize: '26px', color: (counts?.expired ?? 0) > 0 ? '#991b1b' : '#0f172a', margin: '6px 0 0 0' }}>
            {counts?.expired ?? 0}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Cleared</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#16a34a', margin: '6px 0 0 0' }}>
            {counts?.cleared ?? 0}
          </div>
        </div>
      </div>

      {/* 3. Two-column section */}
      <div className="dashboard-2col">
        {/* LEFT (wider): My Alerts - Time Left */}
        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title" style={{ margin: 0 }}>My Alerts - Time Left</h2>
            <Link to="/officer/alerts" style={{ fontSize: '12px', color: '#1e3a8a', textDecoration: 'none', fontWeight: 600 }}>
              View All Alerts
            </Link>
          </div>

          <div className="table-responsive">
            <table className="styled-table">
              <thead>
                <tr>
                  <th>Alert ID</th>
                  <th>Customer</th>
                  <th>Amount</th>
                  <th>Risk</th>
                  <th>Time Left</th>
                  <th style={{ textAlign: 'right' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {activeAlerts.length > 0 ? (
                  activeAlerts.map((alert) => {
                    const { text, color, isExpired } = getTimeLeft(alert.deadline, serverOffset);

                    return (
                      <tr key={alert.alertId}>
                        <td style={{ fontWeight: 600, color: '#475569' }}>
                          #{alert.alertId}
                        </td>
                        <td>
                          <strong>{alert.customerName}</strong>
                        </td>
                        <td>
                          Rs {Number(alert.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td>
                          <span className={`badge ${alert.riskLevel === 'HIGH' ? 'badge-high' : 'badge-medium'}`}>
                            {alert.riskLevel}
                          </span>
                        </td>
                        <td>
                          <span
                            className="countdown-badge"
                            style={{
                              color: color,
                              backgroundColor: isExpired ? '#fee2e2' : '#f8fafc',
                              border: `1px solid ${isExpired ? '#fca5a5' : '#e2e8f0'}`
                            }}
                          >
                            {text}
                          </span>
                        </td>
                        <td style={{ textAlign: 'right' }}>
                          <Link
                            to={`/officer/alerts/${alert.alertId}`}
                            className="btn btn-secondary btn-sm"
                            style={{ padding: '4px 10px', fontSize: '12px' }}
                          >
                            Open
                          </Link>
                        </td>
                      </tr>
                    );
                  })
                ) : (
                  <tr>
                    <td colSpan="6" style={{ textAlign: 'center', color: '#64748b', padding: '24px' }}>
                      No active alerts
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* RIGHT (narrower): Yesterday's Summary */}
        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title" style={{ margin: 0 }}>Yesterday's Summary</h2>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', fontSize: '13px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '8px', borderBottom: '1px solid #f1f5f9' }}>
              <span style={{ color: '#64748b' }}>Date</span>
              <strong style={{ color: '#0f172a' }}>{yesterdaySummary?.summaryDate || 'N/A'}</strong>
            </div>

            <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '8px', borderBottom: '1px solid #f1f5f9' }}>
              <span style={{ color: '#64748b' }}>Total flagged</span>
              <strong style={{ color: '#0f172a' }}>{yesterdaySummary?.totalFlagged ?? 0}</strong>
            </div>

            <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '8px', borderBottom: '1px solid #f1f5f9' }}>
              <span style={{ color: '#64748b' }}>High</span>
              <strong style={{ color: '#dc2626' }}>{yesterdaySummary?.highCount ?? 0}</strong>
            </div>

            <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '8px', borderBottom: '1px solid #f1f5f9' }}>
              <span style={{ color: '#64748b' }}>Medium</span>
              <strong style={{ color: '#d97706' }}>{yesterdaySummary?.mediumCount ?? 0}</strong>
            </div>

            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingBottom: '8px', borderBottom: '1px solid #f1f5f9' }}>
              <span style={{ color: '#64748b' }}>Status</span>
              <div>
                {yesterdaySummary?.nilReport ? (
                  <span
                    className="badge"
                    style={{ backgroundColor: '#f0fdf4', color: '#166534', border: '1px solid #bbf7d0', fontWeight: 600 }}
                  >
                    NIL REPORT (No flagged transactions)
                  </span>
                ) : (
                  <span
                    className="badge"
                    style={{ backgroundColor: '#eff6ff', color: '#1d4ed8', border: '1px solid #bfdbfe', fontWeight: 600 }}
                  >
                    FLAGGED
                  </span>
                )}
              </div>
            </div>
          </div>

          <div style={{ marginTop: '18px', textAlign: 'center' }}>
            <Link
              to="/officer/daily-summaries"
              style={{ fontSize: '12px', color: '#1e3a8a', textDecoration: 'none', fontWeight: 600 }}
            >
              View all summaries
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
