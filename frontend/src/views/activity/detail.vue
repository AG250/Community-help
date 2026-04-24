<template>
  <div class="activity-detail-page">
    <div class="container">
      <div class="back-bar">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>

      <div v-if="loading" class="loading">
        <el-skeleton :rows="10" animated />
      </div>

      <div v-else-if="activity" class="activity-detail">
        <el-card class="activity-card" shadow="hover">
          <!-- 封面图 -->
          <div v-if="activity.coverImg" class="activity-cover">
            <img :src="activity.coverImg" :alt="activity.title" />
          </div>

          <template #header>
            <div class="activity-header">
              <h1 class="activity-title">{{ activity.title }}</h1>
              <el-tag
                :type="activity.status === 0 ? 'primary' : activity.status === 1 ? 'success' : 'info'"
                size="small"
                effect="dark"
                round
              >
                {{ getStatusText(activity.status) }}
              </el-tag>
            </div>
          </template>

          <div class="activity-content">
            <div class="activity-info">
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <div class="info-content">
                  <span class="info-label">活动时间</span>
                  <span class="info-value">{{ formatDateTime(activity.startTime) }} - {{ formatDateTime(activity.endTime) }}</span>
                </div>
              </div>
              
              <div class="info-item">
                <el-icon><Location /></el-icon>
                <div class="info-content">
                  <span class="info-label">活动地点</span>
                  <span class="info-value">{{ activity.location }}</span>
                </div>
              </div>
              
              <div class="info-item">
                <el-icon><User /></el-icon>
                <div class="info-content">
                  <span class="info-label">参与人数</span>
                  <span class="info-value">{{ activity.signupCount }}/{{ activity.maxPeople }}</span>
                </div>
              </div>
            </div>

            <div class="activity-progress">
              <div class="progress-header">
                <span>报名进度</span>
                <span>{{ Math.round(activity.signupCount / activity.maxPeople * 100) }}%</span>
              </div>
              <el-progress 
                :percentage="Math.round(activity.signupCount / activity.maxPeople * 100)" 
                :color="customColors" 
                :stroke-width="8"
              />
            </div>

            <div class="activity-desc">
              <h3>活动详情</h3>
              <p>{{ activity.content }}</p>
            </div>

            <div class="action-bar" v-if="activity.status === 0">
              <el-button 
                v-if="!activity.isSignedUp"
                type="primary" 
                size="large"
                @click="handleSignup"
              >
                立即报名
              </el-button>
              <div v-else class="signed-up-actions">
                <el-tag type="success" effect="dark" round size="large">
                  已报名
                </el-tag>
                <el-button 
                  type="danger" 
                  size="large"
                  @click="handleCancelSignup"
                >
                  取消报名
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Clock, Location, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getActivityDetail, signupActivity, cancelSignup as cancelSignupApi, type Activity } from '@/api/activity'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const activity = ref<Activity | null>(null)
const customColors = [
  { color: '#FF8C42', percentage: 20 },
  { color: '#E67E3A', percentage: 60 },
  { color: '#67C23A', percentage: 100 }
]

async function loadActivityDetail() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    activity.value = await getActivityDetail(id)
  } catch (error) {
    console.error('加载活动详情失败', error)
  } finally {
    loading.value = false
  }
}

async function handleSignup() {
  if (!activity.value) return

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  if (!userStore.isVolunteerVerified) {
    ElMessageBox.confirm(
      '您还未认证志愿者，无法报名参加活动。请先完成实名认证并申请成为志愿者。',
      '提示',
      {
        confirmButtonText: '去认证',
        cancelButtonText: '取消',
        type: 'warning',
      }
    ).then(() => {
      window.location.href = '/user'
    }).catch(() => {
      // user cancelled
    })
    return
  }
  
  try {
    await signupActivity({ activityId: activity.value.id })
    ElMessage.success('报名成功')
    activity.value.isSignedUp = true
    activity.value.signupCount++
  } catch (error: any) {
    console.error('报名失败', error)
    ElMessage.error(error.message || '报名失败')
  }
}

async function handleCancelSignup() {
  if (!activity.value) return
  
  try {
    await cancelSignupApi(activity.value.id)
    ElMessage.success('取消报名成功')
    activity.value.isSignedUp = false
    activity.value.signupCount--
  } catch (error: any) {
    console.error('取消报名失败', error)
    ElMessage.error(error.message || '取消报名失败')
  }
}

function getStatusText(status: number): string {
  const map: Record<number, string> = {
    0: '招募中',
    1: '进行中',
    2: '已结束'
  }
  return map[status] || '未知'
}

function formatDateTime(dateStr: string): string {
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadActivityDetail()
})
</script>

<style lang="scss" scoped>
.activity-detail-page {
  padding: 20px 0 40px;
}

.back-bar {
  margin-bottom: 20px;
}

.activity-card {
  border: 1px solid var(--border-color) !important;

  :deep(.el-card__header) {
    padding: 20px 24px;
  }

  :deep(.el-card__body) {
    padding: 0;
  }
}

.activity-cover {
  width: 100%;
  height: 300px;
  overflow: hidden;
  border-radius: var(--radius-md) var(--radius-md) 0 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .activity-title {
    font-size: 22px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
}

.activity-content {
  padding: 24px;
}

.activity-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  gap: 12px;
  align-items: center;

  .el-icon {
    width: 20px;
    height: 20px;
    color: var(--primary-color);
    flex-shrink: 0;
  }
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-light);
}

.info-value {
  font-size: 15px;
  color: var(--text-primary);
  font-weight: 500;
}

.activity-progress {
  margin-bottom: 24px;
  padding: 20px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: var(--text-secondary);
}

.activity-desc {
  margin-bottom: 24px;

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 12px;
  }

  p {
    font-size: 15px;
    line-height: 1.8;
    color: var(--text-primary);
    white-space: pre-wrap;
  }
}

.action-bar {
  display: flex;
  justify-content: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.signed-up-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
