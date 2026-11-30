import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

// Helper to attach HTTP Basic Auth header when logged in
export const setAuthCredentials = (email, password) => {
  if (email && password) {
    const token = btoa(`${email}:${password}`);
    api.defaults.headers.common['Authorization'] = `Basic ${token}`;
  } else {
    delete api.defaults.headers.common['Authorization'];
  }
};

// Auth
export const registerUser = (data) => api.post('/auth/register', data);
export const loginUser = (email, password) => {
  const token = btoa(`${email}:${password}`);
  return api.post('/auth/login', {}, {
    headers: { Authorization: `Basic ${token}` },
  });
};

// Classes (Req 5 & Schedule)
export const getClasses = (title = '') =>
  api.get('/classes', { params: title ? { title } : {} });
export const createClass = (data) => api.post('/classes', data);
export const updateClass = (id, data) => api.put(`/classes/${id}`, data);
export const deleteClass = (id) => api.delete(`/classes/${id}`);

// Registrations & Roster (Req 1, 2, 3)
export const registerForClass = (memberId, classId) =>
  api.post('/registrations', { memberId, classId });
export const cancelRegistration = (registrationId) =>
  api.patch(`/registrations/${registrationId}/cancel`);
export const getMemberRegistrations = (memberId) =>
  api.get(`/registrations/member/${memberId}`);
export const getClassRoster = (classId) =>
  api.get(`/classes/${classId}/registrations`);

// Manager Reports (Req 4)
export const getMonthlyRevenue = (year, month) =>
  api.get('/reports/revenue', { params: { year, month } });

export default api;