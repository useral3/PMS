<template>
  <div class="backup-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据备份</span>
          <el-button type="primary" @click="manualBackup">手动备份</el-button>
        </div>
      </template>
      
      <div class="backup-info">
        <h3>备份状态</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="上次自动备份时间">{{ lastAutoBackup }}</el-descriptions-item>
          <el-descriptions-item label="上次手动备份时间">{{ lastManualBackup }}</el-descriptions-item>
          <el-descriptions-item label="备份文件数量">{{ backupCount }}</el-descriptions-item>
          <el-descriptions-item label="备份状态">{{ backupStatus }}</el-descriptions-item>
        </el-descriptions>
        
        <h3 class="mt-4">备份文件列表</h3>
        <el-table :data="backupFiles" style="width: 100%">
          <el-table-column prop="name" label="文件名" />
          <el-table-column prop="size" label="文件大小" width="120" />
          <el-table-column prop="time" label="创建时间" width="180" />
          <el-table-column prop="type" label="备份类型" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.type === 'AUTO' ? 'info' : 'success'">
                {{ scope.row.type === 'AUTO' ? '自动' : '手动' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button type="primary" size="small" @click="downloadBackup(scope.row)">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { systemApi } from '../../api/system'
import { ElMessage } from 'element-plus'

// 备份信息
const lastAutoBackup = ref('2026-03-30 00:00:00')
const lastManualBackup = ref('2026-03-29 15:30:00')
const backupCount = ref(10)
const backupStatus = ref('正常')

// 备份文件列表
const backupFiles = ref([
  { name: 'backup_20260330_000000.sql', size: '10MB', time: '2026-03-30 00:00:00', type: 'AUTO' },
  { name: 'backup_20260329_153000.sql', size: '9.5MB', time: '2026-03-29 15:30:00', type: 'MANUAL' },
  { name: 'backup_20260329_000000.sql', size: '9.5MB', time: '2026-03-29 00:00:00', type: 'AUTO' }
])

// 手动备份
const manualBackup = async () => {
  try {
    await systemApi.backup()
    ElMessage.success('备份成功')
    // 刷新备份信息
    lastManualBackup.value = new Date().toLocaleString()
    backupCount.value++
  } catch (error) {
    ElMessage.error('备份失败')
  }
}

// 下载备份文件
const downloadBackup = (file) => {
  // 这里应该调用API下载备份文件
  ElMessage.success('下载开始')
}

onMounted(() => {
  // 这里可以从后端获取备份状态和文件列表
})
</script>

<style scoped>
.backup-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.backup-info {
  margin-top: 20px;
}

.mt-4 {
  margin-top: 20px;
}
</style>