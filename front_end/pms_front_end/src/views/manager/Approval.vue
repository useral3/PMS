<template>
  <div class="approval-container">
    <div class="page-header">
      <h2>审批管理</h2>
      <el-button type="primary" @click="refreshList" class="refresh-button">
        <el-icon><Refresh /></el-icon>
        刷新列表
      </el-button>
    </div>
    
    <!-- 待审批任务 -->
    <el-card class="approval-card">
      <template #header>
        <div class="card-header">
          <span>待审批任务</span>
          <el-badge :value="pendingTasks.length" type="danger" class="task-count" />
        </div>
      </template>
      
      <el-table :data="pendingTasks" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="提交人" width="120" />
        <el-table-column prop="dailyDate" label="日报日期" width="120" />
        <el-table-column prop="workContent" label="工作内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="approveTask(scope.row)">
              批准
            </el-button>
            <el-button size="small" type="danger" @click="rejectTask(scope.row)">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-if="pendingTasks.length === 0" class="empty-state">
        <el-empty description="暂无待审批任务" />
      </div>
    </el-card>
    
    <!-- 审批历史 -->
    <el-card class="history-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>审批历史</span>
        </div>
      </template>
      
      <div class="search-filter">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="审批状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态">
              <el-option label="全部" value="" />
              <el-option label="已批准" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="approvalHistory" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="提交人" width="120" />
        <el-table-column prop="dailyDate" label="日报日期" width="120" />
        <el-table-column prop="workContent" label="工作内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="approvalStatus" label="审批状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.approvalStatus)">
              {{ getStatusText(scope.row.approvalStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approvalTime" label="审批时间" width="180" />
        <el-table-column prop="approvalComment" label="审批意见" min-width="200" show-overflow-tooltip />
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 审批对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="提交人">
          <el-input v-model="formData.userName" disabled />
        </el-form-item>
        <el-form-item label="日报日期">
          <el-input v-model="formData.dailyDate" disabled />
        </el-form-item>
        <el-form-item label="工作内容">
          <el-input
            v-model="formData.workContent"
            type="textarea"
            :rows="4"
            disabled
          />
        </el-form-item>
        <el-form-item label="工作计划">
          <el-input
            v-model="formData.workPlan"
            type="textarea"
            :rows="3"
            disabled
          />
        </el-form-item>
        <el-form-item label="审批意见" prop="approvalComment">
          <el-input
            v-model="formData.approvalComment"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="danger" @click="submitApproval('rejected')">拒绝</el-button>
          <el-button type="primary" @click="submitApproval('approved')">批准</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { approvalApi } from '../../api/approval'

// 审批数据
const pendingTasks = ref([])
const approvalHistory = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogTitle = ref('审批任务')
const formRef = ref(null)

const searchForm = reactive({
  dateRange: [],
  status: ''
})

const formData = reactive({
  id: '',
  userName: '',
  dailyDate: '',
  workContent: '',
  workPlan: '',
  approvalComment: ''
})

const formRules = {
  approvalComment: [
    { required: true, message: '请输入审批意见', trigger: 'blur' }
  ]
}

const getStatusType = (status) => {
  return status === 'approved' ? 'success' : 'danger'
}

const getStatusText = (status) => {
  return status === 'approved' ? '已批准' : '已拒绝'
}

// 加载待审批任务
const loadPendingTasks = async () => {
  try {
    const response = await approvalApi.getPendingList()
    if (response.code === 200) {
      pendingTasks.value = response.data
    } else {
      ElMessage.error('获取待审批任务失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 加载审批历史
const loadApprovalHistory = async () => {
  try {
    const response = await approvalApi.getHistoryList({
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    if (response.code === 200) {
      approvalHistory.value = response.data.records
      total.value = response.data.total
    } else {
      ElMessage.error('获取审批历史失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const refreshList = async () => {
  await loadPendingTasks()
  await loadApprovalHistory()
  ElMessage.success('列表已刷新')
}

const approveTask = (row) => {
  dialogTitle.value = '审批任务 - 批准'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const rejectTask = (row) => {
  dialogTitle.value = '审批任务 - 拒绝'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const submitApproval = async (status) => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await approvalApi.handleApproval({
          approvalId: formData.id,
          approvalResult: status,
          approvalOpinion: formData.approvalComment
        })
        
        ElMessage.success(status === 'approved' ? '批准成功' : '拒绝成功')
        dialogVisible.value = false
        await refreshList()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const handleSearch = async () => {
  // 搜索功能
  await loadApprovalHistory()
}

const resetSearch = () => {
  searchForm.dateRange = []
  searchForm.status = ''
  ElMessage.success('搜索条件已重置')
}

const handleSizeChange = async (size) => {
  pageSize.value = size
  await loadApprovalHistory()
}

const handleCurrentChange = async (current) => {
  currentPage.value = current
  await loadApprovalHistory()
}

onMounted(async () => {
  // 初始化数据
  await loadPendingTasks()
  await loadApprovalHistory()
})
</script>

<style scoped>
.approval-container {
  padding: 20px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.refresh-button {
  font-size: 14px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-count {
  margin-left: 10px;
}

.search-filter {
  margin-bottom: 20px;
}

.search-form {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 6px;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.dialog-footer {
  text-align: right;
}

.dialog-footer .el-button {
  margin-left: 8px;
}
</style>