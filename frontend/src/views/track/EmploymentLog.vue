<template>
  <!-- 就业变更日志页面 -->
  <div class="employment-log-container">
    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="graduateId" label="毕业生ID" />
      <el-table-column prop="changeField" label="变更字段" />
      <el-table-column prop="oldValue" label="旧值" />
      <el-table-column prop="newValue" label="新值" />
      <el-table-column label="变更时间">
        <template #default="{ row }">
          {{ formatTime(row.changeTime) }}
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/timeFormat'

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const tableData = ref([])
const loading = ref(false)

/** 加载就业变更日志列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/employment-log/list', {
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
    console.error('加载就业变更日志失败', e)
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.employment-log-container {
  padding: 20px;
}
.pagination-wrapper {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>
