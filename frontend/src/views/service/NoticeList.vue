<template>
  <!-- 通知公告管理页面 -->
  <div class="notice-list-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="标题">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 180px">
          <el-option label="就业通知" value="就业通知" />
          <el-option label="政策公告" value="政策公告" />
          <el-option label="系统通知" value="系统通知" />
          <el-option label="其他" value="其他" />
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
        <el-icon><Plus /></el-icon> 发布通知
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="title" label="标题" />
      <el-table-column label="类型">
        <template #default="{ row }">
          <el-tag :type="typeTagType(row.type)">{{ row.type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布者" />
      <el-table-column label="置顶">
        <template #default="{ row }">
          <el-tag v-if="row.isTop === 1" type="danger" size="small">置顶</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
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
    <el-dialog title="通知详情" v-model="viewDialogVisible" width="650px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="标题" :span="2">{{ viewData.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ viewData.type }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{ viewData.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="是否置顶">{{ viewData.isTop === 1 ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(viewData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div style="white-space: pre-wrap;">{{ viewData.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <!-- 附件下载 -->
      <div v-if="viewData.filePath" style="margin-top: 15px;">
        <el-link type="primary" :href="viewData.filePath" target="_blank">
          <el-icon><Download /></el-icon> 下载附件：{{ viewData.fileName || '附件' }}
        </el-link>
      </div>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="就业通知" value="就业通知" />
            <el-option label="政策公告" value="政策公告" />
            <el-option label="系统通知" value="系统通知" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="formData.content" type="textarea" :rows="6" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="formData.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="附件">
          <!-- 已有附件显示 -->
          <div v-if="formData.filePath && !fileRemoved" style="margin-bottom: 8px;">
            <el-link type="primary" :href="formData.filePath" target="_blank">{{ formData.fileName || '已上传附件' }}</el-link>
            <el-button type="danger" link @click="removeFile" style="margin-left: 10px;">删除</el-button>
          </div>
          <!-- 文件上传组件 -->
          <el-upload
            v-if="!formData.filePath || fileRemoved"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :limit="1"
            :on-exceed="handleExceed"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon> 上传附件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传文件，大小不超过10MB</div>
            </template>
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
import { Search, Refresh, Plus, Download, Upload } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.roleId && userStore.user.roleId <= 3)

// 类型标签颜色映射
const typeTagType = (type) => {
  const map = {
    '就业通知': 'primary',
    '政策公告': 'success',
    '系统通知': 'warning',
    '其他': 'info'
  }
  return map[type] || ''
}

// 上传请求头（携带Token）
const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

// 查询参数
const queryParams = reactive({
  title: '',
  type: ''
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
const dialogTitle = ref('发布通知')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)
const fileRemoved = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  title: '',
  type: '',
  content: '',
  isTop: 0,
  filePath: '',
  fileName: ''
})

// 表单校验规则
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

/** 加载通知公告列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/notice/list', {
      params: {
        title: queryParams.title || undefined,
        type: queryParams.type || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载通知公告列表失败', e)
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
  queryParams.title = ''
  queryParams.type = ''
  pageNum.value = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = null
  formData.title = ''
  formData.type = ''
  formData.content = ''
  formData.isTop = 0
  formData.filePath = ''
  formData.fileName = ''
  fileRemoved.value = false
}

/** 查看详情 */
const handleView = async (row) => {
  try {
    const res = await request.get(`/api/notice/${row.id}`)
    if (res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    }
  } catch (e) {
    console.error('查看通知详情失败', e)
  }
}

/** 打开新增弹窗 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '发布通知'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑通知'
  Object.assign(formData, {
    id: row.id,
    title: row.title,
    type: row.type,
    content: row.content,
    isTop: row.isTop || 0,
    filePath: row.filePath,
    fileName: row.fileName
  })
  dialogVisible.value = true
}

/** 删除附件 */
const removeFile = () => {
  formData.filePath = ''
  formData.fileName = ''
  fileRemoved.value = true
}

/** 文件上传成功回调 */
const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    formData.filePath = res.data
    formData.fileName = res.data.substring(res.data.lastIndexOf('/') + 1)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

/** 文件上传失败回调 */
const handleUploadError = () => {
  ElMessage.error('文件上传失败')
}

/** 超出文件数量限制 */
const handleExceed = () => {
  ElMessage.warning('最多只能上传1个文件')
}

/** 提交表单（新增或编辑） */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/notice', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } else {
      const res = await request.post('/api/notice', formData)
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

/** 删除通知公告 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该通知公告吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/api/notice/${row.id}`)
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
.notice-list-container {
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
