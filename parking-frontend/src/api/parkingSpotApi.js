import api from './axios'

export const parkingSpotApi = {
  getAll: (page = 0, size = 10) => api.get('/spots/', { params: { page, size } }),
  getAllWithStatus: (occupied, page = 0, size = 10) =>
    api.get('/spots/status', { params: { occupied, page, size } }),

  getById: (id) => api.get(`/spots/${id}`),
  create: (data) => api.post('/spots/', data),
  update: (id, data) => api.put(`/spots/${id}`, data),
  delete: (id) => api.delete(`/spots/${id}`),
}
