import axios from 'axios';

const API_BASE_URL = window.location.port === '5173'
  ? 'http://localhost:8080/api'
  : '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
});

// Attach JWT token to every request automatically
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('regulatrack_token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle 401 responses by clearing token and redirecting to login
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('regulatrack_token');
      localStorage.removeItem('regulatrack_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

// ----------------------------------------------------------------------
// Auth APIs
// ----------------------------------------------------------------------
export const login = async (username, password) => {
  const response = await api.post('/auth/login', { username, password });
  const data = response.data?.data;
  if (data?.token) {
    localStorage.setItem('regulatrack_token', data.token);
    localStorage.setItem('regulatrack_user', JSON.stringify(data));
  }
  return data;
};

export const logout = () => {
  localStorage.removeItem('regulatrack_token');
  localStorage.removeItem('regulatrack_user');
  window.location.href = '/login';
};

export const getStoredUser = () => {
  const raw = localStorage.getItem('regulatrack_user');
  try {
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
};

// ----------------------------------------------------------------------
// Dashboard API
// ----------------------------------------------------------------------
export const fetchDashboard = async () => {
  const res = await api.get('/dashboard');
  return res.data?.data;
};

// ----------------------------------------------------------------------
// Admin: Users, Rules, Watchlist, Audit Logs
// ----------------------------------------------------------------------
export const fetchUsers = async (page = 0, size = 10) => {
  const res = await api.get(`/users?page=${page}&size=${size}`);
  return res.data?.data;
};

export const createUser = async (userData) => {
  const res = await api.post('/users', userData);
  return res.data?.data;
};

export const updateUser = async (id, userData) => {
  const res = await api.put(`/users/${id}`, userData);
  return res.data?.data;
};

export const deleteUser = async (id) => {
  const res = await api.delete(`/users/${id}`);
  return res.data?.data;
};

export const fetchRules = async () => {
  const res = await api.get('/rules');
  return res.data?.data || [];
};

export const updateRule = async (id, ruleData) => {
  const res = await api.put(`/rules/${id}`, ruleData);
  return res.data?.data;
};

export const fetchWatchlist = async () => {
  const res = await api.get('/watchlist');
  return res.data?.data || [];
};

export const addToWatchlist = async (data) => {
  const res = await api.post('/watchlist', data);
  return res.data?.data;
};

export const removeFromWatchlist = async (id) => {
  const res = await api.delete(`/watchlist/${id}`);
  return res.data?.data;
};

export const fetchAuditLogs = async (username = '', action = '', page = 0, size = 15) => {
  let url = `/audit-logs?page=${page}&size=${size}`;
  if (username) url += `&username=${encodeURIComponent(username)}`;
  if (action) url += `&action=${encodeURIComponent(action)}`;
  const res = await api.get(url);
  return res.data?.data;
};

// ----------------------------------------------------------------------
// Branch Officer: Customers & Transactions
// ----------------------------------------------------------------------
export const fetchCustomers = async (search = '', page = 0, size = 10) => {
  let url = `/customers?page=${page}&size=${size}`;
  if (search) url += `&search=${encodeURIComponent(search)}`;
  const res = await api.get(url);
  return res.data?.data;
};

export const createCustomer = async (customerData) => {
  const res = await api.post('/customers', customerData);
  return res.data?.data;
};

export const updateCustomer = async (id, customerData) => {
  const res = await api.put(`/customers/${id}`, customerData);
  return res.data?.data;
};

export const recordTransaction = async (transactionData) => {
  const res = await api.post('/transactions', transactionData);
  return res.data?.data;
};

export const fetchTransactions = async (params = {}) => {
  const query = new URLSearchParams(params).toString();
  const res = await api.get(`/transactions?${query}`);
  return res.data?.data;
};

export const fetchMyTransactions = async (page = 0, size = 10) => {
  const res = await api.get(`/transactions/my?page=${page}&size=${size}`);
  return res.data?.data;
};

// ----------------------------------------------------------------------
// Compliance Officer: Alerts & Regulatory Reports
// ----------------------------------------------------------------------
export const fetchAlerts = async (status = '', page = 0, size = 10) => {
  let url = `/alerts?page=${page}&size=${size}`;
  if (status && status !== 'ALL') url += `&status=${status}`;
  const res = await api.get(url);
  return res.data?.data;
};

export const fetchAlertById = async (id) => {
  const res = await api.get(`/alerts/${id}`);
  return res.data?.data;
};

export const fetchAlertHistory = async (id) => {
  const res = await api.get(`/alerts/${id}/history`);
  return res.data?.data || [];
};

export const reviewAlert = async (id, status, remarks) => {
  const res = await api.put(`/alerts/${id}/review`, { status, remarks });
  return res.data?.data;
};

export const extendAlert = async (id, reason) => {
  const res = await api.put(`/alerts/${id}/extend`, { reason });
  return res.data?.data;
};

export const fetchOfficerAlertCounts = async () => {
  const res = await api.get('/alerts/officer-counts');
  return res.data?.data;
};

export const fetchExpiredAlertsSummary = async () => {
  const res = await api.get('/alerts/expired-summary');
  return res.data?.data || [];
};

export const fetchDailySummaries = async () => {
  const res = await api.get('/daily-summaries');
  return res.data?.data || [];
};

export const fetchLatestDailySummary = async () => {
  const res = await api.get('/daily-summaries/latest');
  return res.data?.data;
};

export const generateReport = async (reportType, startDate, endDate) => {
  const res = await api.post('/reports/generate', { reportType, startDate, endDate });
  return res.data?.data;
};

export const fetchReports = async (page = 0, size = 10) => {
  const res = await api.get(`/reports?page=${page}&size=${size}`);
  return res.data?.data;
};

export const verifyReportIntegrity = async (id) => {
  const res = await api.get(`/reports/${id}/verify`);
  return res.data?.data;
};

export const downloadReportUrl = (id) => {
  return `${API_BASE_URL}/reports/${id}/download`;
};

export const downloadReportPdf = async (id, fileName) => {
  const res = await api.get(`/reports/${id}/download`, {
    responseType: 'blob',
  });
  const blob = new Blob([res.data], { type: 'application/pdf' });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName || `regulatory_report_${id}.pdf`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
};

export default api;
