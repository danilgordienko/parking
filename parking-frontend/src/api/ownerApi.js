import api from './axios'

export const ownerApi = {
  getAll: () => api.get('/owners/'),

  search: (name) => api.get('/owners/search', { params: { name } }),

  getById: (id) => api.get(`/owners/${id}`),

  create: (data) => api.post('/owners/', data),

  update: (id, data) => api.put(`/owners/${id}`, data),

  delete: (id) => api.delete(`/owners/${id}`),
}
