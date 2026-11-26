import React, { useState, useEffect } from 'react';
import { fetchCustomers, recordTransaction } from '../../services/api';

export default function AddTransaction() {
  const [customers, setCustomers] = useState([]);
  const [selectedCustomerId, setSelectedCustomerId] = useState('');
  const [amount, setAmount] = useState('200000'); // Default Rs 2,00,000 for 10x demo
  const [type, setType] = useState('TRANSFER');
  const [description, setDescription] = useState('Commercial supplier payment');
  const [loading, setLoading] = useState(false);
  const [evalResult, setEvalResult] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    loadCustomerList();
  }, []);

  const loadCustomerList = async () => {
    try {
      const data = await fetchCustomers('', 0, 100);
      const list = data?.content || [];
      setCustomers(list);

      // Default to Vikram Sharma (Avg: Rs 20,000) for instant 10x demo
      const vikram = list.find((c) => c.name.toLowerCase().includes('vikram') || c.accountNumber === 'ACC-100201');
      if (vikram) {
        setSelectedCustomerId(vikram.id);
      } else if (list.length > 0) {
        setSelectedCustomerId(list[0].id);
      }
    } catch (err) {
      console.error('Failed to load customers:', err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedCustomerId) {
      setError('Please select a customer.');
      return;
    }
    if (parseFloat(amount) <= 0) {
      setError('Transaction amount must be greater than zero.');
      return;
    }

    setLoading(true);
    setError('');
    setEvalResult(null);

    try {
      const result = await recordTransaction({
        customerId: parseInt(selectedCustomerId, 10),
        amount: parseFloat(amount),
        type,
        description,
      });

      setEvalResult(result);
      loadCustomerList(); // refresh customer rolling baseline
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to record transaction.');
    } finally {
      setLoading(false);
    }
  };

  const selectedCustomerObj = customers.find((c) => c.id === parseInt(selectedCustomerId, 10));
  const currentRatio = (selectedCustomerObj && selectedCustomerObj.averageMonthlyTransaction > 0 && amount)
    ? (parseFloat(amount) / parseFloat(selectedCustomerObj.averageMonthlyTransaction)).toFixed(1)
    : 'N/A';

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Record Financial Transaction &amp; AML Screening</h1>
          <p className="page-subtitle">Immediate real-time execution of all 6 compliance rules against customer baseline</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr', gap: '24px' }}>
        {/* Transaction Intake Form */}
        <div className="card">
          <h2 className="card-title">Transaction Intake Form</h2>

          {/* Quick Demo Autofill Presets */}
          <div style={{ marginBottom: '16px', padding: '10px', background: '#eff6ff', borderRadius: '6px', border: '1px solid #bfdbfe' }}>
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#1e40af', display: 'block', marginBottom: '6px' }}>
              ⚡ Quick Demo Scenario Buttons:
            </span>
            <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
              <button
                type="button"
                className="btn btn-sm btn-primary"
                onClick={() => {
                  const vikram = customers.find((c) => c.name.toLowerCase().includes('vikram') || c.accountNumber === 'ACC-100201');
                  if (vikram) setSelectedCustomerId(vikram.id);
                  setAmount('200000');
                  setType('TRANSFER');
                  setDescription('Invoice settlement (10x deviation)');
                }}
              >
                10× Anomaly: Rs 2,00,000 vs Rs 20,000
              </button>
              <button
                type="button"
                className="btn btn-sm btn-secondary"
                onClick={() => {
                  setAmount('1500000');
                  setType('DEPOSIT');
                  setDescription('Commercial bulk deposit');
                }}
              >
                High-Value: Rs 15,00,000 (Rule 2)
              </button>
            </div>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Select Customer</label>
              <select
                className="form-control"
                value={selectedCustomerId}
                onChange={(e) => setSelectedCustomerId(e.target.value)}
              >
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.accountNumber}) - Avg: Rs {Number(c.averageMonthlyTransaction || 0).toLocaleString('en-IN')}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-grid">
              <div className="form-group">
                <label className="form-label">Amount (Rs)</label>
                <input
                  type="number"
                  step="any"
                  required
                  className="form-control"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  placeholder="e.g. 200000"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Computed Ratio vs Baseline</label>
                <div style={{
                  padding: '8px 12px',
                  background: parseFloat(currentRatio) >= 10.0 ? '#fee2e2' : '#f0fdf4',
                  color: parseFloat(currentRatio) >= 10.0 ? '#dc2626' : '#16a34a',
                  border: '1px solid var(--border-color)',
                  borderRadius: '6px',
                  fontWeight: 700,
                  fontSize: '14px',
                }}>
                  {currentRatio}× Historical Avg
                </div>
              </div>
            </div>

            <div className="form-grid">
              <div className="form-group">
                <label className="form-label">Channel / Type</label>
                <select
                  className="form-control"
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                >
                  <option value="TRANSFER">TRANSFER (Wire / RTGS / NEFT)</option>
                  <option value="DEPOSIT">DEPOSIT (Cash / Cheque)</option>
                  <option value="WITHDRAWAL">WITHDRAWAL (ATM / Branch)</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Description / Remarks</label>
                <input
                  type="text"
                  className="form-control"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Purpose of transaction"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="btn btn-primary"
              style={{ width: '100%', padding: '10px', marginTop: '12px' }}
            >
              {loading ? 'Evaluating AML Risk Engine...' : 'Process Transaction'}
            </button>
          </form>
        </div>

        {/* Real-Time Evaluation Result Card */}
        <div>
          {evalResult ? (
            <div className={`verdict-card ${evalResult.flagged ? 'verdict-flagged' : 'verdict-cleared'}`}>
              <div className="verdict-title" style={{ color: evalResult.flagged ? '#b91c1c' : '#15803d' }}>
                {evalResult.flagged ? '🚨 SUSPICIOUS ACTIVITY FLAGGED' : '✓ TRANSACTION CLEARED'}
              </div>
              <p style={{ fontSize: '13px', color: '#475569' }}>
                {evalResult.flagged
                  ? 'The AML Engine detected regulatory anomalies and automatically created an Alert for the Compliance Officer.'
                  : 'Transaction risk score is within acceptable limits. No alert generated.'}
              </p>

              <div className="verdict-details">
                <div>
                  <span style={{ color: '#64748b', fontSize: '11px', textTransform: 'uppercase', display: 'block' }}>Risk Score</span>
                  <span style={{ fontSize: '20px', fontWeight: 800 }}>{evalResult.riskScore} / 100</span>
                </div>

                <div>
                  <span style={{ color: '#64748b', fontSize: '11px', textTransform: 'uppercase', display: 'block' }}>Risk Level</span>
                  <span className={`badge ${
                    evalResult.riskLevel === 'HIGH' ? 'badge-high' : evalResult.riskLevel === 'MEDIUM' ? 'badge-medium' : 'badge-low'
                  }`}>
                    {evalResult.riskLevel}
                  </span>
                </div>

                <div>
                  <span style={{ color: '#64748b', fontSize: '11px', textTransform: 'uppercase', display: 'block' }}>Amount</span>
                  <strong>Rs {Number(evalResult.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</strong>
                </div>

                <div>
                  <span style={{ color: '#64748b', fontSize: '11px', textTransform: 'uppercase', display: 'block' }}>Customer</span>
                  <strong>{evalResult.customerName}</strong>
                </div>
              </div>

              <div className="verdict-reason">
                <strong>Trigger Reasons:</strong>
                <p style={{ marginTop: '4px', color: evalResult.flagged ? '#b91c1c' : '#15803d' }}>
                  {evalResult.flagReason}
                </p>
              </div>
            </div>
          ) : (
            <div className="card" style={{ textAlign: 'center', padding: '40px 20px', color: '#64748b' }}>
              <div style={{ fontSize: '32px', marginBottom: '8px' }}>⚖️</div>
              <h3 style={{ fontSize: '15px', color: '#334155' }}>Awaiting Transaction Submission</h3>
              <p style={{ fontSize: '12px', marginTop: '6px' }}>
                Enter transaction details and click <strong>"Process Transaction"</strong>.
                The risk score, level, and triggered reasons will appear here immediately.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
