import { get, post, put, del } from '@/utils/request'

export interface Post {
  id: number
  title: string
  content: string
  coverImage?: string
  categoryId: number
  categoryName: string
  userId: number
  userNickname: string
  userAvatarUrl: string
  likeCount: number
  commentCount: number
  isLiked: boolean
  isTop?: number
  createTime: string
  updateTime?: string
}

export interface PostListParams {
  current: number
  size: number
  categoryId?: number
  keyword?: string
  sortBy?: 'latest' | 'hot' | 'likes'
}

export interface PostPublishDTO {
  title: string
  content: string
  coverImage?: string
  categoryId: number
}

export interface PostDetail extends Post {
  comments: Comment[]
}

export interface Comment {
  id: number
  content: string
  authorId: number
  authorName: string
  authorAvatar: string
  createTime: string
  children?: Comment[]
  userNickname?: string
  userAvatarUrl?: string
  userId?: number
  postId?: number
  parentId?: number
}

export interface PageResult<T> {
  list: T[]
  total: number
  current: number
  size: number
}

export function getPostList(params: PostListParams): Promise<PageResult<Post>> {
  return get('/post/list', {
    current: params.current,
    size: params.size,
    categoryId: params.categoryId,
    sortBy: params.sortBy
  }).then((res: any) => ({
    list: res.records || [],
    total: res.total,
    current: res.current,
    size: res.size
  }))
}

export function getMyPosts(): Promise<Post[]> {
  return get('/post/my')
}

export function getPostDetail(id: number): Promise<PostDetail> {
  return get(`/post/${id}`)
}

export function publishPost(data: PostPublishDTO): Promise<any> {
  return post('/post/publish', data)
}

export function updatePost(id: number, data: PostPublishDTO): Promise<any> {
  return put(`/post/${id}`, data)
}

export function deletePost(id: number): Promise<any> {
  return del(`/post/${id}`)
}

export function likePost(id: number): Promise<any> {
  return post(`/post/like/${id}`)
}

export function unlikePost(id: number): Promise<any> {
  return del(`/post/like/${id}`)
}

export function getCategories(): Promise<{ id: number; name: string }[]> {
  return get('/category/list')
}

export function getHotPosts(): Promise<Post[]> {
  return get('/post/hot', { limit: 10 })
}

export function getLatestPosts(): Promise<Post[]> {
  return get('/post/latest', { limit: 10 })
}

export interface CommentDTO {
  postId: number
  content: string
  parentId?: number
}

export function addComment(data: CommentDTO): Promise<any> {
  return post('/comment/add', data)
}
