import axiosClient from './axiosClient';

export const authApi = {
  register: (payload) => axiosClient.post('/auth/register', payload).then((r) => r.data),
  login: (payload) => axiosClient.post('/auth/login', payload).then((r) => r.data),
  getCurrentUserEmail: () => axiosClient.get('/users/me').then((r) => r.data),
};

export const candidateApi = {
  getMe: () => axiosClient.get('/candidates/me').then((r) => r.data),
  getById: (candidateId) => axiosClient.get(`/candidates/${candidateId}`).then((r) => r.data),
  saveProfile: (payload) => axiosClient.put('/candidates/me/profile', payload).then((r) => r.data),
  getAddresses: () => axiosClient.get('/candidates/me/addresses').then((r) => r.data),
  getAddressByType: (type) => axiosClient.get(`/candidates/me/addresses/${type}`).then((r) => r.data),
  saveAddress: (payload) => axiosClient.put('/candidates/me/addresses', payload).then((r) => r.data),
  deleteAddress: (type) => axiosClient.delete(`/candidates/me/addresses/${type}`).then((r) => r.data),
};

export const experienceApi = {
  getMine: () => axiosClient.get('/experiences/me').then((r) => r.data),
  getById: (id) => axiosClient.get(`/experiences/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/experiences', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/experiences/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/experiences/${id}`).then((r) => r.data),
};

export const educationApi = {
  getMine: () => axiosClient.get('/educations/me').then((r) => r.data),
  getById: (id) => axiosClient.get(`/educations/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/educations', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/educations/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/educations/${id}`).then((r) => r.data),
};

export const certificationApi = {
  getMine: () => axiosClient.get('/certifications/me').then((r) => r.data),
  getById: (id) => axiosClient.get(`/certifications/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/certifications', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/certifications/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/certifications/${id}`).then((r) => r.data),
};

export const skillApi = {
  getAll: () => axiosClient.get('/skills').then((r) => r.data),
  getById: (id) => axiosClient.get(`/skills/${id}`).then((r) => r.data),
  create: (name) => axiosClient.post('/skills', { name }).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/skills/${id}`).then((r) => r.data),
  getMine: () => axiosClient.get('/skills/me').then((r) => r.data),
  addToMine: (skillId) => axiosClient.post(`/skills/me/${skillId}`).then((r) => r.data),
  removeFromMine: (skillId) => axiosClient.delete(`/skills/me/${skillId}`).then((r) => r.data),
};

export const projectApi = {
  getMine: () => axiosClient.get('/projects/me').then((r) => r.data),
  getById: (id) => axiosClient.get(`/projects/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/projects', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/projects/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/projects/${id}`).then((r) => r.data),
};

export const resumeApi = {
  upload: ({ title, file, primaryResume }, onUploadProgress) => {
    const formData = new FormData();
    formData.append('title', title.trim());
    // Ensure PDF MIME type is explicitly set as application/pdf (required by ResumeServiceImpl)
    const pdfFile =
      file.type === 'application/pdf'
        ? file
        : new File([file], file.name, { type: 'application/pdf' });
    formData.append('file', pdfFile);
    formData.append('primaryResume', String(Boolean(primaryResume)));

    return axiosClient
      .post('/resumes', formData, {
        onUploadProgress,
      })
      .then((r) => r.data);
  },
  getMine: () => axiosClient.get('/resumes/me').then((r) => r.data),
  getById: (resumeId) => axiosClient.get(`/resumes/${resumeId}`).then((r) => r.data),
  downloadFileBlob: (resumeId) =>
    axiosClient
      .get(`/resumes/${resumeId}/file`, { responseType: 'blob' })
      .then((r) => r.data),
  setPrimary: (resumeId) => axiosClient.patch(`/resumes/${resumeId}/primary`).then((r) => r.data),
  remove: (resumeId) => axiosClient.delete(`/resumes/${resumeId}`).then((r) => r.data),
};

export const companyApi = {
  getActive: () => axiosClient.get('/companies').then((r) => r.data),
  getAllAdmin: () => axiosClient.get('/companies/all').then((r) => r.data),
  getById: (id) => axiosClient.get(`/companies/${id}`).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/companies/${id}`, payload).then((r) => r.data),
  updateStatus: (id, status) =>
    axiosClient.patch(`/companies/${id}/status`, null, { params: { status } }).then((r) => r.data),
};

export const companyRequestApi = {
  create: (payload) => axiosClient.post('/company-requests', payload).then((r) => r.data),
  getMine: () => axiosClient.get('/company-requests/me').then((r) => r.data),
  getPending: () => axiosClient.get('/company-requests/pending').then((r) => r.data),
  approve: (requestId) =>
    axiosClient.patch(`/company-requests/${requestId}/approve`).then((r) => r.data),
  reject: (requestId, reason) =>
    axiosClient.patch(`/company-requests/${requestId}/reject`, { reason }).then((r) => r.data),
};

export const recruiterApi = {
  joinCompany: (companyId) =>
    axiosClient.post(`/recruiters/join/${companyId}`).then((r) => r.data),
  approve: (recruiterId) =>
    axiosClient.patch(`/recruiters/${recruiterId}/approve`).then((r) => r.data),
  getMe: () => axiosClient.get('/recruiters/me').then((r) => r.data),
  getByCompany: (companyId) =>
    axiosClient.get(`/recruiters/company/${companyId}`).then((r) => r.data),
};

export const jobApi = {
  getActive: (keyword) =>
    axiosClient
      .get('/jobs', { params: keyword?.trim() ? { keyword: keyword.trim() } : {} })
      .then((r) => r.data),
  getById: (jobId) => axiosClient.get(`/jobs/${jobId}`).then((r) => r.data),
  getByCompany: (companyId) => axiosClient.get(`/jobs/company/${companyId}`).then((r) => r.data),
  getMyPosts: () => axiosClient.get('/jobs/my-posts').then((r) => r.data),
  create: (payload) => axiosClient.post('/jobs', payload).then((r) => r.data),
  update: (jobId, payload) => axiosClient.put(`/jobs/${jobId}`, payload).then((r) => r.data),
  toggleStatus: (jobId, active) =>
    axiosClient.patch(`/jobs/${jobId}/status`, null, { params: { active } }).then((r) => r.data),
  remove: (jobId) => axiosClient.delete(`/jobs/${jobId}`).then((r) => r.data),
};

export const applicationApi = {
  apply: (payload) => axiosClient.post('/applications', payload).then((r) => r.data),
  getMine: () => axiosClient.get('/applications/me').then((r) => r.data),
  getById: (applicationId) =>
    axiosClient.get(`/applications/${applicationId}`).then((r) => r.data),
  getForJob: (jobId) => axiosClient.get(`/applications/job/${jobId}`).then((r) => r.data),
  updateStage: (applicationId, payload) =>
    axiosClient.patch(`/applications/${applicationId}/stage`, payload).then((r) => r.data),
  getStages: (applicationId) =>
    axiosClient.get(`/applications/${applicationId}/stages`).then((r) => r.data),
  withdraw: (applicationId) =>
    axiosClient.patch(`/applications/${applicationId}/withdraw`).then((r) => r.data),
};

export const interviewApi = {
  schedule: (payload) => axiosClient.post('/interviews', payload).then((r) => r.data),
  reschedule: (interviewId, payload) =>
    axiosClient.put(`/interviews/${interviewId}/reschedule`, payload).then((r) => r.data),
  complete: (interviewId, feedback) =>
    axiosClient.patch(`/interviews/${interviewId}/complete`, { feedback }).then((r) => r.data),
  cancel: (interviewId, reason) =>
    axiosClient.patch(`/interviews/${interviewId}/cancel`, { reason }).then((r) => r.data),
  getById: (interviewId) => axiosClient.get(`/interviews/${interviewId}`).then((r) => r.data),
  getByApplication: (applicationId) =>
    axiosClient.get(`/interviews/application/${applicationId}`).then((r) => r.data),
  getRecruiterInterviews: () => axiosClient.get('/interviews/recruiter/me').then((r) => r.data),
  getCandidateInterviews: () => axiosClient.get('/interviews/candidate/me').then((r) => r.data),
};

export const notificationApi = {
  getMine: () => axiosClient.get('/notifications/me').then((r) => r.data),
  markAsRead: (notificationId) =>
    axiosClient.patch(`/notifications/${notificationId}/read`).then((r) => r.data),
  markAllAsRead: () =>
    axiosClient.patch('/notifications/read-all').then((r) => r.data),
};

export const aiAnalyzerApi = {
  analyzeUpload: ({ file, jobId, jobDescription }, onUploadProgress) => {
    const formData = new FormData();
    const pdfFile =
      file.type === 'application/pdf'
        ? file
        : new File([file], file.name, { type: 'application/pdf' });
    formData.append('file', pdfFile);

    if (jobId) formData.append('jobId', String(jobId));
    if (jobDescription?.trim()) formData.append('jobDescription', jobDescription.trim());

    return axiosClient
      .post('/ai/resume-analyzer/upload', formData, {
        onUploadProgress,
      })
      .then((r) => r.data);
  },
  analyzeJson: (payload) =>
    axiosClient.post('/ai/resume-analyzer/analyze', payload).then((r) => r.data),
};
