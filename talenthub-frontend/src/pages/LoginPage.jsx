import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { LogIn, Mail, Lock, Sparkles } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { getApiErrorMessage } from '../api/axiosClient';

export default function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from || '/';

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await login({ email: email.trim(), password });
      showToast(`Signed in as ${res.role}`, 'success');
      if (res.role === 'ADMIN') {
        navigate('/admin');
      } else if (['HR', 'MANAGER', 'CEO'].includes(res.role)) {
        navigate('/recruiter');
      } else {
        navigate(from);
      }
    } catch (err) {
      setError(getApiErrorMessage(err, 'Invalid email or password'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      className="page-container"
      style={{ display: 'flex', justifyContent: 'center', paddingTop: 42 }}
    >
      <div className="card" style={{ width: '100%', maxWidth: 460 }}>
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
            <Sparkles size={22} />
          </div>
          <div>
            <h1 style={{ margin: 0, fontSize: 20, fontWeight: 800 }}>Welcome back</h1>
            <p style={{ margin: '2px 0 0', fontSize: 13, opacity: 0.92 }}>
              Sign in to TalentHub to manage jobs, resumes & interviews
            </p>
          </div>
        </div>

        <form className="card-body stack" onSubmit={handleSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="form-group">
            <label className="form-label" htmlFor="login-email">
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
                id="login-email"
                type="email"
                required
                className="form-input"
                style={{ paddingLeft: 36 }}
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="login-password">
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
                id="login-password"
                type="password"
                required
                className="form-input"
                style={{ paddingLeft: 36 }}
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            <LogIn size={16} />
            <span>{loading ? 'Signing in...' : 'Sign in'}</span>
          </button>

          <div className="divider" style={{ margin: '4px 0' }} />

          <p className="muted" style={{ textAlign: 'center', margin: 0 }}>
            New to TalentHub?{' '}
            <Link to="/register" style={{ fontWeight: 600 }}>
              Create an account
            </Link>
          </p>
        </form>
      </div>
    </div>
  );
}
