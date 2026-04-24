<template>
  <div class="space-y-6">
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div class="flex gap-2 p-1 bg-stone-100 rounded-lg">
        <button 
          @click="typeFilter = 1"
          class="px-6 py-2 rounded-md font-medium transition-colors"
          :class="typeFilter === 1 ? 'bg-white text-amber-700 shadow-sm' : 'text-stone-500 hover:text-stone-800'"
        >
          失物寻主
        </button>
        <button 
          @click="typeFilter = 0"
          class="px-6 py-2 rounded-md font-medium transition-colors"
          :class="typeFilter === 0 ? 'bg-white text-amber-700 shadow-sm' : 'text-stone-500 hover:text-stone-800'"
        >
          寻物启事
        </button>
      </div>
      <button 
        v-if="userStore.isLoggedIn"
        @click="$router.push('/lost/create')"
        class="bg-amber-600 hover:bg-amber-700 text-white px-5 py-2.5 rounded-xl font-medium flex items-center transition-colors"
      >
        <Plus class="w-4 h-4 mr-2" /> 发布新信息
      </button>
      <button 
        v-else
        @click="$router.push('/login')"
        class="bg-amber-600 hover:bg-amber-700 text-white px-5 py-2.5 rounded-xl font-medium flex items-center transition-colors"
      >
        <User class="w-4 h-4 mr-2" /> 登录发布
      </button>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mt-6">
      <div 
        v-for="item in lostItems" 
        :key="item.id" 
        class="card p-0 overflow-hidden flex flex-col hover:shadow-md transition-shadow cursor-pointer"
        @click="goToDetail(item.id)"
      >
        <div class="h-48 overflow-hidden bg-stone-100">
          <img 
            v-if="item.image" 
            :src="item.image" 
            class="w-full h-full object-cover object-center"
            :alt="item.title"
          />
          <div v-else class="w-full h-full flex items-center justify-center text-stone-400">
            <Bell class="w-12 h-12" />
          </div>
        </div>
        <div class="p-4 flex flex-col flex-grow">
          <div class="flex justify-between items-start mb-2">
            <span 
              class="text-xs font-semibold px-2 py-1 rounded"
              :class="item.type === 1 ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'"
            >
              {{ item.type === 1 ? '我捡到了' : '我丢失了' }}
            </span>
            <span class="text-xs text-stone-400">{{ formatTime(item.createTime) }}</span>
          </div>
          <h3 class="font-bold text-stone-800 mt-1 line-clamp-1">{{ item.title }}</h3>
          <p class="text-sm text-stone-500 mt-2 line-clamp-2">{{ item.description }}</p>
          <div class="mt-auto pt-4 flex space-x-2">
            <button 
              class="flex-1 bg-amber-50 hover:bg-amber-100 text-amber-700 py-2 rounded-lg text-sm font-medium transition-colors"
              @click.stop="handleContact(item)"
            >
              {{ item.type === 1 ? '认领此物' : '联系我' }}
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="lostItems.length === 0 && !loading" description="暂无失物招领信息" />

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
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Plus, User, Bell } from '@element-plus/icons-vue'
import Pagination from '@/components/Pagination.vue'
import { getLostItemList, type LostItem } from '@/api/lost'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const lostItems = ref<LostItem[]>([])
const loading = ref(false)
const page = ref(1)
const limit = ref(12)
const total = ref(0)
const typeFilter = ref<number>(1)

async function loadLostItems() {
  loading.value = true
  try {
    const res = await getLostItemList({
      current: page.value,
      size: limit.value,
      type: typeFilter.value
    })
    lostItems.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('加载失物列表失败', error)
  } finally {
    loading.value = false
  }
}

function handlePageChange(newPage: number, newLimit: number) {
  page.value = newPage
  limit.value = newLimit
  loadLostItems()
}

function goToDetail(id: number | string) {
  router.push(`/lost/${id}`)
}

function handleContact(item: LostItem) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  goToDetail(item.id)
}

function formatTime(timeStr: string): string {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}-${date.getDate()}`
}

watch(typeFilter, () => {
  page.value = 1
  loadLostItems()
})

onMounted(() => {
  loadLostItems()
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
