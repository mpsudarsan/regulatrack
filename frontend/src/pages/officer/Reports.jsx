import React, { useState, useEffect } from 'react';
import { fetchReports, generateReport, verifyReportIntegrity, downloadReportPdf } from '../../services/api';

export default function Reports() {
  const [reports, setReports] = useState([]);
  const [reportType, setReportType] = useState('SUSPICIOUS_ACTIVITY');
  const [startDate, setStartDate] = useState(() => {
    const d = new Date();
    d.setDate(d.getDate() - 30);
    return d.toISOString().split('T')[0];
  });
  const [endDate, setEndDate] = useState(() => new Date().toISOString().split('T')[0]);

  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [verificationResult, setVerificationResult] = useState(null);
  const [verifyingId, setVerifyingId] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    loadReports();
  }, []);

  const loadReports = async () => {
    setLoading(true);
    try {
      const data = await fetchReports(0, 50);
      setReports(data?.content || []);
    } catch (err) {
      setError('Failed to load regulatory reports.');
    } finally {
      setLoading(false);
    }
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    setGenerating(true);
    setError('');
    setSuccess('');
    setVerificationResult(null);

    try {
      const report = await generateReport(reportType, startDate, endDate);
      setSuccess(`Report "${report.fileName}" compiled with Apache PDFBox and sealed with SHA-256!`);
      loadReports();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate regulatory report.');
    } finally {
      setGenerating(false);
    }
  };

  const handleVerify = async (reportId) => {
    setVerifyingId(reportId);
    setError('');
    setVerificationResult(null);

    try {
      const result = await verifyReportIntegrity(reportId);
      setVerificationResult(result);
    } catch (err) {
      setError(err.response?.data?.message || 'SHA-256 verification failed.');
    } finally {
      setVerifyingId(null);
    }
  };

  const handleDownload = async (id, fileName) => {
    setDownloadingId(id);
    setError('');
    try {
      await downloadReportPdf(id, fileName);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to download PDF report. Please verify connection.');
    } finally {
      setDownloadingId(null);
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Statutory Regulatory PDF Reporting &amp; SHA-256 Integrity</h1>
          <p className="page-subtitle">Automated Apache PDFBox compilation, AWS S3 archival, and cryptographic non-repudiation</p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">⚠️ {error}</div>}
      {success && <div className="alert-box alert-success">✓ {success}</div>}

      {/* SHA-256 Live Verification Verdict Box */}
      {verificationResult && (
        <div className={`alert-box ${verificationResult.status === 'VERIFIED' ? 'alert-success' : 'alert-error'}`} style={{ flexDirection: 'column' }}>
          <div style={{ fontSize: '15px', fontWeight: 700, marginBottom: '6px' }}>
            {verificationResult.status === 'VERIFIED'
              ? '✓ CRYPTOGRAPHIC VERIFICATION PASSED: NON-REPUDIATED & TAMPER-PROOF'
              : '🚨 INTEGRITY FAILURE: FILE TAMPERING DETECTED!'}
          </div>
          <p style={{ fontSize: '13px', marginBottom: '8px' }}>
            {verificationResult.message}
          </p>
          <div style={{ background: 'rgba(255,255,255,0.7)', padding: '10px', borderRadius: '4px', fontSize: '12px', width: '100%' }}>
            <div>Stored SHA-256 Hash: <code>{verificationResult.storedHash}</code></div>
            <div style={{ marginTop: '4px' }}>
              Recalculated SHA-256 Hash: <code>{verificationResult.recalculatedHash}</code>
            </div>
            <div style={{ fontSize: '11px', color: '#64748b', marginTop: '6px' }}>
              Algorithm: SHA-256 (java.security.MessageDigest) | Timestamp: {new Date(verificationResult.verifiedAt).toLocaleString()}
            </div>
          </div>
        </div>
      )}

      {/* Generate Report Form */}
      <div className="card">
        <h2 className="card-title">Generate Regulatory PDF Report</h2>
        <form onSubmit={handleGenerate}>
          <div className="form-grid">
            <div className="form-group">
              <label className="form-label">Regulatory Report Category</label>
              <select
                className="form-control"
                value={reportType}
                onChange={(e) => setReportType(e.target.value)}
              >
                <option value="SUSPICIOUS_ACTIVITY">
                  Suspicious Activity Report (SAR / STR) - Flagged Transactions
                </option>
                <option value="HIGH_VALUE_SUMMARY">
                  Cash Transaction Report (CTR) - High Value (&ge; Rs 10,00,000)
                </option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Reporting Period Start Date</label>
              <input
                type="date"
                required
                className="form-control"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Reporting Period End Date</label>
              <input
                type="date"
                required
                className="form-control"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={generating}
            className="btn btn-primary"
            style={{ padding: '10px 24px' }}
          >
            {generating ? 'Compiling PDF with PDFBox & Computing SHA-256...' : '⚡ Generate Official Report'}
          </button>
        </form>
      </div>

      {/* Generated Reports Table */}
      <div className="card">
        <h2 className="card-title">Archived Regulatory Reports ({reports.length})</h2>
        <div className="table-responsive">
          <table className="styled-table">
            <thead>
              <tr>
                <th>Generated At</th>
                <th>Report File</th>
                <th>Category</th>
                <th>Flagged Records</th>
                <th>Volume (Rs)</th>
                <th>SHA-256 Checksum</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {reports.length > 0 ? (
                reports.map((r) => (
                  <tr key={r.id}>
                    <td style={{ whiteSpace: 'nowrap', color: '#64748b' }}>
                      {r.generatedAt ? new Date(r.generatedAt).toLocaleString() : 'N/A'}
                    </td>
                    <td>
                      <strong>{r.fileName}</strong>
                      <div style={{ fontSize: '11px', color: '#64748b' }}>
                        By: {r.generatedBy}
                      </div>
                    </td>
                    <td>
                      <span className="badge badge-under-review">{r.reportType}</span>
                    </td>
                    <td>
                      <strong>{r.totalRecords} records</strong>
                    </td>
                    <td>
                      Rs {Number(r.totalAmount || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                    </td>
                    <td>
                      <code style={{ fontSize: '11px', color: '#0f172a' }} title={r.fileHash}>
                        {r.fileHash ? `${r.fileHash.substring(0, 16)}...` : 'N/A'}
                      </code>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '8px' }}>
                        <button
                          type="button"
                          onClick={() => handleDownload(r.id, r.fileName)}
                          disabled={downloadingId === r.id}
                          className="btn btn-sm btn-success"
                        >
                          {downloadingId === r.id ? 'Downloading...' : 'Download PDF'}
                        </button>
                        <button
                          onClick={() => handleVerify(r.id)}
                          disabled={verifyingId === r.id}
                          className="btn btn-sm btn-secondary"
                        >
                          {verifyingId === r.id ? 'Verifying...' : 'Verify Hash'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="7" style={{ textAlign: 'center', color: '#94a3b8' }}>
                    No regulatory reports generated yet. Use the form above to compile a PDF.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
