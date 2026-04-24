import { get, post, put } from '@/utils/request'

export interface LoginDTO {
  username: string
  password: string
}

export interface RegisterDTO {
  username: string
  password: string
  phone: string
  email?: string
}

export interface UserUpdateDTO {
  nickname?: string
  avatarUrl?: string
  bio?: string
  phone?: string
  email?: string
}

export interface RealNameAuthDTO {
  realName: string
  idCard: string
}

export interface LoginVO {
  token: string
  userId: number
}

export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar?: string
  avatarUrl: string
  bio?: string
  phone?: string
  email?: string
  isRealNameVerified?: boolean
  isVolunteerVerified?: boolean
  createTime?: string
  createdAt?: string
  realName?: string
  idCard?: string
  volunteerStatus?: number
  points?: number
  role?: number
}

export interface UserStats {
  postCount: number
  commentCount: number
  likeCount: number
  activityCount: number
}

export function login(data: LoginDTO): Promise<LoginVO> {
  return post('/user/login', data)
}

export function register(data: RegisterDTO): Promise<LoginVO> {
  return post('/user/register', data)
}

export function getUserInfo(): Promise<UserInfo> {
  return get('/user/info')
}

export function updateUser(data: UserUpdateDTO): Promise<any> {
  return put('/user/info', data)
}

export function realNameAuth(data: RealNameAuthDTO): Promise<any> {
  return post('/user/real-name-auth', data)
}

export function getUserStats(): Promise<UserStats> {
  return get('/user/stats')
}

export function applyVolunteer(): Promise<any> {
  return post('/user/apply-volunteer')
}
