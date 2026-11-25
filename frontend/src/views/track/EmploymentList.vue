<template>
  <!-- 就业信息管理页面 -->
  <div class="employment-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="毕业生">
        <el-input v-model="queryParams.graduateName" placeholder="请输入毕业生姓名" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="就业状态">
        <el-select v-model="queryParams.employmentStatus" placeholder="全部状态" clearable style="width: 180px">
          <el-option label="就业" value="就业" />
          <el-option label="待业" value="待业" />
          <el-option label="升学" value="升学" />
          <el-option label="创业" value="创业" />
          <el-option label="入伍" value="入伍" />
          <el-option label="出国深造" value="出国深造" />
        </el-select>
      </el-form-item>
      <el-form-item label="行业">
        <el-input v-model="queryParams.industry" placeholder="请输入行业" clearable @keyup.enter="handleSearch" />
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
    <div class="toolbar" v-if="isAdmin">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增就业信息
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="graduateName" label="毕业生姓名" />
      <el-table-column prop="studentNo" label="学号" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="jobTitle" label="职位" />
      <el-table-column prop="salaryRange" label="薪资范围" />
      <el-table-column prop="industry" label="行业" />
      <el-table-column prop="city" label="城市" />
      <el-table-column label="就业状态">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.employmentStatus)">{{ row.employmentStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="专业相关">
        <template #default="{ row }">
          {{ row.isMajorRelated == 1 ? '是' : '否' }}
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="120" v-if="isAdmin">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="毕业生" prop="graduateId">
          <el-select v-model="formData.graduateId" filterable placeholder="请搜索选择毕业生" style="width: 100%">
            <el-option v-for="g in graduateList" :key="g.id" :label="g.realName + '(' + g.studentNo + ')'" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="formData.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="职位" prop="jobTitle">
          <el-input v-model="formData.jobTitle" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="薪资范围" prop="salaryRange">
          <el-input v-model="formData.salaryRange" placeholder="如：5k-8k" />
        </el-form-item>
        <el-form-item label="行业" prop="industry">
          <el-input v-model="formData.industry" placeholder="请输入行业" />
        </el-form-item>
        <el-form-item label="工作城市" prop="city">
          <el-input v-model="formData.city" placeholder="请输入工作城市" />
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="formData.entryDate" type="date" placeholder="请选择入职日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="就业状态" prop="employmentStatus">
          <el-select v-model="formData.employmentStatus" placeholder="请选择就业状态" style="width: 100%">
            <el-option label="就业" value="就业" />
            <el-option label="待业" value="待业" />
            <el-option label="升学" value="升学" />
            <el-option label="创业" value="创业" />
            <el-option label="入伍" value="入伍" />
            <el-option label="出国深造" value="出国深造" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业相关" prop="isMajorRelated">
          <el-select v-model="formData.isMajorRelated" placeholder="请选择" style="width: 100%">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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

const userStore = useUserStore()
/** 是否为管理员角色（roleId 1-3） */
const isAdmin = computed(() => userStore.user?.roleId && userStore.user.roleId <= 3)

// 就业状态标签颜色映射
const statusTagType = (status) => {
  const map = {
    '就业': 'success',
    '待业': 'warning',
    '升学': 'primary',
    '创业': 'info',
    '入伍': 'danger',
    '出国深造': 'primary'
  }
  return map[status] || ''
}

// 查询参数
const queryParams = reactive({
  graduateName: '',
  employmentStatus: '',
  industry: ''
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增就业信息')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  graduateId: null,
  companyName: '',
  jobTitle: '',
  salaryRange: '',
  industry: '',
  city: '',
  entryDate: '',
  employmentStatus: '',
  isMajorRelated: null,
  remark: ''
})

// 毕业生列表（用于下拉选择）
const graduateList = ref([])

// 表单校验规则
const formRules = {
  graduateId: [{ required: true, message: '请选择毕业生', trigger: 'change' }],
  employmentStatus: [{ required: true, message: '请选择就业状态', trigger: 'change' }]
}

/** 加载毕业生列表（用于下拉选择） */
const loadGraduates = async () => {
  try {
    const res = await request.get('/api/graduate/list', { params: { pageNum: 1, pageSize: 1000 } })
    if (res.code === 200) {
      graduateList.value = res.data.list || []
    }
  } catch (e) {
    console.error('加载毕业生列表失败', e)
  }
}

/** 加载就业信息列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/employment/list', {
      params: {
        graduateName: queryParams.graduateName || undefined,
        employmentStatus: queryParams.employmentStatus || undefined,
        industry: queryParams.industry || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载就业信息列表失败', e)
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
  queryParams.graduateName = ''
  queryParams.employmentStatus = ''
  queryParams.industry = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.graduateId = null
  formData.companyName = ''
  formData.jobTitle = ''
  formData.salaryRange = ''
  formData.industry = ''
  formData.city = ''
  formData.entryDate = ''
  formData.employmentStatus = ''
  formData.isMajorRelated = null
  formData.remark = ''
}

/** 打开新增弹窗 */
const handleAdd = async () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增就业信息'
  await loadGraduates()
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = async (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑就业信息'
  await loadGraduates()
  Object.assign(formData, {
    id: row.id,
    graduateId: row.graduateId,
    companyName: row.companyName,
    jobTitle: row.jobTitle,
    salaryRange: row.salaryRange,
    industry: row.industry,
    city: row.city,
    entryDate: row.entryDate,
    employmentStatus: row.employmentStatus,
    isMajorRelated: row.isMajorRelated,
    remark: row.remark
  })
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/employment', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      const res = await request.post('/api/employment', formData)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '新增失败')
      }
    }
  } catch (e) {
    console.error('提交失败', e)
  } finally {
    submitLoading.value = false
  }
}

/** 删除就业信息 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除该就业信息吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/employment/${row.id}`)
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
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.employment-list-container {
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
