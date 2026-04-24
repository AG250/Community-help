<template>
  <div class="lost-detail-page">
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

      <div v-else-if="item" class="lost-detail">
        <el-card class="lost-card" shadow="hover">
          <!-- 封面图 -->
          <div v-if="item.image" class="lost-cover">
            <img :src="item.image" :alt="item.title" />
          </div>

          <template #header>
            <div class="lost-header">
              <h1 class="lost-title">{{ item.title }}</h1>
              <div class="lost-tags">
                <el-tag
                  :type="item.type === 0 ? 'warning' : 'success'"
                  size="small"
                  effect="dark"
                  round
                >
                  {{ item.type === 0 ? '寻物' : '招领' }}
                </el-tag>
                <el-tag
                  :type="item.status === 0 ? 'danger' : item.status === 1 ? 'success' : 'info'"
                  size="small"
                  effect="dark"
                  round
                >
                  {{ item.status === 0 ? '未认领' : item.status === 1 ? '已认领' : '已过期' }}
                </el-tag>
              </div>
            </div>
          </template>

          <div class="lost-content">
            <div class="lost-meta">
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <div class="meta-info">
                  <span class="meta-label">发布时间</span>
                  <span class="meta-value">{{ formatTime(item.createTime) }}</span>
                </div>
              </div>
              <div v-if="item.location" class="meta-item">
                <el-icon><Location /></el-icon>
                <div class="meta-info">
                  <span class="meta-label">地点</span>
                  <span class="meta-value">{{ item.location }}</span>
                </div>
              </div>
              <div class="meta-item">
                <el-icon><User /></el-icon>
                <div class="meta-info">
                  <span class="meta-label">发布人</span>
                  <span class="meta-value">{{ item.userNickname || '未知' }}</span>
                </div>
              </div>
              <div v-if="item.phone" class="meta-item">
                <el-icon><Phone /></el-icon>
                <div class="meta-info">
                  <span class="meta-label">联系电话</span>
                  <span class="meta-value">{{ item.phone }}</span>
                </div>
              </div>
              <div v-if="item.contact" class="meta-item">
                <el-icon><ChatDotRound /></el-icon>
                <div class="meta-info">
                  <span class="meta-label">其他联系方式</span>
                  <span class="meta-value">{{ item.contact }}</span>
                </div>
              </div>
            </div>

            <div class="lost-desc">
              <h3>详细信息</h3>
              <p>{{ item.description }}</p>
            </div>

            <!-- 认领按钮区域 - 只有招领类型(type=1)才显示认领按钮 -->
            <div class="action-bar" v-if="item.type === 1 && item.status === 0 && item.userId !== userStore.userInfo?.id">
              <el-button
                type="primary"
                size="large"
                @click="handleClaim"
              >
                认领此物
              </el-button>
            </div>
            <div class="action-bar" v-else-if="item.type === 1 && item.status === 1 && item.isClaimedByMe">
              <el-tag type="success" effect="dark" round size="large" class="mr-4">
                您已认领
              </el-tag>
              <el-button
                type="danger"
                size="large"
                @click="handleCancelClaim"
              >
                取消认领
              </el-button>
            </div>
            <div class="action-bar" v-else-if="item.type === 1 && item.status === 1 && !item.isClaimedByMe">
              <el-tag type="info" effect="dark" round size="large">
                已被 {{ item.claimerNickname || '其他用户' }} 认领
              </el-tag>
            </div>
            <!-- 寻物类型(type=0)显示联系发布人提示 -->
            <div class="action-bar" v-else-if="item.type === 0 && item.userId !== userStore.userInfo?.id">
              <el-tag type="warning" effect="dark" round size="large">
                如有线索，请联系发布人
              </el-tag>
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
import { ArrowLeft, Clock, Location, User, Phone, ChatDotRound } from '@element-plus/icons-vue'
import { getLostItemDetail, claimLostItem, cancelClaim } from '@/api/lost'
import type { LostItem } from '@/api/lost'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const item = ref<LostItem | null>(null)

async function loadLostItemDetail() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    item.value = await getLostItemDetail(id)
  } catch (error) {
    console.error('加载失物详情失败', error)
  } finally {
    loading.value = false
  }
}

function formatTime(timeStr: string): string {
  const date = new Date(timeStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

async function handleClaim() {
  if (!item.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await ElMessageBox.confirm(
      '确定要认领此物吗？',
      '确认认领',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await claimLostItem(item.value.id)
    ElMessage.success('认领成功')
    loadLostItemDetail()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('认领失败', error)
      ElMessage.error(error.message || '认领失败')
    }
  }
}

async function handleCancelClaim() {
  if (!item.value) return

  try {
    await ElMessageBox.confirm(
      '确定要取消认领吗？',
      '确认取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await cancelClaim(item.value.id)
    ElMessage.success('取消认领成功')
    loadLostItemDetail()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消认领失败', error)
      ElMessage.error(error.message || '取消认领失败')
    }
  }
}

onMounted(() => {
  loadLostItemDetail()
})
</script>

<style lang="scss" scoped>
.lost-detail-page {
  padding: 20px 0 40px;
}

.back-bar {
  margin-bottom: 20px;
}

.lost-card {
  border: 1px solid var(--border-color) !important;

  :deep(.el-card__header) {
    padding: 20px 24px;
  }

  :deep(.el-card__body) {
    padding: 0;
  }
}

.lost-cover {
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

.lost-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .lost-title {
    font-size: 22px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
}

.lost-tags {
  display: flex;
  gap: 8px;
}

.lost-content {
  padding: 24px;
}

.lost-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  padding: 20px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  margin-bottom: 24px;
}

.meta-item {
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

.meta-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label {
  font-size: 12px;
  color: var(--text-light);
}

.meta-value {
  font-size: 15px;
  color: var(--text-primary);
  font-weight: 500;
}

.lost-desc {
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
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);

  .mr-4 {
    margin-right: 16px;
  }
}

@media (max-width: 640px) {
  .lost-meta {
    grid-template-columns: 1fr;
  }
}
</style>
