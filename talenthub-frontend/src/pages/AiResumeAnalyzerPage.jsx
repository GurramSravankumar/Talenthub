import React, { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Sparkles,
  UploadCloud,
  CheckCircle2,
  AlertTriangle,
  FileText,
  Lightbulb,
  Code2,
  Eye,
} from 'lucide-react';
import { aiAnalyzerApi, jobApi, resumeApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatFileSize, validatePdfFile } from '../utils/formatters';

export default function AiResumeAnalyzerPage() {
  const { isAuthenticated } = useAuth();
  const { showToast } = useToast();
  const [searchParams] = useSearchParams();
  const fileRef = useRef(null);

  const [mode, setMode] = useState('upload'); // 'upload' | 'saved'
  const [reportView, setReportView] = useState('visual'); // 'visual' | 'json'
  const [jobs, setJobs] = useState([]);
  const [myResumes, setMyResumes] = useState([]);

  const [jobId, setJobId] = useState(searchParams.get('jobId') || '');
  const [jobDescription, setJobDescription] = useState('');

  // Mode upload state
  const [pdfFile, setPdfFile] = useState(null);
  const [fileError, setFileError] = useState('');
  const [fileWarning, setFileWarning] = useState('');
  const [progress, setProgress] = useState(0);

  // Mode saved / text state
  const [resumeId, setResumeId] = useState('');
  const [resumeText, setResumeText] = useState('');

  const [analyzing, setAnalyzing] = useState(false);
  const [result, setResult] = useState(null);

  useEffect(() => {
    jobApi.getActive('').then(setJobs).catch(() => {});
    if (isAuthenticated) {
      resumeApi
        .getMine()
        .then((list) => {
          setMyResumes(list);
          const primary = list.find((r) => r.primaryResume) || list[0];
          if (primary) setResumeId(String(primary.resumeId));
        })
        .catch(() => {});
    }
  }, [isAuthenticated]);

  const selectedJobObj = jobs.find((j) => String(j.jobId) === String(jobId));

  const handleSelectFile = async (file) => {
    setFileError('');
    setFileWarning('');
    if (!file) {
      setPdfFile(null);
      return;
    }
    const check = await validatePdfFile(file);
    if (!check.valid) {
      setPdfFile(null);
      setFileError(check.error);
      if (fileRef.current) fileRef.current.value = '';
      return;
    }
    if (check.warning) setFileWarning(check.warning);
    setPdfFile(file);
  };

  const handleAnalyze = async (e) => {
    e.preventDefault();
    setFileError('');

    if (!jobId && !jobDescription.trim()) {
      setFileError('Please select a target job or paste a job description.');
      return;
    }

    setAnalyzing(true);
    setProgress(0);
    try {
      let data;
      if (mode === 'upload') {
        if (!pdfFile) {
          setFileError('Please select a valid PDF resume to analyze.');
          setAnalyzing(false);
          return;
        }
        data = await aiAnalyzerApi.analyzeUpload(
          {
            file: pdfFile,
            jobId: jobId ? Number(jobId) : undefined,
            jobDescription: jobDescription.trim() || undefined,
          },
          (evt) => {
            if (evt.total) setProgress(Math.round((evt.loaded * 100) / evt.total));
          }
        );
      } else {
        if (!resumeId && !resumeText.trim()) {
          setFileError('Select an uploaded resume or paste resume text.');
          setAnalyzing(false);
          return;
        }
        data = await aiAnalyzerApi.analyzeJson({
          resumeId: resumeText.trim() ? null : resumeId ? Number(resumeId) : null,
          resumeText: resumeText.trim() || null,
          jobId: jobId ? Number(jobId) : null,
          jobDescription: jobDescription.trim() || null,
        });
      }
      setResult(data);
      showToast('AI Resume analysis complete!', 'success');
    } catch (err) {
      setFileError(getApiErrorMessage(err, 'Resume analysis failed'));
    } finally {
      setAnalyzing(false);
    }
  };

  const getScoreLabel = (score) => {
    if (score >= 80) return 'Strong Match';
    if (score >= 55) return 'Moderate Match';
    return 'Needs Improvement';
  };

  return (
    <div className="page-container" style={{ maxWidth: 1080 }}>
      <div className="linkedin-two-col" style={{ gridTemplateColumns: 'minmax(0, 1fr) 420px' }}>
        {/* Left: Input Form */}
        <div className="card">
          <div className="card-header">
            <h1 className="card-title">
              <Sparkles size={19} color="var(--violet-600)" />
              <span>AI ATS Resume Analyzer</span>
            </h1>
            <span className="badge badge-sky">PDF + Text Analysis</span>
          </div>

          {!isAuthenticated ? (
            <div className="card-body stack">
              <div className="alert alert-info">
                Sign in to analyze your PDF resume against active TalentHub jobs or custom job
                descriptions.
              </div>
              <Link to="/login" className="btn btn-primary" style={{ alignSelf: 'flex-start' }}>
                Sign in to Analyze
              </Link>
            </div>
          ) : (
            <>
              <div className="tabs">
                <button
                  type="button"
                  className={`tab-btn ${mode === 'upload' ? 'active' : ''}`}
                  onClick={() => setMode('upload')}
                >
                  <UploadCloud size={15} /> Upload PDF File
                </button>
                <button
                  type="button"
                  className={`tab-btn ${mode === 'saved' ? 'active' : ''}`}
                  onClick={() => setMode('saved')}
                >
                  <FileText size={15} /> Saved Resume / Text
                </button>
              </div>

              <form className="card-body stack" onSubmit={handleAnalyze}>
                {fileError && <div className="alert alert-error">{fileError}</div>}
                {fileWarning && (
                  <div className="alert alert-warning">
                    <AlertTriangle size={16} /> <span>{fileWarning}</span>
                  </div>
                )}

                {mode === 'upload' ? (
                  <div className="form-group">
                    <label className="form-label">Select Resume PDF *</label>
                    <div className="upload-dropzone" onClick={() => fileRef.current?.click()}>
                      <input
                        ref={fileRef}
                        type="file"
                        accept="application/pdf,.pdf"
                        style={{ display: 'none' }}
                        onChange={(e) => handleSelectFile(e.target.files?.[0])}
                      />
                      <UploadCloud size={28} color="var(--violet-600)" style={{ marginBottom: 6 }} />
                      {pdfFile ? (
                        <div>
                          <strong style={{ color: 'var(--violet-800)' }}>{pdfFile.name}</strong>
                          <div className="muted" style={{ fontSize: 12 }}>
                            {formatFileSize(pdfFile.size)} • Verified PDF signature
                          </div>
                        </div>
                      ) : (
                        <div className="muted">Click to choose a genuine .pdf resume</div>
                      )}
                    </div>
                  </div>
                ) : (
                  <div className="stack">
                    {myResumes.length > 0 && (
                      <div className="form-group">
                        <label className="form-label">Use Uploaded Resume</label>
                        <select
                          className="form-select"
                          value={resumeId}
                          onChange={(e) => setResumeId(e.target.value)}
                        >
                          <option value="">-- Select uploaded resume --</option>
                          {myResumes.map((r) => (
                            <option key={r.resumeId} value={r.resumeId}>
                              {r.title} ({r.originalFileName})
                            </option>
                          ))}
                        </select>
                      </div>
                    )}
                    <div className="form-group">
                      <label className="form-label">
                        Or Paste Resume Text (overrides saved selection)
                      </label>
                      <textarea
                        className="form-textarea"
                        placeholder="Paste your resume text here..."
                        value={resumeText}
                        onChange={(e) => setResumeText(e.target.value)}
                      />
                    </div>
                  </div>
                )}

                <div className="form-group">
                  <label className="form-label">Target Active Job</label>
                  <select
                    className="form-select"
                    value={jobId}
                    onChange={(e) => setJobId(e.target.value)}
                  >
                    <option value="">-- Select a TalentHub job --</option>
                    {jobs.map((j) => (
                      <option key={j.jobId} value={j.jobId}>
                        {j.title} — {j.companyName}
                      </option>
                    ))}
                  </select>
                  {selectedJobObj && !jobDescription.trim() && (
                    <div
                      style={{
                        marginTop: 6,
                        padding: '10px 12px',
                        borderRadius: 8,
                        background: 'var(--sky-50)',
                        border: '1px solid var(--sky-200)',
                        fontSize: 12.5,
                        color: 'var(--gray-700)',
                        lineHeight: 1.5,
                      }}
                    >
                      <strong style={{ color: 'var(--sky-700)' }}>
                        Auto-using {selectedJobObj.title} job description:
                      </strong>{' '}
                      {selectedJobObj.description}
                    </div>
                  )}
                </div>

                <div className="form-group">
                  <label className="form-label">
                    Or Custom Job Description (optional override)
                  </label>
                  <textarea
                    className="form-textarea"
                    placeholder="Leave blank to use the selected job above, or paste a custom JD..."
                    value={jobDescription}
                    onChange={(e) => setJobDescription(e.target.value)}
                  />
                </div>

                {analyzing && mode === 'upload' && (
                  <div className="progress-bar-track">
                    <div className="progress-bar-fill" style={{ width: `${progress}%` }} />
                  </div>
                )}

                <button type="submit" className="btn btn-primary" disabled={analyzing}>
                  <Sparkles size={16} />
                  <span>{analyzing ? 'Analyzing Resume...' : 'Run ATS Match Analysis'}</span>
                </button>
              </form>
            </>
          )}
        </div>

        {/* Right: Structured ResumeAnalysisResponse Report */}
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Analysis Report</h2>
            {result && (
              <div className="row" style={{ gap: 6 }}>
                <span className="badge badge-violet">{result.analysisSource}</span>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() =>
                    setReportView((v) => (v === 'visual' ? 'json' : 'visual'))
                  }
                  title="Toggle structured JSON response view"
                >
                  {reportView === 'visual' ? <Code2 size={14} /> : <Eye size={14} />}
                  <span>{reportView === 'visual' ? 'JSON' : 'Visual'}</span>
                </button>
              </div>
            )}
          </div>

          {!result ? (
            <div className="empty-state">
              <Sparkles size={32} color="var(--violet-400)" style={{ marginBottom: 8 }} />
              <div style={{ fontWeight: 600 }}>Ready to score your resume</div>
              <p className="muted" style={{ margin: '6px 0 0' }}>
                Upload a PDF or pick a saved resume to view the full{' '}
                <code>ResumeAnalysisResponse</code> report.
              </p>
            </div>
          ) : reportView === 'json' ? (
            <div className="card-body">
              <pre
                style={{
                  margin: 0,
                  padding: 14,
                  borderRadius: 10,
                  background: '#0f172a',
                  color: '#e2e8f0',
                  fontSize: 12.5,
                  lineHeight: 1.55,
                  overflowX: 'auto',
                  whiteSpace: 'pre-wrap',
                }}
              >
                {JSON.stringify(
                  {
                    score: result.score,
                    summary: result.summary,
                    matchedSkills: result.matchedSkills || [],
                    missingSkills: result.missingSkills || [],
                    strengths: result.strengths || [],
                    improvementSuggestions: result.improvementSuggestions || [],
                    analysisSource: result.analysisSource,
                  },
                  null,
                  2
                )}
              </pre>
            </div>
          ) : (
            <div className="card-body stack">
              {/* Score + Summary */}
              <div
                style={{
                  padding: 18,
                  borderRadius: 14,
                  background:
                    'linear-gradient(135deg, var(--violet-600) 0%, var(--sky-500) 100%)',
                  color: '#fff',
                  textAlign: 'center',
                }}
              >
                <div className="row-between" style={{ fontSize: 11.5, opacity: 0.9 }}>
                  <span>ATS MATCH SCORE</span>
                  <span>{getScoreLabel(result.score)}</span>
                </div>
                <div style={{ fontSize: 44, fontWeight: 800, lineHeight: 1.1, margin: '6px 0' }}>
                  {result.score}%
                </div>
                <div
                  style={{
                    height: 6,
                    borderRadius: 999,
                    background: 'rgba(255,255,255,0.25)',
                    overflow: 'hidden',
                    marginBottom: 10,
                  }}
                >
                  <div
                    style={{
                      width: `${Math.min(100, Math.max(0, result.score))}%`,
                      height: '100%',
                      background: '#fff',
                    }}
                  />
                </div>
                <p style={{ margin: 0, fontSize: 13, opacity: 0.95, lineHeight: 1.45 }}>
                  {result.summary}
                </p>
              </div>

              {/* Matched Skills */}
              <div>
                <h3 style={{ margin: '0 0 8px', fontSize: 13.5, fontWeight: 700 }}>
                  <CheckCircle2
                    size={15}
                    color="#16a34a"
                    style={{ verticalAlign: 'middle', marginRight: 6 }}
                  />
                  Matched Skills ({(result.matchedSkills || []).length})
                </h3>
                <div className="row" style={{ gap: 6 }}>
                  {(result.matchedSkills || []).length === 0 ? (
                    <span className="muted">None detected</span>
                  ) : (
                    result.matchedSkills.map((s, idx) => (
                      <span key={idx} className="badge badge-green">
                        {s}
                      </span>
                    ))
                  )}
                </div>
              </div>

              {/* Missing Skills */}
              <div>
                <h3 style={{ margin: '0 0 8px', fontSize: 13.5, fontWeight: 700 }}>
                  <AlertTriangle
                    size={15}
                    color="#d97706"
                    style={{ verticalAlign: 'middle', marginRight: 6 }}
                  />
                  Missing Skills ({(result.missingSkills || []).length})
                </h3>
                <div className="row" style={{ gap: 6 }}>
                  {(result.missingSkills || []).length === 0 ? (
                    <span className="badge badge-sky">All detected role skills matched!</span>
                  ) : (
                    result.missingSkills.map((s, idx) => (
                      <span key={idx} className="badge badge-amber">
                        {s}
                      </span>
                    ))
                  )}
                </div>
              </div>

              {/* Strengths */}
              <div>
                <h3 style={{ margin: '0 0 6px', fontSize: 13.5, fontWeight: 700 }}>
                  Strengths ({(result.strengths || []).length})
                </h3>
                <ul style={{ margin: 0, paddingLeft: 18, fontSize: 13, lineHeight: 1.6 }}>
                  {(result.strengths || []).map((item, i) => (
                    <li key={i}>{item}</li>
                  ))}
                </ul>
              </div>

              {/* Improvement Suggestions */}
              <div>
                <h3 style={{ margin: '0 0 6px', fontSize: 13.5, fontWeight: 700 }}>
                  <Lightbulb
                    size={15}
                    color="var(--sky-600)"
                    style={{ verticalAlign: 'middle', marginRight: 6 }}
                  />
                  Improvement Suggestions ({(result.improvementSuggestions || []).length})
                </h3>
                <ul style={{ margin: 0, paddingLeft: 18, fontSize: 13, lineHeight: 1.6 }}>
                  {(result.improvementSuggestions || []).map((item, i) => (
                    <li key={i}>{item}</li>
                  ))}
                </ul>
              </div>

              {/* Analysis Source Footer */}
              <div
                className="row-between"
                style={{
                  paddingTop: 10,
                  borderTop: '1px solid var(--border-color)',
                  fontSize: 12,
                }}
              >
                <span className="muted">Analysis Source</span>
                <span className="badge badge-gray">{result.analysisSource}</span>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
