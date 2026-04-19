import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    children: [
      // 职工路由
      {
        path: 'daily-report',
        name: 'DailyReport',
        component: () => import('../views/employee/DailyReport.vue')
      },
      // 部门领导路由
      {
        path: 'approval',
        name: 'Approval',
        component: () => import('../views/manager/Approval.vue')
      },
      // HR路由
      {
        path: 'process-config',
        name: 'ProcessConfig',
        component: () => import('../views/hr/ProcessConfig.vue')
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/hr/Statistics.vue')
      },
      // 管理员路由
      {
        path: 'user-management',
        name: 'UserManagement',
        component: () => import('../views/admin/UserManagement.vue')
      },
      {
        path: 'system-log',
        name: 'SystemLog',
        component: () => import('../views/admin/SystemLog.vue')
      },
      {
        path: 'backup',
        name: 'Backup',
        component: () => import('../views/admin/Backup.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router