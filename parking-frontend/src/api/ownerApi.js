import api from './axios'

export const ownerApi = {
  getAll: (page = 0, size = 10) => api.get('/owners/', { params: { page, size } }),
  search: (name) => api.get('/owners/search', { params: { name } }),

  getById: (id) => api.get(`/owners/${id}`),
  create: (data) => api.post('/owners/', data),
  update: (id, data) => api.put(`/owners/${id}`, data),
  delete: (id) => api.delete(`/owners/${id}`),
}
