import React, { useState, useEffect } from 'react';
import { fetchMyTransactions } from '../../services/api';

export default function MyTransactions() {
  const [transactions, setTransactions] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadTransactions(page);
  }, [page]);

  const loadTransactions = async (pageNum) => {
    setLoading(true);
    try {
      const data = await fetchMyTransactions(pageNum, 15);
      setTransactions(data?.content || []);
      setTotalPages(data?.totalPages || 1);
    } catch (err) {
      setError('Failed to load transactions.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Recorded Transactions Ledger</h1>
          <p className="page-subtitle">Transactions submitted through your operator session with AML risk scores</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}

      <div className="card">
        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Date &amp; Time</th>
                <th>Customer / Account</th>
                <th>Channel</th>
                <th>Amount (Rs)</th>
                <th>Risk Score</th>
                <th>Risk Level</th>
                <th>AML Screening Result</th>
                <th>Alert Status</th>
              </tr>
            </thead>
            <tbody>
              {transactions.length > 0 ? (
                transactions.map((t) => (
                  <tr key={t.id}>
                    <td style={{ whiteSpace: 'nowrap', color: '#64748b' }}>
                      {t.transactionDate ? new Date(t.transactionDate).toLocaleString() : 'N/A'}
                    </td>
                    <td>
                      <strong>{t.customerName}</strong>
                      <div style={{ fontSize: '11px', color: '#64748b' }}>{t.accountNumber}</div>
                    </td>
                    <td>
                      <span className="badge badge-under-review">{t.type}</span>
                    </td>
                    <td>
                      <strong>Rs {Number(t.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</strong>
                    </td>
                    <td>
                      <strong>{t.riskScore} / 100</strong>
                    </td>
                    <td>
                      <span className={`badge ${
                        t.riskLevel === 'HIGH' ? 'badge-high' : t.riskLevel === 'MEDIUM' ? 'badge-medium' : 'badge-low'
                      }`}>
                        {t.riskLevel}
                      </span>
                    </td>
                    <td style={{ fontSize: '12px', maxWidth: '260px' }}>
                      {t.flagReason}
                    </td>
                    <td>
                      {t.flagged ? (
                        <span
                          className={`badge ${
                            t.alertStatus === 'OPEN'
                              ? 'badge-open'
                              : t.alertStatus === 'UNDER_REVIEW'
                              ? 'badge-under-review'
                              : t.alertStatus === 'EXPIRED'
                              ? 'badge-expired'
                              : t.alertStatus === 'ESCALATED'
                              ? 'badge-escalated'
                              : 'badge-cleared'
                          }`}
                        >
                          {t.alertStatus || 'FLAGGED'}
                        </span>
                      ) : (
                        <span className="badge badge-low">NOT FLAGGED</span>
                      )}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="8" style={{ textAlign: 'center', color: '#94a3b8' }}>
                    No transactions recorded by this operator account yet.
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
