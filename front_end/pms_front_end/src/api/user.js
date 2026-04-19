import api from './index'

export const userApi = {
  create: (data) => api.post('/user', data),
  update: (id, data) => api.put(`/user/${id}`, data),
  delete: (id) => api.delete(`/user/${id}`),
  getList: (params) => api.get('/user/list', { params }),
  getById: (id) => api.get(`/user/${id}`),
  import: (data) => api.post('/user/import', data),
  changePassword: (data) => api.post('/user/change-password', data)
}