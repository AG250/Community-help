import { get, post, put, del } from '@/utils/request'

export interface LostItem {
  id: number
  title: string
  description: string
  image?: string
  type: number
  status: number
  location?: string
  userId: number
  userNickname: string
  claimerId?: number
  claimerNickname?: string
  isClaimedByMe?: boolean
  phone?: string
  contact?: string
  createTime: string
}

export interface LostItemListParams {
  current: number
  size: number
  type?: number
  status?: number
  keyword?: string
}

export interface LostItemPublishDTO {
  title: string
  description: string
  image?: string
  type: number
  location?: string
  contact?: string
  phone: string
}

export interface LostItemUpdateStatusDTO {
  status: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  current: number
  size: number
}

export function getLostItemList(params: LostItemListParams): Promise<PageResult<LostItem>> {
  return get('/lost/list', {
    current: params.current,
    size: params.size,
    type: params.type,
    status: params.status
  }).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function getLostItemDetail(id: number): Promise<LostItem> {
  return get(`/lost/${id}`)
}

export function publishLostItem(data: LostItemPublishDTO): Promise<any> {
  return post('/lost/publish', data)
}

export function updateLostItemStatus(id: number, data: LostItemUpdateStatusDTO): Promise<any> {
  return put(`/lost/status/${id}`, data)
}

export function deleteLostItem(id: number): Promise<any> {
  return del(`/lost/${id}`)
}

export function getLatestLostItems(): Promise<LostItem[]> {
  return get('/lost/latest', { limit: 10 })
}

export function getMyLostItems(): Promise<LostItem[]> {
  return get('/lost/my')
}

export function claimLostItem(id: number): Promise<any> {
  return post(`/lost/claim/${id}`)
}

export function cancelClaim(id: number): Promise<any> {
  return post(`/lost/cancel-claim/${id}`)
}
