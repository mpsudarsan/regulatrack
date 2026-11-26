import React, { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';

// Pages
import LoginPage from './pages/LoginPage';

// Admin Pages
import AdminDashboard from './pages/admin/AdminDashboard';
import ManageUsers from './pages/admin/ManageUsers';
import RiskRules from './pages/admin/RiskRules';
import Watchlist from './pages/admin/Watchlist';
import AuditLogs from './pages/admin/AuditLogs';
import ExpiredAlerts from './pages/admin/ExpiredAlerts';

// Branch Officer Pages
import BranchDashboard from './pages/branch/BranchDashboard';
import Customers from './pages/branch/Customers';
import AddTransaction from './pages/branch/AddTransaction';
import MyTransactions from './pages/branch/MyTransactions';

// Compliance Officer Pages
import OfficerDashboard from './pages/officer/OfficerDashboard';
import Alerts from './pages/officer/Alerts';
import AlertDetail from './pages/officer/AlertDetail';
import Reports from './pages/officer/Reports';

// Common Pages
import DailySummaries from './pages/common/DailySummaries';

import { getStoredUser } from './services/api';
import './App.css';

export default function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const stored = getStoredUser();
    setUser(stored);
    setLoading(false);
  }, []);

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '100px 20px', color: '#64748b' }}>
        Initializing RegulaTrack...
      </div>
    );
  }

  // Helper for root redirect based on role
  const getHomeRedirect = () => {
    if (!user) return <Navigate to="/login" replace />;
    if (user.role === 'ROLE_ADMIN') return <Navigate to="/admin" replace />;
    if (user.role === 'ROLE_BRANCH_OFFICER') return <Navigate to="/branch" replace />;
    if (user.role === 'ROLE_COMPLIANCE_OFFICER') return <Navigate to="/officer" replace />;
    return <Navigate to="/login" replace />;
  };

  return (
    <BrowserRouter>
      {user && <Navbar user={user} />}

      <Routes>
        {/* Public Login Route */}
        <Route
          path="/login"
          element={
            user ? (
              getHomeRedirect()
            ) : (
              <LoginPage onLoginSuccess={(u) => setUser(u)} />
            )
          }
        />

        {/* Root Redirect */}
        <Route path="/" element={getHomeRedirect()} />

        {/* Admin Routes */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <AdminDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/users"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <ManageUsers />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/rules"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <RiskRules />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/watchlist"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <Watchlist />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/audit-logs"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <AuditLogs />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/expired-alerts"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <ExpiredAlerts />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/daily-summaries"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <DailySummaries />
            </ProtectedRoute>
          }
        />

        {/* Branch Officer Routes */}
        <Route
          path="/branch"
          element={
            <ProtectedRoute allowedRoles={['ROLE_BRANCH_OFFICER']}>
              <BranchDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/branch/customers"
          element={
            <ProtectedRoute allowedRoles={['ROLE_BRANCH_OFFICER']}>
              <Customers />
            </ProtectedRoute>
          }
        />
        <Route
          path="/branch/add-transaction"
          element={
            <ProtectedRoute allowedRoles={['ROLE_BRANCH_OFFICER']}>
              <AddTransaction />
            </ProtectedRoute>
          }
        />
        <Route
          path="/branch/my-transactions"
          element={
            <ProtectedRoute allowedRoles={['ROLE_BRANCH_OFFICER']}>
              <MyTransactions />
            </ProtectedRoute>
          }
        />

        {/* Compliance Officer Routes */}
        <Route
          path="/officer"
          element={
            <ProtectedRoute allowedRoles={['ROLE_COMPLIANCE_OFFICER']}>
              <OfficerDashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/officer/alerts"
          element={
            <ProtectedRoute allowedRoles={['ROLE_COMPLIANCE_OFFICER']}>
              <Alerts />
            </ProtectedRoute>
          }
        />
        <Route
          path="/officer/alerts/:id"
          element={
            <ProtectedRoute allowedRoles={['ROLE_COMPLIANCE_OFFICER']}>
              <AlertDetail />
            </ProtectedRoute>
          }
        />
        <Route
          path="/officer/reports"
          element={
            <ProtectedRoute allowedRoles={['ROLE_COMPLIANCE_OFFICER']}>
              <Reports />
            </ProtectedRoute>
          }
        />
        <Route
          path="/officer/daily-summaries"
          element={
            <ProtectedRoute allowedRoles={['ROLE_COMPLIANCE_OFFICER']}>
              <DailySummaries />
            </ProtectedRoute>
          }
        />

        {/* Catch-all */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
