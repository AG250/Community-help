import { get, post, del } from '@/utils/request'

export interface DashboardStats {
  totalUsers: number
  totalActivities: number
  pendingActivities: number
  pendingVolunteers: number
  totalPosts: number
  totalLostItems: number
}

export interface ActivityAudit {
  id: number
  title: string
  content: string
  coverImg: string
  location: string
  startTime: string
  endTime: string
  maxPeople: number
  creatorId: number
  creatorNickname: string
  creatorPhone: string
  categoryId: number
  categoryName: string
  status: number
  auditStatus: number
  auditRemark: string
  auditorId: number
  auditorNickname: string
  auditTime: string
  createTime: string
}

export interface VolunteerAudit {
  id: number
  username: string
  nickname: string
  realName: string
  phone: string
  avatarUrl: string
  idCard: string
  volunteerStatus: number
  volunteerApplyTime: string
  createdAt: string
}

export interface Post {
  id: number
  userId: number
  title: string
  content: string
  categoryId: number
  categoryName: string
  viewCount: number
  likeCount: number
  commentCount: number
  createTime: string
  isTop: number
  authorNickname: string
  authorAvatar: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  current: number
  size: number
}

export function getDashboardStats(): Promise<DashboardStats> {
  return get('/admin/stats')
}

export function getPendingActivities(current: number = 1, size: number = 10): Promise<PageResult<ActivityAudit>> {
  return get('/admin/activity/pending', { current, size }).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function getActivityAuditList(auditStatus: number | null, current: number = 1, size: number = 10): Promise<PageResult<ActivityAudit>> {
  const params: any = { current, size }
  if (auditStatus !== null) {
    params.auditStatus = auditStatus
  }
  return get('/admin/activity/audit-list', params).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function auditActivity(id: number, auditStatus: number, auditRemark?: string): Promise<any> {
  return post(`/admin/activity/audit/${id}`, { auditStatus, auditRemark })
}

export function getPendingVolunteers(current: number = 1, size: number = 10): Promise<PageResult<VolunteerAudit>> {
  return get('/admin/volunteer/pending', { current, size }).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function getVolunteerList(status: number | null, current: number = 1, size: number = 10): Promise<PageResult<VolunteerAudit>> {
  const params: any = { current, size }
  if (status !== null) {
    params.status = status
  }
  return get('/admin/volunteer/list', params).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function auditVolunteer(userId: number, status: number, remark?: string): Promise<any> {
  return post(`/admin/volunteer/audit/${userId}`, { status, remark })
}

export function getPostList(current: number = 1, size: number = 10, keyword?: string): Promise<PageResult<Post>> {
  const params: any = { current, size }
  if (keyword) {
    params.keyword = keyword
  }
  return get('/admin/post/list', params).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function topPost(postId: number): Promise<any> {
  return post(`/admin/post/top/${postId}`)
}

export function untopPost(postId: number): Promise<any> {
  return post(`/admin/post/untop/${postId}`)
}

export function deletePost(postId: number): Promise<any> {
  return del(`/admin/post/${postId}`)
}
