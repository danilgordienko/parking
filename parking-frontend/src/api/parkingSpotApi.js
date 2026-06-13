import api from './axios'

export const parkingSpotApi = {
  getAll: () => api.get('/spots/'),

  getAllWithStatus: () => api.get('/spots/status'),

  getById: (id) => api.get(`/spots/${id}`),

  create: (data) => api.post('/spots/', data),

  update: (id, data) => api.put(`/spots/${id}`, data),

  delete: (id) => api.delete(`/spots/${id}`),
}
