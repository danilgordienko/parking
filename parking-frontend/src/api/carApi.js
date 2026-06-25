import api from './axios'

export const carApi = {
  getAll: (page = 0, size = 10) => api.get('/cars/', { params: { page, size } }),
  search: (number) => api.get('/cars/search', { params: { number } }),

  getById: (id) => api.get(`/cars/${id}`),
  create: (data) => api.post('/cars/', data),
  update: (id, data) => api.put(`/cars/${id}`, data),
  delete: (id) => api.delete(`/cars/${id}`),
}
