<template>
  <!-- 企业信息管理页面 -->
  <div class="company-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="企业名称">
        <el-input v-model="queryParams.companyName" placeholder="请输入企业名称" clearable @keyup.enter="handleSearch" />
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
        <el-icon><Plus /></el-icon> 新增企业
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="companyName" label="企业名称" />
      <el-table-column prop="creditCode" label="信用代码" />
      <el-table-column prop="contactPerson" label="联系人" />
      <el-table-column prop="contactPhone" label="联系电话" />
      <el-table-column prop="industry" label="行业" />
      <el-table-column prop="scale" label="企业规模" />
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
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
    <el-dialog title="企业详情" v-model="viewDialogVisible" width="650px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="企业名称" :span="2">{{ viewData.companyName }}</el-descriptions-item>
        <el-descriptions-item label="信用代码">{{ viewData.creditCode }}</el-descriptions-item>
        <el-descriptions-item label="行业">{{ viewData.industry }}</el-descriptions-item>
        <el-descriptions-item label="企业规模">{{ viewData.scale }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ viewData.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ viewData.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ viewData.email }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ viewData.address }}</el-descriptions-item>
        <el-descriptions-item label="企业Logo" :span="2">
          <el-image v-if="viewData.logo" :src="viewData.logo" style="width: 100px; height: 100px;" fit="contain" :preview-src-list="[viewData.logo]" />
          <span v-else>暂无</span>
        </el-descriptions-item>
        <el-descriptions-item label="企业描述" :span="2">
          <div style="white-space: pre-wrap;">{{ viewData.description }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatTime(viewData.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="企业名称" prop="companyName">
          <el-input v-model="formData.companyName" placeholder="请输入企业名称" />
        </el-form-item>
        <el-form-item label="信用代码" prop="creditCode">
          <el-input v-model="formData.creditCode" placeholder="请输入统一社会信用代码" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="行业" prop="industry">
          <el-input v-model="formData.industry" placeholder="请输入行业" />
        </el-form-item>
        <el-form-item label="企业规模" prop="scale">
          <el-input v-model="formData.scale" placeholder="如：50-100人" />
        </el-form-item>
        <el-form-item label="企业描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入企业描述" />
        </el-form-item>
        <el-form-item label="企业Logo">
          <el-upload
            class="logo-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
            :before-upload="beforeLogoUpload"
            accept="image/*"
          >
            <img v-if="formData.logo" :src="formData.logo" class="logo-preview" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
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

// 查询参数
const queryParams = reactive({ companyName: '', industry: '' })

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
const dialogTitle = ref('新增企业')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 上传请求头
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

// 表单数据
const formData = reactive({
  id: null,
  companyName: '',
  creditCode: '',
  contactPerson: '',
  contactPhone: '',
  email: '',
  address: '',
  industry: '',
  scale: '',
  description: '',
  logo: ''
})

// 表单校验规则
const formRules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }]
}

/** 加载企业列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/company/list', {
      params: {
        companyName: queryParams.companyName || undefined,
        industry: queryParams.industry || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/** 重置搜索 */
const resetSearch = () => {
  queryParams.companyName = ''
  queryParams.industry = ''
  handleSearch()
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.companyName = ''
  formData.creditCode = ''
  formData.contactPerson = ''
  formData.contactPhone = ''
  formData.email = ''
  formData.address = ''
  formData.industry = ''
  formData.scale = ''
  formData.description = ''
  formData.logo = ''
}

/** 查看详情 */
const handleView = (row) => {
  viewData.value = { ...row }
  viewDialogVisible.value = true
}

/** 新增 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增企业'
  dialogVisible.value = true
}

/** 编辑 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  isEdit.value = true
  dialogTitle.value = '编辑企业'
  dialogVisible.value = true
}

/** Logo上传前校验 */
const beforeLogoUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  return true
}

/** Logo上传成功回调 */
const handleLogoSuccess = (response) => {
  if (response.code === 200) {
    formData.logo = response.data
    ElMessage.success('Logo上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/company', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
      }
    } else {
      const res = await request.post('/api/company', formData)
      if (res.code === 200) {
        ElMessage.success('新增成功')
      }
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 删除 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该企业吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await request.delete('/api/company/' + row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.company-list-container {
  padding: 20px;
}
.search-form {
  margin-bottom: 15px;
}
.toolbar {
  margin-bottom: 15px;
}
.data-table {
  width: 100%;
}
.pagination-wrapper {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
.logo-uploader {
  display: inline-block;
}
.logo-uploader .logo-preview {
  width: 100px;
  height: 100px;
  object-fit: contain;
  display: block;
}
.logo-uploader .logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
}
.logo-uploader .logo-uploader-icon:hover {
  border-color: #409eff;
}
</style>
