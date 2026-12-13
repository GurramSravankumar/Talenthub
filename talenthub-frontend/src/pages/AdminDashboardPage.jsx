import React, { useEffect, useState } from 'react';
import { ShieldCheck, Building2, CheckCircle2, XCircle, Ban, Code2, Trash2 } from 'lucide-react';
import { companyApi, companyRequestApi, recruiterApi, skillApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import { formatDateTime } from '../utils/formatters';

export default function AdminDashboardPage() {
  const { showToast } = useToast();

  const [pendingRequests, setPendingRequests] = useState([]);
  const [companies, setCompanies] = useState([]);
  const [skills, setSkills] = useState([]);
  const [selectedCompanyRecruiters, setSelectedCompanyRecruiters] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadAll = async () => {
    setLoading(true);
    try {
      const [reqs, comps, sks] = await Promise.all([
        companyRequestApi.getPending(),
        companyApi.getAllAdmin(),
        skillApi.getAll(),
      ]);
      setPendingRequests(reqs);
      setCompanies(comps);
      setSkills(sks);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to load Admin console'), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleApproveRequest = async (id) => {
    try {
      await companyRequestApi.approve(id);
      showToast('Company request approved!', 'success');
      await loadAll();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not approve request'), 'error');
    }
  };

  const handleRejectRequest = async (id) => {
    const reason = window.prompt('Rejection reason:', 'Insufficient company details');
    if (reason === null) return;
    try {
      await companyRequestApi.reject(id, reason);
      showToast('Company request rejected', 'info');
      await loadAll();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not reject request'), 'error');
    }
  };

  const handleToggleCompanyStatus = async (comp) => {
    const nextStatus = comp.status === 'ACTIVE' ? 'BLOCKED' : 'ACTIVE';
    try {
      await companyApi.updateStatus(comp.companyId, nextStatus);
      showToast(`${comp.name} status set to ${nextStatus}`, 'success');
      await loadAll();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not change company status'), 'error');
    }
  };

  const handleViewRecruiters = async (comp) => {
    try {
      const list = await recruiterApi.getByCompany(comp.companyId);
      setSelectedCompanyRecruiters({ company: comp, list });
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to load company recruiters'), 'error');
    }
  };

  const handleApproveRecruiter = async (recruiterId) => {
    try {
      await recruiterApi.approve(recruiterId);
      showToast('Recruiter approved!', 'success');
      if (selectedCompanyRecruiters) {
        handleViewRecruiters(selectedCompanyRecruiters.company);
      }
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not approve recruiter'), 'error');
    }
  };

  const handleDeleteSkill = async (skillId) => {
    try {
      await skillApi.remove(skillId);
      setSkills((prev) => prev.filter((s) => s.skillId !== skillId));
      showToast('Skill deleted', 'info');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not delete skill'), 'error');
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <div className="card card-body empty-state">Loading Admin Console...</div>
      </div>
    );
  }

  return (
    <div className="page-container" style={{ maxWidth: 1080 }}>
      <div className="stack">
        <div className="card">
          <div className="card-header">
            <h1 className="card-title">
              <ShieldCheck size={20} color="var(--violet-600)" />
              <span>TalentHub Admin Governance Console</span>
            </h1>
            <span className="badge badge-violet">ADMIN</span>
          </div>
        </div>

        {/* Pending Company Requests */}
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">
              Pending Company Requests ({pendingRequests.length})
            </h2>
          </div>
          {pendingRequests.length === 0 ? (
            <div className="empty-state">No pending company requests.</div>
          ) : (
            <div>
              {pendingRequests.map((req) => (
                <div
                  key={req.id}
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
                    <strong style={{ fontSize: 15.5 }}>{req.companyName}</strong>
                    <div className="muted" style={{ fontSize: 12.5 }}>
                      {req.industry || 'Industry N/A'} • {req.companySize || 'Size N/A'} • Submitted{' '}
                      {formatDateTime(req.createdAt)}
                    </div>
                    {req.description && (
                      <p className="muted" style={{ margin: '6px 0 0' }}>
                        {req.description}
                      </p>
                    )}
                  </div>
                  <div className="row" style={{ gap: 8 }}>
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      onClick={() => handleApproveRequest(req.id)}
                    >
                      <CheckCircle2 size={14} /> Approve
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      onClick={() => handleRejectRequest(req.id)}
                    >
                      <XCircle size={14} /> Reject
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* All Companies */}
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">
              <Building2 size={18} color="var(--sky-600)" />
              <span>All Companies ({companies.length})</span>
            </h2>
          </div>
          {companies.length === 0 ? (
            <div className="empty-state">No companies registered yet.</div>
          ) : (
            <div>
              {companies.map((c) => (
                <div
                  key={c.companyId}
                  style={{
                    padding: '14px 20px',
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
                      <strong>{c.name}</strong>
                      <span
                        className={`badge ${
                          c.status === 'ACTIVE' ? 'badge-green' : 'badge-red'
                        }`}
                      >
                        {c.status}
                      </span>
                    </div>
                    <div className="muted" style={{ fontSize: 12.5 }}>
                      {c.industry || 'General'} • {c.websiteUrl || 'No website'}
                    </div>
                  </div>
                  <div className="row" style={{ gap: 8 }}>
                    <button
                      type="button"
                      className="btn btn-outline-sky btn-sm"
                      onClick={() => handleViewRecruiters(c)}
                    >
                      Manage Recruiters
                    </button>
                    <button
                      type="button"
                      className={`btn btn-sm ${
                        c.status === 'ACTIVE' ? 'btn-danger' : 'btn-primary'
                      }`}
                      onClick={() => handleToggleCompanyStatus(c)}
                    >
                      <Ban size={13} /> {c.status === 'ACTIVE' ? 'Block' : 'Activate'}
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}

          {selectedCompanyRecruiters && (
            <div className="card-body" style={{ background: 'var(--gray-50)' }}>
              <h3 style={{ margin: '0 0 10px', fontSize: 14.5 }}>
                Recruiters at {selectedCompanyRecruiters.company.name}
              </h3>
              {selectedCompanyRecruiters.list.length === 0 ? (
                <div className="muted">No recruiters associated with this company.</div>
              ) : (
                <div className="stack-sm">
                  {selectedCompanyRecruiters.list.map((r) => (
                    <div key={r.recruiterId} className="row-between">
                      <div>
                        <strong>{r.email}</strong>{' '}
                        <span className={`badge ${r.approved ? 'badge-green' : 'badge-amber'}`}>
                          {r.approved ? 'Approved' : 'Pending'}
                        </span>
                      </div>
                      {!r.approved && (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          onClick={() => handleApproveRecruiter(r.recruiterId)}
                        >
                          Approve Recruiter
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>

        {/* Platform Skills */}
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">
              <Code2 size={18} color="var(--violet-600)" />
              <span>Platform Skills ({skills.length})</span>
            </h2>
          </div>
          <div className="card-body">
            <div className="row" style={{ gap: 8 }}>
              {skills.map((s) => (
                <span
                  key={s.skillId}
                  className="badge badge-sky"
                  style={{ padding: '6px 10px', fontSize: 13 }}
                >
                  {s.name}
                  <button
                    type="button"
                    onClick={() => handleDeleteSkill(s.skillId)}
                    style={{
                      border: 'none',
                      background: 'none',
                      cursor: 'pointer',
                      color: '#dc2626',
                      marginLeft: 4,
                      display: 'inline-flex',
                    }}
                    title="Delete skill"
                  >
                    <Trash2 size={12} />
                  </button>
                </span>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
