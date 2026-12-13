import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Building2,
  Globe,
  Users,
  Briefcase,
  UserPlus,
  MapPin,
  PlusCircle,
} from 'lucide-react';
import { companyApi, companyRequestApi, jobApi, recruiterApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatDate, getInitials } from '../utils/formatters';

export default function CompaniesPage() {
  const { isAuthenticated } = useAuth();
  const { showToast } = useToast();
  const [searchParams] = useSearchParams();

  const [companies, setCompanies] = useState([]);
  const [selectedCompany, setSelectedCompany] = useState(null);
  const [companyJobs, setCompanyJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  const [showRequestModal, setShowRequestModal] = useState(false);
  const [reqForm, setReqForm] = useState({
    companyName: '',
    industry: '',
    companySize: '',
    websiteUrl: '',
    logoUrl: '',
    description: '',
  });
  const [submittingReq, setSubmittingReq] = useState(false);

  useEffect(() => {
    setLoading(true);
    companyApi
      .getActive()
      .then((list) => {
        setCompanies(list);
        const paramId = Number(searchParams.get('companyId'));
        const found = paramId ? list.find((c) => c.companyId === paramId) : list[0];
        if (found) setSelectedCompany(found);
      })
      .catch((err) => showToast(getApiErrorMessage(err, 'Failed to load companies'), 'error'))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!selectedCompany) {
      setCompanyJobs([]);
      return;
    }
    jobApi
      .getByCompany(selectedCompany.companyId)
      .then(setCompanyJobs)
      .catch(() => setCompanyJobs([]));
  }, [selectedCompany]);

  const handleJoinCompany = async (companyId) => {
    try {
      await recruiterApi.joinCompany(companyId);
      showToast('Recruiter join request submitted! Pending approval.', 'success');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not request to join company'), 'error');
    }
  };

  const handleCreateCompanyRequest = async (e) => {
    e.preventDefault();
    setSubmittingReq(true);
    try {
      await companyRequestApi.create(reqForm);
      showToast('Company registration request submitted for Admin review.', 'success');
      setShowRequestModal(false);
      setReqForm({
        companyName: '',
        industry: '',
        companySize: '',
        websiteUrl: '',
        logoUrl: '',
        description: '',
      });
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to submit company request'), 'error');
    } finally {
      setSubmittingReq(false);
    }
  };

  return (
    <div className="page-container">
      <div className="row-between" style={{ marginBottom: 18 }}>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 800 }}>Companies on TalentHub</h1>
          <p className="muted" style={{ margin: '4px 0 0' }}>
            Explore verified employers, browse their active jobs, or request to register your company.
          </p>
        </div>
        {isAuthenticated && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setShowRequestModal(true)}
          >
            <PlusCircle size={16} />
            <span>Register New Company</span>
          </button>
        )}
      </div>

      <div className="linkedin-two-col">
        {/* Left: Company Directory */}
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">
              <Building2 size={18} color="var(--violet-600)" />
              <span>Active Companies ({companies.length})</span>
            </h2>
          </div>
          {loading ? (
            <div className="empty-state">Loading companies...</div>
          ) : companies.length === 0 ? (
            <div className="empty-state">No active companies registered yet.</div>
          ) : (
            <div>
              {companies.map((c) => {
                const active = selectedCompany?.companyId === c.companyId;
                return (
                  <div
                    key={c.companyId}
                    className={`job-card ${active ? 'selected' : ''}`}
                    onClick={() => setSelectedCompany(c)}
                  >
                    <div className="row-between">
                      <div className="row" style={{ gap: 12 }}>
                        <div
                          style={{
                            width: 46,
                            height: 46,
                            borderRadius: 12,
                            background:
                              'linear-gradient(135deg, var(--violet-600), var(--sky-500))',
                            color: '#fff',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            fontWeight: 800,
                          }}
                        >
                          {getInitials(c.name)}
                        </div>
                        <div>
                          <div style={{ fontWeight: 700, fontSize: 15.5 }}>{c.name}</div>
                          <div className="muted" style={{ fontSize: 12.5 }}>
                            {c.industry || 'Industry not specified'} • {c.companySize || 'Team'}
                          </div>
                        </div>
                      </div>
                      <span className="badge badge-green">{c.status}</span>
                    </div>
                    {c.description && (
                      <p
                        className="muted"
                        style={{
                          margin: '8px 0 0',
                          display: '-webkit-box',
                          WebkitLineClamp: 2,
                          WebkitBoxOrient: 'vertical',
                          overflow: 'hidden',
                        }}
                      >
                        {c.description}
                      </p>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Right: Selected Company Details & Open Jobs */}
        <div className="stack">
          {selectedCompany ? (
            <div className="card">
              <div className="profile-cover" />
              <div className="card-body" style={{ paddingTop: 0 }}>
                <div
                  className="avatar"
                  style={{ marginTop: -28, width: 64, height: 64, fontSize: 22 }}
                >
                  {getInitials(selectedCompany.name)}
                </div>
                <h2 style={{ margin: '10px 0 4px', fontSize: 19 }}>{selectedCompany.name}</h2>
                <div className="row" style={{ gap: 8, marginBottom: 12 }}>
                  {selectedCompany.industry && (
                    <span className="badge badge-violet">{selectedCompany.industry}</span>
                  )}
                  {selectedCompany.companySize && (
                    <span className="badge badge-sky">
                      <Users size={12} /> {selectedCompany.companySize}
                    </span>
                  )}
                </div>

                <p style={{ fontSize: 13.5, lineHeight: 1.6, color: 'var(--gray-700)' }}>
                  {selectedCompany.description || 'No description provided.'}
                </p>

                {selectedCompany.websiteUrl && (
                  <a
                    href={selectedCompany.websiteUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="row"
                    style={{ fontSize: 13, fontWeight: 600, marginBottom: 14 }}
                  >
                    <Globe size={14} />
                    <span>{selectedCompany.websiteUrl}</span>
                  </a>
                )}

                {isAuthenticated && (
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => handleJoinCompany(selectedCompany.companyId)}
                  >
                    <UserPlus size={14} />
                    <span>Request to Join as Recruiter</span>
                  </button>
                )}

                <div className="divider" />

                <h3 style={{ margin: '0 0 10px', fontSize: 14.5 }}>
                  <Briefcase size={15} style={{ verticalAlign: 'middle', marginRight: 6 }} />
                  Open Roles ({companyJobs.length})
                </h3>

                {companyJobs.length === 0 ? (
                  <p className="muted" style={{ margin: 0 }}>
                    No active openings right now.
                  </p>
                ) : (
                  <div className="stack-sm">
                    {companyJobs.map((job) => (
                      <Link
                        key={job.jobId}
                        to={`/?keyword=${encodeURIComponent(job.title)}`}
                        style={{
                          padding: 10,
                          borderRadius: 10,
                          background: 'var(--gray-50)',
                          border: '1px solid var(--border-color)',
                          textDecoration: 'none',
                          color: 'inherit',
                        }}
                      >
                        <div style={{ fontWeight: 700, fontSize: 13.5, color: 'var(--violet-800)' }}>
                          {job.title}
                        </div>
                        <div className="muted" style={{ fontSize: 12, marginTop: 2 }}>
                          <MapPin size={11} style={{ verticalAlign: 'middle' }} /> {job.location} •{' '}
                          {job.employmentType} • Due {formatDate(job.applicationDeadline)}
                        </div>
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="card card-body empty-state">Select a company to view details.</div>
          )}
        </div>
      </div>

      {/* Create Company Request Modal */}
      {showRequestModal && (
        <div className="modal-backdrop" onClick={() => setShowRequestModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 style={{ margin: 0 }}>Request New Company Registration</h3>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setShowRequestModal(false)}
              >
                Close
              </button>
            </div>
            <form className="modal-body form-grid" onSubmit={handleCreateCompanyRequest}>
              <div className="form-group full">
                <label className="form-label">Company Name *</label>
                <input
                  className="form-input"
                  required
                  maxLength={200}
                  value={reqForm.companyName}
                  onChange={(e) => setReqForm({ ...reqForm, companyName: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Industry</label>
                <input
                  className="form-input"
                  maxLength={200}
                  placeholder="e.g. FinTech, SaaS, AI"
                  value={reqForm.industry}
                  onChange={(e) => setReqForm({ ...reqForm, industry: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Company Size</label>
                <input
                  className="form-input"
                  maxLength={100}
                  placeholder="e.g. 50-200 employees"
                  value={reqForm.companySize}
                  onChange={(e) => setReqForm({ ...reqForm, companySize: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Website URL</label>
                <input
                  className="form-input"
                  maxLength={500}
                  placeholder="https://company.com"
                  value={reqForm.websiteUrl}
                  onChange={(e) => setReqForm({ ...reqForm, websiteUrl: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Logo URL</label>
                <input
                  className="form-input"
                  maxLength={500}
                  placeholder="https://company.com/logo.png"
                  value={reqForm.logoUrl}
                  onChange={(e) => setReqForm({ ...reqForm, logoUrl: e.target.value })}
                />
              </div>
              <div className="form-group full">
                <label className="form-label">Description</label>
                <textarea
                  className="form-textarea"
                  maxLength={2000}
                  value={reqForm.description}
                  onChange={(e) => setReqForm({ ...reqForm, description: e.target.value })}
                />
              </div>
              <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setShowRequestModal(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={submittingReq}>
                  {submittingReq ? 'Submitting...' : 'Submit for Approval'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
