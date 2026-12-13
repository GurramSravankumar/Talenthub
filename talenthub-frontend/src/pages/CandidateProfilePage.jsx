import React, { useEffect, useState } from 'react';
import {
  User,
  Briefcase,
  GraduationCap,
  Award,
  Code2,
  FolderGit2,
  MapPin,
  FileText,
  Plus,
  Trash2,
  Edit3,
  Save,
} from 'lucide-react';
import {
  candidateApi,
  certificationApi,
  educationApi,
  experienceApi,
  projectApi,
  skillApi,
} from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import ResumeManager from '../components/ResumeManager';
import { formatDate, getInitials } from '../utils/formatters';

export default function CandidateProfilePage() {
  const { email } = useAuth();
  const { showToast } = useToast();

  const [tab, setTab] = useState('resumes');
  const [loading, setLoading] = useState(true);
  const [candidate, setCandidate] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [allSkills, setAllSkills] = useState([]);

  // Profile form
  const [editingProfile, setEditingProfile] = useState(false);
  const [profileForm, setProfileForm] = useState({
    firstName: '',
    lastName: '',
    phoneNumber: '',
    headline: '',
    summary: '',
  });
  const [savingProfile, setSavingProfile] = useState(false);

  // Address form
  const [addressForm, setAddressForm] = useState({
    type: 'CURRENT',
    addressLine1: '',
    addressLine2: '',
    city: '',
    state: '',
    country: '',
    postalCode: '',
  });

  // Experience form
  const [expForm, setExpForm] = useState({
    id: null,
    companyName: '',
    jobTitle: '',
    employmentType: 'Full-time',
    location: '',
    startDate: '',
    endDate: '',
    current: false,
    description: '',
  });

  // Education form
  const [eduForm, setEduForm] = useState({
    id: null,
    schoolName: '',
    degree: '',
    fieldOfStudy: '',
    location: '',
    startDate: '',
    endDate: '',
    current: false,
    description: '',
  });

  // Certification form
  const [certForm, setCertForm] = useState({
    id: null,
    name: '',
    issuingOrganization: '',
    issueDate: '',
    expirationDate: '',
    doesNotExpire: true,
    credentialId: '',
    credentialUrl: '',
    certificateImageUrl: '',
    description: '',
  });

  // Project form
  const [projForm, setProjForm] = useState({
    id: null,
    title: '',
    description: '',
    liveDemoUrl: '',
    repositoryUrl: '',
    startDate: '',
    endDate: '',
    ongoing: false,
    skillIds: [],
  });

  // Skill input
  const [newSkillName, setNewSkillName] = useState('');

  const loadCandidate = async () => {
    setLoading(true);
    try {
      const data = await candidateApi.getMe();
      setCandidate(data);
      setResumes(data.resumes || []);
      if (data.profile) {
        setProfileForm({
          firstName: data.profile.firstName || '',
          lastName: data.profile.lastName || '',
          phoneNumber: data.profile.phoneNumber || '',
          headline: data.profile.headline || '',
          summary: data.profile.summary || '',
        });
      }
      setEditingProfile(false);
    } catch {
      setCandidate(null);
      setResumes([]);
      setEditingProfile(true);
    } finally {
      setLoading(false);
    }
  };

  const loadSkills = () => {
    skillApi
      .getAll()
      .then(setAllSkills)
      .catch(() => {});
  };

  useEffect(() => {
    loadCandidate();
    loadSkills();
  }, []);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      await candidateApi.saveProfile(profileForm);
      showToast('Candidate profile saved!', 'success');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not save profile'), 'error');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleSaveAddress = async (e) => {
    e.preventDefault();
    try {
      await candidateApi.saveAddress(addressForm);
      showToast(`${addressForm.type} address saved!`, 'success');
      setAddressForm({
        type: 'CURRENT',
        addressLine1: '',
        addressLine2: '',
        city: '',
        state: '',
        country: '',
        postalCode: '',
      });
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not save address'), 'error');
    }
  };

  const handleDeleteAddress = async (type) => {
    try {
      await candidateApi.deleteAddress(type);
      showToast(`${type} address removed`, 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not delete address'), 'error');
    }
  };

  // Experience handlers
  const handleSaveExperience = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        companyName: expForm.companyName,
        jobTitle: expForm.jobTitle,
        employmentType: expForm.employmentType,
        location: expForm.location,
        startDate: expForm.startDate,
        endDate: expForm.current ? null : expForm.endDate || null,
        current: expForm.current,
        description: expForm.description,
      };
      if (expForm.id) {
        await experienceApi.update(expForm.id, payload);
        showToast('Experience updated!', 'success');
      } else {
        await experienceApi.create(payload);
        showToast('Experience added!', 'success');
      }
      setExpForm({
        id: null,
        companyName: '',
        jobTitle: '',
        employmentType: 'Full-time',
        location: '',
        startDate: '',
        endDate: '',
        current: false,
        description: '',
      });
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to save experience'), 'error');
    }
  };

  const handleDeleteExperience = async (id) => {
    try {
      await experienceApi.remove(id);
      showToast('Experience deleted', 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to delete experience'), 'error');
    }
  };

  // Education handlers
  const handleSaveEducation = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        schoolName: eduForm.schoolName,
        degree: eduForm.degree,
        fieldOfStudy: eduForm.fieldOfStudy,
        location: eduForm.location,
        startDate: eduForm.startDate,
        endDate: eduForm.current ? null : eduForm.endDate || null,
        current: eduForm.current,
        description: eduForm.description,
      };
      if (eduForm.id) {
        await educationApi.update(eduForm.id, payload);
        showToast('Education updated!', 'success');
      } else {
        await educationApi.create(payload);
        showToast('Education added!', 'success');
      }
      setEduForm({
        id: null,
        schoolName: '',
        degree: '',
        fieldOfStudy: '',
        location: '',
        startDate: '',
        endDate: '',
        current: false,
        description: '',
      });
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to save education'), 'error');
    }
  };

  const handleDeleteEducation = async (id) => {
    try {
      await educationApi.remove(id);
      showToast('Education deleted', 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to delete education'), 'error');
    }
  };

  // Certification handlers
  const handleSaveCertification = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        name: certForm.name,
        issuingOrganization: certForm.issuingOrganization,
        issueDate: certForm.issueDate,
        expirationDate: certForm.doesNotExpire ? null : certForm.expirationDate || null,
        doesNotExpire: certForm.doesNotExpire,
        credentialId: certForm.credentialId || null,
        credentialUrl: certForm.credentialUrl || null,
        certificateImageUrl: certForm.certificateImageUrl || null,
        description: certForm.description || null,
      };
      if (certForm.id) {
        await certificationApi.update(certForm.id, payload);
        showToast('Certification updated!', 'success');
      } else {
        await certificationApi.create(payload);
        showToast('Certification added!', 'success');
      }
      setCertForm({
        id: null,
        name: '',
        issuingOrganization: '',
        issueDate: '',
        expirationDate: '',
        doesNotExpire: true,
        credentialId: '',
        credentialUrl: '',
        certificateImageUrl: '',
        description: '',
      });
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to save certification'), 'error');
    }
  };

  const handleDeleteCertification = async (id) => {
    try {
      await certificationApi.remove(id);
      showToast('Certification deleted', 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to delete certification'), 'error');
    }
  };

  // Skills handlers
  const handleCreateAndAttachSkill = async (e) => {
    e.preventDefault();
    const trimmed = newSkillName.trim();
    if (!trimmed) return;
    try {
      let existing = allSkills.find((s) => s.name.toLowerCase() === trimmed.toLowerCase());
      if (!existing) {
        existing = await skillApi.create(trimmed);
        loadSkills();
      }
      await skillApi.addToMine(existing.skillId);
      setNewSkillName('');
      showToast(`Added skill "${existing.name}"`, 'success');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not add skill'), 'error');
    }
  };

  const handleAttachSkill = async (skillId) => {
    try {
      await skillApi.addToMine(skillId);
      showToast('Skill added to profile', 'success');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not attach skill'), 'error');
    }
  };

  const handleRemoveMySkill = async (skillId) => {
    try {
      await skillApi.removeFromMine(skillId);
      showToast('Skill removed', 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not remove skill'), 'error');
    }
  };

  // Projects handlers
  const handleSaveProject = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        title: projForm.title,
        description: projForm.description,
        liveDemoUrl: projForm.liveDemoUrl || null,
        repositoryUrl: projForm.repositoryUrl || null,
        startDate: projForm.startDate,
        endDate: projForm.ongoing ? null : projForm.endDate || null,
        ongoing: projForm.ongoing,
        skillIds: projForm.skillIds,
      };
      if (projForm.id) {
        await projectApi.update(projForm.id, payload);
        showToast('Project updated!', 'success');
      } else {
        await projectApi.create(payload);
        showToast('Project added!', 'success');
      }
      setProjForm({
        id: null,
        title: '',
        description: '',
        liveDemoUrl: '',
        repositoryUrl: '',
        startDate: '',
        endDate: '',
        ongoing: false,
        skillIds: [],
      });
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to save project'), 'error');
    }
  };

  const handleDeleteProject = async (id) => {
    try {
      await projectApi.remove(id);
      showToast('Project deleted', 'info');
      await loadCandidate();
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to delete project'), 'error');
    }
  };

  const toggleProjectSkill = (skillId) => {
    setProjForm((prev) => {
      const exists = prev.skillIds.includes(skillId);
      return {
        ...prev,
        skillIds: exists
          ? prev.skillIds.filter((id) => id !== skillId)
          : [...prev.skillIds, skillId],
      };
    });
  };

  if (loading) {
    return (
      <div className="page-container">
        <div className="card card-body empty-state">Loading your TalentHub profile...</div>
      </div>
    );
  }

  const profile = candidate?.profile;
  const fullName = profile ? `${profile.firstName} ${profile.lastName}` : email;

  return (
    <div className="page-container" style={{ maxWidth: 1020 }}>
      <div className="stack">
        {/* LinkedIn-Style Profile Banner Card */}
        <div className="card">
          <div className="profile-cover-tall" />
          <div className="card-body" style={{ paddingTop: 0 }}>
            <div className="row-between" style={{ alignItems: 'flex-end', marginBottom: 14 }}>
              <div className="avatar avatar-lg" style={{ marginTop: -44 }}>
                {getInitials(fullName)}
              </div>
              {candidate && (
                <button
                  type="button"
                  className="btn btn-outline btn-sm"
                  onClick={() => setEditingProfile((v) => !v)}
                >
                  <Edit3 size={14} />
                  <span>{editingProfile ? 'Cancel Edit' : 'Edit Profile'}</span>
                </button>
              )}
            </div>

            {!editingProfile && profile ? (
              <div>
                <h1 style={{ margin: 0, fontSize: 23, fontWeight: 800 }}>{fullName}</h1>
                <div style={{ fontSize: 15, fontWeight: 500, color: 'var(--violet-700)', marginTop: 3 }}>
                  {profile.headline}
                </div>
                <div className="muted" style={{ marginTop: 6 }}>
                  {candidate.email} • {profile.phoneNumber}
                </div>
                <p style={{ marginTop: 12, fontSize: 14, lineHeight: 1.6, color: 'var(--gray-700)' }}>
                  {profile.summary}
                </p>
              </div>
            ) : (
              <form className="form-grid" onSubmit={handleSaveProfile} style={{ marginTop: 8 }}>
                {!candidate && (
                  <div className="alert alert-info full" style={{ gridColumn: '1 / -1' }}>
                    Create your Candidate Profile to unlock PDF resume uploads, skills, experience,
                    and one-click job applications.
                  </div>
                )}
                <div className="form-group">
                  <label className="form-label">First Name * (2-50 chars)</label>
                  <input
                    className="form-input"
                    required
                    minLength={2}
                    maxLength={50}
                    value={profileForm.firstName}
                    onChange={(e) => setProfileForm({ ...profileForm, firstName: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Last Name * (2-50 chars)</label>
                  <input
                    className="form-input"
                    required
                    minLength={2}
                    maxLength={50}
                    value={profileForm.lastName}
                    onChange={(e) => setProfileForm({ ...profileForm, lastName: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number * (10-15 chars)</label>
                  <input
                    className="form-input"
                    required
                    minLength={10}
                    maxLength={15}
                    placeholder="+1 555 234 5678"
                    value={profileForm.phoneNumber}
                    onChange={(e) => setProfileForm({ ...profileForm, phoneNumber: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Professional Headline * (5-100 chars)</label>
                  <input
                    className="form-input"
                    required
                    minLength={5}
                    maxLength={100}
                    placeholder="Senior Java & React Full-Stack Engineer"
                    value={profileForm.headline}
                    onChange={(e) => setProfileForm({ ...profileForm, headline: e.target.value })}
                  />
                </div>
                <div className="form-group full">
                  <label className="form-label">About / Summary * (10-500 chars)</label>
                  <textarea
                    className="form-textarea"
                    required
                    minLength={10}
                    maxLength={500}
                    value={profileForm.summary}
                    onChange={(e) => setProfileForm({ ...profileForm, summary: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary" disabled={savingProfile}>
                    <Save size={15} />
                    <span>{savingProfile ? 'Saving...' : 'Save Profile'}</span>
                  </button>
                </div>
              </form>
            )}
          </div>

          {/* Section Tabs */}
          <div className="tabs">
            <button
              type="button"
              className={`tab-btn ${tab === 'resumes' ? 'active' : ''}`}
              onClick={() => setTab('resumes')}
            >
              <FileText size={15} /> Resumes ({resumes.length})
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'experience' ? 'active' : ''}`}
              onClick={() => setTab('experience')}
            >
              <Briefcase size={15} /> Experience ({candidate?.experiences?.length || 0})
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'education' ? 'active' : ''}`}
              onClick={() => setTab('education')}
            >
              <GraduationCap size={15} /> Education ({candidate?.educations?.length || 0})
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'skills' ? 'active' : ''}`}
              onClick={() => setTab('skills')}
            >
              <Code2 size={15} /> Skills & Projects
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'certifications' ? 'active' : ''}`}
              onClick={() => setTab('certifications')}
            >
              <Award size={15} /> Certifications ({candidate?.certifications?.length || 0})
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'addresses' ? 'active' : ''}`}
              onClick={() => setTab('addresses')}
            >
              <MapPin size={15} /> Addresses
            </button>
          </div>
        </div>

        {/* Tab: Resumes */}
        {tab === 'resumes' && (
          <ResumeManager
            hasProfile={Boolean(candidate)}
            resumes={resumes}
            onResumesChange={setResumes}
          />
        )}

        {/* Tab: Experience */}
        {tab === 'experience' && (
          <div className="stack">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <Briefcase size={18} color="var(--violet-600)" />
                  <span>{expForm.id ? 'Edit Experience' : 'Add Experience'}</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveExperience}>
                <div className="form-group">
                  <label className="form-label">Company Name *</label>
                  <input
                    className="form-input"
                    required
                    value={expForm.companyName}
                    onChange={(e) => setExpForm({ ...expForm, companyName: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Job Title *</label>
                  <input
                    className="form-input"
                    required
                    value={expForm.jobTitle}
                    onChange={(e) => setExpForm({ ...expForm, jobTitle: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Employment Type *</label>
                  <select
                    className="form-select"
                    value={expForm.employmentType}
                    onChange={(e) => setExpForm({ ...expForm, employmentType: e.target.value })}
                  >
                    <option value="Full-time">Full-time</option>
                    <option value="Part-time">Part-time</option>
                    <option value="Contract">Contract</option>
                    <option value="Internship">Internship</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input
                    className="form-input"
                    value={expForm.location}
                    onChange={(e) => setExpForm({ ...expForm, location: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Start Date *</label>
                  <input
                    type="date"
                    className="form-input"
                    required
                    value={expForm.startDate}
                    onChange={(e) => setExpForm({ ...expForm, startDate: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">End Date {expForm.current ? '(disabled)' : '*'}</label>
                  <input
                    type="date"
                    className="form-input"
                    disabled={expForm.current}
                    required={!expForm.current}
                    value={expForm.current ? '' : expForm.endDate}
                    onChange={(e) => setExpForm({ ...expForm, endDate: e.target.value })}
                  />
                </div>
                <div className="form-group full">
                  <label className="row" style={{ cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={expForm.current}
                      onChange={(e) =>
                        setExpForm({
                          ...expForm,
                          current: e.target.checked,
                          endDate: e.target.checked ? '' : expForm.endDate,
                        })
                      }
                    />
                    <span className="form-label">I currently work in this role</span>
                  </label>
                </div>
                <div className="form-group full">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-textarea"
                    value={expForm.description}
                    onChange={(e) => setExpForm({ ...expForm, description: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  {expForm.id && (
                    <button
                      type="button"
                      className="btn btn-ghost"
                      onClick={() =>
                        setExpForm({
                          id: null,
                          companyName: '',
                          jobTitle: '',
                          employmentType: 'Full-time',
                          location: '',
                          startDate: '',
                          endDate: '',
                          current: false,
                          description: '',
                        })
                      }
                    >
                      Cancel
                    </button>
                  )}
                  <button type="submit" className="btn btn-primary" disabled={!candidate}>
                    <Plus size={15} /> {expForm.id ? 'Update Experience' : 'Add Experience'}
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-header">
                <h3 className="card-title">Experience Timeline</h3>
              </div>
              <div className="card-body stack-sm">
                {(candidate?.experiences || []).length === 0 ? (
                  <div className="muted">No experience added yet.</div>
                ) : (
                  candidate.experiences.map((exp) => (
                    <div
                      key={exp.experienceId}
                      style={{
                        padding: 14,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                        display: 'flex',
                        justifyContent: 'space-between',
                        gap: 12,
                      }}
                    >
                      <div>
                        <div style={{ fontWeight: 700, fontSize: 15 }}>{exp.jobTitle}</div>
                        <div style={{ fontWeight: 500, color: 'var(--violet-700)' }}>
                          {exp.companyName} • {exp.employmentType}
                        </div>
                        <div className="muted" style={{ fontSize: 12.5, marginTop: 2 }}>
                          {formatDate(exp.startDate)} – {exp.current ? 'Present' : formatDate(exp.endDate)}
                          {exp.location ? ` • ${exp.location}` : ''}
                        </div>
                        {exp.description && (
                          <p style={{ margin: '8px 0 0', fontSize: 13.5 }}>{exp.description}</p>
                        )}
                      </div>
                      <div className="row" style={{ alignItems: 'flex-start' }}>
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm"
                          onClick={() =>
                            setExpForm({
                              id: exp.experienceId,
                              companyName: exp.companyName,
                              jobTitle: exp.jobTitle,
                              employmentType: exp.employmentType,
                              location: exp.location || '',
                              startDate: exp.startDate || '',
                              endDate: exp.endDate || '',
                              current: exp.current,
                              description: exp.description || '',
                            })
                          }
                        >
                          <Edit3 size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDeleteExperience(exp.experienceId)}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}

        {/* Tab: Education */}
        {tab === 'education' && (
          <div className="stack">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <GraduationCap size={18} color="var(--sky-600)" />
                  <span>{eduForm.id ? 'Edit Education' : 'Add Education'}</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveEducation}>
                <div className="form-group">
                  <label className="form-label">School / University *</label>
                  <input
                    className="form-input"
                    required
                    value={eduForm.schoolName}
                    onChange={(e) => setEduForm({ ...eduForm, schoolName: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Degree *</label>
                  <input
                    className="form-input"
                    required
                    placeholder="B.Tech / M.S."
                    value={eduForm.degree}
                    onChange={(e) => setEduForm({ ...eduForm, degree: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Field of Study</label>
                  <input
                    className="form-input"
                    placeholder="Computer Science"
                    value={eduForm.fieldOfStudy}
                    onChange={(e) => setEduForm({ ...eduForm, fieldOfStudy: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input
                    className="form-input"
                    value={eduForm.location}
                    onChange={(e) => setEduForm({ ...eduForm, location: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Start Date *</label>
                  <input
                    type="date"
                    className="form-input"
                    required
                    value={eduForm.startDate}
                    onChange={(e) => setEduForm({ ...eduForm, startDate: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">End Date {eduForm.current ? '(disabled)' : '*'}</label>
                  <input
                    type="date"
                    className="form-input"
                    disabled={eduForm.current}
                    required={!eduForm.current}
                    value={eduForm.current ? '' : eduForm.endDate}
                    onChange={(e) => setEduForm({ ...eduForm, endDate: e.target.value })}
                  />
                </div>
                <div className="form-group full">
                  <label className="row" style={{ cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={eduForm.current}
                      onChange={(e) =>
                        setEduForm({
                          ...eduForm,
                          current: e.target.checked,
                          endDate: e.target.checked ? '' : eduForm.endDate,
                        })
                      }
                    />
                    <span className="form-label">Currently studying here</span>
                  </label>
                </div>
                <div className="form-group full">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-textarea"
                    value={eduForm.description}
                    onChange={(e) => setEduForm({ ...eduForm, description: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary" disabled={!candidate}>
                    <Plus size={15} /> {eduForm.id ? 'Update Education' : 'Add Education'}
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-header">
                <h3 className="card-title">Education History</h3>
              </div>
              <div className="card-body stack-sm">
                {(candidate?.educations || []).length === 0 ? (
                  <div className="muted">No education added yet.</div>
                ) : (
                  candidate.educations.map((ed) => (
                    <div
                      key={ed.educationId}
                      style={{
                        padding: 14,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                        display: 'flex',
                        justifyContent: 'space-between',
                        gap: 12,
                      }}
                    >
                      <div>
                        <div style={{ fontWeight: 700 }}>{ed.schoolName}</div>
                        <div style={{ color: 'var(--sky-700)', fontWeight: 500 }}>
                          {ed.degree} {ed.fieldOfStudy ? `• ${ed.fieldOfStudy}` : ''}
                        </div>
                        <div className="muted" style={{ fontSize: 12.5 }}>
                          {formatDate(ed.startDate)} – {ed.current ? 'Present' : formatDate(ed.endDate)}
                        </div>
                      </div>
                      <div className="row">
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm"
                          onClick={() =>
                            setEduForm({
                              id: ed.educationId,
                              schoolName: ed.schoolName,
                              degree: ed.degree,
                              fieldOfStudy: ed.fieldOfStudy || '',
                              location: ed.location || '',
                              startDate: ed.startDate || '',
                              endDate: ed.endDate || '',
                              current: ed.current,
                              description: ed.description || '',
                            })
                          }
                        >
                          <Edit3 size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDeleteEducation(ed.educationId)}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}

        {/* Tab: Skills & Projects */}
        {tab === 'skills' && (
          <div className="stack">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <Code2 size={18} color="var(--violet-600)" />
                  <span>My Skills</span>
                </h2>
              </div>
              <div className="card-body stack">
                <div className="row" style={{ gap: 8 }}>
                  {(candidate?.skills || []).length === 0 ? (
                    <span className="muted">No skills added to your profile yet.</span>
                  ) : (
                    candidate.skills.map((s) => (
                      <span
                        key={s.skillId}
                        className="badge badge-violet"
                        style={{ padding: '6px 12px', fontSize: 13 }}
                      >
                        {s.name}
                        <button
                          type="button"
                          onClick={() => handleRemoveMySkill(s.skillId)}
                          style={{
                            border: 'none',
                            background: 'none',
                            cursor: 'pointer',
                            color: 'var(--violet-800)',
                            marginLeft: 4,
                            fontWeight: 700,
                          }}
                          title="Remove skill"
                        >
                          ×
                        </button>
                      </span>
                    ))
                  )}
                </div>

                <form onSubmit={handleCreateAndAttachSkill} className="row">
                  <input
                    className="form-input"
                    style={{ maxWidth: 320 }}
                    placeholder="Add skill (e.g. Spring Boot, React)"
                    value={newSkillName}
                    onChange={(e) => setNewSkillName(e.target.value)}
                  />
                  <button type="submit" className="btn btn-primary btn-sm" disabled={!candidate}>
                    <Plus size={14} /> Add Skill
                  </button>
                </form>

                {allSkills.length > 0 && (
                  <div>
                    <div className="form-label" style={{ marginBottom: 6 }}>
                      Quick-attach existing platform skills:
                    </div>
                    <div className="row" style={{ gap: 6 }}>
                      {allSkills
                        .filter((s) => !(candidate?.skills || []).some((ms) => ms.skillId === s.skillId))
                        .slice(0, 20)
                        .map((s) => (
                          <button
                            key={s.skillId}
                            type="button"
                            className="btn btn-ghost btn-sm"
                            onClick={() => handleAttachSkill(s.skillId)}
                            disabled={!candidate}
                          >
                            + {s.name}
                          </button>
                        ))}
                    </div>
                  </div>
                )}
              </div>
            </div>

            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <FolderGit2 size={18} color="var(--sky-600)" />
                  <span>{projForm.id ? 'Edit Project' : 'Add Portfolio Project'}</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveProject}>
                <div className="form-group">
                  <label className="form-label">Project Title *</label>
                  <input
                    className="form-input"
                    required
                    value={projForm.title}
                    onChange={(e) => setProjForm({ ...projForm, title: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Live Demo URL</label>
                  <input
                    className="form-input"
                    placeholder="https://..."
                    value={projForm.liveDemoUrl}
                    onChange={(e) => setProjForm({ ...projForm, liveDemoUrl: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Repository URL</label>
                  <input
                    className="form-input"
                    placeholder="https://github.com/..."
                    value={projForm.repositoryUrl}
                    onChange={(e) => setProjForm({ ...projForm, repositoryUrl: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Start Date *</label>
                  <input
                    type="date"
                    className="form-input"
                    required
                    value={projForm.startDate}
                    onChange={(e) => setProjForm({ ...projForm, startDate: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">End Date {projForm.ongoing ? '(disabled)' : '*'}</label>
                  <input
                    type="date"
                    className="form-input"
                    disabled={projForm.ongoing}
                    required={!projForm.ongoing}
                    value={projForm.ongoing ? '' : projForm.endDate}
                    onChange={(e) => setProjForm({ ...projForm, endDate: e.target.value })}
                  />
                </div>
                <div className="form-group" style={{ justifyContent: 'flex-end' }}>
                  <label className="row" style={{ cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={projForm.ongoing}
                      onChange={(e) =>
                        setProjForm({
                          ...projForm,
                          ongoing: e.target.checked,
                          endDate: e.target.checked ? '' : projForm.endDate,
                        })
                      }
                    />
                    <span className="form-label">Ongoing project</span>
                  </label>
                </div>
                <div className="form-group full">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-textarea"
                    value={projForm.description}
                    onChange={(e) => setProjForm({ ...projForm, description: e.target.value })}
                  />
                </div>
                {allSkills.length > 0 && (
                  <div className="form-group full">
                    <label className="form-label">Technologies Used</label>
                    <div className="row" style={{ gap: 6 }}>
                      {allSkills.map((s) => {
                        const checked = projForm.skillIds.includes(s.skillId);
                        return (
                          <button
                            key={s.skillId}
                            type="button"
                            className={`btn btn-sm ${checked ? 'btn-sky' : 'btn-ghost'}`}
                            onClick={() => toggleProjectSkill(s.skillId)}
                          >
                            {s.name}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                )}
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary" disabled={!candidate}>
                    <Plus size={15} /> {projForm.id ? 'Update Project' : 'Add Project'}
                  </button>
                </div>
              </form>

              <div className="divider" />
              <div className="card-body stack-sm" style={{ paddingTop: 0 }}>
                {(candidate?.projects || []).map((p) => (
                  <div
                    key={p.projectId}
                    style={{
                      padding: 14,
                      borderRadius: 10,
                      border: '1px solid var(--border-color)',
                      display: 'flex',
                      justifyContent: 'space-between',
                      gap: 12,
                    }}
                  >
                    <div>
                      <div style={{ fontWeight: 700 }}>{p.title}</div>
                      <div className="muted" style={{ fontSize: 12.5 }}>
                        {formatDate(p.startDate)} – {p.ongoing ? 'Ongoing' : formatDate(p.endDate)}
                      </div>
                      {p.description && <p style={{ margin: '6px 0', fontSize: 13.5 }}>{p.description}</p>}
                      <div className="row" style={{ gap: 6, marginTop: 6 }}>
                        {(p.skills || []).map((s) => (
                          <span key={s.skillId} className="badge badge-sky">
                            {s.name}
                          </span>
                        ))}
                      </div>
                    </div>
                    <div className="row" style={{ alignItems: 'flex-start' }}>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() =>
                          setProjForm({
                            id: p.projectId,
                            title: p.title,
                            description: p.description || '',
                            liveDemoUrl: p.liveDemoUrl || '',
                            repositoryUrl: p.repositoryUrl || '',
                            startDate: p.startDate || '',
                            endDate: p.endDate || '',
                            ongoing: p.ongoing,
                            skillIds: (p.skills || []).map((s) => s.skillId),
                          })
                        }
                      >
                        <Edit3 size={14} />
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDeleteProject(p.projectId)}
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* Tab: Certifications */}
        {tab === 'certifications' && (
          <div className="stack">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <Award size={18} color="var(--violet-600)" />
                  <span>Add Certification</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveCertification}>
                <div className="form-group">
                  <label className="form-label">Certification Name *</label>
                  <input
                    className="form-input"
                    required
                    value={certForm.name}
                    onChange={(e) => setCertForm({ ...certForm, name: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Issuing Organization *</label>
                  <input
                    className="form-input"
                    required
                    value={certForm.issuingOrganization}
                    onChange={(e) =>
                      setCertForm({ ...certForm, issuingOrganization: e.target.value })
                    }
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Issue Date *</label>
                  <input
                    type="date"
                    className="form-input"
                    required
                    value={certForm.issueDate}
                    onChange={(e) => setCertForm({ ...certForm, issueDate: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">
                    Expiration Date {certForm.doesNotExpire ? '(disabled)' : '*'}
                  </label>
                  <input
                    type="date"
                    className="form-input"
                    disabled={certForm.doesNotExpire}
                    required={!certForm.doesNotExpire}
                    value={certForm.doesNotExpire ? '' : certForm.expirationDate}
                    onChange={(e) => setCertForm({ ...certForm, expirationDate: e.target.value })}
                  />
                </div>
                <div className="form-group full">
                  <label className="row" style={{ cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={certForm.doesNotExpire}
                      onChange={(e) =>
                        setCertForm({
                          ...certForm,
                          doesNotExpire: e.target.checked,
                          expirationDate: e.target.checked ? '' : certForm.expirationDate,
                        })
                      }
                    />
                    <span className="form-label">This credential does not expire</span>
                  </label>
                </div>
                <div className="form-group">
                  <label className="form-label">Credential ID</label>
                  <input
                    className="form-input"
                    value={certForm.credentialId}
                    onChange={(e) => setCertForm({ ...certForm, credentialId: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Credential URL</label>
                  <input
                    className="form-input"
                    value={certForm.credentialUrl}
                    onChange={(e) => setCertForm({ ...certForm, credentialUrl: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary" disabled={!candidate}>
                    <Plus size={15} /> Add Certification
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-body stack-sm">
                {(candidate?.certifications || []).length === 0 ? (
                  <div className="muted">No certifications added yet.</div>
                ) : (
                  candidate.certifications.map((c) => (
                    <div
                      key={c.certificationId}
                      style={{
                        padding: 14,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                        display: 'flex',
                        justifyContent: 'space-between',
                      }}
                    >
                      <div>
                        <div style={{ fontWeight: 700 }}>{c.name}</div>
                        <div style={{ color: 'var(--violet-700)' }}>{c.issuingOrganization}</div>
                        <div className="muted" style={{ fontSize: 12.5 }}>
                          Issued {formatDate(c.issueDate)} •{' '}
                          {c.doesNotExpire ? 'No Expiration' : `Expires ${formatDate(c.expirationDate)}`}
                        </div>
                      </div>
                      <div className="row" style={{ alignItems: 'flex-start' }}>
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm"
                          onClick={() =>
                            setCertForm({
                              id: c.certificationId,
                              name: c.name,
                              issuingOrganization: c.issuingOrganization,
                              issueDate: c.issueDate || '',
                              expirationDate: c.expirationDate || '',
                              doesNotExpire: c.doesNotExpire,
                              credentialId: c.credentialId || '',
                              credentialUrl: c.credentialUrl || '',
                              certificateImageUrl: c.certificateImageUrl || '',
                              description: c.description || '',
                            })
                          }
                        >
                          <Edit3 size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDeleteCertification(c.certificationId)}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}

        {/* Tab: Addresses */}
        {tab === 'addresses' && (
          <div className="stack">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">
                  <MapPin size={18} color="var(--sky-600)" />
                  <span>Save Address</span>
                </h2>
              </div>
              <form className="card-body form-grid" onSubmit={handleSaveAddress}>
                <div className="form-group">
                  <label className="form-label">Address Type *</label>
                  <select
                    className="form-select"
                    value={addressForm.type}
                    onChange={(e) => setAddressForm({ ...addressForm, type: e.target.value })}
                  >
                    <option value="CURRENT">CURRENT</option>
                    <option value="PERMANENT">PERMANENT</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Address Line 1 *</label>
                  <input
                    className="form-input"
                    required
                    value={addressForm.addressLine1}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, addressLine1: e.target.value })
                    }
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Address Line 2</label>
                  <input
                    className="form-input"
                    value={addressForm.addressLine2}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, addressLine2: e.target.value })
                    }
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">City *</label>
                  <input
                    className="form-input"
                    required
                    value={addressForm.city}
                    onChange={(e) => setAddressForm({ ...addressForm, city: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">State *</label>
                  <input
                    className="form-input"
                    required
                    value={addressForm.state}
                    onChange={(e) => setAddressForm({ ...addressForm, state: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Country *</label>
                  <input
                    className="form-input"
                    required
                    value={addressForm.country}
                    onChange={(e) => setAddressForm({ ...addressForm, country: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Postal Code</label>
                  <input
                    className="form-input"
                    value={addressForm.postalCode}
                    onChange={(e) => setAddressForm({ ...addressForm, postalCode: e.target.value })}
                  />
                </div>
                <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary" disabled={!candidate}>
                    <Save size={15} /> Save Address
                  </button>
                </div>
              </form>
            </div>

            <div className="card">
              <div className="card-body stack-sm">
                {(candidate?.profile?.addresses || []).length === 0 ? (
                  <div className="muted">No addresses saved yet.</div>
                ) : (
                  candidate.profile.addresses.map((addr) => (
                    <div
                      key={addr.addressId}
                      style={{
                        padding: 14,
                        borderRadius: 10,
                        border: '1px solid var(--border-color)',
                        display: 'flex',
                        justifyContent: 'space-between',
                      }}
                    >
                      <div>
                        <span className="badge badge-sky">{addr.type}</span>
                        <div style={{ fontWeight: 600, marginTop: 6 }}>
                          {addr.addressLine1}
                          {addr.addressLine2 ? `, ${addr.addressLine2}` : ''}
                        </div>
                        <div className="muted">
                          {addr.city}, {addr.state}, {addr.country} {addr.postalCode}
                        </div>
                      </div>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDeleteAddress(addr.type)}
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
