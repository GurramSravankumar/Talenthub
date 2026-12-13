import React, { useEffect, useRef, useState } from 'react';
import {
  FileText,
  UploadCloud,
  Star,
  Download,
  Eye,
  Trash2,
  CheckCircle2,
  AlertTriangle,
  X,
} from 'lucide-react';
import { resumeApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import { formatDateTime, formatFileSize, validatePdfFile } from '../utils/formatters';

export default function ResumeManager({ hasProfile, resumes, onResumesChange }) {
  const { showToast } = useToast();
  const fileInputRef = useRef(null);

  const [title, setTitle] = useState('');
  const [selectedFile, setSelectedFile] = useState(null);
  const [primaryResume, setPrimaryResume] = useState(false);
  const [dragActive, setDragActive] = useState(false);
  const [fileError, setFileError] = useState('');
  const [fileWarning, setFileWarning] = useState('');
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);

  // Authenticated PDF Preview Modal state
  const [previewDoc, setPreviewDoc] = useState(null); // { title, url }
  const [loadingPreviewId, setLoadingPreviewId] = useState(null);

  useEffect(() => {
    return () => {
      if (previewDoc?.url) {
        URL.revokeObjectURL(previewDoc.url);
      }
    };
  }, [previewDoc]);

  const handleFileSelection = async (file) => {
    setFileError('');
    setFileWarning('');
    if (!file) {
      setSelectedFile(null);
      return;
    }

    const result = await validatePdfFile(file);
    if (!result.valid) {
      setSelectedFile(null);
      setFileError(result.error);
      if (fileInputRef.current) fileInputRef.current.value = '';
      return;
    }

    if (result.warning) {
      setFileWarning(result.warning);
    }

    setSelectedFile(file);
    if (!title.trim()) {
      const cleanName = file.name.replace(/\.pdf$/i, '').slice(0, 180);
      setTitle(cleanName);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    const file = e.dataTransfer?.files?.[0];
    if (file) handleFileSelection(file);
  };

  const handleUploadSubmit = async (e) => {
    e.preventDefault();
    setFileError('');

    if (!hasProfile) {
      setFileError('Please save your basic Candidate Profile first before uploading a resume.');
      return;
    }

    if (!selectedFile) {
      setFileError('Please select a valid PDF resume file.');
      return;
    }

    if (!title.trim()) {
      setFileError('Resume title is mandatory.');
      return;
    }

    setUploading(true);
    setUploadProgress(0);
    try {
      const uploaded = await resumeApi.upload(
        {
          title: title.trim(),
          file: selectedFile,
          primaryResume,
        },
        (progressEvent) => {
          if (progressEvent.total) {
            setUploadProgress(Math.round((progressEvent.loaded * 100) / progressEvent.total));
          }
        }
      );

      showToast(`Uploaded "${uploaded.title}" successfully!`, 'success');
      setTitle('');
      setSelectedFile(null);
      setPrimaryResume(false);
      setFileWarning('');
      setUploadProgress(0);
      if (fileInputRef.current) fileInputRef.current.value = '';

      const fresh = await resumeApi.getMine();
      onResumesChange(fresh);
    } catch (err) {
      setFileError(getApiErrorMessage(err, 'Resume upload failed'));
    } finally {
      setUploading(false);
    }
  };

  const handlePreview = async (resume) => {
    setLoadingPreviewId(resume.resumeId);
    try {
      const blob = await resumeApi.downloadFileBlob(resume.resumeId);
      const pdfBlob = new Blob([blob], { type: 'application/pdf' });
      const objectUrl = URL.createObjectURL(pdfBlob);
      if (previewDoc?.url) URL.revokeObjectURL(previewDoc.url);
      setPreviewDoc({ title: resume.title, url: objectUrl, fileName: resume.originalFileName });
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to load PDF preview'), 'error');
    } finally {
      setLoadingPreviewId(null);
    }
  };

  const handleDownload = async (resume) => {
    try {
      const blob = await resumeApi.downloadFileBlob(resume.resumeId);
      const pdfBlob = new Blob([blob], { type: 'application/pdf' });
      const url = URL.createObjectURL(pdfBlob);
      const a = document.createElement('a');
      a.href = url;
      a.download = resume.originalFileName || `${resume.title}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Failed to download PDF'), 'error');
    }
  };

  const handleSetPrimary = async (resumeId) => {
    try {
      await resumeApi.setPrimary(resumeId);
      const fresh = await resumeApi.getMine();
      onResumesChange(fresh);
      showToast('Primary resume updated', 'success');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not set primary resume'), 'error');
    }
  };

  const handleDelete = async (resumeId) => {
    try {
      await resumeApi.remove(resumeId);
      const fresh = await resumeApi.getMine();
      onResumesChange(fresh);
      showToast('Resume deleted', 'info');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not delete resume'), 'error');
    }
  };

  const closePreview = () => {
    if (previewDoc?.url) URL.revokeObjectURL(previewDoc.url);
    setPreviewDoc(null);
  };

  return (
    <div className="stack">
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">
            <UploadCloud size={18} color="var(--violet-600)" />
            <span>Upload Resume (PDF Only)</span>
          </h2>
          <span className="badge badge-sky">Multipart PDF Upload</span>
        </div>

        <form className="card-body stack" onSubmit={handleUploadSubmit}>
          {!hasProfile && (
            <div className="alert alert-warning">
              <AlertTriangle size={18} style={{ flexShrink: 0 }} />
              <span>
                Save your Candidate Profile details above first — TalentHub links resumes to your
                candidate profile.
              </span>
            </div>
          )}

          {fileError && <div className="alert alert-error">{fileError}</div>}
          {fileWarning && (
            <div className="alert alert-warning">
              <AlertTriangle size={18} style={{ flexShrink: 0 }} />
              <span>{fileWarning}</span>
            </div>
          )}

          <div
            className={`upload-dropzone ${dragActive ? 'drag-active' : ''}`}
            onClick={() => fileInputRef.current?.click()}
            onDragOver={(e) => {
              e.preventDefault();
              setDragActive(true);
            }}
            onDragLeave={() => setDragActive(false)}
            onDrop={handleDrop}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept="application/pdf,.pdf"
              style={{ display: 'none' }}
              onChange={(e) => handleFileSelection(e.target.files?.[0])}
            />
            <UploadCloud size={34} color="var(--violet-600)" style={{ marginBottom: 8 }} />
            {selectedFile ? (
              <div>
                <div style={{ fontWeight: 700, color: 'var(--violet-800)' }}>
                  {selectedFile.name}
                </div>
                <div className="muted" style={{ fontSize: 12.5, marginTop: 4 }}>
                  {formatFileSize(selectedFile.size)} • Verified PDF signature
                </div>
              </div>
            ) : (
              <div>
                <div style={{ fontWeight: 700, color: 'var(--gray-800)' }}>
                  Drag & drop your PDF resume here, or click to browse
                </div>
                <div className="muted" style={{ fontSize: 12.5, marginTop: 4 }}>
                  Strictly accepts genuine <code>.pdf</code> files (<code>application/pdf</code>)
                </div>
              </div>
            )}
          </div>

          <div className="form-grid">
            <div className="form-group">
              <label className="form-label" htmlFor="resume-title">
                Resume Title *
              </label>
              <input
                id="resume-title"
                className="form-input"
                required
                maxLength={200}
                placeholder="e.g. Senior Java Backend Resume 2026"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
              />
            </div>

            <div className="form-group" style={{ justifyContent: 'flex-end' }}>
              <label
                className="row"
                style={{
                  cursor: 'pointer',
                  padding: '10px 12px',
                  border: '1px solid var(--border-color)',
                  borderRadius: 8,
                  background: 'var(--gray-50)',
                }}
              >
                <input
                  type="checkbox"
                  checked={primaryResume}
                  onChange={(e) => setPrimaryResume(e.target.checked)}
                />
                <span style={{ fontSize: 13.5, fontWeight: 600 }}>
                  Set as primary resume for job applications
                </span>
              </label>
            </div>
          </div>

          {uploading && (
            <div className="stack-sm">
              <div className="row-between" style={{ fontSize: 12.5 }}>
                <span>Uploading PDF to TalentHub storage...</span>
                <strong>{uploadProgress}%</strong>
              </div>
              <div className="progress-bar-track">
                <div className="progress-bar-fill" style={{ width: `${uploadProgress}%` }} />
              </div>
            </div>
          )}

          <div className="row" style={{ justifyContent: 'flex-end' }}>
            <button
              type="submit"
              className="btn btn-primary"
              disabled={uploading || !selectedFile || !hasProfile}
            >
              <UploadCloud size={16} />
              <span>{uploading ? 'Uploading...' : 'Upload PDF Resume'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* Saved Resumes List */}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">
            <FileText size={18} color="var(--sky-600)" />
            <span>My Uploaded Resumes ({resumes.length})</span>
          </h3>
        </div>

        {resumes.length === 0 ? (
          <div className="empty-state">
            No resumes uploaded yet. Upload your first PDF resume above to apply for jobs.
          </div>
        ) : (
          <div>
            {resumes.map((r) => (
              <div
                key={r.resumeId}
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
                <div className="row" style={{ gap: 12 }}>
                  <div
                    style={{
                      width: 42,
                      height: 42,
                      borderRadius: 10,
                      background: r.primaryResume ? 'var(--violet-100)' : 'var(--sky-100)',
                      color: r.primaryResume ? 'var(--violet-700)' : 'var(--sky-700)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                    }}
                  >
                    <FileText size={20} />
                  </div>
                  <div>
                    <div className="row" style={{ gap: 8 }}>
                      <strong style={{ fontSize: 15 }}>{r.title}</strong>
                      {r.primaryResume && (
                        <span className="badge badge-violet">
                          <CheckCircle2 size={12} /> Primary
                        </span>
                      )}
                    </div>
                    <div className="muted" style={{ fontSize: 12.5, marginTop: 2 }}>
                      {r.originalFileName} • {formatFileSize(r.fileSize)} • Uploaded{' '}
                      {formatDateTime(r.createdAt)}
                    </div>
                  </div>
                </div>

                <div className="row" style={{ gap: 8 }}>
                  <button
                    type="button"
                    className="btn btn-outline-sky btn-sm"
                    onClick={() => handlePreview(r)}
                    disabled={loadingPreviewId === r.resumeId}
                  >
                    <Eye size={14} />
                    <span>{loadingPreviewId === r.resumeId ? 'Loading...' : 'Preview'}</span>
                  </button>

                  <button
                    type="button"
                    className="btn btn-ghost btn-sm"
                    onClick={() => handleDownload(r)}
                  >
                    <Download size={14} />
                    <span>Download</span>
                  </button>

                  {!r.primaryResume && (
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => handleSetPrimary(r.resumeId)}
                    >
                      <Star size={14} />
                      <span>Make Primary</span>
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    onClick={() => handleDelete(r.resumeId)}
                  >
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Embedded Authenticated PDF Viewer Modal */}
      {previewDoc && (
        <div className="modal-backdrop" onClick={closePreview}>
          <div className="modal-content modal-xl" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <h3 style={{ margin: 0, fontSize: 16 }}>{previewDoc.title}</h3>
                <div className="muted" style={{ fontSize: 12 }}>
                  {previewDoc.fileName}
                </div>
              </div>
              <button type="button" className="btn btn-ghost btn-sm" onClick={closePreview}>
                <X size={16} /> Close
              </button>
            </div>
            <div style={{ flex: 1, background: '#1f2937' }}>
              <iframe
                src={previewDoc.url}
                title={previewDoc.title}
                style={{ width: '100%', height: '100%', border: 'none' }}
              />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
