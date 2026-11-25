<template>
  <!-- 话题详情页面 -->
  <div class="forum-detail-container">
    <!-- 返回按钮 -->
    <div class="back-bar">
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
    </div>

    <!-- 话题内容 -->
    <el-card v-loading="topicLoading" class="topic-card">
      <div class="topic-header">
        <div class="topic-user">
          <el-avatar :size="42" :src="topic.userAvatar || ''" />
          <div class="topic-meta">
            <span class="topic-username">{{ topic.userName }}</span>
            <span class="topic-time">{{ formatTime(topic.createTime) }}</span>
          </div>
        </div>
        <span class="topic-views">
          <el-icon><View /></el-icon> {{ topic.viewCount }}
        </span>
      </div>
      <h2 class="topic-title">{{ topic.title }}</h2>
      <div class="topic-content" style="white-space: pre-wrap;">{{ topic.content }}</div>
    </el-card>

    <!-- 评论列表 -->
    <el-card class="comment-card">
      <template #header>
        <span>评论 ({{ commentList.length }})</span>
      </template>
      <div v-if="commentList.length === 0" class="no-comment">暂无评论</div>
      <div v-for="item in commentList" :key="item.id" class="comment-item">
        <div class="comment-user">
          <el-avatar :size="36" :src="item.userAvatar || ''" />
          <div class="comment-meta">
            <span class="comment-username">{{ item.userName }}</span>
            <span class="comment-time">{{ formatTime(item.createTime) }}</span>
          </div>
        </div>
        <div class="comment-content">{{ item.content }}</div>
        <el-divider />
      </div>
    </el-card>

    <!-- 发表评论 -->
    <el-card class="add-comment-card">
      <template #header>
        <span>发表评论</span>
      </template>
      <el-form @submit.prevent="submitComment">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="4"
          placeholder="请输入评论内容..."
        />
        <div class="comment-submit">
          <el-button type="primary" @click="submitComment" :loading="commentLoading">发表评论</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, View } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'

const route = useRoute()
const router = useRouter()

// 话题ID
const topicId = route.params.id

// 话题数据
const topic = ref({})
const topicLoading = ref(false)

// 评论列表
const commentList = ref([])

// 发表评论
const commentContent = ref('')
const commentLoading = ref(false)

/** 返回论坛列表 */
const goBack = () => {
  router.push('/service/forum')
}

/** 加载话题详情 */
const loadTopic = async () => {
  topicLoading.value = true
  try {
    const res = await request.get(`/api/forum/${topicId}`)
    if (res.code === 200) {
      topic.value = res.data
    }
  } catch (e) {
    console.error('加载话题详情失败', e)
  } finally {
    topicLoading.value = false
  }
}

/** 加载评论列表 */
const loadComments = async () => {
  try {
    const res = await request.get(`/api/comment/topic/${topicId}`)
    if (res.code === 200) {
      commentList.value = res.data || []
    }
  } catch (e) {
    console.error('加载评论列表失败', e)
  }
}

/** 提交评论 */
const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    const res = await request.post('/api/comment', {
      topicId: topicId,
      content: commentContent.value
    })
    if (res.code === 200) {
      ElMessage.success('评论成功')
      commentContent.value = ''
      loadComments()
    } else {
      ElMessage.error(res.message || '评论失败')
    }
  } catch (e) {
    console.error('提交评论失败', e)
  } finally {
    commentLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadTopic()
  loadComments()
})
</script>

<style scoped>
.forum-detail-container {
  padding: 20px;
}
.back-bar {
  margin-bottom: 15px;
}
.topic-card {
  margin-bottom: 20px;
}
.topic-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.topic-user {
  display: flex;
  align-items: center;
  gap: 10px;
}
.topic-meta {
  display: flex;
  flex-direction: column;
}
.topic-username {
  font-weight: bold;
  font-size: 15px;
}
.topic-time {
  color: #999;
  font-size: 13px;
}
.topic-views {
  color: #999;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.topic-title {
  font-size: 20px;
  margin: 10px 0;
}
.topic-content {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}
.comment-card {
  margin-bottom: 20px;
}
.no-comment {
  text-align: center;
  color: #999;
  padding: 20px 0;
}
.comment-item {
  padding: 10px 0;
}
.comment-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.comment-meta {
  display: flex;
  flex-direction: column;
}
.comment-username {
  font-weight: bold;
  font-size: 14px;
}
.comment-time {
  color: #999;
  font-size: 12px;
}
.comment-content {
  margin-left: 46px;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}
.add-comment-card {
  margin-bottom: 20px;
}
.comment-submit {
  margin-top: 10px;
  text-align: right;
}
</style>
