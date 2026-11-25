<template>
  <!-- 求职意向管理页面 -->
  <div class="intention-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="期望城市">
        <el-input v-model="queryParams.expectedCity" placeholder="请输入期望城市" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="期望行业">
        <el-input v-model="queryParams.expectedIndustry" placeholder="请输入期望行业" clearable @keyup.enter="handleSearch" />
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
        <el-icon><Plus /></el-icon> 新增求职意向
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="graduateName" label="毕业生姓名" />
      <el-table-column prop="expectedJob" label="期望职位" />
      <el-table-column prop="expectedCity" label="期望城市" />
      <el-table-column prop="expectedSalary" label="期望薪资" />
      <el-table-column prop="expectedIndustry" label="期望行业" />
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
    <el-dialog title="求职意向详情" v-model="viewDialogVisible" width="550px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="毕业生">{{ viewData.graduateName }}</el-descriptions-item>
        <el-descriptions-item label="期望职位">{{ viewData.expectedJob }}</el-descriptions-item>
        <el-descriptions-item label="期望城市">{{ viewData.expectedCity }}</el-descriptions-item>
        <el-descriptions-item label="期望薪资">{{ viewData.expectedSalary }}</el-descriptions-item>
        <el-descriptions-item label="期望行业" :span="2">{{ viewData.expectedIndustry }}</el-descriptions-item>
        <el-descriptions-item label="自我介绍" :span="2">
          <div style="white-space: pre-wrap;">{{ viewData.selfIntroduction }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="期望职位" prop="expectedJob">
          <el-input v-model="formData.expectedJob" placeholder="请输入期望职位" />
        </el-form-item>
        <el-form-item label="期望城市" prop="expectedCity">
          <el-input v-model="formData.expectedCity" placeholder="请输入期望城市" />
        </el-form-item>
        <el-form-item label="期望薪资" prop="expectedSalary">
          <el-input v-model="formData.expectedSalary" placeholder="如：8k-15k" />
        </el-form-item>
        <el-form-item label="期望行业" prop="expectedIndustry">
          <el-input v-model="formData.expectedIndustry" placeholder="请输入期望行业" />
        </el-form-item>
        <el-form-item label="自我介绍" prop="selfIntroduction">
          <el-input v-model="formData.selfIntroduction" type="textarea" :rows="5" placeholder="请输入自我介绍" />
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
const isAdmin = computed(() => userStore.user?.roleId && userStore.user.roleId <= 3)
const isGraduate = computed(() => userStore.user?.roleId === 4)
// 毕业生或管理员可以编辑意向
const canManage = computed(() => isAdmin.value || isGraduate.value)
// 毕业生对应的 graduateId
const myGraduateId = ref(null)

// 查询参数
const queryParams = reactive({
  expectedCity: '',
  expectedIndustry: ''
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

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增求职意向')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  graduateId: null,
  expectedJob: '',
  expectedCity: '',
  expectedSalary: '',
  expectedIndustry: '',
  selfIntroduction: ''
})

// 表单校验规则
const formRules = {
  expectedJob: [{ required: true, message: '请输入期望职位', trigger: 'blur' }],
  expectedCity: [{ required: true, message: '请输入期望城市', trigger: 'blur' }]
}

/** 加载求职意向列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/intention/list', {
      params: {
        expectedCity: queryParams.expectedCity || undefined,
        expectedIndustry: queryParams.expectedIndustry || undefined,
        graduateId: isGraduate.value ? myGraduateId.value : undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载求职意向列表失败', e)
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
  queryParams.expectedCity = ''
  queryParams.expectedIndustry = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.graduateId = null
  formData.expectedJob = ''
  formData.expectedCity = ''
  formData.expectedSalary = ''
  formData.expectedIndustry = ''
  formData.selfIntroduction = ''
}

/** 查看详情 */
const handleView = async (row) => {
  try {
    const res = await request.get(`/api/intention/${row.id}`)
    if (res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    }
  } catch (e) {
    console.error('查看求职意向详情失败', e)
  }
}

/** 打开新增弹窗 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增求职意向'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑求职意向'
  Object.assign(formData, {
    id: row.id,
    graduateId: row.graduateId,
    expectedJob: row.expectedJob,
    expectedCity: row.expectedCity,
    expectedSalary: row.expectedSalary,
    expectedIndustry: row.expectedIndustry,
    selfIntroduction: row.selfIntroduction
  })
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  // 毕业生用户自动设置 graduateId
  if (isGraduate.value) {
    if (!myGraduateId.value) {
      ElMessage.error('未获取到毕业生信息，请联系管理员检查账号关联')
      return
    }
    formData.graduateId = myGraduateId.value
  }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/intention', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      const res = await request.post('/api/intention', formData)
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

/** 删除求职意向 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该求职意向吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/intention/${row.id}`)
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
  // 毕业生需先获取自己的 graduateId
  if (isGraduate.value) {
    try {
      const res = await request.get('/api/graduate/mine')
      if (res.code === 200 && res.data) {
        myGraduateId.value = res.data.id
      }
    } catch (e) {
      console.error('获取毕业生信息失败', e)
    }
  }
  loadData()
})
</script>

<style scoped>
.intention-list-container {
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
