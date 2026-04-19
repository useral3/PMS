import api from './index'

export const systemApi = {
  getLogList: (params) => api.get('/logs', { params }),
  backup: () => api.post('/system/backup'),
  getSettings: () => api.get('/system/settings'),
  updateSettings: (data) => api.put('/system/settings', data)
}

export const statisticsApi = {
  getStatistics: (params) => {
    if (params.statisticsType === 'personal') {
      return api.get('/statistics/daily-stat', { params: {
        userId: params.userId,
        startDate: params.startDate,
        endDate: params.endDate
      }})
    } else if (params.statisticsType === 'department') {
      return api.get('/statistics/dept-stat', { params: {
        deptName: params.department,
        startDate: params.startDate,
        endDate: params.endDate
      }})
    } else {
      return api.get('/statistics/company-stat', { params: {
        startDate: params.startDate,
        endDate: params.endDate
      }})
    }
  },
  getDetailData: (params) => {
    // 这里需要根据实际后端接口调整
    if (params.statisticsType === 'personal') {
      return api.get('/statistics/daily-stat', { params: {
        userId: params.userId,
        startDate: params.startDate,
        endDate: params.endDate
      }})
    } else if (params.statisticsType === 'department') {
      return api.get('/statistics/dept-stat', { params: {
        deptName: params.department,
        startDate: params.startDate,
        endDate: params.endDate
      }})
    } else {
      return api.get('/statistics/company-stat', { params: {
        startDate: params.startDate,
        endDate: params.endDate
      }})
    }
  },
  exportExcel: (params) => api.get('/statistics/export', { params, responseType: 'blob' })
}