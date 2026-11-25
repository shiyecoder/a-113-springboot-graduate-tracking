<template>
  <!-- 用户审核页面 - 仅显示待审核用户 -->
  <div class="user-audit-container">
    <!-- 页面标题提示 -->
    <div class="page-header">
      <el-icon :size="20"><Bell /></el-icon>
      <span>以下用户正在等待审核，请及时处理</span>
    </div>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="roleName" label="角色" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="注册时间">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150">
        <template #default="{ row }">
          <el-button type="success" link @click="handleApprove(row)">
            <el-icon><Check /></el-icon> 通过
          </el-button>
          <el-button type="danger" link @click="handleReject(row)">
            <el-icon><Close /></el-icon> 驳回
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态提示 -->
    <el-empty v-if="!loading && tableData.length === 0" description="暂无待审核用户" />

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Close, Bell } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

/** 加载待审核用户列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/user/audit', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载待审核用户失败', e)
  } finally {
    loading.value = false
  }
}

/** 审核通过 - 设置状态为1（正常） */
const handleApprove = (row) => {
  ElMessageBox.confirm(`确定通过用户「${row.realName || row.username}」的审核吗？`, '审核确认', {
    confirmButtonText: '确定通过',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      const res = await request.put('/api/user/status', { id: row.id, status: 1 })
      if (res.code === 200) {
        ElMessage.success('审核通过')
        loadData()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (e) {
      console.error('审核通过失败', e)
    }
  }).catch(() => {})
}

/** 审核驳回 - 设置状态为2（禁用） */
const handleReject = (row) => {
  ElMessageBox.confirm(`确定驳回用户「${row.realName || row.username}」的注册申请吗？`, '驳回确认', {
    confirmButtonText: '确定驳回',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.put('/api/user/status', { id: row.id, status: 2 })
      if (res.code === 200) {
        ElMessage.success('已驳回')
        loadData()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (e) {
      console.error('审核驳回失败', e)
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-audit-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 6px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  color: #1a3c6e;
  font-size: 15px;
  font-weight: 500;
  border-left: 4px solid #1a3c6e;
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
