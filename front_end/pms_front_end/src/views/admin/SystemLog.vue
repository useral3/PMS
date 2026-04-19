<template>
  <div class="system-log-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统日志</span>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="操作人">
          <el-input v-model="searchForm.operator" placeholder="请输入操作人" style="width: 180px"></el-input>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.type" placeholder="选择操作类型" style="width: 120px">
            <el-option label="全部" value="" />
            <el-option label="登录" value="LOGIN" />
            <el-option label="填报" value="REPORT" />
            <el-option label="审批" value="APPROVAL" />
            <el-option label="导出" value="EXPORT" />
            <el-option label="删除" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.timeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getLogList">查询</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 日志列表 -->
      <el-table :data="logs" style="width: 100%">
        <el-table-column prop="id" label="序号" width="80" />
        <el-table-column prop="operator" label="操作人" />
        <el-table-column prop="type" label="操作类型" width="120">
          <template #default="scope">
            <el-tag :type="getLogType(scope.row.type)">{{ getLogTypeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="操作内容" />
        <el-table-column prop="ip" label="IP地址" width="150" />
        <el-table-column prop="time" label="操作时间" width="180" />
        <el-table-column prop="result" label="操作结果" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.result === 'SUCCESS' ? 'success' : 'danger'">
              {{ scope.row.result === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { systemApi } from '../../api/system'
import { ElMessage } from 'element-plus'

// 数据
const logs = ref([])
const total = ref(0)
const page = reactive({
  current: 1,
  size: 10
})

// 搜索表单
const searchForm = reactive({
  operator: '',
  type: '',
  timeRange: []
})

// 获取日志列表
const getLogList = async () => {
  try {
    const response = await systemApi.getLogList({
      ...searchForm,
      page: page.current,
      size: page.size
    })
    logs.value = response.data.list
    total.value = response.data.total
  } catch (error) {
    ElMessage.error('获取日志列表失败')
  }
}

// 获取日志类型
const getLogType = (type) => {
  const typeMap = {
    LOGIN: 'info',
    REPORT: 'warning',
    APPROVAL: 'success',
    EXPORT: 'primary',
    DELETE: 'danger'
  }
  return typeMap[type] || ''
}

// 获取日志类型文本
const getLogTypeText = (type) => {
  const textMap = {
    LOGIN: '登录',
    REPORT: '填报',
    APPROVAL: '审批',
    EXPORT: '导出',
    DELETE: '删除'
  }
  return textMap[type] || ''
}

// 分页处理
const handleSizeChange = (size) => {
  page.size = size
  getLogList()
}

const handleCurrentChange = (current) => {
  page.current = current
  getLogList()
}

onMounted(() => {
  getLogList()
})
</script>

<style scoped>
.system-log-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>