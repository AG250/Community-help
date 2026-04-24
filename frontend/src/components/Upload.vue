<template>
  <div class="upload-container">
    <el-upload
      v-model:file-list="fileList"
      :action="uploadUrl"
      :headers="headers"
      :limit="limit"
      :accept="accept"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-remove="handleRemove"
      :on-preview="handlePreview"
      :list-type="listType"
      :disabled="disabled"
    >
      <div v-if="listType === 'picture-card'" class="upload-button">
        <el-icon><Plus /></el-icon>
      </div>
      <el-button v-else type="primary" :disabled="disabled">
        <el-icon><Upload /></el-icon>
        选择文件
      </el-button>
    </el-upload>
    
    <el-dialog v-model="previewVisible" title="图片预览" width="600px">
      <img :src="previewUrl" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'
import type { UploadProps, UploadUserFile } from 'element-plus'

interface Props {
  modelValue?: string | string[]
  limit?: number
  accept?: string
  listType?: 'text' | 'picture' | 'picture-card'
  disabled?: boolean
  oss?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  limit: 1,
  accept: 'image/*',
  listType: 'picture-card',
  disabled: false,
  oss: true
})

const emit = defineEmits<{
  'update:modelValue': [value: string | string[]]
  success: [url: string]
  remove: []
}>()

const uploadUrl = computed(() => {
  return props.oss ? '/api/file/upload' : '/api/upload'
})

const headers = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const fileList = ref<UploadUserFile[]>([])

// 监听 modelValue 变化，初始化 fileList
watch(() => props.modelValue, (val) => {
  if (!val || val === '') {
    fileList.value = []
    return
  }
  
  // 避免重复设置相同的值导致循环
  const currentUrls = Array.isArray(val) ? val : [val]
  const fileListUrls = fileList.value
    .filter(f => f.status === 'success' && f.url)
    .map(f => f.url)
  
  // 如果URL列表相同，则不更新
  if (JSON.stringify(currentUrls.sort()) === JSON.stringify(fileListUrls.sort())) {
    return
  }
  
  if (Array.isArray(val)) {
    fileList.value = val.map((url, index) => ({
      name: `image-${index}`,
      url: url,
      status: 'success'
    }))
  } else {
    fileList.value = [{
      name: 'image',
      url: val,
      status: 'success'
    }]
  }
}, { immediate: true })
const previewVisible = ref(false)
const previewUrl = ref('')

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  if (props.limit && fileList.value.length >= props.limit) {
    ElMessage.warning(`最多只能上传 ${props.limit} 个文件`)
    return false
  }
  return true
}

const handleSuccess: UploadProps['onSuccess'] = (response, file) => {
  let url = ''
  if (props.oss) {
    url = response.data
  } else {
    url = response.data?.url || URL.createObjectURL(file.raw!)
  }
  
  // 更新当前文件的URL，确保能正确显示
  file.url = url
  
  if (props.limit === 1) {
    emit('update:modelValue', url)
  } else {
    // 收集所有成功上传的文件URL
    const urls = fileList.value
      .filter(f => f.status === 'success')
      .map(f => f.url || (f.response as any)?.data || '')
      .filter(Boolean)
    emit('update:modelValue', urls)
  }
  emit('success', url)
  ElMessage.success('上传成功')
}

const handleError: UploadProps['onError'] = (error) => {
  ElMessage.error('上传失败: ' + error.message)
}

const handleRemove: UploadProps['onRemove'] = (_file, fileList) => {
  if (props.limit === 1) {
    emit('update:modelValue', '')
  } else {
    const urls = fileList.map(f => (f.response as any)?.data || '').filter(Boolean)
    emit('update:modelValue', urls)
  }
  emit('remove')
}

const handlePreview: UploadProps['onPreview'] = (file) => {
  previewUrl.value = file.url || (file.response as any)?.data || ''
  previewVisible.value = true
}
</script>

<style lang="scss" scoped>
.upload-container {
  width: 100%;
}

.upload-button {
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #2c3e50;
  }

  .el-icon {
    font-size: 24px;
    color: #8c939d;
  }
}

:deep(.el-upload-picture-card-wrapper) {
  width: 100%;
  
  .el-upload-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    
    .el-upload-list__item {
      width: 100px;
      height: 100px;
      border-radius: 8px;
    }
  }
}
</style>
