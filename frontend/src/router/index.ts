import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/activity',
    name: 'Activity',
    component: () => import('@/views/activity/index.vue'),
    meta: { title: '志愿活动' }
  },
  {
    path: '/activity/:id',
    name: 'ActivityDetail',
    component: () => import('@/views/activity/detail.vue'),
    meta: { title: '活动详情', requiresAuth: true }
  },
  {
    path: '/activity/create',
    name: 'ActivityCreate',
    component: () => import('@/views/activity/create.vue'),
    meta: { title: '发布活动', requiresAuth: true }
  },
  {
    path: '/lost',
    name: 'Lost',
    component: () => import('@/views/lost/index.vue'),
    meta: { title: '失物招领' }
  },
  {
    path: '/lost/:id',
    name: 'LostDetail',
    component: () => import('@/views/lost/detail.vue'),
    meta: { title: '失物详情' }
  },
  {
    path: '/lost/create',
    name: 'LostCreate',
    component: () => import('@/views/lost/create.vue'),
    meta: { title: '发布失物招领', requiresAuth: true }
  },
  {
    path: '/post',
    name: 'Post',
    component: () => import('@/views/post/index.vue'),
    meta: { title: '社区论坛' }
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('@/views/post/detail.vue'),
    meta: { title: '帖子详情' }
  },
  {
    path: '/post/create',
    name: 'PostCreate',
    component: () => import('@/views/post/create.vue'),
    meta: { title: '发布帖子', requiresAuth: true }
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('@/views/user/index.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/index.vue'),
    meta: { title: '管理员后台', requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
