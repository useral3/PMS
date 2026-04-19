<template>
  <div class="login-container">
    <div class="login-form">
      <div class="logo-container">
        <el-avatar size="80" :src="logoUrl" />
        <h2>绩效管理系统</h2>
      </div>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="80px" class="form-content">
        <el-form-item label="账号" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入账号" prefix-icon="el-icon-user" size="large"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" size="large"></el-input>
        </el-form-item>
        <el-form-item class="login-button-container">
          <el-button type="primary" @click="login" class="login-button" size="large" :loading="loading">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="footer">
        <span>© 2026 绩效管理系统</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const logoUrl = 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=modern%20business%20logo%20for%20performance%20management%20system%20with%20professional%20design&image_size=square'

const login = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        console.log('开始登录，账号:', loginForm.username, '密码:', loginForm.password)
        
        // 调用后端登录接口
        const response = await fetch('/api/auth/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            userAccount: loginForm.username,
            userPassword: loginForm.password
          })
        })
        
        console.log('登录响应状态:', response.status)
        console.log('登录响应头:', Object.fromEntries(response.headers))
        
        if (!response.ok) {
          try {
            const errorText = await response.text()
            console.error('登录错误响应:', errorText)
            ElMessage.error('登录失败，服务器错误: ' + errorText)
          } catch (e) {
            console.error('解析错误响应失败:', e)
            ElMessage.error('登录失败，服务器错误')
          }
          return
        }
        
        const result = await response.json()
        console.log('登录响应结果:', result)
        
        if (result.code === 200) {
          const token = result.data
          // 这里简化处理，实际应该从后端获取用户角色信息
          userStore.login({ token, role: 'employee' })
          ElMessage.success('登录成功')
          router.push('/dashboard/daily-report')
        } else {
          ElMessage.error(result.message || '登录失败，请检查账号密码')
        }
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error('登录失败，网络错误: ' + error.message)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 40px;
  width: 400px;
  text-align: center;
}

.logo-container {
  margin-bottom: 30px;
}

.logo-container h2 {
  margin-top: 15px;
  color: #333;
  font-weight: 600;
}

.form-content {
  margin-bottom: 20px;
}

.login-button-container {
  margin-top: 30px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
}

.footer {
  margin-top: 20px;
  color: #999;
  font-size: 12px;
}
</style>