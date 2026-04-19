<template>
  <div class="process-config-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>审批流程配置</span>
        </div>
      </template>
      
      <el-form :model="processForm" :rules="rules" ref="processFormRef" label-width="120px">
        <el-form-item label="流程名称" prop="name">
          <el-input v-model="processForm.name" placeholder="请输入流程名称"></el-input>
        </el-form-item>
        <el-form-item label="审批层级" prop="level">
          <el-slider v-model="processForm.level" :min="1" :max="5" show-input></el-slider>
        </el-form-item>
        
        <!-- 审批人配置 -->
        <el-form-item label="审批人配置">
          <div v-for="(approver, index) in processForm.approvers" :key="index" class="approver-item">
            <el-select v-model="approver.userId" placeholder="选择审批人" style="width: 200px">
              <el-option
                v-for="user in users"
                :key="user.id"
                :label="user.name"
                :value="user.id"
              />
            </el-select>
            <el-button type="danger" size="small" @click="removeApprover(index)" v-if="index > 0">删除</el-button>
          </div>
          <el-button type="primary" size="small" @click="addApprover" v-if="processForm.approvers.length < processForm.level">添加审批人</el-button>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="saveProcess">保存配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// 流程表单
const processForm = reactive({
  name: '默认审批流程',
  level: 2,
  approvers: [
    { userId: '' },
    { userId: '' }
  ]
})

// 验证规则
const rules = {
  name: [
    { required: true, message: '请输入流程名称', trigger: 'blur' }
  ],
  level: [
    { required: true, message: '请选择审批层级', trigger: 'blur' }
  ]
}

// 表单引用
const processFormRef = ref(null)

// 用户列表
const users = ref([
  { id: 1, name: '张三' },
  { id: 2, name: '李四' },
  { id: 3, name: '王五' }
])

// 添加审批人
const addApprover = () => {
  processForm.approvers.push({ userId: '' })
}

// 删除审批人
const removeApprover = (index) => {
  processForm.approvers.splice(index, 1)
}

// 保存配置
const saveProcess = async () => {
  if (!processFormRef.value) return
  
  await processFormRef.value.validate(async (valid) => {
    if (valid) {
      // 这里应该调用API保存流程配置
      ElMessage.success('保存成功')
    }
  })
}

onMounted(() => {
  // 这里可以从后端获取现有的流程配置
})
</script>

<style scoped>
.process-config-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.approver-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
</style>