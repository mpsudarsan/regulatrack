import React, { useState, useEffect } from 'react';
import { fetchCustomers, createCustomer } from '../../services/api';

export default function Customers() {
  const [customers, setCustomers] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Form State
  const [name, setName] = useState('');
  const [accountNumber, setAccountNumber] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [panNumber, setPanNumber] = useState('');
  const [customerType, setCustomerType] = useState('INDIVIDUAL');
  const [initialAverage, setInitialAverage] = useState('20000');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    loadCustomers();
  }, []);

  const loadCustomers = async (query = '') => {
    setLoading(true);
    try {
      const data = await fetchCustomers(query, 0, 50);
      setCustomers(data?.content || []);
    } catch (err) {
      setError('Failed to load customers.');
    } finally {
      setLoading(false);
    }
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    loadCustomers(search);
  };

  const handleCreateCustomer = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      await createCustomer({
        name,
        accountNumber,
        email,
        phone,
        panNumber: panNumber.toUpperCase(),
        customerType,
        initialAverage: parseFloat(initialAverage),
      });

      setSuccess(`Customer ${name} (${accountNumber}) onboarded successfully!`);
      setName('');
      setAccountNumber('');
      setEmail('');
      setPhone('');
      setPanNumber('');
      setInitialAverage('20000');
      loadCustomers();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to onboard customer.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Customer KYC Management &amp; Baselines</h1>
          <p className="page-subtitle">Onboard banking customers and calibrate historical monthly transaction averages</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}
      {success && <div className="alert-box alert-success">✓ {success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '24px' }}>
        {/* Onboarding Form */}
        <div className="card">
          <h2 className="card-title">Onboard New Customer</h2>
          <form onSubmit={handleCreateCustomer}>
            <div className="form-group">
              <label className="form-label">Full Legal Name</label>
              <input
                type="text"
                required
                className="form-control"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Ramesh Kumar"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Account Number</label>
              <input
                type="text"
                required
                className="form-control"
                value={accountNumber}
                onChange={(e) => setAccountNumber(e.target.value)}
                placeholder="e.g. ACC-100206"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input
                type="email"
                required
                className="form-control"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="ramesh@example.com"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input
                type="text"
                className="form-control"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="+91 9876543210"
              />
            </div>

            <div className="form-group">
              <label className="form-label">PAN Number (10 Chars)</label>
              <input
                type="text"
                required
                maxLength={10}
                className="form-control"
                value={panNumber}
                onChange={(e) => setPanNumber(e.target.value)}
                placeholder="ABCDE1234F"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Customer Type</label>
              <select
                className="form-control"
                value={customerType}
                onChange={(e) => setCustomerType(e.target.value)}
              >
                <option value="INDIVIDUAL">INDIVIDUAL (Retail)</option>
                <option value="BUSINESS">BUSINESS (Corporate)</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Initial Historical Average (Rs)</label>
              <input
                type="number"
                step="any"
                required
                className="form-control"
                value={initialAverage}
                onChange={(e) => setInitialAverage(e.target.value)}
              />
              <span className="form-text">Baseline for deviation checks (e.g. Rs 20,000)</span>
            </div>

            <button type="submit" disabled={submitting} className="btn btn-primary" style={{ width: '100%' }}>
              {submitting ? 'Onboarding...' : 'Onboard Customer'}
            </button>
          </form>
        </div>

        {/* Customer Directory Table */}
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h2 className="card-title" style={{ margin: 0, border: 'none' }}>
              Customer Directory ({customers.length})
            </h2>
            <form onSubmit={handleSearchSubmit} style={{ display: 'flex', gap: '8px' }}>
              <input
                type="text"
                className="form-control"
                placeholder="Search name, account, PAN..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                style={{ width: '220px' }}
              />
              <button type="submit" className="btn btn-outline btn-sm">Search</button>
            </form>
          </div>

          <div className="table-responsive">
            <table className="styled-table">
              <thead>
                <tr>
                  <th>Customer</th>
                  <th>Account No</th>
                  <th>PAN</th>
                  <th>Type</th>
                  <th>Avg Volume</th>
                  <th>Risk Rating</th>
                </tr>
              </thead>
              <tbody>
                {customers.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <strong>{c.name}</strong>
                      <div style={{ fontSize: '11px', color: '#64748b' }}>{c.email}</div>
                    </td>
                    <td><code>{c.accountNumber}</code></td>
                    <td><strong>{c.panNumber}</strong></td>
                    <td>{c.customerType}</td>
                    <td>
                      Rs {Number(c.averageMonthlyTransaction || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                    </td>
                    <td>
                      <span className={`badge ${
                        c.riskRating === 'HIGH' ? 'badge-high' : c.riskRating === 'MEDIUM' ? 'badge-medium' : 'badge-low'
                      }`}>
                        {c.riskRating}
                      </span>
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
