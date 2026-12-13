import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

const axiosClient = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
});

axiosClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('talenthub_token');
    if (token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${token}`;
    }

    // Critical for multipart/form-data (resume PDF upload & AI analyzer upload):
    // Let the browser/Axios automatically set Content-Type with the multipart boundary.
    if (config.data instanceof FormData && config.headers) {
      delete config.headers['Content-Type'];
    }

    return config;
  },
  (error) => Promise.reject(error)
);

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const url = error.config?.url || '';
      if (!url.includes('/auth/login') && !url.includes('/auth/register')) {
        localStorage.removeItem('talenthub_token');
        localStorage.removeItem('talenthub_role');
        localStorage.removeItem('talenthub_email');
        window.dispatchEvent(new Event('talenthub:unauthorized'));
      }
    }
    return Promise.reject(error);
  }
);

export function getApiErrorMessage(err, fallback = 'Something went wrong. Please try again.') {
  if (!err) return fallback;
  const data = err.response?.data;
  if (typeof data === 'string' && data.trim()) {
    return data;
  }
  if (data && typeof data === 'object') {
    if (data.message) return data.message;
    if (data.error) return data.error;
  }
  if (err.response?.status === 413) {
    return 'File is too large for server upload limits. Please upload a smaller PDF.';
  }
  if (err.code === 'ERR_NETWORK') {
    return 'Cannot reach the TalentHub backend server on http://localhost:8080.';
  }
  return err.message || fallback;
}

export default axiosClient;
