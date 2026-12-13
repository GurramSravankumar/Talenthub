import React, { useEffect, useState } from 'react';
import {
  Briefcase,
  Building2,
  Users,
  Plus,
  Edit3,
  Trash2,
  Power,
  Eye,
  CalendarPlus,
  UserCheck,
  X,
} from 'lucide-react';
import {
  applicationApi,
  candidateApi,
  companyApi,
  companyRequestApi,
  interviewApi,
  jobApi,
  recruiterApi,
  resumeApi,
} from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import {
  formatDate,
  formatDateTime,
  getApplicationBadgeClass,
} from '../utils/formatters';

const APP_STAGES = [
  'APPLIED',
  'SCREENING',
  'RECRUITER_REVIEW',
  'INTERVIEW',
  'OFFER',
  'HIRED',
  'REJECTED',
];

export default function RecruiterHubPage() {
  const { isRecruiterRole, role } = useAuth();
  const { showToast } = useToast();
  const canApproveRecruiters = ['MANAGER', 'CEO', 'ADMIN'].includes(role);

  const [tab, setTab] = useState('jobs');
  const [recruiter, setRecruiter] = useState(null);
  const [loadingRecruiter, setLoadingRecruiter] = useState(true);
  const [myRequests, setMyRequests] = useState([]);
  const [activeCompanies, setActiveCompanies] = useState([]);
  const [joinCompanyId, setJoinCompanyId] = useState('');

  // Company request form
  const [compReqForm, setCompReqForm] = useState({
    companyName: '',
    industry: '',
    companySize: '',
    websiteUrl: '',
    logoUrl: '',
    description: '',
  });

  // Jobs state
  const [myJobs, setMyJobs] = useState([]);
  const [jobForm, setJobForm] = useState({
    jobId: null,
    title: '',
    location: '',
    employmentType: 'Full-time',
    experienceRequired: '',
    applicationDeadline: '',
    description: '',
    active: true,
  });
  const [savingJob, setSavingJob] = useState(false);

  // Applicants state
  const [selectedJob, setSelectedJob] = useState(null);
  const [applicants, setApplicants] = useState([]);
  const [loadingApplicants, setLoadingApplicants] = useState(false);

  // Stage update modal
  const [stageTarget, setStageTarget] = useState(null);
  const [stageStatus, setStageStatus] = useState('SCREENING');
  const [stageComment, setStageComment] = useState('');

  // Schedule interview modal
  const [interviewTarget, setInterviewTarget] = useState(null);
  const [ivForm, setIvForm] = useState({
    type: 'TECHNICAL',
    scheduledAt: '',
    meetingLink: '',
    feedback: '',
  });

  // Candidate preview modal
  const [candidateModal, setCandidateModal] = useState(null);

  // Team & Company edit
  const [companyRecruiters, setCompanyRecruiters] = useState([]);
  const [companyForm, setCompanyForm] = useState({
    name: '',
    industry: '',
    companySize: '',
    websiteUrl: '',
    logoUrl: '',
    description: '',
  });

  const loadWorkspace = async () => {
    setLoadingRecruiter(true);
    try {
      const [reqs, companies] = await Promise.all([
        companyRequestApi.getMine().catch(() => []),
        companyApi.getActive().catch(() => []),
      ]);
      setMyRequests(reqs);
      setActiveCompanies(companies);

      try {
        const rec = await recruiterApi.getMe();
        setRecruiter(rec);

        if (rec?.companyId) {
          const [team, comp] = await Promise.all([
            recruiterApi.getByCompany(rec.companyId).catch(() => []),
            companyApi.getById(rec.companyId).catch(() => null),
          ]);
          setCompanyRecruiters(team);
          if (comp) {
            setCompanyForm({
              name: comp.name || '',
              industry: comp.industry || '',
              companySize: comp.companySize || '',
              websiteUrl: comp.websiteUrl || '',
              logoUrl: comp.logoUrl || '',
              description: comp.description || '',
            });
          }
        }

        if (rec?.approved && isRecruiterRole) {
          const posts = await jobApi.getMyPosts().catch(() => []);
          setMyJobs(posts);
        }
      } catch {
        setRecruiter(null);
      }
    } finally {
      setLoadingRecruiter(false);
    }
  };

  useEffect(() => {
    loadWorkspace();
  }, []);

  const handleJoinCompany = async (e) => {
    e.preventDefault();
    if (!joinCompanyId) return;
    try {
      await recruiterApi.joinCompany(Number(joinCompanyId));
      showToast('Join request sent! Awaiting company/admin approval.', 'success');
      await loadWorkspace();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to request company join'), 'error');
    }
  };

  const handleCreateCompanyRequest = async (e) => {
    e.preventDefault();
    try {
      await companyRequestApi.create(compReqForm);
      showToast('Company registration request submitted!', 'success');
      setCompReqForm({
        companyName: '',
        industry: '',
        companySize: '',
        websiteUrl: '',
        logoUrl: '',
        description: '',
      });
      await loadWorkspace();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not submit company request'), 'error');
    }
  };

  const handleSaveJob = async (e) => {
    e.preventDefault();
    setSavingJob(true);
    try {
      const payload = {
        title: jobForm.title,
        location: jobForm.location,
        employmentType: jobForm.employmentType,
        experienceRequired: jobForm.experienceRequired,
        applicationDeadline: jobForm.applicationDeadline,
        description: jobForm.description,
        active: jobForm.active,
      };
      if (jobForm.jobId) {
        await jobApi.update(jobForm.jobId, payload);
        showToast('Job updated!', 'success');
      } else {
        await jobApi.create(payload);
        showToast('Job posted!', 'success');
      }
      setJobForm({
        jobId: null,
        title: '',
        location: '',
        employmentType: 'Full-time',
        experienceRequired: '',
        applicationDeadline: '',
        description: '',
        active: true,
      });
      const posts = await jobApi.getMyPosts();
      setMyJobs(posts);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to save job'), 'error');
    } finally {
      setSavingJob(false);
    }
  };

  const handleToggleJobStatus = async (job) => {
    try {
      await jobApi.toggleStatus(job.jobId, !job.active);
      showToast(`Job ${!job.active ? 'activated' : 'paused'}`, 'info');
      const posts = await jobApi.getMyPosts();
      setMyJobs(posts);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not change job status'), 'error');
    }
  };

  const handleDeleteJob = async (jobId) => {
    try {
      await jobApi.remove(jobId);
      showToast('Job deleted', 'info');
      setMyJobs((prev) => prev.filter((j) => j.jobId !== jobId));
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not delete job'), 'error');
    }
  };

  const openApplicantsForJob = async (job) => {
    setSelectedJob(job);
    setTab('applicants');
    setLoadingApplicants(true);
    try {
      const list = await applicationApi.getForJob(job.jobId);
      setApplicants(list);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not load applicants'), 'error');
      setApplicants([]);
    } finally {
      setLoadingApplicants(false);
    }
  };

  const handleViewResumePdf = async (resumeId) => {
    try {
      const blob = await resumeApi.downloadFileBlob(resumeId);
      const url = URL.createObjectURL(new Blob([blob], { type: 'application/pdf' }));
      window.open(url, '_blank', 'noopener,noreferrer');
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not open resume PDF'), 'error');
    }
  };

  const handleViewCandidateProfile = async (candidateId) => {
    try {
      const data = await candidateApi.getById(candidateId);
      setCandidateModal(data);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not load candidate profile'), 'error');
    }
  };

  const handleStageUpdate = async (e) => {
    e.preventDefault();
    if (!stageTarget) return;
    try {
      const updated = await applicationApi.updateStage(stageTarget.applicationId, {
        status: stageStatus,
        comment: stageComment.trim() || null,
      });
      setApplicants((prev) =>
        prev.map((a) => (a.applicationId === stageTarget.applicationId ? updated : a))
      );
      setStageTarget(null);
      setStageComment('');
      showToast(`Moved application to ${stageStatus}`, 'success');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not update application stage'), 'error');
    }
  };

  const handleScheduleInterview = async (e) => {
    e.preventDefault();
    if (!interviewTarget) return;
    try {
      await interviewApi.schedule({
        applicationId: interviewTarget.applicationId,
        type: ivForm.type,
        scheduledAt: ivForm.scheduledAt,
        meetingLink: ivForm.meetingLink || null,
        feedback: ivForm.feedback || null,
      });
      showToast('Interview scheduled & candidate notified!', 'success');
      setInterviewTarget(null);
      setIvForm({ type: 'TECHNICAL', scheduledAt: '', meetingLink: '', feedback: '' });
      if (selectedJob) openApplicantsForJob(selectedJob);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not schedule interview'), 'error');
    }
  };

  const handleUpdateCompany = async (e) => {
    e.preventDefault();
    if (!recruiter?.companyId) return;
    try {
      await companyApi.update(recruiter.companyId, companyForm);
      showToast('Company details updated!', 'success');
      await loadWorkspace();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not update company'), 'error');
    }
  };

  const handleApproveTeammate = async (recruiterId) => {
    try {
      await recruiterApi.approve(recruiterId);
      showToast('Recruiter approved!', 'success');
      await loadWorkspace();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not approve recruiter'), 'error');
    }
  };

  if (loadingRecruiter) {
    return (
      <div className="page-container">
        <div className="card card-body empty-state">Loading Recruiter & Company Hub...</div>
      </div>
    );
  }

  return (
    <div className="page-container" style={{ maxWidth: 1080 }}>
      <div className="stack">
        {/* Status Banner */}
        <div className="card">
          <div className="card-header">
            <div>
              <h1 className="card-title">
                <UserCheck size={19} color="var(--violet-600)" />
                <span>Recruiter & Company Hub</span>
              </h1>
              <div className="muted" style={{ fontSize: 13, marginTop: 2 }}>
                {recruiter
                  ? `${recruiter.companyName} • ${
                      recruiter.approved ? 'Approved Recruiter' : 'Pending Approval'
                    }`
                  : 'Register a new company or join an existing employer team to post jobs.'}
              </div>
            </div>
            {recruiter && (
              <span className={`badge ${recruiter.approved ? 'badge-green' : 'badge-amber'}`}>
                {recruiter.approved ? 'Approved' : 'Pending Approval'}
              </span>
            )}
          </div>

          {recruiter?.approved && (
            <div className="tabs">
              <button
                type="button"
                className={`tab-btn ${tab === 'jobs' ? 'active' : ''}`}
                onClick={() => setTab('jobs')}
              >
                <Briefcase size={15} /> Job Posts ({myJobs.length})
              </button>
              <button
                type="button"
                className={`tab-btn ${tab === 'applicants' ? 'active' : ''}`}
                onClick={() => setTab('applicants')}
              >
                <Users size={15} /> Applicants {selectedJob ? `(${selectedJob.title})` : ''}
              </button>
              <button
                type="button"
                className={`tab-btn ${tab === 'company' ? 'active' : ''}`}
                onClick={() => setTab('company')}
              >
                <Building2 size={15} /> Company & Team
              </button>
            </div>
          )}
        </div>

        {/* Onboarding if no approved recruiter yet */}
        {(!recruiter || !recruiter.approved) && (
          <div className="linkedin-two-col">
            <div className="stack">
              {!recruiter && (
                <div className="card">
                  <div className="card-header">
                    <h2 className="card-title">Join an Existing Company</h2>
                  </div>
                  <form className="card-body stack" onSubmit={handleJoinCompany}>
                    <div className="form-group">
                      <label className="form-label">Select Active Company</label>
                      <select
                        className="form-select"
                        required
                        value={joinCompanyId}
                        onChange={(e) => setJoinCompanyId(e.target.value)}
                      >
                        <option value="">-- Choose company --</option>
                        {activeCompanies.map((c) => (
                          <option key={c.companyId} value={c.companyId}>
                            {c.name} ({c.industry || 'General'})
                          </option>
                        ))}
                      </select>
                    </div>
                    <button type="submit" className="btn btn-sky">
                      Request to Join Company
                    </button>
                  </form>
                </div>
              )}

              <div className="card">
                <div className="card-header">
                  <h2 className="card-title">Request New Company Creation</h2>
                </div>
                <form className="card-body form-grid" onSubmit={handleCreateCompanyRequest}>
                  <div className="form-group full">
                    <label className="form-label">Company Name *</label>
                    <input
                      className="form-input"
                      required
                      value={compReqForm.companyName}
                      onChange={(e) =>
                        setCompReqForm({ ...compReqForm, companyName: e.target.value })
                      }
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Industry</label>
                    <input
                      className="form-input"
                      value={compReqForm.industry}
                      onChange={(e) =>
                        setCompReqForm({ ...compReqForm, industry: e.target.value })
                      }
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Company Size</label>
                    <input
                      className="form-input"
                      value={compReqForm.companySize}
                      onChange={(e) =>
                        setCompReqForm({ ...compReqForm, companySize: e.target.value })
                      }
                    />
                  </div>
                  <div className="form-group full">
                    <label className="form-label">Website URL</label>
                    <input
                      className="form-input"
                      value={compReqForm.websiteUrl}
                      onChange={(e) =>
                        setCompReqForm({ ...compReqForm, websiteUrl: e.target.value })
                      }
                    />
                  </div>
                  <div className="form-group full">
                    <label className="form-label">Description</label>
                    <textarea
                      className="form-textarea"
                      value={compReqForm.description}
                      onChange={(e) =>
                        setCompReqForm({ ...compReqForm, description: e.target.value })
                      }
                    />
                  </div>
                  <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                    <button type="submit" className="btn btn-primary">
                      Submit Company Request
                    </button>
                  </div>
                </form>
              </div>
            </div>

            <div className="card">
              <div className="card-header">
                <h3 className="card-title">My Company Requests ({myRequests.length})</h3>
              </div>
              <div className="card-body stack-sm">
                {myRequests.length === 0 ? (
                  <div className="muted">No company requests submitted yet.</div>
                ) : (
                  myRequests.map((req) => (
                    <div
                      key={req.id}
                      style={{
                        padding: 12,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                      }}
                    >
                      <div className="row-between">
                        <strong>{req.companyName}</strong>
                        <span
                          className={`badge ${
                            req.status === 'APPROVED'
                              ? 'badge-green'
                              : req.status === 'REJECTED'
                              ? 'badge-red'
                              : 'badge-amber'
                          }`}
                        >
                          {req.status}
                        </span>
                      </div>
                      <div className="muted" style={{ fontSize: 12, marginTop: 4 }}>
                        Submitted {formatDateTime(req.createdAt)}
                      </div>
                      {req.rejectionReason && (
                        <div style={{ color: '#991b1b', fontSize: 12.5, marginTop: 4 }}>
                          Reason: {req.rejectionReason}
                        </div>
                      )}
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}

        {/* Tab: Job Posts */}
        {recruiter?.approved && tab === 'jobs' && (
          <div className="stack">
            {!isRecruiterRole && (
              <div className="alert alert-info">
                If your account was just approved from CANDIDATE to HR, sign out and sign back in to
                refresh your JWT role claims for posting jobs.
              </div>
            )}

            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <Plus size={18} color="var(--violet-600)" />
                  <span>{jobForm.jobId ? 'Edit Job Posting' : 'Post a New Job'}</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveJob}>
                <div className="form-group">
                  <label className="form-label">Job Title *</label>
                  <input
                    className="form-input"
                    required
                    maxLength={200}
                    placeholder="Senior Spring Boot Engineer"
                    value={jobForm.title}
                    onChange={(e) => setJobForm({ ...jobForm, title: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Location *</label>
                  <input
                    className="form-input"
                    required
                    maxLength={200}
                    placeholder="Remote / Bengaluru / New York"
                    value={jobForm.location}
                    onChange={(e) => setJobForm({ ...jobForm, location: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Employment Type *</label>
                  <select
                    className="form-select"
                    value={jobForm.employmentType}
                    onChange={(e) => setJobForm({ ...jobForm, employmentType: e.target.value })}
                  >
                    <option value="Full-time">Full-time</option>
                    <option value="Part-time">Part-time</option>
                    <option value="Contract">Contract</option>
                    <option value="Internship">Internship</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Experience Required *</label>
                  <input
                    className="form-input"
                    required
                    maxLength={100}
                    placeholder="2-5 years"
                    value={jobForm.experienceRequired}
                    onChange={(e) =>
                      setJobForm({ ...jobForm, experienceRequired: e.target.value })
                    }
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Application Deadline *</label>
                  <input
                    type="date"
                    className="form-input"
                    required
                    value={jobForm.applicationDeadline}
                    onChange={(e) =>
                      setJobForm({ ...jobForm, applicationDeadline: e.target.value })
                    }
                  />
                </div>
                <div className="form-group" style={{ justifyContent: 'flex-end' }}>
                  <label className="row" style={{ cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={jobForm.active}
                      onChange={(e) => setJobForm({ ...jobForm, active: e.target.checked })}
                    />
                    <span className="form-label">Job is active and accepting applications</span>
                  </label>
                </div>
                <div className="form-group full">
                  <label className="form-label">Job Description *</label>
                  <textarea
                    className="form-textarea"
                    required
                    maxLength={3000}
                    value={jobForm.description}
                    onChange={(e) => setJobForm({ ...jobForm, description: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  {jobForm.jobId && (
                    <button
                      type="button"
                      className="btn btn-ghost"
                      onClick={() =>
                        setJobForm({
                          jobId: null,
                          title: '',
                          location: '',
                          employmentType: 'Full-time',
                          experienceRequired: '',
                          applicationDeadline: '',
                          description: '',
                          active: true,
                        })
                      }
                    >
                      Cancel Edit
                    </button>
                  )}
                  <button type="submit" className="btn btn-primary" disabled={savingJob}>
                    {savingJob ? 'Saving...' : jobForm.jobId ? 'Update Job' : 'Publish Job'}
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-header">
                <h3 className="card-title">My Posted Jobs ({myJobs.length})</h3>
              </div>
              {myJobs.length === 0 ? (
                <div className="empty-state">You haven't posted any jobs yet.</div>
              ) : (
                <div>
                  {myJobs.map((job) => (
                    <div
                      key={job.jobId}
                      style={{
                        padding: '16px 20px',
                        borderBottom: '1px solid var(--border-color)',
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        gap: 12,
                        flexWrap: 'wrap',
                      }}
                    >
                      <div>
                        <div className="row" style={{ gap: 8 }}>
                          <strong style={{ fontSize: 15.5 }}>{job.title}</strong>
                          <span className={`badge ${job.active ? 'badge-green' : 'badge-gray'}`}>
                            {job.active ? 'ACTIVE' : 'PAUSED'}
                          </span>
                        </div>
                        <div className="muted" style={{ fontSize: 12.5, marginTop: 3 }}>
                          {job.location} • {job.employmentType} • Due{' '}
                          {formatDate(job.applicationDeadline)}
                        </div>
                      </div>

                      <div className="row" style={{ gap: 8 }}>
                        <button
                          type="button"
                          className="btn btn-sky btn-sm"
                          onClick={() => openApplicantsForJob(job)}
                        >
                          <Users size={14} /> Applicants
                        </button>
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm"
                          onClick={() =>
                            setJobForm({
                              jobId: job.jobId,
                              title: job.title,
                              location: job.location,
                              employmentType: job.employmentType,
                              experienceRequired: job.experienceRequired,
                              applicationDeadline: job.applicationDeadline || '',
                              description: job.description,
                              active: job.active,
                            })
                          }
                        >
                          <Edit3 size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline-sky btn-sm"
                          onClick={() => handleToggleJobStatus(job)}
                        >
                          <Power size={14} /> {job.active ? 'Pause' : 'Activate'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDeleteJob(job.jobId)}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {/* Tab: Applicants */}
        {recruiter?.approved && tab === 'applicants' && (
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">
                <Users size={18} color="var(--sky-600)" />
                <span>
                  {selectedJob
                    ? `Applicants for ${selectedJob.title} (${applicants.length})`
                    : 'Select a job in "Job Posts" to view applicants'}
                </span>
              </h2>
            </div>

            {!selectedJob ? (
              <div className="empty-state">Click "Applicants" on any job post to review candidates.</div>
            ) : loadingApplicants ? (
              <div className="empty-state">Loading applicants...</div>
            ) : applicants.length === 0 ? (
              <div className="empty-state">No applications received for this job yet.</div>
            ) : (
              <div>
                {applicants.map((app) => (
                  <div
                    key={app.applicationId}
                    style={{
                      padding: '16px 20px',
                      borderBottom: '1px solid var(--border-color)',
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      gap: 12,
                      flexWrap: 'wrap',
                    }}
                  >
                    <div>
                      <div className="row" style={{ gap: 8 }}>
                        <strong style={{ fontSize: 15.5 }}>{app.candidateName}</strong>
                        <span className={getApplicationBadgeClass(app.status)}>{app.status}</span>
                      </div>
                      <div className="muted" style={{ fontSize: 12.5, marginTop: 2 }}>
                        {app.candidateEmail} • Resume: <strong>{app.resumeTitle}</strong> • Applied{' '}
                        {formatDateTime(app.appliedAt)}
                      </div>
                      {app.coverLetter && (
                        <p className="muted" style={{ margin: '6px 0 0', maxWidth: 620 }}>
                          “{app.coverLetter}”
                        </p>
                      )}
                    </div>

                    <div className="row" style={{ gap: 8 }}>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => handleViewCandidateProfile(app.candidateId)}
                      >
                        Profile
                      </button>
                      <button
                        type="button"
                        className="btn btn-outline-sky btn-sm"
                        onClick={() => handleViewResumePdf(app.resumeId)}
                      >
                        <Eye size={14} /> Resume PDF
                      </button>
                      {app.status !== 'WITHDRAWN' && (
                        <>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => {
                              setStageTarget(app);
                              setStageStatus(app.status);
                            }}
                          >
                            Update Stage
                          </button>
                          {app.status !== 'REJECTED' && (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={() => setInterviewTarget(app)}
                            >
                              <CalendarPlus size={14} /> Schedule Interview
                            </button>
                          )}
                        </>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* Tab: Company & Team */}
        {recruiter?.approved && tab === 'company' && (
          <div className="linkedin-two-col">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">Company Profile</h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleUpdateCompany}>
                <div className="form-group full">
                  <label className="form-label">Company Name *</label>
                  <input
                    className="form-input"
                    required
                    value={companyForm.name}
                    onChange={(e) => setCompanyForm({ ...companyForm, name: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Industry</label>
                  <input
                    className="form-input"
                    value={companyForm.industry}
                    onChange={(e) => setCompanyForm({ ...companyForm, industry: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Company Size</label>
                  <input
                    className="form-input"
                    value={companyForm.companySize}
                    onChange={(e) =>
                      setCompanyForm({ ...companyForm, companySize: e.target.value })
                    }
                  />
                </div>
                <div className="form-group full">
                  <label className="form-label">Website URL</label>
                  <input
                    className="form-input"
                    value={companyForm.websiteUrl}
                    onChange={(e) =>
                      setCompanyForm({ ...companyForm, websiteUrl: e.target.value })
                    }
                  />
                </div>
                <div className="form-group full">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-textarea"
                    value={companyForm.description}
                    onChange={(e) =>
                      setCompanyForm({ ...companyForm, description: e.target.value })
                    }
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary">
                    Save Company Info
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-header">
                <h3 className="card-title">Company Recruiters ({companyRecruiters.length})</h3>
              </div>
              <div className="card-body stack-sm">
                {companyRecruiters.map((r) => (
                  <div
                    key={r.recruiterId}
                    style={{
                      padding: 12,
                      borderRadius: 10,
                      border: '1px solid var(--border-color)',
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                    }}
                  >
                    <div>
                      <div style={{ fontWeight: 600, fontSize: 13.5 }}>{r.email}</div>
                      <span className={`badge ${r.approved ? 'badge-green' : 'badge-amber'}`}>
                        {r.approved ? 'Approved' : 'Pending'}
                      </span>
                    </div>
                    {!r.approved && canApproveRecruiters && (
                      <button
                        type="button"
                        className="btn btn-primary btn-sm"
                        onClick={() => handleApproveTeammate(r.recruiterId)}
                      >
                        Approve
                      </button>
                    )}
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Stage Update Modal */}
      {stageTarget && (
        <div className="modal-backdrop" onClick={() => setStageTarget(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 style={{ margin: 0 }}>Update Application Stage</h3>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setStageTarget(null)}
              >
                <X size={16} />
              </button>
            </div>
            <form className="modal-body stack" onSubmit={handleStageUpdate}>
              <div className="form-group">
                <label className="form-label">Target Stage *</label>
                <select
                  className="form-select"
                  value={stageStatus}
                  onChange={(e) => setStageStatus(e.target.value)}
                >
                  {APP_STAGES.map((st) => (
                    <option key={st} value={st}>
                      {st}
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Stage Note / Comment</label>
                <textarea
                  className="form-textarea"
                  value={stageComment}
                  onChange={(e) => setStageComment(e.target.value)}
                  placeholder="Optional recruiter feedback for stage history..."
                />
              </div>
              <div className="row" style={{ justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setStageTarget(null)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Update Stage
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Schedule Interview Modal */}
      {interviewTarget && (
        <div className="modal-backdrop" onClick={() => setInterviewTarget(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 style={{ margin: 0 }}>Schedule Interview — {interviewTarget.candidateName}</h3>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setInterviewTarget(null)}
              >
                <X size={16} />
              </button>
            </div>
            <form className="modal-body stack" onSubmit={handleScheduleInterview}>
              <div className="form-group">
                <label className="form-label">Interview Type *</label>
                <select
                  className="form-select"
                  value={ivForm.type}
                  onChange={(e) => setIvForm({ ...ivForm, type: e.target.value })}
                >
                  <option value="PHONE">PHONE</option>
                  <option value="VIDEO">VIDEO</option>
                  <option value="TECHNICAL">TECHNICAL</option>
                  <option value="MANAGERIAL">MANAGERIAL</option>
                  <option value="HR">HR</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Date & Time (future) *</label>
                <input
                  type="datetime-local"
                  required
                  className="form-input"
                  value={ivForm.scheduledAt}
                  onChange={(e) => setIvForm({ ...ivForm, scheduledAt: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Meeting Link</label>
                <input
                  className="form-input"
                  placeholder="https://meet.google.com/..."
                  value={ivForm.meetingLink}
                  onChange={(e) => setIvForm({ ...ivForm, meetingLink: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Instructions / Notes</label>
                <textarea
                  className="form-textarea"
                  value={ivForm.feedback}
                  onChange={(e) => setIvForm({ ...ivForm, feedback: e.target.value })}
                />
              </div>
              <div className="row" style={{ justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setInterviewTarget(null)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Schedule Interview
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Candidate Inspector Modal */}
      {candidateModal && (
        <div className="modal-backdrop" onClick={() => setCandidateModal(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <h3 style={{ margin: 0 }}>
                  {candidateModal.profile?.firstName} {candidateModal.profile?.lastName}
                </h3>
                <div className="muted" style={{ fontSize: 12.5 }}>
                  {candidateModal.profile?.headline}
                </div>
              </div>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setCandidateModal(null)}
              >
                <X size={16} />
              </button>
            </div>
            <div className="modal-body stack">
              <div>
                <div className="muted">{candidateModal.email} • {candidateModal.profile?.phoneNumber}</div>
                <p style={{ marginTop: 8 }}>{candidateModal.profile?.summary}</p>
              </div>
              {candidateModal.skills?.length > 0 && (
                <div>
                  <strong>Skills</strong>
                  <div className="row" style={{ marginTop: 6, gap: 6 }}>
                    {candidateModal.skills.map((s) => (
                      <span key={s.skillId} className="badge badge-violet">
                        {s.name}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              {candidateModal.experiences?.length > 0 && (
                <div>
                  <strong>Experience</strong>
                  <div className="stack-sm" style={{ marginTop: 6 }}>
                    {candidateModal.experiences.map((e) => (
                      <div key={e.experienceId} style={{ fontSize: 13.5 }}>
                        <strong>{e.jobTitle}</strong> at {e.companyName} ({e.startDate} –{' '}
                        {e.current ? 'Present' : e.endDate})
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
