import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ClipboardList, GitCommitHorizontal, XCircle, Eye, X } from 'lucide-react';
import { applicationApi, resumeApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import { formatDateTime, getApplicationBadgeClass } from '../utils/formatters';

export default function ApplicationsPage() {
  const { showToast } = useToast();
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);

  const [selectedApp, setSelectedApp] = useState(null);
  const [stages, setStages] = useState([]);
  const [loadingStages, setLoadingStages] = useState(false);

  const loadApplications = () => {
    setLoading(true);
    applicationApi
      .getMine()
      .then(setApplications)
      .catch((err) => showToast(getApiErrorMessage(err, 'Failed to load applications'), 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadApplications();
  }, []);

  const openStageHistory = async (app) => {
    setSelectedApp(app);
    setLoadingStages(true);
    try {
      const history = await applicationApi.getStages(app.applicationId);
      setStages(history);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not load stage history'), 'error');
      setStages([]);
    } finally {
      setLoadingStages(false);
    }
  };

  const handleWithdraw = async (applicationId) => {
    try {
      const updated = await applicationApi.withdraw(applicationId);
      setApplications((prev) =>
        prev.map((a) => (a.applicationId === applicationId ? updated : a))
      );
      showToast('Application withdrawn', 'info');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not withdraw application'), 'error');
    }
  };

  const handleViewResume = async (resumeId, title) => {
    try {
      const blob = await resumeApi.downloadFileBlob(resumeId);
      const url = URL.createObjectURL(new Blob([blob], { type: 'application/pdf' }));
      window.open(url, '_blank', 'noopener,noreferrer');
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (err) {
      showToast(getApiErrorMessage(err, `Could not open ${title || 'resume'}`), 'error');
    }
  };

  return (
    <div className="page-container" style={{ maxWidth: 960 }}>
      <div className="card">
        <div className="card-header">
          <h1 className="card-title">
            <ClipboardList size={19} color="var(--violet-600)" />
            <span>My Job Applications ({applications.length})</span>
          </h1>
          <Link to="/" className="btn btn-primary btn-sm">
            Browse Jobs
          </Link>
        </div>

        {loading ? (
          <div className="empty-state">Loading your applications...</div>
        ) : applications.length === 0 ? (
          <div className="empty-state">
            <p style={{ margin: '0 0 8px', fontWeight: 600 }}>No applications yet</p>
            <p className="muted">Explore open positions and submit your first application.</p>
          </div>
        ) : (
          <div>
            {applications.map((app) => (
              <div
                key={app.applicationId}
                style={{
                  padding: '18px 20px',
                  borderBottom: '1px solid var(--border-color)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  gap: 12,
                  flexWrap: 'wrap',
                }}
              >
                <div>
                  <div className="row" style={{ gap: 10 }}>
                    <strong style={{ fontSize: 16, color: 'var(--violet-800)' }}>
                      {app.jobTitle}
                    </strong>
                    <span className={getApplicationBadgeClass(app.status)}>{app.status}</span>
                  </div>
                  <div style={{ fontSize: 13.5, fontWeight: 500, marginTop: 3 }}>
                    {app.companyName}
                  </div>
                  <div className="muted" style={{ fontSize: 12.5, marginTop: 4 }}>
                    Resume: <strong>{app.resumeTitle}</strong> • Applied{' '}
                    {formatDateTime(app.appliedAt)}
                  </div>
                  {app.coverLetter && (
                    <p
                      className="muted"
                      style={{
                        margin: '6px 0 0',
                        fontSize: 13,
                        maxWidth: 620,
                      }}
                    >
                      “{app.coverLetter}”
                    </p>
                  )}
                </div>

                <div className="row" style={{ gap: 8 }}>
                  <button
                    type="button"
                    className="btn btn-ghost btn-sm"
                    onClick={() => handleViewResume(app.resumeId, app.resumeTitle)}
                  >
                    <Eye size={14} /> Resume PDF
                  </button>
                  <button
                    type="button"
                    className="btn btn-outline-sky btn-sm"
                    onClick={() => openStageHistory(app)}
                  >
                    <GitCommitHorizontal size={14} /> Stage History
                  </button>
                  {app.status !== 'WITHDRAWN' && app.status !== 'HIRED' && (
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => handleWithdraw(app.applicationId)}
                    >
                      <XCircle size={14} /> Withdraw
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Stage History Modal */}
      {selectedApp && (
        <div className="modal-backdrop" onClick={() => setSelectedApp(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <h3 style={{ margin: 0 }}>{selectedApp.jobTitle} — Pipeline History</h3>
                <div className="muted" style={{ fontSize: 12.5 }}>
                  {selectedApp.companyName}
                </div>
              </div>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setSelectedApp(null)}
              >
                <X size={16} />
              </button>
            </div>
            <div className="modal-body">
              {loadingStages ? (
                <div className="empty-state">Loading pipeline timeline...</div>
              ) : stages.length === 0 ? (
                <div className="empty-state">No stage records available.</div>
              ) : (
                <div className="stack-sm">
                  {stages.map((st) => (
                    <div
                      key={st.stageHistoryId}
                      style={{
                        padding: 12,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                        background: 'var(--gray-50)',
                      }}
                    >
                      <div className="row-between">
                        <span className={getApplicationBadgeClass(st.stage)}>{st.stage}</span>
                        <span className="muted" style={{ fontSize: 12 }}>
                          Started {formatDateTime(st.startedAt)}
                        </span>
                      </div>
                      {st.comment && (
                        <p style={{ margin: '8px 0 0', fontSize: 13.5 }}>{st.comment}</p>
                      )}
                      {st.recruiterEmail && (
                        <div className="muted" style={{ fontSize: 12, marginTop: 4 }}>
                          Updated by {st.recruiterEmail}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
