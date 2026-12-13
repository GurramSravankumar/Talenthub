import React, { useEffect, useState } from 'react';
import { CalendarClock, Video, CheckCircle2, XCircle, RefreshCw, X } from 'lucide-react';
import { interviewApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatDateTime, getInterviewBadgeClass } from '../utils/formatters';

export default function InterviewsPage() {
  const { isRecruiterRole } = useAuth();
  const { showToast } = useToast();

  const [viewMode, setViewMode] = useState(isRecruiterRole ? 'recruiter' : 'candidate');
  const [interviews, setInterviews] = useState([]);
  const [loading, setLoading] = useState(true);

  const [rescheduleTarget, setRescheduleTarget] = useState(null);
  const [rescheduleForm, setRescheduleForm] = useState({
    type: 'VIDEO',
    scheduledAt: '',
    meetingLink: '',
    feedback: '',
  });

  const loadInterviews = () => {
    setLoading(true);
    const call =
      viewMode === 'recruiter' && isRecruiterRole
        ? interviewApi.getRecruiterInterviews()
        : interviewApi.getCandidateInterviews();

    call
      .then(setInterviews)
      .catch((err) => {
        setInterviews([]);
        const msg = getApiErrorMessage(err, 'Could not load interviews');
        if (!msg.includes('not found')) {
          showToast(msg, 'error');
        }
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadInterviews();
  }, [viewMode]);

  const handleComplete = async (interviewId) => {
    const feedback = window.prompt('Optional completion feedback:');
    if (feedback === null) return;
    try {
      await interviewApi.complete(interviewId, feedback);
      showToast('Interview marked completed', 'success');
      loadInterviews();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not complete interview'), 'error');
    }
  };

  const handleCancel = async (interviewId) => {
    const reason = window.prompt('Reason for cancelling interview:');
    if (reason === null) return;
    try {
      await interviewApi.cancel(interviewId, reason);
      showToast('Interview cancelled', 'info');
      loadInterviews();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not cancel interview'), 'error');
    }
  };

  const openReschedule = (iv) => {
    setRescheduleTarget(iv);
    setRescheduleForm({
      type: iv.type || 'VIDEO',
      scheduledAt: iv.scheduledAt ? iv.scheduledAt.slice(0, 16) : '',
      meetingLink: iv.meetingLink || '',
      feedback: iv.feedback || '',
    });
  };

  const submitReschedule = async (e) => {
    e.preventDefault();
    if (!rescheduleTarget) return;
    try {
      await interviewApi.reschedule(rescheduleTarget.interviewId, {
        type: rescheduleForm.type,
        scheduledAt: rescheduleForm.scheduledAt,
        meetingLink: rescheduleForm.meetingLink || null,
        feedback: rescheduleForm.feedback || null,
      });
      showToast('Interview rescheduled!', 'success');
      setRescheduleTarget(null);
      loadInterviews();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not reschedule interview'), 'error');
    }
  };

  return (
    <div className="page-container" style={{ maxWidth: 960 }}>
      <div className="card">
        <div className="card-header">
          <h1 className="card-title">
            <CalendarClock size={19} color="var(--violet-600)" />
            <span>Interviews ({interviews.length})</span>
          </h1>
          {isRecruiterRole && (
            <div className="row" style={{ gap: 6 }}>
              <button
                type="button"
                className={`btn btn-sm ${viewMode === 'recruiter' ? 'btn-primary' : 'btn-ghost'}`}
                onClick={() => setViewMode('recruiter')}
              >
                Recruiter Schedule
              </button>
              <button
                type="button"
                className={`btn btn-sm ${viewMode === 'candidate' ? 'btn-primary' : 'btn-ghost'}`}
                onClick={() => setViewMode('candidate')}
              >
                My Candidate Interviews
              </button>
            </div>
          )}
        </div>

        {loading ? (
          <div className="empty-state">Loading interviews...</div>
        ) : interviews.length === 0 ? (
          <div className="empty-state">No interviews scheduled yet.</div>
        ) : (
          <div>
            {interviews.map((iv) => (
              <div
                key={iv.interviewId}
                style={{
                  padding: '18px 20px',
                  borderBottom: '1px solid var(--border-color)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'flex-start',
                  gap: 12,
                  flexWrap: 'wrap',
                }}
              >
                <div>
                  <div className="row" style={{ gap: 8 }}>
                    <strong style={{ fontSize: 15.5, color: 'var(--violet-800)' }}>
                      {iv.jobTitle}
                    </strong>
                    <span className="badge badge-violet">{iv.type}</span>
                    <span className={getInterviewBadgeClass(iv.status)}>{iv.status}</span>
                  </div>
                  <div style={{ fontSize: 13.5, marginTop: 4 }}>
                    Candidate: <strong>{iv.candidateName}</strong> • Recruiter: {iv.recruiterEmail}
                  </div>
                  <div className="muted" style={{ fontSize: 12.5, marginTop: 4 }}>
                    Scheduled for: <strong>{formatDateTime(iv.scheduledAt)}</strong>
                  </div>
                  {iv.meetingLink && (
                    <a
                      href={iv.meetingLink}
                      target="_blank"
                      rel="noreferrer"
                      className="row"
                      style={{ fontSize: 13, marginTop: 6, fontWeight: 600 }}
                    >
                      <Video size={14} /> Join Meeting Link
                    </a>
                  )}
                  {iv.feedback && (
                    <p
                      className="muted"
                      style={{
                        margin: '6px 0 0',
                        padding: '8px 10px',
                        background: 'var(--gray-50)',
                        borderRadius: 8,
                      }}
                    >
                      Notes / Feedback: {iv.feedback}
                    </p>
                  )}
                </div>

                {viewMode === 'recruiter' &&
                  isRecruiterRole &&
                  iv.status !== 'CANCELLED' &&
                  iv.status !== 'COMPLETED' && (
                    <div className="row" style={{ gap: 8 }}>
                      <button
                        type="button"
                        className="btn btn-outline-sky btn-sm"
                        onClick={() => openReschedule(iv)}
                      >
                        <RefreshCw size={13} /> Reschedule
                      </button>
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={() => handleComplete(iv.interviewId)}
                      >
                        <CheckCircle2 size={13} /> Complete
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleCancel(iv.interviewId)}
                      >
                        <XCircle size={13} /> Cancel
                      </button>
                    </div>
                  )}
              </div>
            ))}
          </div>
        )}
      </div>

      {rescheduleTarget && (
        <div className="modal-backdrop" onClick={() => setRescheduleTarget(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 style={{ margin: 0 }}>Reschedule Interview</h3>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setRescheduleTarget(null)}
              >
                <X size={16} />
              </button>
            </div>
            <form className="modal-body stack" onSubmit={submitReschedule}>
              <div className="form-group">
                <label className="form-label">Interview Type</label>
                <select
                  className="form-select"
                  value={rescheduleForm.type}
                  onChange={(e) => setRescheduleForm({ ...rescheduleForm, type: e.target.value })}
                >
                  <option value="PHONE">PHONE</option>
                  <option value="VIDEO">VIDEO</option>
                  <option value="TECHNICAL">TECHNICAL</option>
                  <option value="MANAGERIAL">MANAGERIAL</option>
                  <option value="HR">HR</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">New Date & Time (must be in future) *</label>
                <input
                  type="datetime-local"
                  required
                  className="form-input"
                  value={rescheduleForm.scheduledAt}
                  onChange={(e) =>
                    setRescheduleForm({ ...rescheduleForm, scheduledAt: e.target.value })
                  }
                />
              </div>
              <div className="form-group">
                <label className="form-label">Meeting Link</label>
                <input
                  className="form-input"
                  value={rescheduleForm.meetingLink}
                  onChange={(e) =>
                    setRescheduleForm({ ...rescheduleForm, meetingLink: e.target.value })
                  }
                />
              </div>
              <div className="form-group">
                <label className="form-label">Notes / Feedback</label>
                <textarea
                  className="form-textarea"
                  value={rescheduleForm.feedback}
                  onChange={(e) =>
                    setRescheduleForm({ ...rescheduleForm, feedback: e.target.value })
                  }
                />
              </div>
              <div className="row" style={{ justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setRescheduleTarget(null)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Save Reschedule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
