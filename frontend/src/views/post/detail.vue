<template>
  <div class="post-detail-page">
    <div class="container">
      <div class="back-bar">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>

      <div v-if="loading" class="loading">
        <el-skeleton :rows="10" animated />
      </div>

      <div v-else-if="post" class="post-detail">
        <div class="post-header">
          <div class="post-author">
            <el-avatar :size="48" :src="post.userAvatarUrl || defaultAvatar" />
            <div class="author-info">
              <h1 class="post-title">{{ post.title }}</h1>
              <div class="post-meta">
                <span class="author-name">{{ post.userNickname }}</span>
                <span class="meta-divider">·</span>
                <span class="post-time">{{ formatTime(post.createTime) }}</span>
                <span class="meta-divider">·</span>
                <el-tag v-if="post.categoryName" size="small" effect="light" round>{{ post.categoryName }}</el-tag>
              </div>
            </div>
          </div>
        </div>

        <div class="post-content">
          {{ post.content }}
        </div>

        <div class="post-actions">
          <div 
            class="action-item" 
            :class="{ active: post.isLiked }"
            @click="handleLike"
          >
            <el-icon :size="20"><StarFilled v-if="post.isLiked" /><Star v-else /></el-icon>
            <span>{{ post.likeCount }} 赞</span>
          </div>
          <div class="action-item">
            <el-icon :size="20"><ChatLineRound /></el-icon>
            <span>{{ post.commentCount }} 评论</span>
          </div>
        </div>

        <div class="comments-section">
          <h3 class="comments-title">评论 ({{ post.commentCount }})</h3>
          
          <div v-if="userStore.isLoggedIn" class="comment-form">
            <el-avatar :size="40" :src="userStore.userInfo?.avatarUrl || defaultAvatar" />
            <div class="comment-input-wrap">
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="3"
                placeholder="写下你的评论..."
              />
              <el-button type="primary" size="small" @click="submitComment">发表评论</el-button>
            </div>
          </div>
          <div v-else class="login-tip">
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            后参与评论
          </div>

          <div class="comments-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <el-avatar :size="36" :src="comment.authorAvatar || defaultAvatar" />
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.authorName }}</span>
                  <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                  <el-button type="primary" link size="small" @click="showReplyInput(comment)">回复</el-button>
                </div>
                <p class="comment-text">{{ comment.content }}</p>

                <div v-if="replyingTo === comment.id" class="reply-form">
                  <el-input
                    v-model="replyContent"
                    type="textarea"
                    :rows="2"
                    :placeholder="`回复 @${comment.authorName}...`"
                  />
                  <div class="reply-actions">
                    <el-button size="small" @click="cancelReply">取消</el-button>
                    <el-button type="primary" size="small" @click="submitReply(comment.id)">回复</el-button>
                  </div>
                </div>
                
                <div v-if="comment.children && comment.children.length > 0" class="comment-children">
                  <div v-for="child in comment.children" :key="child.id" class="comment-item">
                    <el-avatar :size="32" :src="child.authorAvatar || defaultAvatar" />
                    <div class="comment-content">
                      <div class="comment-header">
                        <span class="comment-author">{{ child.authorName }}</span>
                        <span class="comment-time">{{ formatTime(child.createTime) }}</span>
                      </div>
                      <p class="comment-text">{{ child.content }}</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <el-empty v-if="comments.length === 0" description="暂无评论" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Star, StarFilled, ChatLineRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getPostDetail, likePost, unlikePost, addComment } from '@/api/post'
import type { PostDetail, Comment } from '@/api/post'

const route = useRoute()
const userStore = useUserStore()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const loading = ref(false)
const post = ref<PostDetail | null>(null)
const comments = ref<Comment[]>([])
const commentContent = ref('')
const replyingTo = ref<number | null>(null)
const replyContent = ref('')

async function loadPostDetail() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    post.value = await getPostDetail(id)
    comments.value = post.value.comments || []
  } catch (error) {
    console.error('加载帖子详情失败', error)
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    if (post.value?.isLiked) {
      await unlikePost(post.value.id)
      post.value.likeCount--
      post.value.isLiked = false
    } else {
      await likePost(post.value!.id)
      post.value!.likeCount++
      post.value!.isLiked = true
    }
  } catch (error) {
    console.error('操作失败', error)
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await addComment({
      postId: post.value!.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadPostDetail()
  } catch (error: any) {
    console.error('评论失败', error)
    ElMessage.error(error.message || '评论失败')
  }
}

function showReplyInput(comment: Comment) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  replyingTo.value = comment.id
  replyContent.value = ''
}

function cancelReply() {
  replyingTo.value = null
  replyContent.value = ''
}

async function submitReply(parentId: number) {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await addComment({
      postId: post.value!.id,
      content: replyContent.value.trim(),
      parentId
    })
    ElMessage.success('回复成功')
    cancelReply()
    loadPostDetail()
  } catch (error: any) {
    console.error('回复失败', error)
    ElMessage.error(error.message || '回复失败')
  }
}

function formatTime(timeStr: string): string {
  const date = new Date(timeStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadPostDetail()
})
</script>

<style lang="scss" scoped>
.post-detail-page {
  padding: 20px 0 40px;
}

.back-bar {
  margin-bottom: 20px;
}

.post-detail {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: 32px;
  border: 1px solid var(--border-color);
}

.post-header {
  margin-bottom: 24px;
}

.post-author {
  display: flex;
  gap: 16px;
}

.author-info {
  flex: 1;
}

.post-title {
  font-size: 26px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
  margin-bottom: 12px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
}

.author-name {
  font-weight: 500;
  color: var(--text-primary);
}

.meta-divider {
  color: var(--border-color);
}

.post-content {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
  word-wrap: break-word;
}

.post-actions {
  display: flex;
  gap: 32px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.25s ease;
  padding: 8px 12px;
  border-radius: var(--radius-sm);

  &:hover {
    background: var(--primary-bg);
    color: var(--primary-color);
  }

  &.active {
    color: var(--primary-color);
    background: var(--primary-bg);
  }
}

.comments-section {
  margin-top: 40px;
  padding-top: 32px;
  border-top: 1px solid var(--border-color);
}

.comments-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 24px;
}

.comment-form {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
}

.comment-input-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: flex-end;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  color: var(--text-secondary);
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.comment-time {
  font-size: 12px;
  color: var(--text-light);
}

.comment-text {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.6;
}

.comment-children {
  margin-top: 16px;
  padding-left: 24px;
  border-left: 2px solid var(--border-color);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.reply-form {
  margin-top: 12px;
  padding: 12px;
  background: var(--bg-light);
  border-radius: var(--radius-sm);
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}
</style>
