<template>
  <!-- 用人单位门户首页 -->
  <div class="company-home">
    <!-- 欢迎区域 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="welcome-title">欢迎回来，{{ userStore.user?.realName || '企业用户' }}</h1>
          <p class="welcome-desc">宁大科院毕业生服务平台 · 企业招聘管理中心</p>
        </div>
        <div class="banner-stats">
          <div class="stat-item">
            <span class="stat-num">{{ overview.recruitmentCount || 0 }}</span>
            <span class="stat-label">发布岗位</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">{{ overview.intentionCount || 0 }}</span>
            <span class="stat-label">收到意向</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷功能卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="func-card" @click="$router.push('/service/recruitment')">
          <el-icon :size="32" color="#1a3c6e"><Document /></el-icon>
          <div class="func-text">
            <span class="func-title">招聘管理</span>
            <span class="func-desc">发布和管理招聘岗位</span>
          </div>
          <el-icon class="func-arrow"><ArrowRight /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="func-card" @click="$router.push('/service/intention')">
          <el-icon :size="32" color="#4CAF50"><User /></el-icon>
          <div class="func-text">
            <span class="func-title">求职意向</span>
            <span class="func-desc">查看毕业生求职意向</span>
          </div>
          <el-icon class="func-arrow"><ArrowRight /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="func-card" @click="$router.push('/service/forum')">
          <el-icon :size="32" color="#FF9800"><ChatDotRound /></el-icon>
          <div class="func-text">
            <span class="func-title">校友交流</span>
            <span class="func-desc">参与校企交流讨论</span>
          </div>
          <el-icon class="func-arrow"><ArrowRight /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="func-card" @click="$router.push('/service/notice')">
          <el-icon :size="32" color="#546E7A"><Bell /></el-icon>
          <div class="func-text">
            <span class="func-title">通知公告</span>
            <span class="func-desc">查看最新平台公告</span>
          </div>
          <el-icon class="func-arrow"><ArrowRight /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 下方内容 -->
    <el-row :gutter="20">
      <!-- 我的招聘岗位 -->
      <el-col :span="14">
        <div class="content-card">
          <div class="card-header">
            <h3>我的招聘岗位</h3>
            <el-button link type="primary" @click="$router.push('/service/recruitment')">管理岗位</el-button>
          </div>
          <el-table :data="myRecruitments" stripe style="width: 100%" max-height="320">
            <el-table-column prop="jobTitle" label="岗位名称" min-width="120" />
            <el-table-column prop="salaryRange" label="薪资" width="120" />
            <el-table-column prop="workCity" label="城市" width="80" />
            <el-table-column prop="hireCount" label="人数" width="60" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '招聘中' : '已关闭' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="myRecruitments.length === 0" description="暂未发布招聘岗位" :image-size="60" />
        </div>
      </el-col>

      <!-- 最新通知 -->
      <el-col :span="10">
        <div class="content-card">
          <div class="card-header">
            <h3>最新通知</h3>
            <el-button link type="primary" @click="$router.push('/service/notice')">查看全部</el-button>
          </div>
          <div class="notice-list">
            <div v-for="item in notices" :key="item.id" class="notice-item">
              <div class="notice-dot"></div>
              <div class="notice-content">
                <span class="notice-title">{{ item.title }}</span>
                <span class="notice-time">{{ item.createTime?.substring(0, 10) }}</span>
              </div>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无通知" :image-size="60" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const userStore = useUserStore()

const overview = ref({})
const myRecruitments = ref([])
const notices = ref([])
const myCompanyId = ref(null)

/** 加载企业信息并获取 companyId */
const loadCompanyInfo = async () => {
  try {
    const res = await request.get('/api/company/mine')
    if (res.code === 200 && res.data) {
      myCompanyId.value = res.data.id
    }
  } catch (e) {
    console.error('获取企业信息失败', e)
  }
}

/** 加载企业概览 */
const loadOverview = async () => {
  try {
    const res = await request.get('/api/statistics/overview')
    if (res.code === 200) {
      overview.value = res.data || {}
    }
  } catch (e) {
    console.error('加载概览失败', e)
  }
}

/** 加载我的招聘岗位 */
const loadMyRecruitments = async () => {
  if (!myCompanyId.value) return
  try {
    const res = await request.get('/api/recruitment/list', { params: { companyId: myCompanyId.value, pageNum: 1, pageSize: 10 } })
    if (res.code === 200) {
      myRecruitments.value = res.data?.list || []
      overview.value.recruitmentCount = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载招聘岗位失败', e)
  }
}

/** 加载通知 */
const loadNotices = async () => {
  try {
    const res = await request.get('/api/notice/list', { params: { pageNum: 1, pageSize: 6 } })
    if (res.code === 200) {
      notices.value = res.data?.records || res.data?.list || []
    }
  } catch (e) {
    console.error('加载通知失败', e)
  }
}

onMounted(async () => {
  await loadCompanyInfo()
  loadOverview()
  loadMyRecruitments()
  loadNotices()
})
</script>

<style scoped>
.company-home {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #00897B 0%, #26A69A 60%, #4DB6AC 100%);
  border-radius: 12px;
  padding: 30px 36px;
  color: #fff;
}
.banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.welcome-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 6px;
}
.welcome-desc {
  font-size: 14px;
  color: rgba(255,255,255,0.75);
  margin: 0;
}
.banner-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}
.stat-item {
  text-align: center;
}
.stat-num {
  display: block;
  font-size: 32px;
  font-weight: 700;
}
.stat-label {
  display: block;
  font-size: 13px;
  color: rgba(255,255,255,0.7);
  margin-top: 2px;
}
.stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(255,255,255,0.3);
}
/* 功能卡片 */
.func-card {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  transition: all 0.2s;
}
.func-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.func-text {
  flex: 1;
}
.func-title {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.func-desc {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}
.func-arrow {
  color: #c0c4cc;
}
/* 内容卡片 */
.content-card {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}
/* 通知列表 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.notice-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}
.notice-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #1a3c6e;
  margin-top: 7px;
  flex-shrink: 0;
}
.notice-content {
  flex: 1;
}
.notice-title {
  display: block;
  font-size: 14px;
  color: #303133;
  line-height: 1.4;
}
.notice-time {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}
</style>
