<template>
  <div class="lost-create-page">
    <div class="container">
      <div class="back-bar">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <h2 class="card-title">发布失物招领</h2>
        </template>
        
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="信息类型" prop="type">
            <el-radio-group v-model="form.type" size="large">
              <el-radio :label="0">寻物启事（我丢失了物品）</el-radio>
              <el-radio :label="1">失物招领（我捡到了物品）</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="标题" prop="title">
            <el-input 
              v-model="form.title" 
              maxlength="100" 
              show-word-limit 
              placeholder="请输入标题，例如：丢失黑色钱包"
              size="large"
            />
          </el-form-item>

          <el-form-item label="物品图片">
            <Upload 
              v-model="form.image" 
              :limit="1" 
              accept="image/*"
            />
          </el-form-item>

          <el-form-item label="地点" prop="location">
            <el-input 
              v-model="form.location" 
              placeholder="请输入丢失/拾到地点"
              size="large"
            />
          </el-form-item>

          <el-form-item label="联系电话" prop="phone">
            <el-input 
              v-model="form.phone" 
              placeholder="请输入联系电话"
              size="large"
            />
          </el-form-item>

          <el-form-item label="其他联系方式" prop="contact">
            <el-input 
              v-model="form.contact" 
              placeholder="请输入其他联系方式，如微信号、QQ号等（选填）"
              size="large"
            />
          </el-form-item>

          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              maxlength="2000"
              show-word-limit
              placeholder="请详细描述物品特征、丢失/拾到经过等信息"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" size="large" @click="handleSubmit">
              {{ submitting ? '发布中...' : '发布信息' }}
            </el-button>
            <el-button size="large" @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import Upload from '@/components/Upload.vue'
import { publishLostItem, type LostItemPublishDTO } from '@/api/lost'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive({
  title: '',
  description: '',
  image: '',
  type: 0,
  location: '',
  contact: '',
  phone: ''
})

const rules: FormRules = {
  type: [
    { required: true, message: '请选择信息类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入详细描述', trigger: 'blur' },
    { min: 5, message: '描述至少 5 个字符', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入地点', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

onMounted(async () => {
  // 检查用户是否实名认证
  await userStore.initUserInfo()
  if (!userStore.isRealNameVerified) {
    ElMessageBox.alert('请先完成实名认证后再发布失物招领', '提示', {
      confirmButtonText: '去认证',
      type: 'warning',
      callback: (action) => {
        if (action === 'confirm') {
          router.push('/user')
        } else {
          router.back()
        }
      }
    })
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const data: LostItemPublishDTO = {
          title: form.title,
          description: form.description,
          image: form.image || undefined,
          type: form.type,
          location: form.location,
          contact: form.contact,
          phone: form.phone
        }
        await publishLostItem(data)
        ElMessage.success('发布成功')
        router.push('/lost')
      } catch (error: any) {
        console.error('发布失败', error)
        ElMessage.error(error.message || '发布失败')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.lost-create-page {
  padding: 20px 0 40px;
}

.back-bar {
  margin-bottom: 20px;
}

.form-card {
  max-width: 800px;
  margin: 0 auto;
  border: 1px solid var(--border-color) !important;

  :deep(.el-card__header) {
    padding: 20px 24px;
  }

  :deep(.el-card__body) {
    padding: 32px;
  }
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-primary);
}

:deep(.el-radio-group) {
  display: flex;
  gap: 20px;
}
</style>
