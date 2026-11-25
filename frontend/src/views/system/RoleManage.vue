<template>
  <!-- 角色管理页面 -->
  <div class="role-manage-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="queryParams" class="search-form">
      <el-form-item label="角色名称">
        <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable @keyup.enter="handleSearch" />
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
        <el-icon><Plus /></el-icon> 新增角色
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="roleKey" label="角色标识" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">正常</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleAssignMenus(row)">分配菜单</el-button>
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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识，如 admin" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单弹窗 -->
    <el-dialog title="分配菜单" v-model="menuDialogVisible" width="500px" destroy-on-close>
      <el-tree
        ref="menuTreeRef"
        :data="filteredMenuTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :props="{ label: 'name', children: 'children' }"
        check-strictly
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSaveMenus" :loading="menuSubmitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'

// 查询参数
const queryParams = reactive({ roleName: '' })

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

// 表单校验规则
const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 分配菜单弹窗
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const filteredMenuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const menuSubmitLoading = ref(false)

/**
 * 递归过滤菜单树，隐藏"菜单管理"菜单项
 */
const filterMenuTree = (menus) => {
  return menus
    .filter(menu => menu.name !== '菜单管理')
    .map(menu => ({
      ...menu,
      children: menu.children ? filterMenuTree(menu.children) : []
    }))
}

/** 加载角色列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/role/list', {
      params: {
        roleName: queryParams.roleName || undefined,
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
  queryParams.roleName = ''
  handleSearch()
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.roleName = ''
  formData.roleKey = ''
  formData.description = ''
  formData.status = 1
}

/** 新增 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

/** 编辑 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      const res = await request.put('/api/role', formData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
      }
    } else {
      const res = await request.post('/api/role', formData)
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
  ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await request.delete('/api/role/' + row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

/** 打开分配菜单弹窗 */
const handleAssignMenus = async (row) => {
  currentRoleId.value = row.id
  // 加载所有菜单树
  const menuRes = await request.get('/api/menu/tree')
  if (menuRes.code === 200) {
    // 过滤掉"菜单管理"
    filteredMenuTree.value = filterMenuTree(menuRes.data || [])
  }
  // 加载角色已有菜单ID
  const idRes = await request.get('/api/menu/roleMenuIds/' + row.id)
  if (idRes.code === 200) {
    checkedMenuIds.value = idRes.data || []
  }
  menuDialogVisible.value = true
}

/** 保存分配的菜单 */
const handleSaveMenus = async () => {
  if (!menuTreeRef.value) return
  menuSubmitLoading.value = true
  try {
    // 获取选中和半选中的节点ID
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    const res = await request.post('/api/role/assignMenus', {
      roleId: currentRoleId.value,
      menuIds: menuIds
    })
    if (res.code === 200) {
      ElMessage.success('菜单分配成功')
      menuDialogVisible.value = false
    }
  } finally {
    menuSubmitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-manage-container {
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
</style>
