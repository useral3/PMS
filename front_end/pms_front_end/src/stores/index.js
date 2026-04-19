import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || ''
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    currentRole: (state) => state.role
  },
  actions: {
    login(userInfo) {
      this.user = userInfo
      this.token = userInfo.token
      this.role = userInfo.role
      localStorage.setItem('token', userInfo.token)
      localStorage.setItem('role', userInfo.role)
    },
    logout() {
      this.user = null
      this.token = ''
      this.role = ''
      localStorage.removeItem('token')
      localStorage.removeItem('role')
    }
  }
})

export const useDailyReportStore = defineStore('dailyReport', {
  state: () => ({
    reports: [],
    currentReport: null
  }),
  actions: {
    setReports(reports) {
      this.reports = reports
    },
    setCurrentReport(report) {
      this.currentReport = report
    }
  }
})