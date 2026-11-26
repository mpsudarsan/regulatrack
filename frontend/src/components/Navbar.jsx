import React from 'react';
import { NavLink } from 'react-router-dom';
import { logout } from '../services/api';

export default function Navbar({ user }) {
  if (!user) return null;

  const role = user.role;

  return (
    <nav className="navbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: '24px' }}>
        <NavLink to="/" className="navbar-brand">
          <span>RegulaTrack</span>
        </NavLink>

        <ul className="navbar-nav">
          {/* Admin Navigation Links */}
          {role === 'ROLE_ADMIN' && (
            <>
              <li><NavLink to="/admin" end>Dashboard</NavLink></li>
              <li><NavLink to="/admin/expired-alerts">Expired Alerts</NavLink></li>
              <li><NavLink to="/admin/daily-summaries">Daily Summaries</NavLink></li>
              <li><NavLink to="/admin/users">Users</NavLink></li>
              <li><NavLink to="/admin/rules">Risk Rules</NavLink></li>
              <li><NavLink to="/admin/watchlist">Watchlist</NavLink></li>
              <li><NavLink to="/admin/audit-logs">Audit Logs</NavLink></li>
            </>
          )}

          {/* Branch Officer Navigation Links */}
          {role === 'ROLE_BRANCH_OFFICER' && (
            <>
              <li><NavLink to="/branch" end>Dashboard</NavLink></li>
              <li><NavLink to="/branch/customers">Customers</NavLink></li>
              <li><NavLink to="/branch/add-transaction">Add Transaction</NavLink></li>
              <li><NavLink to="/branch/my-transactions">My Transactions</NavLink></li>
            </>
          )}

          {/* Compliance Officer Navigation Links */}
          {role === 'ROLE_COMPLIANCE_OFFICER' && (
            <>
              <li><NavLink to="/officer" end>Dashboard</NavLink></li>
              <li><NavLink to="/officer/alerts">Alerts</NavLink></li>
              <li><NavLink to="/officer/daily-summaries">Daily Summaries</NavLink></li>
              <li><NavLink to="/officer/reports">Reports</NavLink></li>
            </>
          )}
        </ul>
      </div>

      <div className="navbar-user">
        <span style={{ fontSize: '13px', fontWeight: 600 }}>
          {user.fullName || user.username}
        </span>
        <span className="role-tag">
          {role === 'ROLE_ADMIN' ? 'Admin' : role === 'ROLE_BRANCH_OFFICER' ? 'Branch Officer' : 'Compliance Officer'}
        </span>
        <button onClick={logout} className="btn btn-outline btn-sm" style={{ color: '#fff', borderColor: 'rgba(255,255,255,0.4)' }}>
          Logout
        </button>
      </div>
    </nav>
  );
}
