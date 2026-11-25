<template>
  <!-- 用户管理列表页面 -->
  <div class="user-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="姓名">
        <el-input v-model="queryParams.realName" placeholder="请输入真实姓名" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="queryParams.roleId" placeholder="全部角色" clearable style="width: 180px">
          <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
          <el-option label="待审核" :value="0" />
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="2" />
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
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增用户
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="roleName" label="角色" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">正常</el-tag>
          <el-tag v-else-if="row.status === 2" type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 1" type="success" link @click="handleToggleStatus(row, 1)">启用</el-button>
          <el-button v-if="row.status === 1" type="warning" link @click="handleToggleStatus(row, 2)">禁用</el-button>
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

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="formData.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            accept="image/*"
          >
            <img v-if="formData.avatar" :src="formData.avatar" class="avatar-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'

// 查询参数
const queryParams = reactive({
  realName: '',
  roleId: null,
  status: null
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 角色列表
const roleList = ref([])

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  roleId: null,
  phone: '',
  email: '',
  avatar: ''
})

// 上传请求头（携带token）
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

// 表单校验规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/** 加载用户列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/user/list', {
      params: {
        realName: queryParams.realName || undefined,
        roleId: queryParams.roleId || undefined,
        status: queryParams.status !== null && queryParams.status !== '' ? queryParams.status : undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载用户列表失败', e)
  } finally {
    loading.value = false
  }
}

/** 加载角色列表 */
const loadRoles = async () => {
  try {
    const res = await request.get('/api/role/all')
    if (res.code === 200) {
      roleList.value = res.data || []
    }
  } catch (e) {
    console.error('加载角色列表失败', e)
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
  queryParams.roleId = null
  queryParams.status = null
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.roleId = null
  formData.phone = ''
  formData.email = ''
  formData.avatar = ''
}

/** 打开新增弹窗 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑用户'
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    roleId: row.roleId,
    phone: row.phone,
    email: row.email,
    avatar: row.avatar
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
      // 编辑用户
      const res = await request.put('/api/user', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      // 新增用户
      const res = await request.post('/api/user', formData)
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

/** 删除用户 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除用户「${row.realName || row.username}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/user/${row.id}`)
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

/** 切换用户状态（启用/禁用） */
const handleToggleStatus = (row, status) => {
  const label = status === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定${label}用户「${row.realName || row.username}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.put('/api/user/status', { id: row.id, status })
      if (res.code === 200) {
        ElMessage.success(`${label}成功`)
        loadData()
      } else {
        ElMessage.error(res.message || `${label}失败`)
      }
    } catch (e) {
      console.error(`${label}失败`, e)
    }
  }).catch(() => {})
}

/** 头像上传成功回调 */
const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    formData.avatar = response.data
  } else {
    ElMessage.error('头像上传失败')
  }
}

/** 头像上传前校验 */
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

// 页面加载时获取数据
onMounted(() => {
  loadRoles()
  loadData()
})
</script>

<style scoped>
.user-list-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

.search-form {
  background: #fff;
  padding: 20px 20px 0;
  border-radius: 6px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.toolbar {
  margin-bottom: 16px;
}

.data-table {
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  background: #fff;
  padding: 12px 20px;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

/* 头像上传 */
.avatar-uploader {
  display: inline-block;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #1a3c6e;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
}

/* 深蓝色主题 */
:deep(.el-button--primary) {
  --el-button-bg-color: #1a3c6e;
  --el-button-border-color: #1a3c6e;
  --el-button-hover-bg-color: #2d5fa0;
  --el-button-hover-border-color: #2d5fa0;
  --el-button-active-bg-color: #153158;
  --el-button-active-border-color: #153158;
}

:deep(.el-table th.el-table__cell) {
  background-color: #f0f3f8;
  color: #1a3c6e;
  font-weight: 600;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #1a3c6e;
}
</style>
