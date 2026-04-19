<template>
  <div class="user-management-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="openAddForm" class="add-button">
        <el-icon><Plus /></el-icon>
        新增用户
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.department" placeholder="请选择部门">
            <el-option label="全部部门" value="" />
            <el-option label="技术部" value="tech" />
            <el-option label="市场部" value="market" />
            <el-option label="人力资源部" value="hr" />
            <el-option label="财务部" value="finance" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="" />
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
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
    
    <!-- 用户列表 -->
    <el-card class="user-list">
      <el-table :data="users" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userAccount" label="账号" width="120" />
        <el-table-column prop="userName" label="姓名" width="120" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="roleName" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="getRoleType(scope.row.roleId)">
              {{ scope.row.roleName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userStatus" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.userStatus"
              active-value="1"
              inactive-value="0"
              @change="updateUserStatus(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row)">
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
    
    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="账号" prop="userAccount">
          <el-input v-model="formData.userAccount" placeholder="请输入账号" :disabled="!isAdd" />
        </el-form-item>
        <el-form-item label="密码" prop="userPassword">
          <el-input v-model="formData.userPassword" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="userName">
          <el-input v-model="formData.userName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="部门" prop="deptName">
          <el-select v-model="formData.deptName" placeholder="请选择部门">
            <el-option label="技术部" value="技术部" />
            <el-option label="市场部" value="市场部" />
            <el-option label="人力资源部" value="人力资源部" />
            <el-option label="财务部" value="财务部" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="formData.roleId" placeholder="请选择角色">
            <el-option label="普通员工" value="1" />
            <el-option label="部门领导" value="2" />
            <el-option label="HR" value="3" />
            <el-option label="管理员" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="userStatus">
          <el-switch v-model="formData.userStatus" active-value="1" inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveUser">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { userApi } from '../../api/user'

// 用户数据
const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref(null)
const isAdd = ref(true)

const searchForm = reactive({
  username: '',
  department: '',
  status: ''
})

const formData = reactive({
  id: '',
  userAccount: '',
  userPassword: '',
  userName: '',
  deptName: '',
  roleId: '',
  userStatus: '1'
})

const formRules = {
  userAccount: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  userName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  deptName: [
    { required: true, message: '请选择部门', trigger: 'blur' }
  ],
  roleId: [
    { required: true, message: '请选择角色', trigger: 'blur' }
  ]
}

const getRoleType = (roleId) => {
  const typeMap = {
    1: 'info',
    2: 'warning',
    3: 'primary',
    4: 'danger'
  }
  return typeMap[roleId] || 'info'
}

const getRoleName = (roleId) => {
  const roleMap = {
    '1': '普通员工',
    '2': '部门领导',
    '3': 'HR',
    '4': '管理员'
  }
  return roleMap[roleId] || '普通员工'
}

// 加载用户列表
const loadUsers = async () => {
  try {
    const response = await userApi.getList({
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    if (response.code === 200) {
      users.value = response.data.records.map(user => ({
        ...user,
        roleName: getRoleName(user.roleId)
      }))
      total.value = response.data.total
    } else {
      ElMessage.error('获取用户列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const openAddForm = () => {
  dialogTitle.value = '新增用户'
  formData.id = ''
  formData.userAccount = ''
  formData.userPassword = ''
  formData.userName = ''
  formData.deptName = ''
  formData.roleId = ''
  formData.userStatus = '1'
  isAdd.value = true
  dialogVisible.value = true
}

const openEditForm = (row) => {
  dialogTitle.value = '编辑用户'
  Object.assign(formData, row)
  isAdd.value = false
  dialogVisible.value = true
}

const saveUser = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (formData.id) {
          // 编辑
          await userApi.update(formData.id, formData)
          ElMessage.success('编辑成功')
        } else {
          // 新增
          await userApi.create(formData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadUsers()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const updateUserStatus = async (row) => {
  try {
    await userApi.update(row.id, { userStatus: row.userStatus })
    ElMessage.success('状态已更新')
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const deleteUser = (row) => {
  ElMessageBox.confirm('确定要删除此用户吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(async () => {
    try {
      await userApi.delete(row.id)
      ElMessage.success('删除成功')
      await loadUsers()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSearch = async () => {
  // 搜索功能
  await loadUsers()
}

const resetSearch = () => {
  searchForm.username = ''
  searchForm.department = ''
  searchForm.status = ''
  ElMessage.success('搜索条件已重置')
}

const handleSizeChange = async (size) => {
  pageSize.value = size
  await loadUsers()
}

const handleCurrentChange = async (current) => {
  currentPage.value = current
  await loadUsers()
}

onMounted(async () => {
  // 初始化数据
  await loadUsers()
})
</script>

<style scoped>
.user-management-container {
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

.user-list {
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