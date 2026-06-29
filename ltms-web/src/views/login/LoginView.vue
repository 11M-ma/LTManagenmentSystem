<template>
  <div class="login-container">
    <div class="login-card">
      <h2 class="login-title">物流运输管理系统</h2>
      <p class="login-subtitle">Logistics & Transportation Management</p>
      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock"
            @keyup.enter="handleLogin" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-tips">
        <p>测试账号: admin / admin123 (管理员)</p>
        <p>测试账号: company / company123 (运输公司)</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
// role check now uses result.role directly
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

// 根据端口判断当前是管理端还是公司端
const isAdminApp = computed(() => window.location.port !== '5173')

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const result = await userStore.login(form.username, form.password)

    // 角色校验：管理端只能用管理员登录，公司端只能用公司登录
    if (isAdminApp.value && result.role !== 'ADMIN') {
      ElMessage.error('此页面仅供管理员登录，请使用管理员账号')
      return
    }
    if (!isAdminApp.value && result.role !== 'COMPANY') {
      ElMessage.error('此页面仅供运输公司登录，请使用运输公司账号')
      return
    }

    // 校验通过后才存储 token
    userStore.commitLogin(result)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    // 如果拦截器没有显示错误，这里兜底
    if (e?.message) ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.15);
}

.login-title {
  text-align: center;
  color: #303133;
  margin-bottom: 8px;
  font-size: 24px;
}

.login-subtitle {
  text-align: center;
  color: #909399;
  margin-bottom: 32px;
  font-size: 13px;
}

.login-tips {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #909399;
  line-height: 1.8;
}
</style>
