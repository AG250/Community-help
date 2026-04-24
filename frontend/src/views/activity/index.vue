<template>
  <div class="space-y-6 flex flex-col min-h-0 h-full">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div class="flex-1 w-full relative max-w-lg">
        <Search class="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-stone-400" />
        <input 
          v-model="searchKeyword"
          type="text" 
          placeholder="搜索志愿活动..." 
          class="w-full pl-10 pr-4 py-2.5 rounded-xl border border-stone-200 focus:outline-none focus:ring-2 focus:ring-amber-500 focus:border-amber-500 bg-white"
          @keyup.enter="handleSearch"
        />
      </div>
      <div class="flex items-center gap-3 w-full md:w-auto overflow-x-auto pb-2 md:pb-0 hide-scrollbar">
        <button 
          @click="handleCategoryChange(undefined)"
          class="px-4 py-2 rounded-full text-sm font-medium whitespace-nowrap transition-colors"
          :class="categoryId === undefined ? 'bg-amber-600 text-white' : 'border border-stone-200 bg-white text-stone-600 hover:bg-stone-50'"
        >
          全部
        </button>
        <button 
          v-for="cat in categories" 
          :key="cat.id"
          @click="handleCategoryChange(cat.id)"
          class="px-4 py-2 rounded-full text-sm font-medium whitespace-nowrap transition-colors"
          :class="categoryId === cat.id ? 'bg-amber-600 text-white' : 'border border-stone-200 bg-white text-stone-600 hover:bg-stone-50'"
        >
          {{ cat.name }}
        </button>
      </div>
      <button 
        v-if="userStore.isLoggedIn"
        @click="$router.push('/activity/create')"
        class="shrink-0 px-5 py-2.5 bg-stone-800 hover:bg-stone-700 text-white font-medium rounded-xl flex items-center transition-colors"
      >
        <Plus class="w-4 h-4 mr-1.5" /> 发布活动
      </button>
    </div>

    <!-- Active List -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
      <div 
        v-for="item in activityList" 
        :key="item.id" 
        class="card p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition-shadow cursor-pointer"
        @click="goToDetail(item.id)"
      >
        <div class="w-full sm:w-40 sm:h-40 h-48 shrink-0 overflow-hidden rounded-xl bg-stone-100">
          <img 
            v-if="item.coverImg" 
            :src="item.coverImg" 
            class="w-full h-full object-cover"
            :alt="item.title"
          />
          <div v-else class="w-full h-full flex items-center justify-center text-stone-400">
            <Flag class="w-12 h-12" />
          </div>
        </div>
        <div class="flex flex-col flex-1 min-w-0">
          <div class="flex justify-between items-start mb-2 gap-2">
            <div class="flex items-center gap-2">
              <span class="text-xs font-semibold px-2 py-1 bg-amber-100 text-amber-800 rounded-md shrink-0">
                {{ item.categoryName || '志愿活动' }}
              </span>
              <span 
                class="text-xs font-semibold px-2 py-1 rounded-md shrink-0"
                :class="getStatusClass(item.status)"
              >
                {{ getStatusText(item.status) }}
              </span>
            </div>
            <span class="text-amber-600 font-bold text-sm bg-amber-50 px-2 py-1 rounded shrink-0">
              +20 积分
            </span>
          </div>
          <h3 class="font-bold text-lg text-stone-800 mt-1 line-clamp-1">{{ item.title }}</h3>
          <p class="text-stone-500 text-sm mt-2 line-clamp-2">{{ item.content }}</p>
          <div class="mt-auto pt-4 flex items-center justify-between">
            <div class="flex items-center text-xs text-stone-400 gap-3">
              <span class="flex items-center">
                <Clock class="w-3.5 h-3.5 mr-1"/>
                {{ formatDateTime(item.startTime) }}
              </span>
              <span class="flex items-center">
                <User class="w-3.5 h-3.5 mr-1"/>
                {{ item.signupCount || 0 }}/{{ item.maxPeople || 20 }} 人
              </span>
            </div>
            <!-- 根据状态显示不同的按钮 -->
            <button 
              v-if="item.status === 0 && !item.isSignedUp"
              class="bg-amber-100 hover:bg-amber-200 text-amber-800 px-4 py-1.5 rounded-lg text-sm font-medium transition-colors"
              @click.stop="handleSignup(item.id)"
            >
              我要报名
            </button>
            <button 
              v-else-if="item.status === 0 && item.isSignedUp"
              class="bg-gray-100 hover:bg-gray-200 text-gray-600 px-4 py-1.5 rounded-lg text-sm font-medium transition-colors"
              @click.stop="handleCancelSignup(item.id)"
            >
              取消报名
            </button>
            <span 
              v-else-if="item.status === 1"
              class="text-xs text-blue-600 bg-blue-50 px-3 py-1.5 rounded-lg font-medium"
            >
              进行中
            </span>
            <span 
              v-else-if="item.status === 2"
              class="text-xs text-gray-500 bg-gray-100 px-3 py-1.5 rounded-lg font-medium"
            >
              已结束
            </span>
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="activityList.length === 0 && !loading" description="暂无活动" />

    <Pagination
      v-if="total > 0"
      :total="total"
      :page="page"
      :limit="limit"
      @change="handlePageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Search, Clock, User, Plus, Flag } from '@element-plus/icons-vue'
import Pagination from '@/components/Pagination.vue'
import { getActivityList, getCategories, signupActivity, cancelSignup, type Activity } from '@/api/activity'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const activityList = ref<Activity[]>([])
const categories = ref<{ id: number; name: string }[]>([])
const loading = ref(false)
const page = ref(1)
const limit = ref(12)
const total = ref(0)
const categoryId = ref<number | undefined>()
const searchKeyword = ref('')

async function loadCategories() {
  try {
    categories.value = await getCategories()
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

async function loadActivityList() {
  loading.value = true
  try {
    const res = await getActivityList({
      current: page.value,
      size: limit.value,
      categoryId: categoryId.value,
      keyword: searchKeyword.value || undefined
    })
    activityList.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('加载活动列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleCategoryChange(id: number | undefined) {
  categoryId.value = id
  page.value = 1
  loadActivityList()
}

function handleSearch() {
  page.value = 1
  loadActivityList()
}

function handlePageChange(newPage: number, newLimit: number) {
  page.value = newPage
  limit.value = newLimit
  loadActivityList()
}

function goToDetail(id: number) {
  router.push(`/activity/${id}`)
}

async function handleSignup(id: number) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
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
      router.push('/user')
    }).catch(() => {
      // user cancelled
    })
    return
  }

  try {
    await signupActivity({ activityId: id })
    ElMessage.success('报名成功')
    loadActivityList()
  } catch (error: any) {
    console.error('报名失败', error)
    ElMessage.error(error.message || '报名失败')
  }
}

async function handleCancelSignup(id: number) {
  try {
    await ElMessageBox.confirm(
      '确定要取消报名吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await cancelSignup(id)
    ElMessage.success('取消报名成功')
    loadActivityList()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消报名失败', error)
      ElMessage.error(error.message || '取消报名失败')
    }
  }
}

function getStatusText(status: number): string {
  switch (status) {
    case 0:
      return '可报名'
    case 1:
      return '进行中'
    case 2:
      return '已结束'
    default:
      return '未知'
  }
}

function getStatusClass(status: number): string {
  switch (status) {
    case 0:
      return 'bg-green-100 text-green-800'
    case 1:
      return 'bg-blue-100 text-blue-800'
    case 2:
      return 'bg-gray-100 text-gray-600'
    default:
      return 'bg-gray-100 text-gray-600'
  }
}

function formatDateTime(dateStr: string): string {
  if (!dateStr) return '待定'
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}月${day}日 ${hours}:${minutes}`
}

onMounted(() => {
  loadCategories()
  loadActivityList()
})
</script>

<style lang="scss" scoped>
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
