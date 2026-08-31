import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  me: () => request.get('/auth/me'),
  updateProfile: (data) => request.put('/auth/profile', data),
  updatePassword: (data) => request.put('/auth/password', data)
}

export const equipmentApi = {
  page: (params) => request.get('/equipment', { params }),
  get: (id) => request.get(`/equipment/${id}`),
  add: (data) => request.post('/equipment', data),
  update: (id, data) => request.put(`/equipment/${id}`, data),
  remove: (id) => request.delete(`/equipment/${id}`),
  updateStatus: (id, status) => request.put(`/equipment/${id}/status`, null, { params: { status } }),
  categories: () => request.get('/categories'),
  labs: () => request.get('/laboratories')
}

export const reservationApi = {
  create: (data) => request.post('/reservation', data),
  my: () => request.get('/reservation/my'),
  pending: () => request.get('/reservation/pending'),
  approved: () => request.get('/reservation/approved'),
  cancel: (id) => request.put(`/reservation/${id}/cancel`),
  audit: (id, data) => request.put(`/reservation/${id}/audit`, data)
}

export const borrowApi = {
  borrow: (data) => request.post('/borrow', data),
  return: (id, data) => request.put(`/borrow/${id}/return`, data),
  my: () => request.get('/borrow/my'),
  all: () => request.get('/borrow')
}

export const maintenanceApi = {
  create: (data) => request.post('/maintenance', data),
  finish: (id, result) => request.put(`/maintenance/${id}/finish`, null, { params: { result } }),
  list: () => request.get('/maintenance')
}

export const adminApi = {
  dashboard: () => request.get('/admin/dashboard'),
  users: (params) => request.get('/admin/users', { params }),
  updateUserStatus: (id, status) => request.put(`/admin/users/${id}/status`, null, { params: { status } }),
  logs: () => request.get('/admin/logs'),
  addLab: (data) => request.post('/admin/labs', data),
  updateLab: (id, data) => request.put(`/admin/labs/${id}`, data)
}
