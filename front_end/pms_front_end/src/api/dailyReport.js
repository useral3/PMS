import api from './index'

export const dailyReportApi = {
  create: (data) => api.post('/daily-reports', data),
  update: (id, data) => api.put(`/daily-reports/${id}`, data),
  delete: (id) => api.delete(`/daily-reports/${id}`),
  getById: (id) => api.get(`/daily-reports/${id}`),
  getMyList: (params) => api.get('/daily-reports/my-list', { params }),
  getDeptList: (params) => api.get('/daily-reports/dept-list', { params }),
  submit: (id) => api.put(`/daily-reports/${id}/submit`),
  uploadAttachment: (id, data) => api.put(`/daily-reports/${id}/attachment`, data)
}