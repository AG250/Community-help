<template>
  <header class="h-16 bg-white border-b border-stone-200 flex items-center justify-between px-8 z-50 shrink-0 sticky top-0">
    <router-link to="/" class="flex-shrink-0 flex items-center gap-2">
      <div class="w-8 h-8 bg-amber-600 rounded flex items-center justify-center text-white font-bold tracking-normal">C</div>
      <span class="text-xl font-semibold tracking-tight text-stone-900">和睦里社区服务</span>
    </router-link>
    
    <nav class="hidden md:flex gap-8 text-sm font-medium text-stone-600">
      <router-link 
        v-for="item in menuItems" 
        :key="item.path"
        :to="item.path" 
        class="nav-link py-5 transition-colors"
        :class="{ 'nav-link-active': activeMenu === item.path }"
      >
        {{ item.title }}
      </router-link>
    </nav>
    
    <div class="flex items-center gap-4">
      <template v-if="userStore.isLoggedIn">
        <div class="text-right hidden sm:block">
          <p class="text-xs text-stone-400">欢迎您，{{ userStore.userInfo?.nickname || '用户' }}</p>
          <p class="text-sm font-bold text-amber-700">我的积分: {{ userStore.userInfo?.points || 0 }}</p>
        </div>
        <el-dropdown @command="handleCommand">
          <div class="w-10 h-10 rounded-full bg-stone-200 border border-stone-300 overflow-hidden flex items-center justify-center cursor-pointer hover:border-amber-400 transition-colors">
            <img 
              v-if="userStore.userInfo?.avatarUrl" 
              :src="userStore.userInfo.avatarUrl" 
              class="w-full h-full object-cover"
              alt="avatar"
            />
            <User v-else class="w-5 h-5 text-stone-400" />
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item v-if="userStore.isAdmin" @click="router.push('/admin')">
                <el-icon><Setting /></el-icon>
                管理员后台
              </el-dropdown-item>
              <el-dropdown-item v-else-if="userStore.isLoggedIn && userStore.userInfo?.role !== undefined" disabled>
                <el-icon><Setting /></el-icon>
                管理员后台 (无权限, role={{ userStore.userInfo?.role }})
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <router-link to="/login" class="btn btn-primary text-sm px-4 py-2">
          登录
        </router-link>
      </template>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, SwitchButton, Setting } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuItems = [
  { path: '/', title: '首页' },
  { path: '/activity', title: '志愿活动' },
  { path: '/post', title: '社区论坛' },
  { path: '/lost', title: '失物招领' }
]

const activeMenu = computed(() => {
  if (route.path === '/') return '/'
  // 优先匹配完整路径，再匹配父路径
  const exactMatch = menuItems.find(item => route.path === item.path)
  if (exactMatch) return exactMatch.path
  // 匹配子路径（如 /activity/123 应该匹配 /activity）
  const parentMatch = menuItems.find(item => {
    if (item.path === '/') return false
    return route.path.startsWith(item.path + '/') || route.path === item.path
  })
  return parentMatch?.path || '/'
})

function handleCommand(command: string) {
  if (command === 'profile') {
    router.push('/user')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/')
  }
}
</script>

<style lang="scss" scoped>
.nav-link {
  @apply hover:text-amber-700 transition-colors relative;
  
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 2px;
    background-color: var(--color-primary);
    transform: scaleX(0);
    transition: transform 0.2s ease;
  }
  
  &:hover::after {
    transform: scaleX(0.5);
  }
}

.nav-link-active {
  @apply text-amber-700;
  
  &::after {
    transform: scaleX(1);
  }
}
</style>
