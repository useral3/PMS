<template>
  <div class="dashboard-container">
    <!-- 侧边栏 -->
    <el-aside width="240px" class="sidebar">
      <div class="sidebar-header">
        <el-avatar size="40" :src="logoUrl" />
        <h3>绩效管理系统</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409EFF"
      >
        <!-- 职工菜单 -->
        <el-menu-item index="/dashboard/daily-report">
          <el-icon><Calendar /></el-icon>
          <span>日报管理</span>
        </el-menu-item>
        
        <!-- 部门领导菜单 -->
        <el-menu-item index="/dashboard/approval">
          <el-icon><Check /></el-icon>
          <span>审批管理</span>
        </el-menu-item>
        
        <!-- HR菜单 -->
        <el-sub-menu index="hr">
          <template #title>
            <el-icon><User /></el-icon>
            <span>HR管理</span>
          </template>
          <el-menu-item index="/dashboard/process-config">
            <span>流程配置</span>
          </el-menu-item>
          <el-menu-item index="/dashboard/statistics">
            <span>数据统计</span>
          </el-menu-item>
        </el-sub-menu>
        
        <!-- 管理员菜单 -->
        <el-sub-menu index="admin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/dashboard/user-management">
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/dashboard/system-log">
            <span>系统日志</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container class="main-content">
      <!-- 顶部导航栏 -->
      <el-header height="60px" class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPage }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar size="32" :src="userAvatar" />
              <span class="username">{{ userInfo.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区域 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores'
import { ElMessage } from 'element-plus'
import { Calendar, Check, User, Setting } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const logoUrl = 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=modern%20business%20logo%20for%20performance%20management%20system%20with%20professional%20design&image_size=square'
const userAvatar = 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=professional%20user%20avatar%20portrait&image_size=square'

const activeMenu = computed(() => {
  return route.path
})

const currentPage = computed(() => {
  const path = route.path
  const pageMap = {
    '/dashboard/daily-report': '日报管理',
    '/dashboard/approval': '审批管理',
    '/dashboard/process-config': '流程配置',
    '/dashboard/statistics': '数据统计',
    '/dashboard/user-management': '用户管理',
    '/dashboard/system-log': '系统日志'
  }
  return pageMap[path] || '首页'
})

const userInfo = computed(() => {
  return userStore.userInfo || { username: '用户' }
})

const handleLogout = () => {
  userStore.clearToken()
  userStore.clearUserInfo()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(() => {
  // 检查是否已登录
  if (!userStore.token) {
    router.push('/login')
  }
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: #001529;
  color: white;
  border-right: 1px solid #e8e8e8;
}

.sidebar-header {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #1f2d3d;
  margin-bottom: 20px;
}

.sidebar-header h3 {
  margin: 0 0 0 12px;
  font-size: 16px;
  font-weight: 600;
}

.sidebar-menu {
  border-right: none;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  background-color: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  margin-left: 8px;
  font-size: 14px;
  font-weight: 500;
}

.el-main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background-color: #f5f7fa;
}
</style>