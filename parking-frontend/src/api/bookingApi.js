import api from './axios'

export const bookingApi = {
  getAll: (page = 0, size = 10) => api.get('/bookings/', { params: { page, size } }),
  search: (params) => api.get('/bookings/search', { params }),
  create: (data) => api.post('/bookings/', data),
  release: (id) => api.patch(`/bookings/${id}/release`),
  pay: (id) => api.patch(`/bookings/${id}/pay`),
}
