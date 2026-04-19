<template>
  <div class="statistics-container">
    <div class="page-header">
      <h2>数据统计</h2>
      <el-button type="primary" @click="exportExcel" class="export-button">
        <el-icon><Download /></el-icon>
        导出报表
      </el-button>
    </div>
    
    <!-- 统计筛选 -->
    <div class="filter-section">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="统计类型">
          <el-select v-model="filterForm.statisticsType" placeholder="请选择统计类型" @change="handleStatisticsTypeChange">
            <el-option label="个人统计" value="personal" />
            <el-option label="部门统计" value="department" />
            <el-option label="公司统计" value="company" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item v-if="filterForm.statisticsType === 'department'">
          <el-select v-model="filterForm.department" placeholder="请选择部门">
            <el-option label="全部部门" value="" />
            <el-option label="技术部" value="tech" />
            <el-option label="市场部" value="market" />
            <el-option label="人力资源部" value="hr" />
            <el-option label="财务部" value="finance" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="filterForm.statisticsType === 'personal'">
          <el-select v-model="filterForm.userId" placeholder="请选择员工">
            <el-option label="全部员工" value="" />
            <el-option label="张三" value="1" />
            <el-option label="李四" value="2" />
            <el-option label="王五" value="3" />
            <el-option label="赵六" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>日报总数</span>
          </div>
        </template>
        <div class="stat-value">{{ statsData.totalReports }}</div>
        <div class="stat-desc">总提交日报数量</div>
      </el-card>
      <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>已审批</span>
          </div>
        </template>
        <div class="stat-value">{{ statsData.approvedReports }}</div>
        <div class="stat-desc">已审批通过的日报</div>
      </el-card>
      <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>未审批</span>
          </div>
        </template>
        <div class="stat-value">{{ statsData.pendingReports }}</div>
        <div class="stat-desc">待审批的日报</div>
      </el-card>
      <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>审批通过率</span>
          </div>
        </template>
        <div class="stat-value">{{ statsData.approvalRate }}%</div>
        <div class="stat-desc">审批通过的比例</div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>日报提交趋势</span>
        </div>
      </template>
      <div class="chart-container">
        <!-- 这里可以集成ECharts等图表库 -->
        <div class="chart-placeholder">
          <el-empty description="图表数据加载中..." />
        </div>
      </div>
    </el-card>
    
    <!-- 详细数据表格 -->
    <el-card class="data-table-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>详细数据</span>
        </div>
      </template>
      <el-table :data="detailData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column v-if="filterForm.statisticsType === 'personal'" prop="userName" label="员工姓名" width="120" />
        <el-table-column v-if="filterForm.statisticsType === 'department'" prop="department" label="部门" width="120" />
        <el-table-column prop="reportCount" label="日报数量" width="100" />
        <el-table-column prop="approvedCount" label="已审批" width="100" />
        <el-table-column prop="pendingCount" label="未审批" width="100" />
        <el-table-column prop="approvalRate" label="通过率" width="100">
          <template #default="scope">
            <el-progress :percentage="scope.row.approvalRate" :format="() => `${scope.row.approvalRate}%`" :stroke-width="8" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Search } from '@element-plus/icons-vue'
import { statisticsApi } from '../../api/system'

const filterForm = reactive({
  statisticsType: 'personal',
  dateRange: [],
  department: '',
  userId: ''
})

// 统计数据
const statsData = ref({
  totalReports: 0,
  approvedReports: 0,
  pendingReports: 0,
  approvalRate: 0
})

// 详细数据
const detailData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 加载统计数据
const loadStatisticsData = async () => {
  try {
    const response = await statisticsApi.getStatistics({
      statisticsType: filterForm.statisticsType,
      startDate: filterForm.dateRange[0] || '',
      endDate: filterForm.dateRange[1] || '',
      department: filterForm.department,
      userId: filterForm.userId
    })
    if (response.code === 200) {
      statsData.value = response.data
    } else {
      ElMessage.error('获取统计数据失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 加载详细数据
const loadDetailData = async () => {
  try {
    const response = await statisticsApi.getDetailData({
      statisticsType: filterForm.statisticsType,
      startDate: filterForm.dateRange[0] || '',
      endDate: filterForm.dateRange[1] || '',
      department: filterForm.department,
      userId: filterForm.userId,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    if (response.code === 200) {
      detailData.value = response.data.records
      total.value = response.data.total
    } else {
      ElMessage.error('获取详细数据失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const handleStatisticsTypeChange = () => {
  // 重置相关筛选条件
  if (filterForm.statisticsType !== 'department') {
    filterForm.department = ''
  }
  if (filterForm.statisticsType !== 'personal') {
    filterForm.userId = ''
  }
  // 重新加载数据
  loadStatisticsData()
  loadDetailData()
}

const handleSearch = async () => {
  await loadStatisticsData()
  await loadDetailData()
  ElMessage.success('数据已更新')
}

const resetFilter = async () => {
  filterForm.dateRange = []
  filterForm.department = ''
  filterForm.userId = ''
  await loadStatisticsData()
  await loadDetailData()
  ElMessage.success('筛选条件已重置')
}

const exportExcel = async () => {
  try {
    await statisticsApi.exportExcel({
      statisticsType: filterForm.statisticsType,
      startDate: filterForm.dateRange[0] || '',
      endDate: filterForm.dateRange[1] || '',
      department: filterForm.department,
      userId: filterForm.userId
    })
    ElMessage.success('报表导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleSizeChange = async (size) => {
  pageSize.value = size
  await loadDetailData()
}

const handleCurrentChange = async (current) => {
  currentPage.value = current
  await loadDetailData()
}

onMounted(async () => {
  // 初始化数据
  await loadStatisticsData()
  await loadDetailData()
})
</script>

<style scoped>
.statistics-container {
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

.export-button {
  font-size: 14px;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-form {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  overflow: hidden;
}

.card-header {
  font-size: 14px;
  font-weight: 500;
  color: #666;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #409EFF;
  margin: 10px 0;
}

.stat-desc {
  font-size: 12px;
  color: #999;
}

.chart-card {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.chart-container {
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.data-table-card {
  border-radius: 8px;
  overflow: hidden;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>