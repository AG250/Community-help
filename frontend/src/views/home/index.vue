<template>
  <div class="space-y-12">
    <!-- Featured Section: 热门志愿活动 -->
    <section>
      <div class="flex justify-between items-end mb-6">
        <div>
          <h2 class="text-2xl font-bold text-stone-800">热门志愿者活动</h2>
          <p class="text-stone-500 mt-1">加入我们，一起传递温暖</p>
        </div>
        <router-link to="/activity" class="text-amber-600 font-medium hover:text-amber-700 flex items-center text-sm">
          查看全部 <ArrowRight class="w-4 h-4 ml-1" />
        </router-link>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div 
          v-for="item in hotActivities" 
          :key="item.id" 
          class="card p-0 overflow-hidden group cursor-pointer hover:shadow-md transition-shadow"
          @click="goToActivity(item.id)"
        >
          <div class="h-48 overflow-hidden">
            <img 
              :src="item.coverImg || `https://picsum.photos/seed/act${item.id}/400/250`" 
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" 
              :alt="item.title" 
            />
          </div>
          <div class="p-6">
            <div class="flex justify-between items-start">
              <span class="text-xs font-semibold px-2.5 py-1 bg-amber-100 text-amber-800 rounded-full">
                {{ item.categoryName || '志愿活动' }}
              </span>
              <span class="text-sm text-stone-500 flex items-center">
                <User class="w-4 h-4 mr-1"/> {{ item.signupCount || 0 }}/{{ item.maxPeople || 20 }}
              </span>
            </div>
            <h3 class="font-bold text-lg mt-3 text-stone-800 line-clamp-1">{{ item.title }}</h3>
            <p class="text-stone-600 text-sm mt-2 line-clamp-2">{{ item.content }}</p>
            <div class="mt-4 pt-4 border-t border-stone-100 flex items-center justify-between text-sm text-stone-500">
              <span class="flex items-center">
                <Clock class="w-4 h-4 mr-1.5"/> 
                {{ formatDate(item.startTime) }}
              </span>
              <span class="text-amber-600 font-medium">+20 积分</span>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="hotActivities.length === 0" description="暂无热门活动" />
    </section>

    <!-- Two-column sections: Forum & Quick Links -->
    <section class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <!-- 最新社区动态 -->
      <div class="lg:col-span-2 space-y-6">
        <div class="flex justify-between items-end mb-2">
          <h2 class="text-2xl font-bold text-stone-800">最新社区动态</h2>
          <router-link to="/post" class="text-amber-600 font-medium hover:text-amber-700 text-sm">去论坛</router-link>
        </div>
        <div class="card space-y-4">
          <div 
            v-for="item in latestPosts" 
            :key="item.id" 
            class="flex gap-4 p-4 rounded-xl hover:bg-stone-50 transition-colors border border-transparent hover:border-stone-100 cursor-pointer"
            @click="goToPost(item.id)"
          >
            <div class="w-10 h-10 rounded-full bg-amber-200 flex items-center justify-center shrink-0">
               <UserIcon class="w-6 h-6 text-amber-700" />
            </div>
            <div class="flex-grow min-w-0">
              <h4 class="font-medium text-stone-800 truncate">{{ item.title }}</h4>
              <p class="text-xs text-stone-500 mt-1">
                {{ item.userNickname || '匿名用户' }} · {{ formatTime(item.createTime) }} · {{ item.categoryName || '社区动态' }}
              </p>
            </div>
            <div class="flex items-center text-stone-400 text-sm shrink-0">
              <ChatLineSquare class="w-4 h-4 mr-1" /> {{ item.commentCount || 0 }}
            </div>
          </div>
          <el-empty v-if="latestPosts.length === 0" description="暂无社区动态" />
        </div>
      </div>

      <!-- 便民服务快捷入口 -->
      <div class="space-y-6">
        <h2 class="text-2xl font-bold text-stone-800">便民服务快捷入口</h2>
        <div class="grid grid-cols-1 gap-4">
          <router-link to="/lost" class="card bg-amber-50/50 hover:bg-amber-50 border-amber-100 flex items-center p-5 transition-colors cursor-pointer">
            <div class="w-12 h-12 bg-amber-100 text-amber-600 rounded-xl flex items-center justify-center mr-4">
              <Search class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">失物招领</h3>
              <p class="text-sm text-stone-500 mt-0.5">帮物品找到它的主人</p>
            </div>
          </router-link>
          
          <router-link to="/activity" class="card bg-stone-50 hover:bg-stone-100 border-stone-200 flex items-center p-5 transition-colors cursor-pointer">
            <div class="w-12 h-12 bg-stone-200 text-stone-600 rounded-xl flex items-center justify-center mr-4">
              <Flag class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">志愿活动</h3>
              <p class="text-sm text-stone-500 mt-0.5">参与志愿服务，传递温暖</p>
            </div>
          </router-link>
          
          <div 
            v-if="userStore.isLoggedIn"
            @click="$router.push('/post/create')"
            class="card bg-orange-50 hover:bg-orange-100 border-orange-200 flex items-center p-5 transition-colors cursor-pointer"
          >
            <div class="w-12 h-12 bg-orange-200 text-orange-600 rounded-xl flex items-center justify-center mr-4">
              <EditPen class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">发布帖子</h3>
              <p class="text-sm text-stone-500 mt-0.5">分享生活点滴与建议</p>
            </div>
          </div>
          
          <router-link 
            v-else
            to="/login" 
            class="card bg-orange-50 hover:bg-orange-100 border-orange-200 flex items-center p-5 transition-colors cursor-pointer"
          >
            <div class="w-12 h-12 bg-orange-200 text-orange-600 rounded-xl flex items-center justify-center mr-4">
              <User class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">登录参与</h3>
              <p class="text-sm text-stone-500 mt-0.5">加入社区，开始互动</p>
            </div>
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ArrowRight, User, Clock, ChatLineSquare, Search, Flag, EditPen, User as UserIcon } from '@element-plus/icons-vue'
import { getLatestPosts } from '@/api/post'
import { getActivityList } from '@/api/activity'
import type { Post } from '@/api/post'
import type { Activity } from '@/api/activity'

const router = useRouter()
const userStore = useUserStore()

const hotActivities = ref<Activity[]>([])
const latestPosts = ref<Post[]>([])

async function loadData() {
  try {
    const [activitiesRes, postsRes] = await Promise.all([
      getActivityList({ current: 1, size: 3 }),
      getLatestPosts()
    ])
    hotActivities.value = activitiesRes.list.slice(0, 3)
    latestPosts.value = postsRes.slice(0, 4)
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

function goToActivity(id: number | string) {
  router.push(`/activity/${id}`)
}

function goToPost(id: number | string) {
  router.push(`/post/${id}`)
}

function formatDate(dateStr: string): string {
  if (!dateStr) return '待定'
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}月${day}日 ${hours}:${minutes}`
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
  loadData()
})
</script>

<style lang="scss" scoped>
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
