import React, { useEffect, useState } from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import {
  Briefcase,
  Building2,
  FileText,
  Sparkles,
  CalendarClock,
  Bell,
  ShieldCheck,
  UserCheck,
  ClipboardList,
  LogOut,
  LogIn,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { notificationApi } from '../api/endpoints';
import { getInitials } from '../utils/formatters';

export default function Navbar() {
  const { isAuthenticated, email, role, isRecruiterRole, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    let cancelled = false;
    if (!isAuthenticated) {
      setUnreadCount(0);
      return;
    }

    const fetchUnread = () => {
      notificationApi
        .getMine()
        .then((items) => {
          if (!cancelled && Array.isArray(items)) {
            setUnreadCount(items.filter((n) => !n.read).length);
          }
        })
        .catch(() => {});
    };

    fetchUnread();
    const onRefresh = () => fetchUnread();
    window.addEventListener('talenthub:notifications-refresh', onRefresh);
    return () => {
      cancelled = true;
      window.removeEventListener('talenthub:notifications-refresh', onRefresh);
    };
  }, [isAuthenticated]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand-link">
          <div className="brand-logo">TH</div>
          <span className="brand-text">TalentHub</span>
        </Link>

        <nav className="nav-links" aria-label="Primary navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Briefcase size={18} />
            <span>Jobs</span>
          </NavLink>

          <NavLink
            to="/companies"
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
          >
            <Building2 size={18} />
            <span>Companies</span>
          </NavLink>

          <NavLink
            to="/ai-analyzer"
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
          >
            <Sparkles size={18} />
            <span>AI Match</span>
          </NavLink>

          {isAuthenticated && (
            <>
              <NavLink
                to="/candidate"
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              >
                <FileText size={18} />
                <span>Profile</span>
              </NavLink>

              <NavLink
                to="/applications"
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              >
                <ClipboardList size={18} />
                <span>Applications</span>
              </NavLink>

              <NavLink
                to="/interviews"
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              >
                <CalendarClock size={18} />
                <span>Interviews</span>
              </NavLink>

              <NavLink
                to="/recruiter"
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              >
                <UserCheck size={18} />
                <span>{isRecruiterRole ? 'Recruiter' : 'Company Hub'}</span>
              </NavLink>

              {isAdmin && (
                <NavLink
                  to="/admin"
                  className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
                >
                  <ShieldCheck size={18} />
                  <span>Admin</span>
                </NavLink>
              )}

              <NavLink
                to="/notifications"
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              >
                <div style={{ position: 'relative', display: 'inline-flex' }}>
                  <Bell size={18} />
                  {unreadCount > 0 && (
                    <span
                      style={{
                        position: 'absolute',
                        top: -5,
                        right: -7,
                        background: 'var(--violet-600)',
                        color: '#fff',
                        borderRadius: 999,
                        fontSize: 10,
                        fontWeight: 700,
                        minWidth: 16,
                        height: 16,
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        padding: '0 4px',
                      }}
                    >
                      {unreadCount > 9 ? '9+' : unreadCount}
                    </span>
                  )}
                </div>
                <span>Alerts</span>
              </NavLink>
            </>
          )}
        </nav>

        <div className="nav-actions">
          {isAuthenticated ? (
            <>
              <div
                className="row"
                style={{
                  gap: 8,
                  padding: '4px 10px 4px 4px',
                  borderRadius: 999,
                  background: 'var(--gray-100)',
                  border: '1px solid var(--border-color)',
                }}
              >
                <div
                  className="avatar"
                  style={{ width: 28, height: 28, fontSize: 11, borderWidth: 1 }}
                >
                  {getInitials(email)}
                </div>
                <div style={{ lineHeight: 1.15 }}>
                  <div style={{ fontSize: 12, fontWeight: 600, color: 'var(--gray-800)' }}>
                    {email?.split('@')[0]}
                  </div>
                  <div style={{ fontSize: 10, fontWeight: 700, color: 'var(--violet-700)' }}>
                    {role}
                  </div>
                </div>
              </div>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={handleLogout}
                title="Sign out"
              >
                <LogOut size={15} />
                <span>Sign out</span>
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-outline btn-sm">
                <LogIn size={15} />
                <span>Sign in</span>
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm">
                Join now
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
