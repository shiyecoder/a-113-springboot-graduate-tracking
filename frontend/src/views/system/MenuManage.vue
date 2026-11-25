<template>
  <!-- 菜单管理页面 -->
  <div class="menu-manage-container">
    <!-- 操作按钮 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd(null)">
        <el-icon><Plus /></el-icon> 新增顶级菜单
      </el-button>
    </div>

    <!-- 树形表格 -->
    <el-table
      :data="menuTree"
      border
      stripe
      v-loading="loading"
      row-key="id"
      :tree-props="{ children: 'children' }"
      class="data-table"
    >
      <el-table-column prop="name" label="菜单名称" />
      <el-table-column label="图标">
        <template #default="{ row }">
          <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由地址" />
      <el-table-column prop="component" label="组件路径" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="是否可见">
        <template #default="{ row }">
          <el-switch
            v-model="row.visible"
            :active-value="1"
            :inactive-value="0"
            @change="handleToggle(row, 'visible')"
          />
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleToggle(row, 'status')"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleAdd(row)">添加子菜单</el-button>
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="无（顶级菜单）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由地址" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由地址" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称，如 HomeFilled" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-switch v-model="formData.visible" :active-value="1" :inactive-value="0" active-text="显示" inactive-text="隐藏" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'

// 菜单树数据
const menuTree = ref([])
// 上级菜单下拉树选项（包含一个"无"的顶级选项）
const menuTreeOptions = ref([])
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  parentId: null,
  name: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

// 表单校验规则
const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/** 加载菜单树 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/menu/tree')
    if (res.code === 200) {
      menuTree.value = res.data || []
      // 构建上级菜单下拉选项
      menuTreeOptions.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.parentId = null
  formData.name = ''
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.sortOrder = 0
  formData.visible = 1
  formData.status = 1
}

/** 新增菜单（parentRow=null 表示顶级，parentRow有值表示子菜单） */
const handleAdd = (parentRow) => {
  resetForm()
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  isEdit.value = false
  dialogTitle.value = parentRow ? '添加子菜单' : '新增顶级菜单'
  dialogVisible.value = true
}

/** 编辑菜单 */
const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, {
    id: row.id,
    parentId: row.parentId,
    name: row.name,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    visible: row.visible,
    status: row.status
  })
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    // parentId为null或空时设为0表示顶级菜单
    const submitData = { ...formData, parentId: formData.parentId || 0 }
    if (isEdit.value) {
      const res = await request.put('/api/menu', submitData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
      }
    } else {
      const res = await request.post('/api/menu', submitData)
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

/** 切换可见性或状态后保存 */
const handleToggle = async (row, field) => {
  try {
    await request.put('/api/menu', row)
  } catch {
    // 还原
    row[field] = row[field] === 1 ? 0 : 1
  }
}

/** 删除菜单 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该菜单吗？删除后其子菜单也会一并删除。', '提示', { type: 'warning' }).then(async () => {
    const res = await request.delete('/api/menu/' + row.id)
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
.menu-manage-container {
  padding: 20px;
}
.toolbar {
  margin-bottom: 15px;
}
.data-table {
  width: 100%;
}
</style>
