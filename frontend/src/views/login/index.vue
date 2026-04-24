<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="bg-circle circle-1"></div>
      <div class="bg-circle circle-2"></div>
      <div class="bg-circle circle-3"></div>
    </div>
    <div class="login-container">
      <div class="login-card">
        <div class="login-header">
          <div class="logo-area">
            <div class="w-10 h-10 bg-amber-600 rounded flex items-center justify-center text-white font-bold text-xl">C</div>
          </div>
          <h1 class="login-title">欢迎回来</h1>
          <p class="login-subtitle">登录和睦里社区服务</p>
        </div>

        <div class="login-tabs">
          <div 
            class="login-tab" 
            :class="{ active: loginType === 'login' }"
            @click="loginType = 'login'"
          >
            登录
          </div>
          <div 
            class="login-tab" 
            :class="{ active: loginType === 'register' }"
            @click="loginType = 'register'"
          >
            注册
          </div>
        </div>

        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          label-position="top"
          @submit.prevent="handleSubmit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              size="large"
            />
          </el-form-item>

          <el-form-item v-if="loginType === 'register'" label="确认密码" prop="confirmPassword">
            <el-input 
              v-model="form.confirmPassword" 
              type="password" 
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
              size="large"
            />
          </el-form-item>

          <el-form-item v-if="loginType === 'register'" label="手机号" prop="phone">
            <el-input 
              v-model="form.phone" 
              placeholder="请输入手机号"
              :prefix-icon="Phone"
              size="large"
            />
          </el-form-item>

          <el-form-item>
            <el-button 
              type="primary" 
              :loading="loading" 
              native-type="submit"
              class="submit-btn"
              size="large"
            >
              {{ loginType === 'login' ? '登 录' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <span>登录即表示同意</span>
          <a href="#">《用户协议》</a>
          <span>和</span>
          <a href="#">《隐私政策》</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const loginType = ref<'login' | 'register'>('login')

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (loginType.value === 'register') {
    if (value !== form.password) {
      callback(new Error('两次输入密码不一致'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

watch(loginType, () => {
  formRef.value?.clearValidate()
})

async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (loginType.value === 'login') {
          await userStore.login({
            username: form.username,
            password: form.password
          })
          ElMessage.success('登录成功')
        } else {
          await userStore.register({
            username: form.username,
            password: form.password,
            phone: form.phone
          })
          ElMessage.success('注册成功')
        }

        const redirect = route.query.redirect as string || '/'
        router.push(redirect)
      } catch (error) {
        console.error('操作失败', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: calc(100vh - 220px - 64px - 48px);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-background);
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;

  .bg-circle {
    position: absolute;
    border-radius: 50%;
    opacity: 0.4;

    &.circle-1 {
      width: 400px;
      height: 400px;
      background: radial-gradient(circle, var(--color-amber-200) 0%, transparent 70%);
      top: -100px;
      right: -100px;
    }

    &.circle-2 {
      width: 300px;
      height: 300px;
      background: radial-gradient(circle, var(--color-amber-100) 0%, transparent 70%);
      bottom: -50px;
      left: -50px;
    }

    &.circle-3 {
      width: 200px;
      height: 200px;
      background: radial-gradient(circle, var(--color-amber-300) 0%, transparent 70%);
      top: 50%;
      left: 20%;
      transform: translate(-50%, -50%);
    }
  }
}

.login-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
  padding: 40px 36px;
  border: 1px solid var(--color-stone-200);
}

.login-header {
  text-align: center;
  margin-bottom: 28px;

  .logo-area {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    background: var(--color-amber-50);
    border-radius: var(--radius-lg);
    margin-bottom: 16px;
  }
}

.login-title {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-main);
  margin-bottom: 8px;
}

.login-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.login-tabs {
  display: flex;
  margin-bottom: 24px;
  background: var(--color-stone-100);
  border-radius: var(--radius-md);
  padding: 4px;
}

.login-tab {
  flex: 1;
  text-align: center;
  padding: 10px;
  font-size: 15px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.25s ease;
  border-radius: var(--radius-sm);
  font-weight: 500;

  &:hover {
    color: var(--color-primary);
  }

  &.active {
    background: #ffffff;
    color: var(--color-primary);
    box-shadow: var(--shadow-sm);
  }
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}

.login-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 12px;
  color: var(--color-text-light);

  a {
    color: var(--color-primary);
    
    &:hover {
      text-decoration: underline;
    }
  }
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-main);
}
</style>
