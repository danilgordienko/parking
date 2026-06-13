import api from './axios'

export const carApi = {
  // GET /api/v1/cars/ -> возвращает { cars: [...] } где cars - массив CarWithOwnerNameDto
  getAll: () => api.get('/cars/'),

  // GET /api/v1/cars/search?number=... -> возвращает CarWithOwnerNameDto (один автомобиль)
  search: (number) => api.get('/cars/search', { params: { number } }),

  // GET /api/v1/cars/{id} -> возвращает CarDto
  getById: (id) => api.get(`/cars/${id}`),

  // POST /api/v1/cars/
  create: (data) => api.post('/cars/', data),

  // PUT /api/v1/cars/{id}
  update: (id, data) => api.put(`/cars/${id}`, data),

  // DELETE /api/v1/cars/{id}
  delete: (id) => api.delete(`/cars/${id}`),
}
