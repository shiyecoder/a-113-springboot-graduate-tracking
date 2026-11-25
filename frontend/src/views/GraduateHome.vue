<template>
  <!-- 毕业生门户首页 -->
  <div class="graduate-home">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="welcome-title">你好，{{ userStore.user?.realName || '同学' }} 👋</h1>
          <p class="welcome-desc">欢迎回到宁大科院毕业生服务平台，祝你前程似锦</p>
        </div>
        <div class="banner-illustration">
          <svg viewBox="0 0 200 160" fill="none" class="illust-svg">
            <circle cx="100" cy="80" r="60" fill="rgba(255,255,255,0.08)"/>
            <path d="M100 30L60 50v10l40 20 40-20V50L100 30z" fill="rgba(255,255,255,0.6)"/>
            <path d="M70 55v20l30 18 30-18V55L100 70 70 55z" fill="rgba(255,255,255,0.35)"/>
            <rect x="85" y="22" width="30" height="4" rx="2" fill="rgba(255,255,255,0.5)"/>
            <line x1="100" y1="70" x2="100" y2="105" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
            <circle cx="100" cy="108" r="4" fill="rgba(255,255,255,0.4)"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- 我的就业状态 -->
    <div class="status-section">
      <div class="section-header">
        <h3>我的就业状态</h3>
        <el-button type="primary" size="small" @click="openEmploymentDialog">填报/修改就业信息</el-button>
      </div>
      <div class="status-cards">
        <div class="status-card" :class="'status-' + (myStatus.employmentStatus || 'unknown')">
          <el-icon :size="28"><Briefcase /></el-icon>
          <div class="status-info">
            <span class="status-label">当前状态</span>
            <span class="status-value">{{ myStatus.employmentStatus || '未填报' }}</span>
          </div>
        </div>
        <div class="status-card">
          <el-icon :size="28" color="#2d5fa0"><OfficeBuilding /></el-icon>
          <div class="status-info">
            <span class="status-label">就职单位</span>
            <span class="status-value">{{ myStatus.companyName || '暂无' }}</span>
          </div>
        </div>
        <div class="status-card">
          <el-icon :size="28" color="#4CAF50"><Position /></el-icon>
          <div class="status-info">
            <span class="status-label">工作岗位</span>
            <span class="status-value">{{ myStatus.jobTitle || '暂无' }}</span>
          </div>
        </div>
        <div class="status-card">
          <el-icon :size="28" color="#FF9800"><Location /></el-icon>
          <div class="status-info">
            <span class="status-label">工作城市</span>
            <span class="status-value">{{ myStatus.city || '暂无' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 + 最新动态 -->
    <div class="main-grid">
      <!-- 快捷服务入口 -->
      <div class="quick-entry">
        <div class="section-header">
          <h3>快捷服务</h3>
        </div>
        <div class="entry-grid">
          <div class="entry-item" @click="$router.push('/service/recruitment')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#1a3c6e,#2d5fa0)">
              <el-icon :size="24" color="#fff"><Search /></el-icon>
            </div>
            <span>招聘信息</span>
          </div>
          <div class="entry-item" @click="$router.push('/service/guidance')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#4CAF50,#66BB6A)">
              <el-icon :size="24" color="#fff"><Reading /></el-icon>
            </div>
            <span>就业指导</span>
          </div>
          <div class="entry-item" @click="$router.push('/service/forum')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#FF9800,#FFB74D)">
              <el-icon :size="24" color="#fff"><ChatDotRound /></el-icon>
            </div>
            <span>校友交流</span>
          </div>
          <div class="entry-item" @click="$router.push('/service/intention')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#9C27B0,#BA68C8)">
              <el-icon :size="24" color="#fff"><Edit /></el-icon>
            </div>
            <span>求职意向</span>
          </div>
          <div class="entry-item" @click="$router.push('/track/employment')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#00897B,#26A69A)">
              <el-icon :size="24" color="#fff"><DataLine /></el-icon>
            </div>
            <span>就业信息</span>
          </div>
          <div class="entry-item" @click="$router.push('/service/notice')">
            <div class="entry-icon" style="background:linear-gradient(135deg,#546E7A,#78909C)">
              <el-icon :size="24" color="#fff"><Bell /></el-icon>
            </div>
            <span>通知公告</span>
          </div>
        </div>
      </div>

      <!-- 最新通知 -->
      <div class="recent-notices">
        <div class="section-header">
          <h3>最新通知</h3>
          <el-button link type="primary" @click="$router.push('/service/notice')">查看全部</el-button>
        </div>
        <div class="notice-list">
          <div v-for="item in notices" :key="item.id" class="notice-item">
            <el-tag size="small" :type="item.type === '紧急' ? 'danger' : 'info'" class="notice-tag">{{ item.type || '通知' }}</el-tag>
            <span class="notice-title">{{ item.title }}</span>
            <span class="notice-time">{{ item.createTime?.substring(0, 10) }}</span>
          </div>
          <el-empty v-if="notices.length === 0" description="暂无通知" :image-size="60" />
        </div>
      </div>
    </div>

    <!-- 最新招聘 -->
    <div class="recent-recruitment">
      <div class="section-header">
        <h3>最新招聘</h3>
        <el-button link type="primary" @click="$router.push('/service/recruitment')">查看全部</el-button>
      </div>
      <el-row :gutter="16">
        <el-col :span="6" v-for="item in recruitments" :key="item.id">
          <div class="recruit-card" @click="$router.push('/service/recruitment')">
            <div class="recruit-title">{{ item.jobTitle }}</div>
            <div class="recruit-salary">{{ item.salaryRange || '面议' }}</div>
            <div class="recruit-info">
              <span>{{ item.companyName }}</span>
              <span>{{ item.workCity }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="recruitments.length === 0" description="暂无招聘信息" :image-size="60" />
    </div>

    <!-- 就业信息填报/修改弹窗 -->
    <el-dialog :title="empDialogTitle" v-model="empDialogVisible" width="600px" destroy-on-close>
      <el-form :model="empForm" :rules="empRules" ref="empFormRef" label-width="100px">
        <el-form-item label="就业状态" prop="employmentStatus">
          <el-select v-model="empForm.employmentStatus" placeholder="请选择就业状态" style="width: 100%">
            <el-option label="就业" value="就业" />
            <el-option label="待业" value="待业" />
            <el-option label="升学" value="升学" />
            <el-option label="创业" value="创业" />
            <el-option label="入伍" value="入伍" />
            <el-option label="出国深造" value="出国深造" />
          </el-select>
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="empForm.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="职位" prop="jobTitle">
          <el-input v-model="empForm.jobTitle" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="薪资范围">
          <el-input v-model="empForm.salaryRange" placeholder="如：5k-8k" />
        </el-form-item>
        <el-form-item label="行业">
          <el-input v-model="empForm.industry" placeholder="请输入行业" />
        </el-form-item>
        <el-form-item label="工作城市">
          <el-input v-model="empForm.city" placeholder="请输入工作城市" />
        </el-form-item>
        <el-form-item label="入职日期">
          <el-date-picker v-model="empForm.entryDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="专业相关">
          <el-select v-model="empForm.isMajorRelated" placeholder="请选择" style="width: 100%">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="empForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="empDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitEmployment" :loading="empSubmitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const userStore = useUserStore()

const myStatus = ref({})
const myGraduateId = ref(null)
const notices = ref([])
const recruitments = ref([])

// 就业信息弹窗相关
const empDialogVisible = ref(false)
const empDialogTitle = ref('填报就业信息')
const empFormRef = ref(null)
const empSubmitLoading = ref(false)
const isEmpEdit = ref(false)
const empForm = reactive({
  id: null,
  graduateId: null,
  employmentStatus: '',
  companyName: '',
  jobTitle: '',
  salaryRange: '',
  industry: '',
  city: '',
  entryDate: '',
  isMajorRelated: null,
  remark: ''
})
const empRules = {
  employmentStatus: [{ required: true, message: '请选择就业状态', trigger: 'change' }]
}

/** 加载我的就业状态：先获取毕业生信息，再获取就业信息 */
const loadMyStatus = async () => {
  try {
    const gradRes = await request.get('/api/graduate/mine')
    if (gradRes.code === 200 && gradRes.data) {
      myGraduateId.value = gradRes.data.id
      const empRes = await request.get('/api/employment/graduate/' + gradRes.data.id)
      if (empRes.code === 200 && empRes.data) {
        myStatus.value = empRes.data
      }
    }
  } catch (e) {
    console.error('加载就业状态失败', e)
  }
}

/** 打开就业信息填报/修改弹窗 */
const openEmploymentDialog = () => {
  if (myStatus.value && myStatus.value.id) {
    // 已有就业信息，修改
    isEmpEdit.value = true
    empDialogTitle.value = '修改就业信息'
    Object.assign(empForm, {
      id: myStatus.value.id,
      graduateId: myStatus.value.graduateId,
      employmentStatus: myStatus.value.employmentStatus || '',
      companyName: myStatus.value.companyName || '',
      jobTitle: myStatus.value.jobTitle || '',
      salaryRange: myStatus.value.salaryRange || '',
      industry: myStatus.value.industry || '',
      city: myStatus.value.city || '',
      entryDate: myStatus.value.entryDate || '',
      isMajorRelated: myStatus.value.isMajorRelated,
      remark: myStatus.value.remark || ''
    })
  } else {
    // 没有就业信息，新增
    isEmpEdit.value = false
    empDialogTitle.value = '填报就业信息'
    Object.assign(empForm, {
      id: null, graduateId: myGraduateId.value,
      employmentStatus: '', companyName: '', jobTitle: '',
      salaryRange: '', industry: '', city: '',
      entryDate: '', isMajorRelated: null, remark: ''
    })
  }
  empDialogVisible.value = true
}

/** 提交就业信息 */
const submitEmployment = async () => {
  const valid = await empFormRef.value.validate().catch(() => false)
  if (!valid) return
  if (!myGraduateId.value) {
    ElMessage.error('未获取到毕业生信息，请联系管理员检查账号关联')
    return
  }
  empForm.graduateId = myGraduateId.value
  empSubmitLoading.value = true
  try {
    if (isEmpEdit.value) {
      const res = await request.put('/api/employment', empForm)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        empDialogVisible.value = false
        loadMyStatus()
      } else { ElMessage.error(res.message || '修改失败') }
    } else {
      const res = await request.post('/api/employment', empForm)
      if (res.code === 200) {
        ElMessage.success('填报成功')
        empDialogVisible.value = false
        loadMyStatus()
      } else { ElMessage.error(res.message || '填报失败') }
    }
  } catch (e) { console.error('提交就业信息失败', e) }
  finally { empSubmitLoading.value = false }
}

/** 加载最新通知 */
const loadNotices = async () => {
  try {
    const res = await request.get('/api/notice/list', { params: { pageNum: 1, pageSize: 5 } })
    if (res.code === 200) {
      notices.value = res.data?.records || res.data?.list || []
    }
  } catch (e) {
    console.error('加载通知失败', e)
  }
}

/** 加载最新招聘（只显示已通过的） */
const loadRecruitments = async () => {
  try {
    const res = await request.get('/api/recruitment/list', { params: { status: 1, pageNum: 1, pageSize: 4 } })
    if (res.code === 200) {
      recruitments.value = res.data?.records || res.data?.list || []
    }
  } catch (e) {
    console.error('加载招聘信息失败', e)
  }
}

onMounted(() => {
  loadMyStatus()
  loadNotices()
  loadRecruitments()
})
</script>

<style scoped>
.graduate-home {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #1a3c6e 0%, #2d5fa0 60%, #4a7bc7 100%);
  border-radius: 12px;
  padding: 32px 40px;
  color: #fff;
}
.banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.welcome-title {
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 8px;
}
.welcome-desc {
  font-size: 15px;
  color: rgba(255,255,255,0.75);
  margin: 0;
}
.illust-svg {
  width: 150px;
  height: 120px;
}
/* 就业状态 */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}
.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}
.status-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.status-card {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.status-card:hover {
  transform: translateY(-2px);
}
.status-label {
  display: block;
  font-size: 12px;
  color: #909399;
}
.status-value {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-top: 2px;
}
.status-card:first-child .status-value { color: #1a3c6e; }
/* 主网格 */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}
/* 快捷入口 */
.entry-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}
.entry-item {
  background: #fff;
  border-radius: 10px;
  padding: 20px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.entry-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.entry-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.entry-item span {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}
/* 通知列表 */
.recent-notices {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.notice-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.notice-item:last-child { border-bottom: none; }
.notice-tag { flex-shrink: 0; }
.notice-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}
/* 招聘卡片 */
.recent-recruitment {
  margin-bottom: 20px;
}
.recruit-card {
  background: #fff;
  border-radius: 10px;
  padding: 18px;
  cursor: pointer;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  transition: all 0.2s;
}
.recruit-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.recruit-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}
.recruit-salary {
  font-size: 16px;
  font-weight: 700;
  color: #FF6B35;
  margin-bottom: 10px;
}
.recruit-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}
</style>
