<template>
  <!-- 数据报表页面 -->
  <div class="report-container">
    <!-- 筛选条件 -->
    <el-form :inline="true" :model="filterParams" class="search-form">
      <el-form-item label="院系">
        <el-select v-model="filterParams.departmentId" placeholder="全部院系" clearable style="width: 180px" @change="handleDeptChange">
          <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="专业">
        <el-select v-model="filterParams.majorId" placeholder="全部专业" clearable style="width: 180px">
          <el-option v-for="major in majorList" :key="major.id" :label="major.name" :value="major.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="毕业年份">
        <el-select v-model="filterParams.graduationYear" placeholder="全部年份" clearable style="width: 180px">
          <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadAllStats">
          <el-icon><Search /></el-icon> 查询
        </el-button>
        <el-button @click="resetFilter">
          <el-icon><Refresh /></el-icon> 重置
        </el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon> 导出Excel
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 标签页 -->
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 就业状态统计 -->
      <el-tab-pane label="就业状态统计" name="status">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="statusData" border stripe class="data-table">
              <el-table-column prop="name" label="就业状态" />
              <el-table-column prop="value" label="人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="statusChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 行业分布统计 -->
      <el-tab-pane label="行业分布" name="industry">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="industryData" border stripe class="data-table">
              <el-table-column prop="name" label="行业" />
              <el-table-column prop="value" label="人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="industryChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 薪资分布统计 -->
      <el-tab-pane label="薪资分布" name="salary">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="salaryData" border stripe class="data-table">
              <el-table-column prop="name" label="薪资范围" />
              <el-table-column prop="value" label="人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="salaryChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 城市分布统计 -->
      <el-tab-pane label="城市分布" name="city">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="cityData" border stripe class="data-table">
              <el-table-column prop="name" label="城市" />
              <el-table-column prop="value" label="人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="cityChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 院系就业统计 -->
      <el-tab-pane label="院系就业统计" name="department">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="departmentData" border stripe class="data-table">
              <el-table-column prop="name" label="院系" />
              <el-table-column prop="value" label="就业人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="deptChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 年度趋势 -->
      <el-tab-pane label="年度趋势" name="year">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-table :data="yearData" border stripe class="data-table">
              <el-table-column prop="name" label="年份" />
              <el-table-column prop="value" label="就业人数" />
            </el-table>
          </el-col>
          <el-col :span="12">
            <div ref="yearChartRef" class="chart-box"></div>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

// 配色方案
const colorPalette = ['#1a3c6e', '#2d5fa0', '#4a7bc7', '#6b9bd2', '#8bb5dd', '#2196F3', '#4CAF50', '#00897B', '#546E7A', '#78909C']

// 筛选参数
const filterParams = reactive({
  departmentId: null,
  majorId: null,
  graduationYear: null
})

// 下拉选项
const deptList = ref([])
const majorList = ref([])
const yearOptions = ref([])

// 当前标签页
const activeTab = ref('status')

// 统计数据
const statusData = ref([])
const industryData = ref([])
const salaryData = ref([])
const cityData = ref([])
const departmentData = ref([])
const yearData = ref([])

// 图表DOM引用
const statusChartRef = ref(null)
const industryChartRef = ref(null)
const salaryChartRef = ref(null)
const cityChartRef = ref(null)
const deptChartRef = ref(null)
const yearChartRef = ref(null)

// 图表实例
let charts = []

/** 生成毕业年份选项 2020-2027 */
const initYearOptions = () => {
  for (let y = 2020; y <= 2027; y++) {
    yearOptions.value.push(y)
  }
}

/** 加载院系下拉 */
const loadDeptList = async () => {
  const res = await request.get('/api/department/all')
  if (res.code === 200) {
    deptList.value = res.data || []
  }
}

/** 院系变更时加载对应专业 */
const handleDeptChange = async (deptId) => {
  filterParams.majorId = null
  if (deptId) {
    const res = await request.get('/api/major/dept/' + deptId)
    if (res.code === 200) {
      majorList.value = res.data || []
    }
  } else {
    majorList.value = []
  }
}

/** 重置筛选 */
const resetFilter = () => {
  filterParams.departmentId = null
  filterParams.majorId = null
  filterParams.graduationYear = null
  majorList.value = []
  loadAllStats()
}

/** 加载所有统计数据 */
const loadAllStats = async () => {
  await Promise.all([
    loadStats('/api/employment/stats/status', statusData),
    loadStats('/api/employment/stats/industry', industryData),
    loadStats('/api/employment/stats/salary', salaryData),
    loadStats('/api/employment/stats/city', cityData),
    loadStats('/api/employment/stats/department', departmentData),
    loadStats('/api/employment/stats/year', yearData)
  ])
  await nextTick()
  renderAllCharts()
}

/** 加载单项统计 */
const loadStats = async (url, target) => {
  try {
    const res = await request.get(url, {
      params: {
        departmentId: filterParams.departmentId || undefined,
        majorId: filterParams.majorId || undefined,
        graduationYear: filterParams.graduationYear || undefined
      }
    })
    if (res.code === 200) {
      target.value = res.data || []
    }
  } catch {
    target.value = []
  }
}

/** 初始化图表实例 */
const initChart = (domRef) => {
  if (!domRef) return null
  const chart = echarts.init(domRef)
  charts.push(chart)
  return chart
}

/** 渲染饼图 */
const renderPieChart = (domRef, data, title) => {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: colorPalette,
    series: [{
      type: 'pie',
      radius: '60%',
      data: data,
      label: { formatter: '{b}: {c}' }
    }]
  })
}

/** 渲染柱状图 */
const renderBarChart = (domRef, data, title) => {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis' },
    color: colorPalette,
    xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: 30 } },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: data.map(d => d.value), barWidth: '40%' }]
  })
}

/** 渲染折线图 */
const renderLineChart = (domRef, data, title) => {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis' },
    color: colorPalette,
    xAxis: { type: 'category', data: data.map(d => d.name) },
    yAxis: { type: 'value' },
    series: [{ type: 'line', data: data.map(d => d.value), smooth: true, areaStyle: { opacity: 0.15 } }]
  })
}

/** 渲染所有图表 */
const renderAllCharts = () => {
  // 清空旧实例
  charts.forEach(c => c.dispose())
  charts = []

  renderPieChart(statusChartRef.value, statusData.value, '就业状态分布')
  renderBarChart(industryChartRef.value, industryData.value, '行业分布')
  renderBarChart(salaryChartRef.value, salaryData.value, '薪资分布')
  renderPieChart(cityChartRef.value, cityData.value, '城市分布')
  renderBarChart(deptChartRef.value, departmentData.value, '院系就业统计')
  renderLineChart(yearChartRef.value, yearData.value, '年度就业趋势')
}

/** 导出Excel */
const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const params = new URLSearchParams()
    if (token) params.append('token', token)
    if (filterParams.departmentId) params.append('departmentId', filterParams.departmentId)
    if (filterParams.majorId) params.append('majorId', filterParams.majorId)
    if (filterParams.graduationYear) params.append('graduationYear', filterParams.graduationYear)
    const link = document.createElement('a')
    link.href = '/api/employment/export?' + params.toString()
    link.download = '就业数据报表.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    ElMessage.success('正在下载...')
  } catch {
    ElMessage.error('导出失败')
  }
}

/** 监听tab切换后重绘图表 */
watch(activeTab, () => {
  nextTick(() => {
    charts.forEach(c => c.resize())
  })
})

/** 窗口大小变化时重绘 */
const handleResize = () => {
  charts.forEach(c => c.resize())
}

onMounted(() => {
  initYearOptions()
  loadDeptList()
  loadAllStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  charts.forEach(c => c.dispose())
  charts = []
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.report-container {
  padding: 20px;
}
.search-form {
  margin-bottom: 15px;
}
.data-table {
  width: 100%;
}
.chart-box {
  width: 100%;
  height: 350px;
}
</style>
