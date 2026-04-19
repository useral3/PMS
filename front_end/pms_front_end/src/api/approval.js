import api from './index'

export const approvalApi = {
  getPendingList: (params) => api.get('/approvals/pending', { params }),
  getHistoryList: (params) => api.get('/approvals/handled', { params }),
  handleApproval: (params) => api.put(`/approvals/${params.approvalId}/handle`, {
    result: params.approvalResult,
    opinion: params.approvalOpinion
  }),
  getApprovalRecord: (dailyId) => api.get(`/approvals/record/${dailyId}`)
}