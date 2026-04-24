<template>
  <div class="min-h-screen bg-stone-50">
    <!-- Header -->
    <header class="bg-white border-b border-stone-200 sticky top-0 z-50">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-4">
            <button @click="$router.push('/')" class="p-2 hover:bg-stone-100 rounded-full transition-colors">
              <ArrowLeft class="w-5 h-5 text-stone-600" />
            </button>
            <h1 class="text-xl font-bold text-stone-800">管理员后台</h1>
          </div>
          <div class="flex items-center gap-4">
            <span class="text-sm text-stone-500">{{ userStore.userInfo?.nickname }}</span>
            <div class="w-8 h-8 rounded-full bg-emerald-100 flex items-center justify-center">
              <Lock class="w-4 h-4 text-emerald-600" />
            </div>
          </div>
        </div>
      </div>
    </header>

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- Stat Cards -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="card p-5 flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-blue-50 flex items-center justify-center shrink-0">
            <UserFilled class="w-6 h-6 text-blue-600" />
          </div>
          <div>
            <p class="text-stone-500 text-sm">注册用户总数</p>
            <h3 class="text-2xl font-bold text-stone-800">{{ stats.totalUsers || 0 }}</h3>
          </div>
        </div>
        <div class="card p-5 flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-emerald-50 flex items-center justify-center shrink-0">
            <StarFilled class="w-6 h-6 text-emerald-600" />
          </div>
          <div>
            <p class="text-stone-500 text-sm">累计志愿活动</p>
            <h3 class="text-2xl font-bold text-stone-800">{{ stats.totalActivities || 0 }}</h3>
          </div>
        </div>
        <div class="card p-5 flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-amber-50 flex items-center justify-center shrink-0">
            <Clock class="w-6 h-6 text-amber-600" />
          </div>
          <div>
            <p class="text-stone-500 text-sm">待审批活动</p>
            <h3 class="text-2xl font-bold text-stone-800">{{ stats.pendingActivities || 0 }}</h3>
          </div>
        </div>
        <div class="card p-5 flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-purple-50 flex items-center justify-center shrink-0">
            <ChatLineSquare class="w-6 h-6 text-purple-600" />
          </div>
          <div>
            <p class="text-stone-500 text-sm">论坛帖子总数</p>
            <h3 class="text-2xl font-bold text-stone-800">{{ stats.totalPosts || 0 }}</h3>
          </div>
        </div>
      </div>

      <!-- Tab Navigation -->
      <div class="bg-white rounded-xl shadow-sm border border-stone-200 mb-6">
        <div class="flex border-b border-stone-200">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            @click="activeTab = tab.key"
            class="px-6 py-4 text-sm font-medium transition-colors relative"
            :class="activeTab === tab.key ? 'text-emerald-600' : 'text-stone-500 hover:text-stone-700'"
          >
            {{ tab.label }}
            <span
              v-if="tab.badge && stats[tab.badge] > 0"
              class="ml-2 px-2 py-0.5 text-xs bg-red-100 text-red-600 rounded-full"
            >
              {{ stats[tab.badge] }}
            </span>
            <div
              v-if="activeTab === tab.key"
              class="absolute bottom-0 left-0 right-0 h-0.5 bg-emerald-600"
            ></div>
          </button>
        </div>
      </div>

      <!-- Activity Management -->
      <div v-if="activeTab === 'activity'" class="space-y-6">
        <div class="flex items-center justify-between">
          <h3 class="font-bold text-lg text-stone-800">活动审批管理</h3>
          <div class="flex gap-2">
            <select
              v-model="activityFilter"
              class="px-4 py-2 border border-stone-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
            >
              <option :value="null">全部状态</option>
              <option :value="0">待审批</option>
              <option :value="1">已通过</option>
              <option :value="2">未通过</option>
            </select>
          </div>
        </div>

        <div class="card p-0 overflow-hidden">
          <table class="min-w-full divide-y divide-stone-200">
            <thead class="bg-stone-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">活动信息</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">发起人</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">时间</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-right text-xs font-medium text-stone-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-stone-200">
              <tr v-for="activity in activities" :key="activity.id">
                <td class="px-6 py-4">
                  <div class="flex items-center gap-3">
                    <img
                      v-if="activity.coverImg"
                      :src="activity.coverImg"
                      class="w-12 h-12 rounded-lg object-cover"
                    />
                    <div v-else class="w-12 h-12 rounded-lg bg-stone-100 flex items-center justify-center">
                      <Picture class="w-5 h-5 text-stone-400" />
                    </div>
                    <div>
                      <p class="text-sm font-medium text-stone-800">{{ activity.title }}</p>
                      <p class="text-xs text-stone-500">{{ activity.location }}</p>
                    </div>
                  </div>
                </td>
                <td class="px-6 py-4">
                  <div class="text-sm text-stone-800">{{ activity.creatorNickname }}</div>
                  <div class="text-xs text-stone-500">{{ activity.creatorPhone }}</div>
                </td>
                <td class="px-6 py-4">
                  <div class="text-sm text-stone-800">{{ formatDate(activity.startTime) }}</div>
                  <div class="text-xs text-stone-500">{{ formatDate(activity.endTime) }}</div>
                </td>
                <td class="px-6 py-4">
                  <span
                    class="px-2 py-1 text-xs rounded-full"
                    :class="getActivityStatusClass(activity.auditStatus)"
                  >
                    {{ getActivityStatusText(activity.auditStatus) }}
                  </span>
                </td>
                <td class="px-6 py-4 text-right">
                  <template v-if="activity.auditStatus === 0">
                    <button
                      @click="handleApproveActivity(activity)"
                      class="text-emerald-600 hover:text-emerald-900 mr-3 text-sm font-medium"
                    >
                      通过
                    </button>
                    <button
                      @click="handleRejectActivity(activity)"
                      class="text-red-600 hover:text-red-900 text-sm font-medium"
                    >
                      驳回
                    </button>
                  </template>
                  <span v-else class="text-stone-400 text-sm">
                    {{ activity.auditorNickname }} {{ formatDate(activity.auditTime) }}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="flex justify-center gap-2" v-if="activityTotal > activitySize">
          <button
            v-for="page in activityTotalPages"
            :key="page"
            @click="activityCurrent = page; loadActivities()"
            class="px-3 py-1 rounded-lg text-sm"
            :class="activityCurrent === page ? 'bg-emerald-600 text-white' : 'bg-white text-stone-600 hover:bg-stone-100'"
          >
            {{ page }}
          </button>
        </div>
      </div>

      <!-- Volunteer Management -->
      <div v-if="activeTab === 'volunteer'" class="space-y-6">
        <div class="flex items-center justify-between">
          <h3 class="font-bold text-lg text-stone-800">志愿者审批管理</h3>
          <div class="flex gap-2">
            <select
              v-model="volunteerFilter"
              class="px-4 py-2 border border-stone-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
            >
              <option :value="null">全部状态</option>
              <option :value="1">认证中</option>
              <option :value="2">已通过</option>
              <option :value="3">未通过</option>
            </select>
          </div>
        </div>

        <div class="card p-0 overflow-hidden">
          <table class="min-w-full divide-y divide-stone-200">
            <thead class="bg-stone-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">用户信息</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">真实姓名</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">身份证号</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-right text-xs font-medium text-stone-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-stone-200">
              <tr v-for="volunteer in volunteers" :key="volunteer.id">
                <td class="px-6 py-4">
                  <div class="flex items-center gap-3">
                    <img
                      v-if="volunteer.avatarUrl"
                      :src="volunteer.avatarUrl"
                      class="w-10 h-10 rounded-full object-cover"
                    />
                    <div v-else class="w-10 h-10 rounded-full bg-emerald-100 flex items-center justify-center">
                      <User class="w-5 h-5 text-emerald-600" />
                    </div>
                    <div>
                      <p class="text-sm font-medium text-stone-800">{{ volunteer.nickname }}</p>
                      <p class="text-xs text-stone-500">{{ volunteer.phone }}</p>
                    </div>
                  </div>
                </td>
                <td class="px-6 py-4 text-sm text-stone-800">{{ volunteer.realName }}</td>
                <td class="px-6 py-4 text-sm text-stone-800">{{ maskIdCard(volunteer.idCard) }}</td>
                <td class="px-6 py-4">
                  <span
                    class="px-2 py-1 text-xs rounded-full"
                    :class="getVolunteerStatusClass(volunteer.volunteerStatus)"
                  >
                    {{ getVolunteerStatusText(volunteer.volunteerStatus) }}
                  </span>
                </td>
                <td class="px-6 py-4 text-right">
                  <template v-if="volunteer.volunteerStatus === 1">
                    <button
                      @click="handleApproveVolunteer(volunteer)"
                      class="text-emerald-600 hover:text-emerald-900 mr-3 text-sm font-medium"
                    >
                      通过
                    </button>
                    <button
                      @click="handleRejectVolunteer(volunteer)"
                      class="text-red-600 hover:text-red-900 text-sm font-medium"
                    >
                      驳回
                    </button>
                  </template>
                  <span v-else class="text-stone-400 text-sm">已处理</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="flex justify-center gap-2" v-if="volunteerTotal > volunteerSize">
          <button
            v-for="page in volunteerTotalPages"
            :key="page"
            @click="volunteerCurrent = page; loadVolunteers()"
            class="px-3 py-1 rounded-lg text-sm"
            :class="volunteerCurrent === page ? 'bg-emerald-600 text-white' : 'bg-white text-stone-600 hover:bg-stone-100'"
          >
            {{ page }}
          </button>
        </div>
      </div>

      <!-- Post Management -->
      <div v-if="activeTab === 'post'" class="space-y-6">
        <div class="flex items-center justify-between">
          <h3 class="font-bold text-lg text-stone-800">帖子管理</h3>
          <div class="flex gap-2">
            <input
              v-model="postKeyword"
              type="text"
              placeholder="搜索帖子..."
              class="px-4 py-2 border border-stone-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500"
              @keyup.enter="loadPosts"
            />
            <button
              @click="loadPosts"
              class="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm hover:bg-emerald-700 transition-colors"
            >
              搜索
            </button>
          </div>
        </div>

        <div class="card p-0 overflow-hidden">
          <table class="min-w-full divide-y divide-stone-200">
            <thead class="bg-stone-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">帖子标题</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">作者</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">数据</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">状态</th>
                <th class="px-6 py-3 text-right text-xs font-medium text-stone-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-stone-200">
              <tr v-for="post in posts" :key="post.id">
                <td class="px-6 py-4">
                  <div class="text-sm font-medium text-stone-800 max-w-xs truncate">{{ post.title }}</div>
                  <div class="text-xs text-stone-500">{{ formatDate(post.createTime) }}</div>
                </td>
                <td class="px-6 py-4">
                  <div class="flex items-center gap-2">
                    <img
                      v-if="post.userAvatarUrl"
                      :src="post.userAvatarUrl"
                      class="w-6 h-6 rounded-full object-cover"
                    />
                    <span class="text-sm text-stone-800">{{ post.userNickname }}</span>
                  </div>
                </td>
                <td class="px-6 py-4">
                  <div class="flex gap-3 text-xs text-stone-500">
                    <span class="flex items-center gap-1">
                      <View class="w-3 h-3" /> {{ post.viewCount }}
                    </span>
                    <span class="flex items-center gap-1">
                      <StarFilled class="w-3 h-3" /> {{ post.likeCount }}
                    </span>
                    <span class="flex items-center gap-1">
                      <ChatLineSquare class="w-3 h-3" /> {{ post.commentCount }}
                    </span>
                  </div>
                </td>
                <td class="px-6 py-4">
                  <span
                    v-if="post.isTop === 1"
                    class="px-2 py-1 text-xs bg-red-100 text-red-600 rounded-full"
                  >
                    置顶
                  </span>
                  <span v-else class="px-2 py-1 text-xs bg-stone-100 text-stone-600 rounded-full">
                    普通
                  </span>
                </td>
                <td class="px-6 py-4 text-right">
                  <button
                    v-if="post.isTop === 0"
                    @click="handleTopPost(post)"
                    class="text-emerald-600 hover:text-emerald-900 mr-3 text-sm font-medium"
                  >
                    置顶
                  </button>
                  <button
                    v-else
                    @click="handleUntopPost(post)"
                    class="text-amber-600 hover:text-amber-900 mr-3 text-sm font-medium"
                  >
                    取消置顶
                  </button>
                  <button
                    @click="handleDeletePost(post)"
                    class="text-red-600 hover:text-red-900 text-sm font-medium"
                  >
                    删除
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="flex justify-center gap-2" v-if="postTotal > postSize">
          <button
            v-for="page in postTotalPages"
            :key="page"
            @click="postCurrent = page; loadPosts()"
            class="px-3 py-1 rounded-lg text-sm"
            :class="postCurrent === page ? 'bg-emerald-600 text-white' : 'bg-white text-stone-600 hover:bg-stone-100'"
          >
            {{ page }}
          </button>
        </div>
      </div>
    </div>

    <!-- Reject Modal -->
    <div v-if="showRejectModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="bg-white rounded-xl p-6 w-full max-w-md mx-4">
        <h3 class="text-lg font-bold text-stone-800 mb-4">驳回原因</h3>
        <textarea
          v-model="rejectReason"
          rows="4"
          class="w-full px-4 py-2 border border-stone-200 rounded-lg resize-none focus:outline-none focus:ring-2 focus:ring-emerald-500"
          placeholder="请输入驳回原因..."
        ></textarea>
        <div class="flex justify-end gap-3 mt-4">
          <button
            @click="showRejectModal = false"
            class="px-4 py-2 text-stone-600 hover:bg-stone-100 rounded-lg transition-colors"
          >
            取消
          </button>
          <button
            @click="confirmReject"
            class="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors"
          >
            确认驳回
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useToast } from '@/composables/useToast'
import {
  getDashboardStats,
  getActivityAuditList,
  getVolunteerList,
  getPostList,
  auditActivity,
  auditVolunteer,
  topPost,
  untopPost,
  deletePost,
  type DashboardStats,
  type ActivityAudit,
  type VolunteerAudit,
  type Post
} from '@/api/admin'
import {
  ArrowLeft,
  UserFilled,
  StarFilled,
  Clock,
  ChatLineSquare,
  Lock,
  Picture,
  User,
  View
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const toast = useToast()

const activeTab = ref('activity')
const tabs = [
  { key: 'activity', label: '活动审批', badge: 'pendingActivities' },
  { key: 'volunteer', label: '志愿者管理', badge: 'pendingVolunteers' },
  { key: 'post', label: '帖子管理' }
]

// Stats
const stats = ref<DashboardStats>({
  totalUsers: 0,
  totalActivities: 0,
  pendingActivities: 0,
  pendingVolunteers: 0,
  totalPosts: 0,
  totalLostItems: 0
})

// Activity
const activities = ref<ActivityAudit[]>([])
const activityFilter = ref<number | null>(0)
const activityCurrent = ref(1)
const activitySize = ref(10)
const activityTotal = ref(0)
const activityTotalPages = ref(1)

// Volunteer
const volunteers = ref<VolunteerAudit[]>([])
const volunteerFilter = ref<number | null>(1)
const volunteerCurrent = ref(1)
const volunteerSize = ref(10)
const volunteerTotal = ref(0)
const volunteerTotalPages = ref(1)

// Post
const posts = ref<Post[]>([])
const postKeyword = ref('')
const postCurrent = ref(1)
const postSize = ref(10)
const postTotal = ref(0)
const postTotalPages = ref(1)

// Modal
const showRejectModal = ref(false)
const rejectReason = ref('')
const rejectTarget = ref<{ type: 'activity' | 'volunteer', id: number } | null>(null)

onMounted(() => {
  loadStats()
  loadActivities()
  loadVolunteers()
  loadPosts()
})

watch(activityFilter, () => {
  activityCurrent.value = 1
  loadActivities()
})

watch(volunteerFilter, () => {
  volunteerCurrent.value = 1
  loadVolunteers()
})

async function loadStats() {
  try {
    stats.value = await getDashboardStats()
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

async function loadActivities() {
  try {
    const res = await getActivityAuditList(activityFilter.value, activityCurrent.value, activitySize.value)
    activities.value = res.list
    activityTotal.value = res.total
    activityTotalPages.value = Math.ceil(res.total / activitySize.value)
  } catch (error) {
    toast.error('加载活动列表失败')
  }
}

async function loadVolunteers() {
  try {
    const res = await getVolunteerList(volunteerFilter.value, volunteerCurrent.value, volunteerSize.value)
    volunteers.value = res.list
    volunteerTotal.value = res.total
    volunteerTotalPages.value = Math.ceil(res.total / volunteerSize.value)
  } catch (error) {
    toast.error('加载志愿者列表失败')
  }
}

async function loadPosts() {
  try {
    const res = await getPostList(postCurrent.value, postSize.value, postKeyword.value || undefined)
    posts.value = res.list
    postTotal.value = res.total
    postTotalPages.value = Math.ceil(res.total / postSize.value)
  } catch (error) {
    toast.error('加载帖子列表失败')
  }
}

function getActivityStatusClass(status: number) {
  switch (status) {
    case 0: return 'bg-amber-100 text-amber-600'
    case 1: return 'bg-emerald-100 text-emerald-600'
    case 2: return 'bg-red-100 text-red-600'
    default: return 'bg-stone-100 text-stone-600'
  }
}

function getActivityStatusText(status: number) {
  switch (status) {
    case 0: return '待审批'
    case 1: return '已通过'
    case 2: return '未通过'
    default: return '未知'
  }
}

function getVolunteerStatusClass(status: number) {
  switch (status) {
    case 0: return 'bg-stone-100 text-stone-600'
    case 1: return 'bg-amber-100 text-amber-600'
    case 2: return 'bg-emerald-100 text-emerald-600'
    case 3: return 'bg-red-100 text-red-600'
    default: return 'bg-stone-100 text-stone-600'
  }
}

function getVolunteerStatusText(status: number) {
  switch (status) {
    case 0: return '未认证'
    case 1: return '认证中'
    case 2: return '已通过'
    case 3: return '未通过'
    default: return '未知'
  }
}

function formatDate(date: string) {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

function maskIdCard(idCard: string) {
  if (!idCard) return '-'
  if (idCard.length <= 8) return idCard
  return idCard.slice(0, 4) + '****' + idCard.slice(-4)
}

async function handleApproveActivity(activity: ActivityAudit) {
  try {
    await auditActivity(activity.id, 1)
    toast.success('审批通过')
    loadActivities()
    loadStats()
  } catch (error) {
    toast.error('操作失败')
  }
}

function handleRejectActivity(activity: ActivityAudit) {
  rejectTarget.value = { type: 'activity', id: activity.id }
  rejectReason.value = ''
  showRejectModal.value = true
}

async function handleApproveVolunteer(volunteer: VolunteerAudit) {
  try {
    await auditVolunteer(volunteer.id, 2)
    toast.success('审批通过')
    loadVolunteers()
    loadStats()
  } catch (error) {
    toast.error('操作失败')
  }
}

function handleRejectVolunteer(volunteer: VolunteerAudit) {
  rejectTarget.value = { type: 'volunteer', id: volunteer.id }
  rejectReason.value = ''
  showRejectModal.value = true
}

async function confirmReject() {
  if (!rejectTarget.value) return

  try {
    if (rejectTarget.value.type === 'activity') {
      await auditActivity(rejectTarget.value.id, 2, rejectReason.value)
    } else {
      await auditVolunteer(rejectTarget.value.id, 3, rejectReason.value)
    }
    toast.success('已驳回')
    showRejectModal.value = false
    if (rejectTarget.value.type === 'activity') {
      loadActivities()
    } else {
      loadVolunteers()
    }
    loadStats()
  } catch (error) {
    toast.error('操作失败')
  }
}

async function handleTopPost(post: Post) {
  try {
    await topPost(post.id)
    toast.success('置顶成功')
    loadPosts()
  } catch (error) {
    toast.error('操作失败')
  }
}

async function handleUntopPost(post: Post) {
  try {
    await untopPost(post.id)
    toast.success('已取消置顶')
    loadPosts()
  } catch (error) {
    toast.error('操作失败')
  }
}

async function handleDeletePost(post: Post) {
  if (!confirm('确定要删除该帖子吗？此操作不可恢复。')) return

  try {
    await deletePost(post.id)
    toast.success('删除成功')
    loadPosts()
    loadStats()
  } catch (error) {
    toast.error('删除失败')
  }
}
</script>
