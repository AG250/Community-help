import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getUserInfo, updateUser, realNameAuth, getUserStats, applyVolunteer, type LoginDTO, type RegisterDTO, type UserUpdateDTO, type RealNameAuthDTO } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const isRealNameVerified = ref(false)
  const isVolunteerVerified = ref(false)
  const isVolunteerPending = ref(false)
  const isInitialized = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 2 || userInfo.value?.role === 3)
  const isPlatformAdmin = computed(() => userInfo.value?.role === 3)

  async function login(data: LoginDTO) {
    const res = await loginApi(data)
    token.value = res.token
    localStorage.setItem('token', res.token)
    await getUserInfoAction()
    return res
  }

  async function register(data: RegisterDTO) {
    const res = await registerApi(data)
    token.value = res.token
    localStorage.setItem('token', res.token)
    await getUserInfoAction()
    return res
  }

  async function getUserInfoAction() {
    try {
      const info = await getUserInfo()
      userInfo.value = info
      isRealNameVerified.value = !!(info.realName && info.idCard)
      isVolunteerVerified.value = info.volunteerStatus === 2
      isVolunteerPending.value = info.volunteerStatus === 1
    } catch (error) {
      console.error('获取用户信息失败', error)
      // 如果获取失败，清除token
      logout()
    }
  }

  async function initUserInfo() {
    if (isInitialized.value) return
    if (token.value) {
      await getUserInfoAction()
    }
    isInitialized.value = true
  }

  async function updateUserInfo(data: UserUpdateDTO) {
    const res = await updateUser(data)
    userInfo.value = { ...userInfo.value, ...data }
    return res
  }

  async function realNameAuthAction(data: RealNameAuthDTO) {
    const res = await realNameAuth(data)
    await getUserInfoAction()
    return res
  }

  async function getUserStatsAction() {
    try {
      const stats = await getUserStats()
      return stats
    } catch (error) {
      console.error('获取用户统计失败', error)
      return null
    }
  }

  async function applyVolunteerAction() {
    const res = await applyVolunteer()
    await getUserInfoAction()
    return res
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    isRealNameVerified.value = false
    isVolunteerVerified.value = false
    isVolunteerPending.value = false
    localStorage.removeItem('token')
  }

  return {
    token,
    userInfo,
    isRealNameVerified,
    isVolunteerVerified,
    isVolunteerPending,
    isLoggedIn,
    isInitialized,
    isAdmin,
    isPlatformAdmin,
    login,
    register,
    getUserInfoAction,
    initUserInfo,
    updateUserInfo,
    realNameAuthAction,
    getUserStatsAction,
    applyVolunteerAction,
    logout
  }
})
