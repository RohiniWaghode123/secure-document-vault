import axios from 'axios';

const API_BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add JWT token to every request (except auth endpoints)
api.interceptors.request.use(
  (config) => {
    // Don't add token to auth endpoints (register/login)
    const isAuthEndpoint = config.url?.includes('/auth/');
    
    if (!isAuthEndpoint) {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Auth Services
export const authService = {
  register: (username, email, password) => {
    return api.post('/auth/register', { username, email, password });
  },
  
  login: (username, password) => {
    return api.post('/auth/login', { username, password });
  },
};

// Document Services
export const documentService = {
  uploadDocument: (file, description) => {
    const formData = new FormData();
    formData.append('file', file);
    if (description) {
      formData.append('description', description);
    }
    
    return api.post('/documents/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
  
  getUserDocuments: () => {
    return api.get('/documents');
  },
  
  downloadDocument: (documentId) => {
    return api.get(`/documents/download/${documentId}`, {
      responseType: 'blob',
    });
  },
  
  deleteDocument: (documentId) => {
    return api.delete(`/documents/${documentId}`);
  },
};

export default api;






