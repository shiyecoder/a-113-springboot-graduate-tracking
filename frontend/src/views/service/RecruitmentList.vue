<template>
  <!-- 招聘信息管理页面 -->
  <div class="recruitment-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="职位">
        <el-input v-model="queryParams.jobTitle" placeholder="请输入职位名称" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="城市">
        <el-input v-model="queryParams.workCity" placeholder="请输入工作城市" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态" v-if="canManage">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 180px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已关闭" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon> 重置
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <div class="toolbar" v-if="canManage">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 发布招聘
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="companyName" label="企业名称" />
      <el-table-column prop="jobTitle" label="职位名称" />
      <el-table-column prop="salaryRange" label="薪资范围" />
      <el-table-column prop="workCity" label="工作城市" />
      <el-table-column prop="educationReq" label="学历要求" />
      <el-table-column prop="hireCount" label="招聘人数" />
      <el-table-column label="截止日期">
        <template #default="{ row }">
          {{ formatTime(row.deadline, 'YYYY-MM-DD') }}
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button v-if="isAdmin" type="warning" link @click="handleAudit(row)">审核</el-button>
          <el-button v-if="canManage" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="canManage" type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 查看详情弹窗 -->
    <el-dialog title="招聘详情" v-model="viewDialogVisible" width="650px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="企业名称">{{ viewData.companyName }}</el-descriptions-item>
        <el-descriptions-item label="职位名称">{{ viewData.jobTitle }}</el-descriptions-item>
        <el-descriptions-item label="薪资范围">{{ viewData.salaryRange }}</el-descriptions-item>
        <el-descriptions-item label="工作城市">{{ viewData.workCity }}</el-descriptions-item>
        <el-descriptions-item label="学历要求">{{ viewData.educationReq }}</el-descriptions-item>
        <el-descriptions-item label="专业要求">{{ viewData.majorReq }}</el-descriptions-item>
        <el-descriptions-item label="招聘人数">{{ viewData.hireCount }}</el-descriptions-item>
        <el-descriptions-item label="截止日期">{{ formatTime(viewData.deadline, 'YYYY-MM-DD') }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(viewData.status)">{{ statusText(viewData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(viewData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="职位描述" :span="2">
          <div style="white-space: pre-wrap;">{{ viewData.jobDescription }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog title="审核招聘信息" v-model="auditDialogVisible" width="400px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="职位">{{ auditData.jobTitle }}</el-form-item>
        <el-form-item label="企业">{{ auditData.companyName }}</el-form-item>
        <el-form-item label="审核操作">
          <el-radio-group v-model="auditStatus">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
            <el-radio :value="3">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitAudit" :loading="auditLoading">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="职位名称" prop="jobTitle">
          <el-input v-model="formData.jobTitle" placeholder="请输入职位名称" />
        </el-form-item>
        <el-form-item label="薪资范围" prop="salaryRange">
          <el-input v-model="formData.salaryRange" placeholder="如：8k-15k" />
        </el-form-item>
        <el-form-item label="工作城市" prop="workCity">
          <el-input v-model="formData.workCity" placeholder="请输入工作城市" />
        </el-form-item>
        <el-form-item label="学历要求" prop="educationReq">
          <el-input v-model="formData.educationReq" placeholder="如：本科" />
        </el-form-item>
        <el-form-item label="专业要求" prop="majorReq">
          <el-input v-model="formData.majorReq" placeholder="请输入专业要求" />
        </el-form-item>
        <el-form-item label="招聘人数" prop="hireCount">
          <el-input-number v-model="formData.hireCount" :min="1" placeholder="请输入招聘人数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker v-model="formData.deadline" type="date" placeholder="请选择截止日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="职位描述" prop="jobDescription">
          <el-input v-model="formData.jobDescription" type="textarea" :rows="5" placeholder="请输入职位描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'
import { useUserStore } from '../../store/user'

// 当前登录用户信息
const userStore = useUserStore()
// 管理员（roleId 1-3）
const isAdmin = computed(() => userStore.user?.roleId && userStore.user.roleId <= 3)
// 企业用户
const isCompany = computed(() => userStore.user?.roleId === 5)
// 管理员或企业可以操作
const canManage = computed(() => isAdmin.value || isCompany.value)

// 企业用户的 companyId
const myCompanyId = ref(null)

// 状态文本映射
const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已关闭' }
  return map[status] ?? '未知'
}

// 状态标签颜色映射
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || ''
}

// 查询参数
const queryParams = reactive({
  jobTitle: '',
  workCity: '',
  status: null
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 查看详情弹窗
const viewDialogVisible = ref(false)
const viewData = ref({})

// 审核弹窗
const auditDialogVisible = ref(false)
const auditData = ref({})
const auditStatus = ref(1)
const auditLoading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('发布招聘')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  companyId: null,
  jobTitle: '',
  salaryRange: '',
  workCity: '',
  educationReq: '',
  majorReq: '',
  hireCount: 1,
  deadline: '',
  jobDescription: '',
  status: 0
})

// 表单校验规则
const formRules = {
  jobTitle: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  workCity: [{ required: true, message: '请输入工作城市', trigger: 'blur' }],
  hireCount: [{ required: true, message: '请输入招聘人数', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

/** 加载招聘信息列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/recruitment/list', {
      params: {
        jobTitle: queryParams.jobTitle || undefined,
        workCity: queryParams.workCity || undefined,
        status: canManage.value ? (queryParams.status != null ? queryParams.status : undefined) : 1,
        companyId: isCompany.value ? myCompanyId.value : undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载招聘信息列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/** 重置搜索条件 */
const resetSearch = () => {
  queryParams.jobTitle = ''
  queryParams.workCity = ''
  queryParams.status = null
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.companyId = null
  formData.jobTitle = ''
  formData.salaryRange = ''
  formData.workCity = ''
  formData.educationReq = ''
  formData.majorReq = ''
  formData.hireCount = 1
  formData.deadline = ''
  formData.jobDescription = ''
  formData.status = 0
}

/** 查看详情 */
const handleView = async (row) => {
  try {
    const res = await request.get(`/api/recruitment/${row.id}`)
    if (res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    }
  } catch (e) {
    console.error('查看招聘详情失败', e)
  }
}

/** 打开审核弹窗 */
const handleAudit = (row) => {
  auditData.value = row
  auditStatus.value = 1
  auditDialogVisible.value = true
}

/** 提交审核 */
const submitAudit = async () => {
  auditLoading.value = true
  try {
    const res = await request.put('/api/recruitment/audit', {
      id: auditData.value.id,
      status: auditStatus.value
    })
    if (res.code === 200) {
      ElMessage.success('审核成功')
      auditDialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (e) {
    console.error('审核失败', e)
  } finally {
    auditLoading.value = false
  }
}

/** 打开新增弹窗 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '发布招聘'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑招聘信息'
  Object.assign(formData, {
    id: row.id,
    jobTitle: row.jobTitle,
    salaryRange: row.salaryRange,
    workCity: row.workCity,
    educationReq: row.educationReq,
    majorReq: row.majorReq,
    hireCount: row.hireCount,
    deadline: row.deadline,
    jobDescription: row.jobDescription
  })
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  // 企业用户自动设置 companyId
  if (isCompany.value) {
    if (!myCompanyId.value) {
      ElMessage.error('未获取到企业信息，请刷新页面后重试')
      return
    }
    formData.companyId = myCompanyId.value
  }
  // 新增时默认待审核
  if (!isEdit.value && formData.status == null) {
    formData.status = 0
  }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/recruitment', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      const res = await request.post('/api/recruitment', formData)
      if (res.code === 200) {
        ElMessage.success('发布成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '发布失败')
      }
    }
  } catch (e) {
    console.error('提交失败', e)
  } finally {
    submitLoading.value = false
  }
}

/** 删除招聘信息 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该招聘信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/recruitment/${row.id}`)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (e) {
      console.error('删除失败', e)
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(async () => {
  // 企业用户先获取自己的 companyId
  if (isCompany.value) {
    try {
      const res = await request.get('/api/company/mine')
      if (res.code === 200 && res.data) {
        myCompanyId.value = res.data.id
      }
    } catch (e) {
      console.error('获取企业信息失败', e)
    }
  }
  loadData()
})
</script>

<style scoped>
.recruitment-list-container {
  padding: 20px;
}
.search-form {
  margin-bottom: 15px;
}
.toolbar {
  margin-bottom: 15px;
}
.pagination-wrapper {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>
