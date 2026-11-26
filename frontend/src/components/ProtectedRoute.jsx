import React from 'react';
import { Navigate } from 'react-router-dom';
import { getStoredUser } from '../services/api';

export default function ProtectedRoute({ children, allowedRoles }) {
  const user = getStoredUser();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return (
      <div className="container" style={{ textAlign: 'center', padding: '60px 20px' }}>
        <div className="card" style={{ maxWidth: '500px', margin: '0 auto' }}>
          <h2 style={{ color: '#dc2626', marginBottom: '12px' }}>Access Denied</h2>
          <p style={{ color: '#64748b', marginBottom: '20px' }}>
            Your account role (<strong>{user.role}</strong>) does not have permission to view this page.
          </p>
          <a href="/" className="btn btn-primary">Return to Home Dashboard</a>
        </div>
      </div>
    );
  }

  return children;
}
