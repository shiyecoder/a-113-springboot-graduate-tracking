<template>
  <!-- 毕业生信息管理页面 -->
  <div class="graduate-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="姓名">
        <el-input v-model="queryParams.realName" placeholder="请输入姓名" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="学号">
        <el-input v-model="queryParams.studentNo" placeholder="请输入学号" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="院系">
        <el-select v-model="queryParams.departmentId" placeholder="全部院系" clearable style="width: 180px" @change="handleDeptChange">
          <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="专业">
        <el-select v-model="queryParams.majorId" placeholder="全部专业" clearable style="width: 180px">
          <el-option v-for="major in filteredMajorList" :key="major.id" :label="major.name" :value="major.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="毕业年份">
        <el-select v-model="queryParams.graduationYear" placeholder="全部年份" clearable style="width: 180px">
          <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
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
    <div class="toolbar" v-if="isAdmin">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增毕业生
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="studentNo" label="学号" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column label="性别">
        <template #default="{ row }">
          {{ row.gender == 1 ? '男' : row.gender == 2 ? '女' : '' }}
        </template>
      </el-table-column>
      <el-table-column prop="departmentName" label="院系" />
      <el-table-column prop="majorName" label="专业" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="graduationYear" label="毕业年份" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button v-if="isAdmin" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="isAdmin" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    <el-dialog title="毕业生详情" v-model="viewDialogVisible" width="550px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ viewData.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ viewData.realName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ viewData.gender == 1 ? '男' : viewData.gender == 2 ? '女' : '' }}</el-descriptions-item>
        <el-descriptions-item label="院系">{{ viewData.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ viewData.majorName }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ viewData.className }}</el-descriptions-item>
        <el-descriptions-item label="入学年份">{{ viewData.enrollmentYear }}</el-descriptions-item>
        <el-descriptions-item label="毕业年份">{{ viewData.graduationYear }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ viewData.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ viewData.email }}</el-descriptions-item>
        <el-descriptions-item label="籍贯" :span="2">{{ viewData.hometown }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="formData.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="formData.gender" placeholder="请选择性别" style="width: 100%">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="院系" prop="departmentId">
          <el-select v-model="formData.departmentId" placeholder="请选择院系" style="width: 100%" @change="handleFormDeptChange">
            <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="majorId">
          <el-select v-model="formData.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="major in formMajorList" :key="major.id" :label="major.name" :value="major.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="formData.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="入学年份" prop="enrollmentYear">
          <el-select v-model="formData.enrollmentYear" placeholder="请选择入学年份" style="width: 100%">
            <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
          </el-select>
        </el-form-item>
        <el-form-item label="毕业年份" prop="graduationYear">
          <el-select v-model="formData.graduationYear" placeholder="请选择毕业年份" style="width: 100%">
            <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="籍贯" prop="hometown">
          <el-input v-model="formData.hometown" placeholder="请输入籍贯" />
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

// 年份选项（2020-2027）
const yearOptions = [2020, 2021, 2022, 2023, 2024, 2025, 2026, 2027]

// 查询参数
const queryParams = reactive({
  realName: '',
  studentNo: '',
  departmentId: null,
  majorId: null,
  graduationYear: null
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 院系和专业列表
const departmentList = ref([])
const filteredMajorList = ref([])
const formMajorList = ref([])

// 查看详情弹窗
const viewDialogVisible = ref(false)
const viewData = reactive({})

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增毕业生')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  studentNo: '',
  realName: '',
  gender: null,
  departmentId: null,
  majorId: null,
  className: '',
  enrollmentYear: null,
  graduationYear: null,
  phone: '',
  email: '',
  hometown: ''
})

// 表单校验规则
const formRules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择院系', trigger: 'change' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }]
}

/** 加载毕业生列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/graduate/list', {
      params: {
        realName: queryParams.realName || undefined,
        studentNo: queryParams.studentNo || undefined,
        departmentId: queryParams.departmentId || undefined,
        majorId: queryParams.majorId || undefined,
        graduationYear: queryParams.graduationYear || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载毕业生列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 加载所有院系 */
const loadDepartments = async () => {
  try {
    const res = await request.get('/api/department/all')
    if (res.code === 200) {
      departmentList.value = res.data || []
    }
  } catch (e) {
    console.error('加载院系列表失败', e)
  }
}

/** 根据院系ID加载专业列表 */
const loadMajorsByDept = async (deptId) => {
  if (!deptId) return []
  try {
    const res = await request.get(`/api/major/dept/${deptId}`)
    if (res.code === 200) {
      return res.data || []
    }
  } catch (e) {
    console.error('加载专业列表失败', e)
  }
  return []
}

/** 搜索栏院系变更 */
const handleDeptChange = async (val) => {
  queryParams.majorId = null
  if (val) {
    filteredMajorList.value = await loadMajorsByDept(val)
  } else {
    filteredMajorList.value = []
  }
}

/** 表单院系变更（级联） */
const handleFormDeptChange = async (val) => {
  formData.majorId = null
  if (val) {
    formMajorList.value = await loadMajorsByDept(val)
  } else {
    formMajorList.value = []
  }
}

/** 搜索 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/** 重置搜索条件 */
const resetSearch = () => {
  queryParams.realName = ''
  queryParams.studentNo = ''
  queryParams.departmentId = null
  queryParams.majorId = null
  queryParams.graduationYear = null
  filteredMajorList.value = []
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.studentNo = ''
  formData.realName = ''
  formData.gender = null
  formData.departmentId = null
  formData.majorId = null
  formData.className = ''
  formData.enrollmentYear = null
  formData.graduationYear = null
  formData.phone = ''
  formData.email = ''
  formData.hometown = ''
  formMajorList.value = []
}

/** 查看详情 */
const handleView = (row) => {
  Object.assign(viewData, row)
  viewDialogVisible.value = true
}

/** 打开新增弹窗 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增毕业生'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = async (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑毕业生'
  // 先加载对应院系的专业列表
  if (row.departmentId) {
    formMajorList.value = await loadMajorsByDept(row.departmentId)
  }
  Object.assign(formData, {
    id: row.id,
    studentNo: row.studentNo,
    realName: row.realName,
    gender: row.gender,
    departmentId: row.departmentId,
    majorId: row.majorId,
    className: row.className,
    enrollmentYear: row.enrollmentYear,
    graduationYear: row.graduationYear,
    phone: row.phone,
    email: row.email,
    hometown: row.hometown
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
      const res = await request.put('/api/graduate', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      const res = await request.post('/api/graduate', formData)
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

/** 删除毕业生 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除毕业生「${row.realName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/graduate/${row.id}`)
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
  loadDepartments()
  loadData()
})
</script>

<style scoped>
.graduate-list-container {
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
