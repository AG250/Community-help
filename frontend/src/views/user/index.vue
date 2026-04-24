<template>
  <div class="space-y-6">
    <div class="card">
      <div class="profile-header">
        <div class="w-20 h-20 rounded-full bg-amber-200 flex items-center justify-center overflow-hidden shrink-0">
          <img
            v-if="userStore.userInfo?.avatarUrl"
            :src="userStore.userInfo.avatarUrl"
            class="w-full h-full object-cover"
            alt="avatar"
          />
          <User v-else class="w-10 h-10 text-amber-700" />
        </div>
        <div class="user-info">
          <h2 class="nickname">{{ userStore.userInfo?.nickname || '用户' }}</h2>
          <p class="username">@{{ userStore.userInfo?.username }}</p>
          <div class="badges">
            <span v-if="userStore.isRealNameVerified" class="tag tag-success">
              <CircleCheckFilled class="w-3 h-3 mr-1" />
              实名认证
            </span>
            <span v-if="userStore.isVolunteerVerified" class="tag tag-primary">
              <StarFilled class="w-3 h-3 mr-1" />
              志愿者
            </span>
          </div>
        </div>
        <button @click="showEditDialog = true" class="btn btn-outline shrink-0">
          <Edit class="w-4 h-4 mr-1" />
          编辑资料
        </button>
      </div>

      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-value">{{ userStats.postCount }}</div>
          <div class="stat-label">帖子</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ userStats.commentCount }}</div>
          <div class="stat-label">评论</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ userStats.likeCount }}</div>
          <div class="stat-label">获赞</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ userStats.activityCount }}</div>
          <div class="stat-label">参与活动</div>
        </div>
      </div>

      <div class="content-section">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="我的帖子" name="posts">
            <div v-if="myPosts.length > 0" class="space-y-4">
              <div 
                v-for="post in myPosts" 
                :key="post.id"
                class="post-item"
                @click="goToPostDetail(post.id)"
              >
                <h4 class="post-title">{{ post.title }}</h4>
                <p class="post-content line-clamp-2">{{ post.content }}</p>
                <div class="post-meta">
                  <span>{{ formatTime(post.createTime) }}</span>
                  <span class="ml-4">{{ post.commentCount || 0 }} 评论</span>
                  <span class="ml-4">{{ post.likeCount || 0 }} 点赞</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无帖子" />
          </el-tab-pane>
          <el-tab-pane label="我的活动" name="activities">
            <div v-if="myActivities.length > 0" class="space-y-4">
              <div 
                v-for="activity in myActivities" 
                :key="activity.id"
                class="activity-item"
                @click="goToActivityDetail(activity.id)"
              >
                <div class="flex justify-between items-start">
                  <h4 class="activity-title">{{ activity.title }}</h4>
                  <span class="text-xs px-2 py-1 bg-amber-100 text-amber-800 rounded">
                    {{ activity.categoryName || '志愿活动' }}
                  </span>
                </div>
                <p class="activity-content line-clamp-2">{{ activity.content }}</p>
                <div class="activity-meta">
                  <span>地点: {{ activity.location }}</span>
                  <span class="ml-4">时间: {{ formatTime(activity.startTime) }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无参与活动" />
          </el-tab-pane>
          <el-tab-pane label="失物招领" name="lost">
            <div v-if="myLostItems.length > 0" class="space-y-4">
              <div 
                v-for="item in myLostItems" 
                :key="item.id"
                class="lost-item"
                @click="goToLostDetail(item.id)"
              >
                <div class="flex justify-between items-start">
                  <h4 class="lost-title">{{ item.title }}</h4>
                  <span 
                    class="text-xs px-2 py-1 rounded"
                    :class="item.type === 0 ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'"
                  >
                    {{ item.type === 0 ? '寻物' : '招领' }}
                  </span>
                </div>
                <p class="lost-content line-clamp-2">{{ item.description }}</p>
                <div class="lost-meta">
                  <span>地点: {{ item.location || '未知' }}</span>
                  <span class="ml-4">{{ formatTime(item.createTime) }}</span>
                  <span 
                    class="ml-4 text-xs px-2 py-0.5 rounded"
                    :class="item.status === 0 ? 'bg-yellow-100 text-yellow-800' : 'bg-green-100 text-green-800'"
                  >
                    {{ item.status === 0 ? '待处理' : '已完成' }}
                  </span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无失物招领" />
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="auth-section">
        <div class="section-title">认证中心</div>
        <div class="auth-cards">
          <div class="auth-card">
            <div class="auth-info">
              <h3>实名认证</h3>
              <p>认证后可享受更多社区服务</p>
            </div>
            <button 
              v-if="!userStore.isRealNameVerified" 
              class="btn btn-primary"
              @click="showRealNameDialog = true"
            >
              立即认证
            </button>
            <span v-else class="tag tag-success">已认证</span>
          </div>
          <div class="auth-card">
            <div class="auth-info">
              <h3>志愿者认证</h3>
              <p>认证后可参与志愿者活动</p>
            </div>
            <button 
              v-if="!userStore.isVolunteerVerified && !userStore.isVolunteerPending" 
              class="btn btn-primary"
              @click="handleApplyVolunteer"
            >
              立即认证
            </button>
            <span v-else-if="userStore.isVolunteerPending" class="tag tag-warning">
              <Clock class="w-3 h-3 mr-1" />
              审核中
            </span>
            <span v-else class="tag tag-success">已认证</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showEditDialog" title="编辑资料" width="500px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="头像">
          <Upload v-model="editForm.avatarUrl" :limit="1" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="editForm.bio" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRealNameDialog" title="实名认证" width="500px" :close-on-click-modal="false">
      <el-form :model="authForm" label-width="80px">
        <el-form-item label="真实姓名">
          <el-input v-model="authForm.realName" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="authForm.idCard" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRealNameDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleAuth">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled, StarFilled, Edit, User, Clock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import Upload from '@/components/Upload.vue'
import { getMyPosts, type Post } from '@/api/post'
import { getMyActivities, type Activity } from '@/api/activity'
import { getMyLostItems, type LostItem } from '@/api/lost'

const userStore = useUserStore()
const router = useRouter()

const activeTab = ref('posts')
const showEditDialog = ref(false)
const showRealNameDialog = ref(false)
const saving = ref(false)
const submitting = ref(false)

const userStats = reactive({
  postCount: 0,
  commentCount: 0,
  likeCount: 0,
  activityCount: 0
})

const myPosts = ref<Post[]>([])
const myActivities = ref<Activity[]>([])
const myLostItems = ref<LostItem[]>([])
const loading = ref(false)

const editForm = reactive({
  nickname: '',
  avatarUrl: '',
  bio: '',
  phone: '',
  email: ''
})

const authForm = reactive({
  realName: '',
  idCard: ''
})

async function handleSave() {
  saving.value = true
  try {
    await userStore.updateUserInfo(editForm)
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    console.error('保存失败', error)
  } finally {
    saving.value = false
  }
}

async function handleAuth() {
  submitting.value = true
  try {
    await userStore.realNameAuthAction(authForm)
    ElMessage.success('提交成功，请等待审核')
    showRealNameDialog.value = false
  } catch (error) {
    console.error('认证失败', error)
  } finally {
    submitting.value = false
  }
}

async function handleApplyVolunteer() {
  if (!userStore.isRealNameVerified) {
    ElMessage.warning('请先完成实名认证')
    showRealNameDialog.value = true
    return
  }
  try {
    await userStore.applyVolunteerAction()
    ElMessage.success('申请已提交，请等待审核')
  } catch (error: any) {
    console.error('申请失败', error)
    ElMessage.error(error.message || '申请失败')
  }
}

async function loadUserStats() {
  if (userStore.isLoggedIn) {
    try {
      const stats = await userStore.getUserStatsAction()
      if (stats) {
        userStats.postCount = stats.postCount || 0
        userStats.commentCount = stats.commentCount || 0
        userStats.likeCount = stats.likeCount || 0
        userStats.activityCount = stats.activityCount || 0
      }
    } catch (error) {
      console.error('加载用户统计失败', error)
    }
  }
}

async function loadMyPosts() {
  try {
    myPosts.value = await getMyPosts()
  } catch (error) {
    console.error('加载我的帖子失败', error)
  }
}

async function loadMyActivities() {
  try {
    myActivities.value = await getMyActivities()
  } catch (error) {
    console.error('加载我的活动失败', error)
  }
}

async function loadMyLostItems() {
  try {
    myLostItems.value = await getMyLostItems()
  } catch (error) {
    console.error('加载我的失物招领失败', error)
  }
}

function goToPostDetail(id: number) {
  router.push(`/post/${id}`)
}

function goToActivityDetail(id: number) {
  router.push(`/activity/${id}`)
}

function goToLostDetail(id: number) {
  router.push(`/lost/${id}`)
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

onMounted(() => {
  if (userStore.userInfo) {
    editForm.nickname = userStore.userInfo.nickname || ''
    editForm.avatarUrl = userStore.userInfo.avatarUrl || ''
    editForm.bio = userStore.userInfo.bio || ''
    editForm.phone = userStore.userInfo.phone || ''
    editForm.email = userStore.userInfo.email || ''
  }
  loadUserStats()
  loadMyPosts()
  loadMyActivities()
  loadMyLostItems()
})
</script>

<style lang="scss" scoped>
.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-stone-200);
  margin-bottom: 24px;
}

.user-info {
  flex: 1;
}

.nickname {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-main);
  margin-bottom: 6px;
}

.username {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 10px;
}

.badges {
  display: flex;
  gap: 8px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
  padding: 20px;
  background: var(--color-stone-50);
  border-radius: var(--radius-lg);
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-amber-50);
    transform: translateY(-2px);
  }
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: 6px;
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.content-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-main);
  margin-bottom: 16px;
}

.auth-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.auth-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: var(--color-stone-50);
  border-radius: var(--radius-lg);
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-amber-50);
  }
}

.auth-info {
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text-main);
    margin-bottom: 4px;
  }

  p {
    font-size: 14px;
    color: var(--color-text-secondary);
  }
}

.post-item,
.activity-item,
.lost-item {
  padding: 16px;
  background: var(--color-stone-50);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-amber-50);
    transform: translateY(-2px);
  }
}

.post-title,
.activity-title,
.lost-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-main);
  margin-bottom: 8px;
}

.post-content,
.activity-content,
.lost-content {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.post-meta,
.activity-meta,
.lost-meta {
  font-size: 12px;
  color: var(--color-text-light);
}

.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

@media (max-width: 640px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
  }

  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .auth-card {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }
}
</style>
