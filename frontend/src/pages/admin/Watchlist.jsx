import React, { useState, useEffect } from 'react';
import { fetchWatchlist, addToWatchlist, removeFromWatchlist } from '../../services/api';

export default function Watchlist() {
  const [watchlist, setWatchlist] = useState([]);
  const [type, setType] = useState('PAN');
  const [value, setValue] = useState('');
  const [reason, setReason] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    loadWatchlist();
  }, []);

  const loadWatchlist = async () => {
    try {
      const data = await fetchWatchlist();
      setWatchlist(data);
    } catch (err) {
      setError('Failed to load watchlist entries.');
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      await addToWatchlist({ type, value, reason });
      setSuccess(`Watchlist entry added for ${value}!`);
      setValue('');
      setReason('');
      loadWatchlist();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add to watchlist.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleRemove = async (id, val) => {
    if (!window.confirm(`Remove ${val} from surveillance watchlist?`)) return;

    try {
      await removeFromWatchlist(id);
      setSuccess(`Removed ${val} from watchlist.`);
      loadWatchlist();
    } catch (err) {
      setError('Failed to remove from watchlist.');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Surveillance Watchlist Management</h1>
          <p className="page-subtitle">Designate high-scrutiny PAN numbers and bank accounts for mandatory AML alerts</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}
      {success && <div className="alert-box alert-success">✓ {success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '24px' }}>
        {/* Add Entry Form */}
        <div className="card">
          <h2 className="card-title">Add Target to Watchlist</h2>
          <form onSubmit={handleAdd}>
            <div className="form-group">
              <label className="form-label">Identifier Type</label>
              <select
                className="form-control"
                value={type}
                onChange={(e) => setType(e.target.value)}
              >
                <option value="PAN">PAN (National Tax ID)</option>
                <option value="ACCOUNT_NUMBER">Account Number</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Target Value</label>
              <input
                type="text"
                required
                className="form-control"
                value={value}
                onChange={(e) => setValue(e.target.value)}
                placeholder={type === 'PAN' ? 'e.g. ABCDE1234F' : 'e.g. ACC-100201'}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Justification / Reason</label>
              <textarea
                required
                className="form-control"
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                placeholder="Regulatory mandate, shell entity director, FIU advisory..."
              />
            </div>

            <button type="submit" disabled={submitting} className="btn btn-primary" style={{ width: '100%' }}>
              {submitting ? 'Adding...' : 'Add to Watchlist'}
            </button>
          </form>
        </div>

        {/* Watchlist Table */}
        <div className="card">
          <h2 className="card-title">Active Watchlist Surveillance ({watchlist.length})</h2>
          <div className="table-responsive">
            <table className="styled-table">
              <thead>
                <tr>
                  <th>Type</th>
                  <th>Value</th>
                  <th>Surveillance Reason</th>
                  <th>Added By</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {watchlist.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <span className="badge badge-under-review">{item.type}</span>
                    </td>
                    <td><strong>{item.value}</strong></td>
                    <td>{item.reason}</td>
                    <td style={{ fontSize: '11px', color: '#64748b' }}>
                      {item.addedBy}
                    </td>
                    <td>
                      <button
                        onClick={() => handleRemove(item.id, item.value)}
                        className="btn btn-sm btn-danger"
                      >
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
