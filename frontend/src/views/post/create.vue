<template>
  <div class="post-create-page">

    <div class="container">
      <el-card class="form-card" shadow="hover">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="标题" prop="title">
            <el-input 
              v-model="form.title" 
              maxlength="100" 
              show-word-limit 
              placeholder="请输入帖子标题"
              size="large"
            />
          </el-form-item>

          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" size="large">
              <el-option 
                v-for="cat in categories" 
                :key="cat.id" 
                :label="cat.name" 
                :value="cat.id" 
              />
            </el-select>
          </el-form-item>

          <el-form-item label="内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              maxlength="5000"
              show-word-limit
              placeholder="请输入帖子内容"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" size="large" @click="handleSubmit">
              {{ submitting ? '发布中...' : '发布' }}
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
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import Banner from '@/components/Banner.vue'
import { publishPost, getCategories } from '@/api/post'

const router = useRouter()

const formRef = ref<FormInstance>()
const submitting = ref(false)
const categories = ref<{ id: number; name: string }[]>([])

const form = reactive({
  title: '',
  content: '',
  categoryId: undefined as number | undefined
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 5, message: '内容至少 5 个字符', trigger: 'blur' }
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
        await publishPost({
          title: form.title,
          content: form.content,
          categoryId: form.categoryId!
        })
        ElMessage.success('发布成功')
        router.push('/post')
      } catch (error) {
        console.error('发布失败', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadCategories()
})
</script>

<style lang="scss" scoped>
.post-create-page {
  padding: 20px 0 40px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: center;
}

.form-card {
  width: 100%;
  max-width: 800px;
  border: 1px solid var(--border-color) !important;

  :deep(.el-card__body) {
    padding: 32px;
  }
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-primary);
}
</style>
