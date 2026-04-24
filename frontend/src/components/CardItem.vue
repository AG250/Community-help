<template>
  <div class="card-item" @click="handleClick">
    <div v-if="image" class="card-image">
      <img :src="image" :alt="title" />
    </div>
    <div class="card-content">
      <div class="card-header">
        <h3 class="card-title">{{ title }}</h3>
        <span v-if="tag" class="card-tag" :class="`tag-${tagType}`">{{ tag }}</span>
      </div>
      <p v-if="description" class="card-description">{{ description }}</p>
      <div class="card-footer">
        <span class="card-time">{{ formatTime(time) }}</span>
        <div v-if="showStats" class="card-stats">
          <span v-if="likeCount !== undefined" class="stat-item">
            <el-icon><Star /></el-icon>
            {{ likeCount }}
          </span>
          <span v-if="commentCount !== undefined" class="stat-item">
            <el-icon><ChatLineSquare /></el-icon>
            {{ commentCount }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Star, ChatLineSquare } from '@element-plus/icons-vue'

interface Props {
  id?: number | string
  image?: string
  title: string
  description?: string
  time?: string
  tag?: string
  tagType?: 'success' | 'warning' | 'danger' | 'default'
  likeCount?: number
  commentCount?: number
  showStats?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  tagType: 'default',
  showStats: true
})

const emit = defineEmits<{
  click: [id: number | string]
}>()

function handleClick() {
  if (props.id) {
    emit('click', props.id)
  }
}

function formatTime(time?: string): string {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  return time.split('T')[0]
}
</script>

<style lang="scss" scoped>
.card-item {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
    border-color: var(--primary-light);
  }
}

.card-image {
  width: 100%;
  height: 180px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }
}

.card-item:hover .card-image img {
  transform: scale(1.05);
}

.card-content {
  padding: 16px;
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
  flex: 1;
}

.card-tag {
  flex-shrink: 0;
  padding: 2px 8px;
  font-size: 12px;
  border-radius: 6px;
  background: var(--primary-bg);
  color: var(--primary-color);
  font-weight: 500;

  &.tag-success {
    background: #f0f9eb;
    color: var(--success-color);
  }

  &.tag-warning {
    background: #fdf6ec;
    color: var(--warning-color);
  }

  &.tag-danger {
    background: #fef0f0;
    color: var(--danger-color);
  }
}

.card-description {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-time {
  font-size: 12px;
  color: var(--text-light);
}

.card-stats {
  display: flex;
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-light);

  .el-icon {
    font-size: 14px;
  }
}
</style>
