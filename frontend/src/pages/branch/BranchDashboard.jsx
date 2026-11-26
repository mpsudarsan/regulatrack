import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { fetchDashboard, getStoredUser } from '../../services/api';

/**
 * Branch Officer Dashboard:
 * Overview of branch transactions recorded, flagged activities, and KYC customer base.
 */
export default function BranchDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const user = getStoredUser();

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      const res = await fetchDashboard();
      setData(res);
    } catch (err) {
      console.error('Failed to load branch officer dashboard:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="container" style={{ padding: '40px', textAlign: 'center', color: '#64748b' }}>
        Loading Branch Officer Dashboard...
      </div>
    );
  }

  return (
    <div className="container">
      {/* 1. Heading with logged-in user on right */}
      <div className="page-header" style={{ marginBottom: '20px', alignItems: 'center' }}>
        <h1 className="page-title" style={{ margin: 0, fontSize: '20px' }}>
          Branch Officer Dashboard
        </h1>
        <div style={{ color: '#64748b', fontSize: '13px' }}>
          Logged in as: <strong style={{ color: '#0f172a' }}>{user?.fullName || user?.username || 'branch'}</strong>
        </div>
      </div>

      {/* 2. Row of 3 small cards: numbers only */}
      <div className="stat-grid-3">
        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">My Transactions</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#1e3a8a', margin: '6px 0 0 0' }}>
            {data?.myTransactions ?? 0}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">My Flagged Transactions</div>
          <div className="stat-number" style={{ fontSize: '26px', color: (data?.myFlaggedTransactions ?? 0) > 0 ? '#dc2626' : '#0f172a', margin: '6px 0 0 0' }}>
            {data?.myFlaggedTransactions ?? 0}
          </div>
        </div>

        <div className="panel" style={{ padding: '16px 20px' }}>
          <div className="stat-label">Total KYC Customers</div>
          <div className="stat-number" style={{ fontSize: '26px', color: '#1e3a8a', margin: '6px 0 0 0' }}>
            {data?.totalCustomers ?? 0}
          </div>
        </div>
      </div>

      {/* 3. Simple Panels */}
      {/* Panel 1: Actions */}
      <div className="panel" style={{ marginBottom: '20px', display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
        <Link to="/branch/add-transaction" className="btn btn-primary">
          Record New Transaction
        </Link>
        <Link to="/branch/customers" className="btn btn-secondary">
          Customer Directory &amp; KYC
        </Link>
        <Link to="/branch/my-transactions" className="btn btn-outline">
          My Recorded Ledger
        </Link>
      </div>

      {/* Panel 2: AML Surveillance Rules Summary */}
      <div className="panel">
        <div className="panel-header">
          <h2 className="panel-title" style={{ margin: 0 }}>AML Surveillance Rules Summary</h2>
        </div>
        <p style={{ color: '#475569', fontSize: '13px', lineHeight: 1.6 }}>
          Transactions recorded by branch personnel are automatically evaluated against statutory rules:
        </p>
        <ul style={{ paddingLeft: '20px', marginTop: '10px', color: '#475569', fontSize: '13px', lineHeight: 1.8 }}>
          <li><strong>Rule 1 (Deviation from History):</strong> Flags amounts exceeding customer historical baseline (5x = +40 pts, 10x = +60 pts).</li>
          <li><strong>Rule 2 (High Value):</strong> Any single transaction &ge; Rs 10,00,000 adds +30 pts (statutory CTR requirement).</li>
          <li><strong>Rule 3 (Structuring / Smurfing):</strong> 3 or more transactions within 24 hours between Rs 9,00,000 and Rs 9,99,999 adds +40 pts.</li>
          <li><strong>Rule 4 (Rapid Velocity):</strong> More than 5 transactions in 1 hour by the same customer adds +20 pts.</li>
          <li><strong>Rule 5 (New Account):</strong> Accounts &lt; 7 days old with transactions &gt; Rs 1,00,000 add +20 pts.</li>
          <li><strong>Rule 6 (Watchlist):</strong> Matching designated PAN or account number adds +50 pts.</li>
        </ul>
      </div>
    </div>
  );
}
