import { get, post, del } from '@/utils/request'

export interface Activity {
  id: number
  title: string
  content: string
  coverImg?: string
  startTime: string
  endTime: string
  location: string
  creatorId: number
  creatorNickname: string
  maxPeople: number
  signupCount: number
  status: number
  categoryId?: number
  categoryName?: string
  createTime: string
  isSignedUp?: boolean
}

export interface ActivityListParams {
  current: number
  size: number
  status?: number
  categoryId?: number
  keyword?: string
}

export interface ActivityPublishDTO {
  title: string
  content: string
  coverImg?: string
  startTime: string
  endTime: string
  location: string
  maxPeople: number
  categoryId: number
}

export interface ActivitySignupDTO {
  activityId: number
  remark?: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  current: number
  size: number
}

export function getActivityList(params: ActivityListParams): Promise<PageResult<Activity>> {
  return get('/activity/list', {
    current: params.current,
    size: params.size,
    status: params.status,
    categoryId: params.categoryId,
    keyword: params.keyword
  }).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function getActivityDetail(id: number): Promise<Activity> {
  return get(`/activity/${id}`)
}

export function publishActivity(data: ActivityPublishDTO): Promise<any> {
  return post('/activity/publish', data)
}

export function signupActivity(data: ActivitySignupDTO): Promise<any> {
  return post('/activity/signup', data)
}

export function cancelSignup(activityId: number): Promise<any> {
  return del(`/activity/signup/${activityId}`)
}

export function getMyActivities(): Promise<Activity[]> {
  return get('/activity/my')
}

export function getLatestActivities(): Promise<Activity[]> {
  return get('/activity/latest', { limit: 10 })
}

export function getCategories(): Promise<{ id: number; name: string }[]> {
  return get('/category/list')
}
