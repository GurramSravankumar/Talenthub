import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { UserPlus, Mail, Lock, Briefcase } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { getApiErrorMessage } from '../api/axiosClient';

const ROLES = [
  { value: 'CANDIDATE', label: 'Candidate (Job Seeker)' },
  { value: 'HR', label: 'HR / Recruiter' },
  { value: 'MANAGER', label: 'Hiring Manager' },
  { value: 'CEO', label: 'CEO / Founder' },
];

const PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^a-zA-Z0-9]).{8,100}$/;

export default function RegisterPage() {
  const { register } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('CANDIDATE');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!PASSWORD_REGEX.test(password)) {
      setError(
        'Password must be 8-100 characters and include uppercase, lowercase, a number, and a special character.'
      );
      return;
    }

    setLoading(true);
    try {
      const msg = await register({ email: email.trim(), password, role });
      showToast(typeof msg === 'string' ? msg : 'Registration successful! Please sign in.', 'success');
      navigate('/login');
    } catch (err) {
      setError(getApiErrorMessage(err, 'Registration failed'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      className="page-container"
      style={{ display: 'flex', justifyContent: 'center', paddingTop: 34 }}
    >
      <div className="card" style={{ width: '100%', maxWidth: 490 }}>
        <div
          className="profile-cover"
          style={{
            height: 92,
            display: 'flex',
            alignItems: 'center',
            padding: '0 24px',
            color: '#fff',
            gap: 12,
          }}
        >
          <div
            style={{
              width: 44,
              height: 44,
              borderRadius: 12,
              background: 'rgba(255,255,255,0.2)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <UserPlus size={22} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: 20, fontWeight: 800 }}>Join TalentHub</h1>
            <p style={{ margin: '2px 0 0', fontSize: 13, opacity: 0.92 }}>
              Build your career profile or hire top talent
            </p>
          </div>
        </div>

        <form className="card-body stack" onSubmit={handleSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="form-group">
            <label className="form-label" htmlFor="reg-email">
              Email address
            </label>
            <div style={{ position: 'relative' }}>
              <Mail
                size={16}
                style={{
                  position: 'absolute',
                  left: 12,
                  top: '50%',
                  transform: 'translateY(-50%)',
                  color: 'var(--gray-400)',
                }}
              />
              <input
                id="reg-email"
                type="email"
                required
                maxLength={254}
                className="form-input"
                style={{ paddingLeft: 36 }}
                placeholder="alex@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-password">
              Password
            </label>
            <div style={{ position: 'relative' }}>
              <Lock
                size={16}
                style={{
                  position: 'absolute',
                  left: 12,
                  top: '50%',
                  transform: 'translateY(-50%)',
                  color: 'var(--gray-400)',
                }}
              />
              <input
                id="reg-password"
                type="password"
                required
                className="form-input"
                style={{ paddingLeft: 36 }}
                placeholder="Strong password (e.g. Talent@2026)"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
            <span className="form-hint">
              Min 8 characters with uppercase, lowercase, digit, and special symbol.
            </span>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-role">
              Account role
            </label>
            <div style={{ position: 'relative' }}>
              <Briefcase
                size={16}
                style={{
                  position: 'absolute',
                  left: 12,
                  top: '50%',
                  transform: 'translateY(-50%)',
                  color: 'var(--gray-400)',
                }}
              />
              <select
                id="reg-role"
                className="form-select"
                style={{ paddingLeft: 36 }}
                value={role}
                onChange={(e) => setRole(e.target.value)}
              >
                {ROLES.map((r) => (
                  <option key={r.value} value={r.value}>
                    {r.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            <UserPlus size={16} />
            <span>{loading ? 'Creating account...' : 'Create account'}</span>
          </button>

          <div className="divider" style={{ margin: '4px 0' }} />

          <p className="muted" style={{ textAlign: 'center', margin: 0 }}>
            Already have an account?{' '}
            <Link to="/login" style={{ fontWeight: 600 }}>
              Sign in
            </Link>
          </p>
        </form>
      </div>
    </div>
  );
}
