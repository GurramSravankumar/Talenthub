import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/endpoints';

const AuthContext = createContext(null);

function parseJwtPayload(token) {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('talenthub_token'));
  const [role, setRole] = useState(() => localStorage.getItem('talenthub_role'));
  const [email, setEmail] = useState(() => localStorage.getItem('talenthub_email'));

  const logout = () => {
    localStorage.removeItem('talenthub_token');
    localStorage.removeItem('talenthub_role');
    localStorage.removeItem('talenthub_email');
    setToken(null);
    setRole(null);
    setEmail(null);
  };

  useEffect(() => {
    const handleUnauthorized = () => logout();
    window.addEventListener('talenthub:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('talenthub:unauthorized', handleUnauthorized);
  }, []);

  useEffect(() => {
    if (token && !email) {
      const payload = parseJwtPayload(token);
      if (payload?.sub) {
        localStorage.setItem('talenthub_email', payload.sub);
        setEmail(payload.sub);
      } else {
        authApi
          .getCurrentUserEmail()
          .then((userEmail) => {
            if (userEmail) {
              localStorage.setItem('talenthub_email', userEmail);
              setEmail(userEmail);
            }
          })
          .catch(() => {});
      }
    }
  }, [token, email]);

  const login = async ({ email: userEmail, password }) => {
    const data = await authApi.login({ email: userEmail, password });
    const jwtPayload = parseJwtPayload(data.accessToken);
    const resolvedEmail = jwtPayload?.sub || userEmail;

    localStorage.setItem('talenthub_token', data.accessToken);
    localStorage.setItem('talenthub_role', data.role);
    localStorage.setItem('talenthub_email', resolvedEmail);

    setToken(data.accessToken);
    setRole(data.role);
    setEmail(resolvedEmail);
    return data;
  };

  const register = async (payload) => {
    return authApi.register(payload);
  };

  const isAuthenticated = Boolean(token);
  const isCandidate = role === 'CANDIDATE';
  const isRecruiterRole = ['HR', 'MANAGER', 'CEO', 'ADMIN'].includes(role);
  const isAdmin = role === 'ADMIN';

  return (
    <AuthContext.Provider
      value={{
        token,
        role,
        email,
        isAuthenticated,
        isCandidate,
        isRecruiterRole,
        isAdmin,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
