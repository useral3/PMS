<template>
  <div class="daily-report-container">
    <div class="page-header">
      <h2>日报管理</h2>
      <el-button type="primary" @click="openAddForm" class="add-button">
        <el-icon><Plus /></el-icon>
        新增日报
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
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
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="" />
            <el-option label="草稿" value="draft" />
            <el-option label="已提交" value="submitted" />
            <el-option label="已审批" value="approved" />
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
    
    <!-- 日报列表 -->
    <el-card class="report-list">
      <el-table :data="dailyReports" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="dailyDate" label="日期" width="120" />
        <el-table-column prop="workContent" label="工作内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="workPlan" label="工作计划" min-width="200" show-overflow-tooltip />
        <el-table-column prop="dailyStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.dailyStatus)">
              {{ getStatusText(scope.row.dailyStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)" :disabled="scope.row.dailyStatus !== 'draft'">
              编辑
            </el-button>
            <el-button size="small" type="primary" @click="submitReport(scope.row)" :disabled="scope.row.dailyStatus !== 'draft'">
              提交
            </el-button>
            <el-button size="small" type="danger" @click="deleteReport(scope.row)" :disabled="scope.row.dailyStatus !== 'draft'">
              删除
            </el-button>
          </template>
        </el-table-column>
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
    
    <!-- 新增/编辑日报对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="日期" prop="dailyDate">
          <el-date-picker
            v-model="formData.dailyDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            :disabled="!isDraft"
          />
        </el-form-item>
        <el-form-item label="工作内容" prop="workContent">
          <el-input
            v-model="formData.workContent"
            type="textarea"
            :rows="4"
            placeholder="请输入工作内容"
          />
        </el-form-item>
        <el-form-item label="工作计划" prop="workPlan">
          <el-input
            v-model="formData.workPlan"
            type="textarea"
            :rows="3"
            placeholder="请输入明日工作计划"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveReport">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { dailyReportApi } from '../../api/dailyReport'

// 日报数据
const dailyReports = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogTitle = ref('新增日报')
const formRef = ref(null)
const isDraft = ref(true)

const searchForm = reactive({
  dateRange: [],
  status: ''
})

const formData = reactive({
  id: '',
  dailyDate: '',
  workContent: '',
  workPlan: '',
  remark: ''
})

const formRules = {
  dailyDate: [
    { required: true, message: '请选择日期', trigger: 'blur' }
  ],
  workContent: [
    { required: true, message: '请输入工作内容', trigger: 'blur' }
  ],
  workPlan: [
    { required: true, message: '请输入工作计划', trigger: 'blur' }
  ]
}

const getStatusType = (status) => {
  const typeMap = {
    draft: 'info',
    submitted: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    draft: '草稿',
    submitted: '已提交',
    approved: '已审批',
    rejected: '已拒绝'
  }
  return textMap[status] || status
}

// 加载日报列表
const loadDailyReports = async () => {
  try {
    const response = await dailyReportApi.getMyList({
      userId: 1, // 这里应该从登录信息中获取用户ID
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    if (response.code === 200) {
      dailyReports.value = response.data.records
      total.value = response.data.total
    } else {
      ElMessage.error('获取日报列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const openAddForm = () => {
  dialogTitle.value = '新增日报'
  formData.id = ''
  formData.dailyDate = new Date().toISOString().split('T')[0]
  formData.workContent = ''
  formData.workPlan = ''
  formData.remark = ''
  isDraft.value = true
  dialogVisible.value = true
}

const openEditForm = (row) => {
  dialogTitle.value = '编辑日报'
  Object.assign(formData, row)
  isDraft.value = row.dailyStatus === 'draft'
  dialogVisible.value = true
}

const saveReport = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (formData.id) {
          // 编辑
          await dailyReportApi.update(formData.id, formData)
          ElMessage.success('编辑成功')
        } else {
          // 新增
          await dailyReportApi.create(formData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadDailyReports()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const submitReport = async (row) => {
  ElMessageBox.confirm('确定要提交此日报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await dailyReportApi.submit(row.id)
      row.dailyStatus = 'submitted'
      ElMessage.success('提交成功')
    } catch (error) {
      ElMessage.error('提交失败')
    }
  }).catch(() => {})
}

const deleteReport = (row) => {
  ElMessageBox.confirm('确定要删除此日报吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(async () => {
    try {
      await dailyReportApi.delete(row.id)
      ElMessage.success('删除成功')
      await loadDailyReports()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSearch = async () => {
  // 搜索功能
  await loadDailyReports()
}

const resetSearch = () => {
  searchForm.dateRange = []
  searchForm.status = ''
  ElMessage.success('搜索条件已重置')
}

const handleSizeChange = async (size) => {
  pageSize.value = size
  await loadDailyReports()
}

const handleCurrentChange = async (current) => {
  currentPage.value = current
  await loadDailyReports()
}

onMounted(async () => {
  // 初始化数据
  await loadDailyReports()
})
</script>

<style scoped>
.daily-report-container {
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

.add-button {
  font-size: 14px;
}

.search-filter {
  margin-bottom: 20px;
}

.search-form {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.report-list {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.dialog-footer {
  text-align: right;
}
</style>