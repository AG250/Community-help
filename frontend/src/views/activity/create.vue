<template>
  <div class="activity-create-page">
    <div class="container">
      <div class="back-bar">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <h2 class="card-title">发布志愿活动</h2>
        </template>
        
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="活动标题" prop="title">
            <el-input 
              v-model="form.title" 
              maxlength="100" 
              show-word-limit 
              placeholder="请输入活动标题"
              size="large"
            />
          </el-form-item>

          <el-form-item label="活动分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" size="large">
              <el-option 
                v-for="cat in categories" 
                :key="cat.id" 
                :label="cat.name" 
                :value="cat.id" 
              />
            </el-select>
          </el-form-item>

          <el-form-item label="封面图片">
            <Upload 
              v-model="form.coverImg" 
              :limit="1" 
              accept="image/*"
            />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="开始时间" prop="startTime">
                <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  size="large"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束时间" prop="endTime">
                <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  size="large"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="活动地点" prop="location">
            <el-input 
              v-model="form.location" 
              placeholder="请输入活动地点"
              size="large"
            />
          </el-form-item>

          <el-form-item label="最大人数" prop="maxPeople">
            <el-input-number 
              v-model="form.maxPeople" 
              :min="1" 
              :max="1000"
              size="large"
              style="width: 200px"
            />
          </el-form-item>

          <el-form-item label="活动内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              maxlength="5000"
              show-word-limit
              placeholder="请输入活动内容"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" size="large" @click="handleSubmit">
              {{ submitting ? '发布中...' : '发布活动' }}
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
import { publishActivity, getCategories, type ActivityPublishDTO } from '@/api/activity'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const submitting = ref(false)
const categories = ref<{ id: number; name: string }[]>([])

const form = reactive({
  title: '',
  content: '',
  coverImg: '',
  startTime: '',
  endTime: '',
  location: '',
  maxPeople: 20,
  categoryId: undefined as number | undefined
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入活动内容', trigger: 'blur' },
    { min: 10, message: '内容至少 10 个字符', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  location: [
    { required: true, message: '请输入活动地点', trigger: 'blur' }
  ],
  maxPeople: [
    { required: true, message: '请输入最大人数', trigger: 'change' }
  ]
}

async function loadCategories() {
  try {
    categories.value = await getCategories()
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const data: ActivityPublishDTO = {
          title: form.title,
          content: form.content,
          coverImg: form.coverImg || undefined,
          startTime: formatDateTime(form.startTime),
          endTime: formatDateTime(form.endTime),
          location: form.location,
          maxPeople: form.maxPeople,
          categoryId: form.categoryId!
        }
        await publishActivity(data)
        ElMessage.success('发布成功')
        router.push('/activity')
      } catch (error: any) {
        console.error('发布失败', error)
        ElMessage.error(error.message || '发布失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

function formatDateTime(date: string | Date): string {
  if (!date) return ''
  const d = new Date(date)
  return d.toISOString().slice(0, 19).replace('T', ' ')
}

onMounted(async () => {
  // 检查用户是否实名认证
  await userStore.initUserInfo()
  if (!userStore.isRealNameVerified) {
    ElMessageBox.alert('请先完成实名认证后再发布志愿活动', '提示', {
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
    return
  }
  loadCategories()
})
</script>

<style lang="scss" scoped>
.activity-create-page {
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

:deep(.el-select) {
  width: 100%;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-primary);
}
</style>
