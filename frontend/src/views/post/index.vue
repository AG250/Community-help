<template>
  <div class="grid grid-cols-1 lg:grid-cols-4 gap-8">
    <!-- Sidebar -->
    <div class="lg:col-span-1 space-y-6">
      <button 
        v-if="userStore.isLoggedIn"
        @click="$router.push('/post/create')"
        class="w-full py-3 bg-amber-600 hover:bg-amber-700 text-white font-semibold rounded-xl flex justify-center items-center transition-colors"
      >
        <EditPen class="w-4 h-4 mr-2" /> 发帖
      </button>
      <button 
        v-else
        @click="$router.push('/login')"
        class="w-full py-3 bg-amber-600 hover:bg-amber-700 text-white font-semibold rounded-xl flex justify-center items-center transition-colors"
      >
        <User class="w-4 h-4 mr-2" /> 登录发帖
      </button>

      <div class="card p-4 space-y-2">
        <h3 class="font-bold text-stone-800 mb-3 px-2">板块分类</h3>
        <button 
          @click="handleCategoryChange(undefined)"
          class="w-full text-left px-3 py-2 rounded-lg font-medium transition-colors"
          :class="!categoryId ? 'bg-amber-50 text-amber-800' : 'hover:bg-stone-50 text-stone-600'"
        >
          全部动态
        </button>
        <button 
          v-for="cat in categories" 
          :key="cat.id"
          @click="handleCategoryChange(cat.id)"
          class="w-full text-left px-3 py-2 rounded-lg font-medium transition-colors"
          :class="categoryId === cat.id ? 'bg-amber-50 text-amber-800' : 'hover:bg-stone-50 text-stone-600'"
        >
          {{ cat.name }}
        </button>
      </div>

      <div class="card p-5">
        <h3 class="font-bold text-stone-800 mb-4">活跃用户</h3>
        <div class="flex flex-wrap gap-2">
          <div 
            v-for="i in 8" 
            :key="i" 
            class="w-10 h-10 rounded-full bg-stone-200 overflow-hidden flex items-center justify-center text-stone-400"
          >
            <User class="w-5 h-5" />
          </div>
        </div>
      </div>
    </div>

    <!-- Main Feed -->
    <div class="lg:col-span-3 space-y-4">
      <!-- Sort Tabs -->
      <div class="flex gap-6 border-b border-stone-200 pb-2">
        <button 
          @click="sortBy = 'latest'"
          class="font-semibold pb-2 -mb-[9px] transition-colors"
          :class="sortBy === 'latest' ? 'text-amber-600 border-b-2 border-amber-600' : 'text-stone-500 hover:text-stone-800'"
        >
          最新发布
        </button>
        <button 
          @click="sortBy = 'hot'"
          class="font-medium pb-2 transition-colors"
          :class="sortBy === 'hot' ? 'text-amber-600 border-b-2 border-amber-600' : 'text-stone-500 hover:text-stone-800'"
        >
          最多回复
        </button>
        <button 
          @click="sortBy = 'likes'"
          class="font-medium pb-2 transition-colors"
          :class="sortBy === 'likes' ? 'text-amber-600 border-b-2 border-amber-600' : 'text-stone-500 hover:text-stone-800'"
        >
          最多点赞
        </button>
      </div>

      <!-- Post List -->
      <div 
        v-for="item in postList" 
        :key="item.id" 
        class="card p-5 hover:shadow-md transition-shadow cursor-pointer"
        @click="goToDetail(item.id)"
      >
        <div class="flex gap-4">
          <div class="w-12 h-12 rounded-full bg-amber-200 flex items-center justify-center shrink-0 overflow-hidden">
            <img 
              v-if="item.userAvatarUrl" 
              :src="item.userAvatarUrl" 
              class="w-full h-full object-cover"
              :alt="item.userNickname"
            />
            <User v-else class="w-6 h-6 text-amber-700" />
          </div>
          <div class="flex-grow min-w-0">
            <div class="flex items-center gap-2 mb-1 flex-wrap">
              <span class="font-semibold text-stone-800">{{ item.userNickname || '匿名用户' }}</span>
              <span class="text-xs text-stone-400">· {{ formatTime(item.createTime) }}</span>
              <span
                v-if="item.isTop === 1"
                class="text-xs bg-red-100 text-red-600 px-2 py-0.5 rounded flex items-center gap-1"
              >
                <Top class="w-3 h-3" /> 置顶
              </span>
              <span
                v-if="item.categoryName"
                class="text-xs bg-stone-100 text-stone-600 px-2 py-0.5 rounded ml-auto border border-stone-200"
              >
                {{ item.categoryName }}
              </span>
            </div>
            <h3 class="text-lg font-bold text-stone-800 mt-2 line-clamp-1">{{ item.title }}</h3>
            <p class="text-stone-600 mt-2 text-sm leading-relaxed line-clamp-3">
              {{ item.content }}
            </p>
            <div v-if="item.coverImage" class="mt-3 rounded-lg overflow-hidden h-40">
              <img :src="item.coverImage" :alt="item.title" class="w-full h-full object-cover" />
            </div>
            <div class="mt-4 flex items-center gap-6 text-sm text-stone-400">
              <span class="flex items-center hover:text-amber-600 transition-colors">
                <Star class="w-4 h-4 mr-1"/> {{ item.likeCount || 0 }}
              </span>
              <span class="flex items-center hover:text-amber-600 transition-colors">
                <ChatLineSquare class="w-4 h-4 mr-1"/> {{ item.commentCount || 0 }}
              </span>
              <span class="flex items-center ml-auto hover:text-stone-600 transition-colors">
                <Share class="w-4 h-4 mr-1"/> 分享
              </span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="postList.length === 0 && !loading" description="暂无帖子" />

      <Pagination
        v-if="total > 0"
        :total="total"
        :page="page"
        :limit="limit"
        @change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { EditPen, User, Star, ChatLineSquare, Share, Top } from '@element-plus/icons-vue'
import Pagination from '@/components/Pagination.vue'
import { getPostList, getCategories, type Post } from '@/api/post'

const router = useRouter()
const userStore = useUserStore()

const postList = ref<Post[]>([])
const categories = ref<{ id: number; name: string }[]>([])
const loading = ref(false)
const page = ref(1)
const limit = ref(10)
const total = ref(0)
const categoryId = ref<number | undefined>()
const sortBy = ref<'latest' | 'hot' | 'likes'>('latest')

async function loadCategories() {
  try {
    categories.value = await getCategories()
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

async function loadPostList() {
  loading.value = true
  try {
    const res = await getPostList({
      current: page.value,
      size: limit.value,
      categoryId: categoryId.value,
      sortBy: sortBy.value
    })
    postList.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('加载帖子列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleCategoryChange(id: number | undefined) {
  categoryId.value = id
  page.value = 1
  loadPostList()
}

function handlePageChange(newPage: number, newLimit: number) {
  page.value = newPage
  limit.value = newLimit
  loadPostList()
}

function goToDetail(id: number | string) {
  router.push(`/post/${id}`)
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

watch(sortBy, () => {
  page.value = 1
  loadPostList()
})

onMounted(() => {
  loadCategories()
  loadPostList()
})
</script>

<style lang="scss" scoped>
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.line-clamp-3 {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
