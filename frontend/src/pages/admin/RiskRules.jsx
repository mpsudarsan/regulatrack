import React, { useState, useEffect } from 'react';
import { fetchRules, updateRule } from '../../services/api';

export default function RiskRules() {
  const [rules, setRules] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingRule, setEditingRule] = useState(null);
  const [thresholdValue, setThresholdValue] = useState('');
  const [secondaryThreshold, setSecondaryThreshold] = useState('');
  const [points, setPoints] = useState('');
  const [enabled, setEnabled] = useState(true);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    loadRules();
  }, []);

  const loadRules = async () => {
    try {
      const data = await fetchRules();
      setRules(data);
    } catch (err) {
      setError('Failed to load compliance risk rules.');
    } finally {
      setLoading(false);
    }
  };

  const handleEditClick = (rule) => {
    setEditingRule(rule);
    setThresholdValue(rule.thresholdValue);
    setSecondaryThreshold(rule.secondaryThreshold || '');
    setPoints(rule.points);
    setEnabled(rule.enabled);
    setSuccess('');
    setError('');
  };

  const handleSaveRule = async (e) => {
    e.preventDefault();
    if (!editingRule) return;

    try {
      await updateRule(editingRule.id, {
        thresholdValue: parseFloat(thresholdValue),
        secondaryThreshold: secondaryThreshold ? parseFloat(secondaryThreshold) : null,
        points: parseInt(points, 10),
        enabled,
      });

      setSuccess(`Rule "${editingRule.ruleName}" updated successfully!`);
      setEditingRule(null);
      loadRules();
    } catch (err) {
      setError('Failed to update risk rule.');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Compliance Risk Rules Matrix</h1>
          <p className="page-subtitle">Configure detection sensitivity thresholds, secondary conditions, and scoring points</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}
      {success && <div className="alert-box alert-success">✓ {success}</div>}

      {/* Inline Edit Form */}
      {editingRule && (
        <div className="card" style={{ borderLeft: '5px solid var(--primary)', backgroundColor: '#f0f9ff' }}>
          <h2 className="card-title">Edit Rule: {editingRule.ruleName} ({editingRule.ruleCode})</h2>
          <form onSubmit={handleSaveRule}>
            <div className="form-grid">
              <div className="form-group">
                <label className="form-label">Primary Threshold Value</label>
                <input
                  type="number"
                  step="any"
                  required
                  className="form-control"
                  value={thresholdValue}
                  onChange={(e) => setThresholdValue(e.target.value)}
                />
                <span className="form-text">e.g. 5.0 for 5x multiplier or 1000000 for cash limit</span>
              </div>

              <div className="form-group">
                <label className="form-label">Secondary Threshold Value (Optional)</label>
                <input
                  type="number"
                  step="any"
                  className="form-control"
                  value={secondaryThreshold}
                  onChange={(e) => setSecondaryThreshold(e.target.value)}
                />
                <span className="form-text">e.g. 10.0 for 10x deviation, or 900000 for structuring</span>
              </div>

              <div className="form-group">
                <label className="form-label">Risk Points Awarded</label>
                <input
                  type="number"
                  required
                  className="form-control"
                  value={points}
                  onChange={(e) => setPoints(e.target.value)}
                />
              </div>

              <div className="form-group" style={{ display: 'flex', alignItems: 'center', gap: '8px', paddingTop: '28px' }}>
                <input
                  type="checkbox"
                  id="ruleEnabled"
                  checked={enabled}
                  onChange={(e) => setEnabled(e.target.checked)}
                />
                <label htmlFor="ruleEnabled" style={{ fontWeight: 600, cursor: 'pointer' }}>
                  Rule Active / Enabled
                </label>
              </div>
            </div>

            <div style={{ display: 'flex', gap: '10px', marginTop: '12px' }}>
              <button type="submit" className="btn btn-primary">Save Changes</button>
              <button type="button" onClick={() => setEditingRule(null)} className="btn btn-outline">Cancel</button>
            </div>
          </form>
        </div>
      )}

      {/* Rules Table */}
      <div className="card">
        <h2 className="card-title">Active AML Rules Engine ({rules.length})</h2>
        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Rule Code</th>
                <th>Name &amp; Logic</th>
                <th>Thresholds</th>
                <th>Points</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {rules.map((r) => (
                <tr key={r.id}>
                  <td><code>{r.ruleCode}</code></td>
                  <td>
                    <strong>{r.ruleName}</strong>
                    <div style={{ fontSize: '11px', color: '#64748b', marginTop: '2px' }}>
                      {r.description}
                    </div>
                  </td>
                  <td>
                    <div>Primary: <strong>{r.thresholdValue}</strong></div>
                    {r.secondaryThreshold && (
                      <div style={{ fontSize: '11px', color: '#64748b' }}>
                        Secondary: {r.secondaryThreshold}
                      </div>
                    )}
                  </td>
                  <td>
                    <span className="badge badge-medium">+{r.points} pts</span>
                  </td>
                  <td>
                    <span className={`badge ${r.enabled ? 'badge-cleared' : 'badge-escalated'}`}>
                      {r.enabled ? 'Active' : 'Disabled'}
                    </span>
                  </td>
                  <td>
                    <button
                      onClick={() => handleEditClick(r)}
                      className="btn btn-sm btn-outline"
                    >
                      Configure
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
