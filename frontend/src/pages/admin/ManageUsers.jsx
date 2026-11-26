import React, { useState, useEffect } from 'react';
import { fetchUsers, createUser, updateUser, deleteUser } from '../../services/api';

export default function ManageUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Form State
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [role, setRole] = useState('ROLE_BRANCH_OFFICER');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    try {
      const data = await fetchUsers(0, 50);
      setUsers(data?.content || []);
    } catch (err) {
      setError('Failed to load user accounts.');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      await createUser({ username, password, fullName, email, role });
      setSuccess(`User account ${username} created successfully!`);
      setUsername('');
      setPassword('');
      setFullName('');
      setEmail('');
      setRole('ROLE_BRANCH_OFFICER');
      loadUsers();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create user account.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleStatus = async (user) => {
    try {
      await updateUser(user.id, {
        fullName: user.fullName,
        email: user.email,
        role: user.role,
        enabled: !user.enabled,
      });
      setSuccess(`User ${user.username} is now ${!user.enabled ? 'Enabled' : 'Disabled'}.`);
      loadUsers();
    } catch (err) {
      setError('Failed to update user status.');
    }
  };

  const handleDeleteUser = async (id, uname) => {
    if (!window.confirm(`Are you sure you want to delete user account "${uname}"?`)) {
      return;
    }
    try {
      await deleteUser(id);
      setSuccess(`User ${uname} deleted successfully.`);
      loadUsers();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete user.');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">User &amp; Access Control Management</h1>
          <p className="page-subtitle">Create platform operator accounts and assign RBAC roles</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}
      {success && <div className="alert-box alert-success">✓ {success}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '24px' }}>
        {/* User Creation Form */}
        <div className="card">
          <h2 className="card-title">Create New User</h2>
          <form onSubmit={handleCreateUser}>
            <div className="form-group">
              <label className="form-label">Username</label>
              <input
                type="text"
                required
                className="form-control"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="e.g. john_branch"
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
                placeholder="Min 6 characters"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input
                type="text"
                required
                className="form-control"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="e.g. John Doe"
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
                placeholder="john@regulatrack.internal"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Assigned Role</label>
              <select
                className="form-control"
                value={role}
                onChange={(e) => setRole(e.target.value)}
              >
                <option value="ROLE_BRANCH_OFFICER">Branch Officer (ROLE_BRANCH_OFFICER)</option>
                <option value="ROLE_COMPLIANCE_OFFICER">Compliance Officer (ROLE_COMPLIANCE_OFFICER)</option>
                <option value="ROLE_ADMIN">System Administrator (ROLE_ADMIN)</option>
              </select>
            </div>

            <button type="submit" disabled={submitting} className="btn btn-primary" style={{ width: '100%' }}>
              {submitting ? 'Creating...' : 'Create Account'}
            </button>
          </form>
        </div>

        {/* User Table */}
        <div className="card">
          <h2 className="card-title">Registered Accounts ({users.length})</h2>
          <div className="table-responsive">
            <table className="styled-table">
              <thead>
                <tr>
                  <th>Username</th>
                  <th>Name &amp; Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td><strong>{u.username}</strong></td>
                    <td>
                      <div>{u.fullName}</div>
                      <div style={{ fontSize: '11px', color: '#64748b' }}>{u.email}</div>
                    </td>
                    <td>
                      <span className="badge badge-under-review">{u.role.replace('ROLE_', '')}</span>
                    </td>
                    <td>
                      <span className={`badge ${u.enabled ? 'badge-cleared' : 'badge-escalated'}`}>
                        {u.enabled ? 'Active' : 'Disabled'}
                      </span>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '6px' }}>
                        <button
                          onClick={() => handleToggleStatus(u)}
                          className={`btn btn-sm ${u.enabled ? 'btn-secondary' : 'btn-success'}`}
                        >
                          {u.enabled ? 'Disable' : 'Enable'}
                        </button>
                        {u.username !== 'admin' && (
                          <button
                            onClick={() => handleDeleteUser(u.id, u.username)}
                            className="btn btn-sm btn-danger"
                          >
                            Delete
                          </button>
                        )}
                      </div>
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
