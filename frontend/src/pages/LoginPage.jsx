import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { login } from '../services/api';

export default function LoginPage({ onLoginSuccess }) {
  const [username, setUsername] = useState('branch');
  const [password, setPassword] = useState('branch123');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const user = await login(username, password);
      if (onLoginSuccess) {
        onLoginSuccess(user);
      }

      // Redirect according to user role
      if (user.role === 'ROLE_ADMIN') {
        navigate('/admin');
      } else if (user.role === 'ROLE_BRANCH_OFFICER') {
        navigate('/branch');
      } else if (user.role === 'ROLE_COMPLIANCE_OFFICER') {
        navigate('/officer');
      } else {
        navigate('/');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid username or password. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const selectDemoRole = (u, p) => {
    setUsername(u);
    setPassword(p);
    setError('');
  };

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <div className="login-header">
          <h1>RegulaTrack</h1>
          <p>Financial Transaction Monitoring &amp; Regulatory Compliance Platform</p>
        </div>

        {error && (
          <div className="alert-box alert-error">
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Username</label>
            <input
              type="text"
              required
              className="form-control"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter username"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              required
              className="form-control"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
            />
          </div>

          <button
            type="submit"
            disabled={loading}
            className="btn btn-primary"
            style={{ width: '100%', padding: '10px', marginTop: '8px' }}
          >
            {loading ? 'Authenticating...' : 'Sign In'}
          </button>
        </form>

        <div className="demo-account-box">
          <div style={{ fontWeight: 600, color: '#475569', marginBottom: '4px' }}>
            Quick Demo Logins (Click to autofill):
          </div>
          <div className="demo-btn-group">
            <button
              type="button"
              className="demo-btn"
              onClick={() => selectDemoRole('branch', 'branch123')}
            >
              Branch Officer
            </button>
            <button
              type="button"
              className="demo-btn"
              onClick={() => selectDemoRole('officer', 'officer123')}
            >
              Compliance Officer
            </button>
            <button
              type="button"
              className="demo-btn"
              onClick={() => selectDemoRole('admin', 'admin123')}
            >
              Admin
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
