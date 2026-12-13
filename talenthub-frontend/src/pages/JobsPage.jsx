import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import {
  Search,
  MapPin,
  Briefcase,
  Clock,
  Building2,
  Sparkles,
  Send,
  FileText,
  CheckCircle2,
  AlertCircle,
  X,
  ArrowRight,
} from 'lucide-react';
import {
  applicationApi,
  candidateApi,
  companyApi,
  jobApi,
  resumeApi,
} from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatDate, getInitials } from '../utils/formatters';

export default function JobsPage() {
  const { isAuthenticated, email, role } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const [keyword, setKeyword] = useState(searchParams.get('keyword') || '');
  const [jobs, setJobs] = useState([]);
  const [companies, setCompanies] = useState([]);
  const [selectedJob, setSelectedJob] = useState(null);
  const [loadingJobs, setLoadingJobs] = useState(true);
  const [candidate, setCandidate] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [myApplications, setMyApplications] = useState([]);

  // Apply modal state
  const [applyOpen, setApplyOpen] = useState(false);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [coverLetter, setCoverLetter] = useState('');
  const [applying, setApplying] = useState(false);
  const [applyError, setApplyError] = useState('');

  const loadJobs = async (kw = '') => {
    setLoadingJobs(true);
    try {
      const data = await jobApi.getActive(kw);
      setJobs(data);
      if (data.length > 0) {
        setSelectedJob((prev) =>
          prev && data.some((j) => j.jobId === prev.jobId)
            ? data.find((j) => j.jobId === prev.jobId)
            : data[0]
        );
      } else {
        setSelectedJob(null);
      }
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to load jobs'), 'error');
    } finally {
      setLoadingJobs(false);
    }
  };

  useEffect(() => {
    loadJobs(searchParams.get('keyword') || '');
    companyApi
      .getActive()
      .then(setCompanies)
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!isAuthenticated) {
      setCandidate(null);
      setResumes([]);
      setMyApplications([]);
      return;
    }
    candidateApi
      .getMe()
      .then((c) => {
        setCandidate(c);
        setResumes(c.resumes || []);
        const primary = (c.resumes || []).find((r) => r.primaryResume);
        if (primary) setSelectedResumeId(String(primary.resumeId));
      })
      .catch(() => {
        resumeApi
          .getMine()
          .then((list) => {
            setResumes(list);
            const primary = list.find((r) => r.primaryResume);
            if (primary) setSelectedResumeId(String(primary.resumeId));
          })
          .catch(() => {});
      });

    applicationApi
      .getMine()
      .then(setMyApplications)
      .catch(() => {});
  }, [isAuthenticated]);

  const handleSearch = (e) => {
    e.preventDefault();
    if (keyword.trim()) {
      setSearchParams({ keyword: keyword.trim() });
    } else {
      setSearchParams({});
    }
    loadJobs(keyword);
  };

  const handleClearSearch = () => {
    setKeyword('');
    setSearchParams({});
    loadJobs('');
  };

  const alreadyApplied =
    selectedJob &&
    myApplications.some(
      (a) => a.jobId === selectedJob.jobId && a.status !== 'WITHDRAWN'
    );

  const openApplyModal = (jobOverride = null) => {
    const target = jobOverride || selectedJob;
    if (jobOverride) setSelectedJob(jobOverride);
    if (!isAuthenticated) {
      navigate('/login', { state: { from: '/' } });
      return;
    }
    setApplyError('');
    setCoverLetter('');
    if (!selectedResumeId && resumes.length > 0) {
      const primary = resumes.find((r) => r.primaryResume) || resumes[0];
      setSelectedResumeId(String(primary.resumeId));
    }
    if (target) setApplyOpen(true);
  };

  const handleApplySubmit = async (e) => {
    e.preventDefault();
    if (!selectedJob) return;
    setApplyError('');
    setApplying(true);
    try {
      const payload = {
        jobId: selectedJob.jobId,
        resumeId: selectedResumeId ? Number(selectedResumeId) : null,
        coverLetter: coverLetter.trim() || null,
      };
      const created = await applicationApi.apply(payload);
      setMyApplications((prev) => [created, ...prev]);
      setApplyOpen(false);
      showToast(`Applied to ${selectedJob.title} at ${selectedJob.companyName}!`, 'success');
      window.dispatchEvent(new Event('talenthub:notifications-refresh'));
    } catch (err) {
      setApplyError(getApiErrorMessage(err, 'Could not submit application'));
    } finally {
      setApplying(false);
    }
  };

  return (
    <div className="page-container">
      {/* Search Banner */}
      <div
        className="card"
        style={{
          marginBottom: 20,
          background: 'linear-gradient(135deg, #6d28d9 0%, #7c3aed 45%, #0ea5e9 100%)',
          color: '#fff',
          border: 'none',
        }}
      >
        <div className="card-body" style={{ padding: '24px 24px' }}>
          <div className="row-between" style={{ marginBottom: 14 }}>
            <div>
              <h1 style={{ margin: 0, fontSize: 24, fontWeight: 800 }}>
                Discover Your Next Opportunity
              </h1>
              <p style={{ margin: '4px 0 0', fontSize: 14, opacity: 0.92 }}>
                Browse verified roles, track stages in real time, and match your PDF resume with AI.
              </p>
            </div>
            <Link
              to="/ai-analyzer"
              className="btn"
              style={{
                background: 'rgba(255,255,255,0.18)',
                color: '#fff',
                borderColor: 'rgba(255,255,255,0.35)',
              }}
            >
              <Sparkles size={16} />
              <span>AI Resume Match</span>
            </Link>
          </div>

          <form onSubmit={handleSearch} className="row" style={{ gap: 10 }}>
            <div style={{ position: 'relative', flex: '1 1 320px' }}>
              <Search
                size={18}
                style={{
                  position: 'absolute',
                  left: 14,
                  top: '50%',
                  transform: 'translateY(-50%)',
                  color: 'var(--gray-400)',
                }}
              />
              <input
                type="text"
                className="form-input"
                style={{ paddingLeft: 42, border: 'none', height: 44 }}
                placeholder="Search by job title, skill, location, or company..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
            </div>
            <button
              type="submit"
              className="btn"
              style={{
                background: '#fff',
                color: 'var(--violet-700)',
                height: 44,
                padding: '0 22px',
              }}
            >
              Search Jobs
            </button>
            {keyword && (
              <button
                type="button"
                className="btn"
                onClick={handleClearSearch}
                style={{
                  background: 'rgba(255,255,255,0.16)',
                  color: '#fff',
                  borderColor: 'rgba(255,255,255,0.3)',
                  height: 44,
                }}
              >
                Reset
              </button>
            )}
          </form>
        </div>
      </div>

      {/* LinkedIn 3-column layout */}
      <div className="linkedin-grid">
        {/* Left Identity Rail */}
        <aside className="stack">
          <div className="card">
            <div className="profile-cover" />
            <div className="card-body" style={{ paddingTop: 0, textAlign: 'center' }}>
              <div
                className="avatar"
                style={{ margin: '-28px auto 10px', width: 60, height: 60, fontSize: 20 }}
              >
                {isAuthenticated
                  ? getInitials(
                      candidate?.profile
                        ? `${candidate.profile.firstName} ${candidate.profile.lastName}`
                        : email
                    )
                  : 'TH'}
              </div>

              {isAuthenticated ? (
                <>
                  <div style={{ fontWeight: 700, fontSize: 16 }}>
                    {candidate?.profile
                      ? `${candidate.profile.firstName} ${candidate.profile.lastName}`
                      : email}
                  </div>
                  <div className="muted" style={{ fontSize: 12.5, marginTop: 3 }}>
                    {candidate?.profile?.headline || `Signed in as ${role}`}
                  </div>
                  <div className="divider" />
                  {role === 'ADMIN' ? (
                    <div className="stack-sm">
                      <Link to="/admin" className="btn btn-primary btn-sm">
                        Admin Governance Console
                      </Link>
                      <Link to="/companies" className="btn btn-outline-sky btn-sm">
                        Browse Companies
                      </Link>
                      <Link to="/recruiter" className="btn btn-ghost btn-sm">
                        Company Hub
                      </Link>
                    </div>
                  ) : ['HR', 'MANAGER', 'CEO'].includes(role) ? (
                    <div className="stack-sm">
                      <Link to="/recruiter" className="btn btn-primary btn-sm">
                        Open Recruiter Hub
                      </Link>
                      <Link to="/interviews" className="btn btn-outline-sky btn-sm">
                        Interview Schedule
                      </Link>
                      <Link to="/companies" className="btn btn-ghost btn-sm">
                        Companies Directory
                      </Link>
                    </div>
                  ) : (
                    <>
                      <div className="stack-sm" style={{ textAlign: 'left', fontSize: 13 }}>
                        <div className="row-between">
                          <span className="muted">Uploaded Resumes</span>
                          <span className="badge badge-violet">{resumes.length}</span>
                        </div>
                        <div className="row-between">
                          <span className="muted">My Applications</span>
                          <span className="badge badge-sky">{myApplications.length}</span>
                        </div>
                        <div className="row-between">
                          <span className="muted">Profile Skills</span>
                          <span className="badge badge-gray">{candidate?.skills?.length || 0}</span>
                        </div>
                      </div>
                      <div className="divider" />
                      <div className="stack-sm">
                        <Link to="/candidate" className="btn btn-outline btn-sm">
                          <FileText size={14} />
                          <span>Manage Profile & PDF Resumes</span>
                        </Link>
                        <Link to="/applications" className="btn btn-ghost btn-sm">
                          <span>Track Applications</span>
                        </Link>
                      </div>
                    </>
                  )}
                </>
              ) : (
                <>
                  <div style={{ fontWeight: 700, fontSize: 16 }}>Welcome to TalentHub</div>
                  <p className="muted" style={{ fontSize: 13, margin: '6px 0 14px' }}>
                    Sign in to upload your PDF resume, apply in one click, and track interviews.
                  </p>
                  <div className="stack-sm">
                    <Link to="/login" className="btn btn-primary btn-sm">
                      Sign in
                    </Link>
                    <Link to="/register" className="btn btn-outline-sky btn-sm">
                      Create account
                    </Link>
                  </div>
                </>
              )}
            </div>
          </div>
        </aside>

        {/* Center Job Feed + Detail */}
        <section className="stack">
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">
                <Briefcase size={18} color="var(--violet-600)" />
                <span>Active Openings ({jobs.length})</span>
              </h2>
              <span className="badge badge-sky">Live from TalentHub API</span>
            </div>

            {loadingJobs ? (
              <div className="empty-state">Loading active job openings...</div>
            ) : jobs.length === 0 ? (
              <div className="empty-state">
                <p style={{ margin: '0 0 8px', fontWeight: 600, color: 'var(--gray-700)' }}>
                  No active jobs found
                </p>
                <p className="muted" style={{ margin: 0 }}>
                  Try a different keyword or check back soon.
                </p>
              </div>
            ) : (
              <div>
                {jobs.map((job) => {
                  const isSelected = selectedJob?.jobId === job.jobId;
                  const applied = myApplications.some(
                    (a) => a.jobId === job.jobId && a.status !== 'WITHDRAWN'
                  );
                  return (
                    <div
                      key={job.jobId}
                      className={`job-card ${isSelected ? 'selected' : ''}`}
                      onClick={() => setSelectedJob(job)}
                    >
                      <div className="row-between" style={{ alignItems: 'flex-start' }}>
                        <div className="row" style={{ alignItems: 'flex-start', gap: 12 }}>
                          <div
                            style={{
                              width: 44,
                              height: 44,
                              borderRadius: 10,
                              background:
                                'linear-gradient(135deg, var(--violet-100), var(--sky-100))',
                              color: 'var(--violet-700)',
                              display: 'flex',
                              alignItems: 'center',
                              justifyContent: 'center',
                              fontWeight: 800,
                              flexShrink: 0,
                            }}
                          >
                            {getInitials(job.companyName)}
                          </div>
                          <div>
                            <div
                              style={{
                                fontWeight: 700,
                                fontSize: 15.5,
                                color: 'var(--violet-800)',
                              }}
                            >
                              {job.title}
                            </div>
                            <div style={{ fontSize: 13.5, fontWeight: 500, marginTop: 2 }}>
                              {job.companyName}
                            </div>
                            <div className="row" style={{ marginTop: 8, gap: 8 }}>
                              <span className="badge badge-gray">
                                <MapPin size={12} /> {job.location}
                              </span>
                              <span className="badge badge-sky">{job.employmentType}</span>
                              <span className="badge badge-violet">{job.experienceRequired}</span>
                              {applied && (
                                <span className="badge badge-green">
                                  <CheckCircle2 size={12} /> Applied
                                </span>
                              )}
                            </div>
                          </div>
                        </div>
                        <div className="stack-sm" style={{ alignItems: 'flex-end', flexShrink: 0 }}>
                          <span className="muted" style={{ fontSize: 12 }}>
                            Due {formatDate(job.applicationDeadline)}
                          </span>
                          {applied ? (
                            <span className="badge badge-green">
                              <CheckCircle2 size={12} /> Applied
                            </span>
                          ) : (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={(e) => {
                                e.stopPropagation();
                                openApplyModal(job);
                              }}
                            >
                              <Send size={13} />
                              <span>Apply</span>
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>

          {/* Selected Job Detail Panel */}
          {selectedJob && (
            <div className="card">
              <div className="card-header">
                <div>
                  <h2 className="card-title" style={{ fontSize: 18 }}>
                    {selectedJob.title}
                  </h2>
                  <div className="muted" style={{ marginTop: 3 }}>
                    {selectedJob.companyName} • {selectedJob.location}
                  </div>
                </div>
                <div className="row">
                  <Link
                    to={`/ai-analyzer?jobId=${selectedJob.jobId}`}
                    className="btn btn-outline-sky btn-sm"
                  >
                    <Sparkles size={14} />
                    <span>AI Match</span>
                  </Link>
                  {['HR', 'MANAGER', 'CEO', 'ADMIN'].includes(role) && (
                    <Link to="/recruiter" className="btn btn-ghost btn-sm">
                      Recruiter Hub
                    </Link>
                  )}
                  {alreadyApplied ? (
                    <span className="badge badge-green" style={{ padding: '8px 14px' }}>
                      <CheckCircle2 size={15} /> Already Applied
                    </span>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      onClick={() => openApplyModal(selectedJob)}
                    >
                      <Send size={14} />
                      <span>Apply Now</span>
                    </button>
                  )}
                </div>
              </div>

              <div className="card-body stack">
                <div className="row" style={{ gap: 10 }}>
                  <span className="badge badge-sky">
                    <Briefcase size={12} /> {selectedJob.employmentType}
                  </span>
                  <span className="badge badge-violet">
                    Experience: {selectedJob.experienceRequired}
                  </span>
                  <span className="badge badge-gray">
                    <Clock size={12} /> Deadline: {formatDate(selectedJob.applicationDeadline)}
                  </span>
                </div>

                <div>
                  <h3 style={{ margin: '0 0 8px', fontSize: 14.5, fontWeight: 700 }}>
                    Role Description
                  </h3>
                  <p
                    style={{
                      margin: 0,
                      whiteSpace: 'pre-wrap',
                      lineHeight: 1.65,
                      color: 'var(--gray-700)',
                      fontSize: 14,
                    }}
                  >
                    {selectedJob.description}
                  </p>
                </div>
              </div>
            </div>
          )}
        </section>

        {/* Right Spotlight Rail */}
        <aside className="stack right-rail">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title" style={{ fontSize: 14.5 }}>
                <Building2 size={16} color="var(--sky-600)" />
                <span>Hiring Companies</span>
              </h3>
              <Link to="/companies" style={{ fontSize: 12.5, fontWeight: 600 }}>
                View all
              </Link>
            </div>
            <div className="card-body stack-sm">
              {companies.length === 0 ? (
                <div className="muted">No active companies yet.</div>
              ) : (
                companies.slice(0, 5).map((comp) => (
                  <Link
                    key={comp.companyId}
                    to={`/companies?companyId=${comp.companyId}`}
                    className="row-between"
                    style={{
                      padding: '8px 10px',
                      borderRadius: 10,
                      background: 'var(--gray-50)',
                      textDecoration: 'none',
                      color: 'inherit',
                    }}
                  >
                    <div className="row" style={{ gap: 10 }}>
                      <div
                        style={{
                          width: 34,
                          height: 34,
                          borderRadius: 8,
                          background: 'var(--violet-100)',
                          color: 'var(--violet-700)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          fontWeight: 700,
                          fontSize: 12,
                        }}
                      >
                        {getInitials(comp.name)}
                      </div>
                      <div>
                        <div style={{ fontWeight: 600, fontSize: 13.5 }}>{comp.name}</div>
                        <div className="muted" style={{ fontSize: 11.5 }}>
                          {comp.industry || 'Technology'}
                        </div>
                      </div>
                    </div>
                    <ArrowRight size={14} color="var(--gray-400)" />
                  </Link>
                ))
              )}
            </div>
          </div>

          <div
            className="card"
            style={{
              background: 'linear-gradient(180deg, var(--violet-50) 0%, var(--sky-50) 100%)',
              borderColor: 'var(--violet-200)',
            }}
          >
            <div className="card-body stack-sm">
              <div className="row" style={{ gap: 8 }}>
                <Sparkles size={18} color="var(--violet-600)" />
                <span style={{ fontWeight: 700, color: 'var(--violet-800)' }}>
                  AI ATS Resume Check
                </span>
              </div>
              <p className="muted" style={{ margin: 0, fontSize: 13 }}>
                Upload your PDF resume or test an existing resume against any job description to get
                an instant match score & skill gap report.
              </p>
              <Link to="/ai-analyzer" className="btn btn-sky btn-sm">
                Launch Resume Analyzer
              </Link>
            </div>
          </div>
        </aside>
      </div>

      {/* Apply Modal */}
      {applyOpen && selectedJob && (
        <div className="modal-backdrop" onClick={() => setApplyOpen(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <h3 style={{ margin: 0, fontSize: 17 }}>Apply to {selectedJob.title}</h3>
                <div className="muted" style={{ fontSize: 12.5 }}>
                  {selectedJob.companyName} • {selectedJob.location}
                </div>
              </div>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setApplyOpen(false)}
              >
                <X size={16} />
              </button>
            </div>

            <form className="modal-body stack" onSubmit={handleApplySubmit}>
              {applyError && <div className="alert alert-error">{applyError}</div>}

              {!candidate && (
                <div className="alert alert-warning">
                  <AlertCircle size={18} style={{ flexShrink: 0 }} />
                  <div>
                    Make sure you have completed your{' '}
                    <Link to="/candidate" style={{ fontWeight: 700 }}>
                      Candidate Profile & PDF Resume
                    </Link>{' '}
                    before applying.
                  </div>
                </div>
              )}

              <div className="form-group">
                <label className="form-label" htmlFor="apply-resume">
                  Select Resume (PDF)
                </label>
                {resumes.length === 0 ? (
                  <div className="alert alert-info">
                    <FileText size={18} style={{ flexShrink: 0 }} />
                    <div>
                      No PDF resumes uploaded yet.{' '}
                      <Link to="/candidate" style={{ fontWeight: 700 }}>
                        Upload your PDF resume here
                      </Link>
                      .
                    </div>
                  </div>
                ) : (
                  <select
                    id="apply-resume"
                    className="form-select"
                    value={selectedResumeId}
                    onChange={(e) => setSelectedResumeId(e.target.value)}
                  >
                    {resumes.map((r) => (
                      <option key={r.resumeId} value={r.resumeId}>
                        {r.title} ({r.originalFileName}) {r.primaryResume ? '— Primary' : ''}
                      </option>
                    ))}
                  </select>
                )}
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="apply-cover">
                  Cover Letter (optional, max 2000 chars)
                </label>
                <textarea
                  id="apply-cover"
                  className="form-textarea"
                  maxLength={2000}
                  placeholder="Share why you're a strong fit for this role..."
                  value={coverLetter}
                  onChange={(e) => setCoverLetter(e.target.value)}
                />
              </div>

              <div className="row" style={{ justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setApplyOpen(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={applying || resumes.length === 0}
                >
                  <Send size={15} />
                  <span>{applying ? 'Submitting...' : 'Submit Application'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
