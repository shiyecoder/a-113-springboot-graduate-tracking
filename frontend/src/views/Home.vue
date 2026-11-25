<template>
  <!-- 根据角色显示不同首页 -->
  <GraduateHome v-if="roleId === 4" />
  <CompanyHome v-else-if="roleId === 5" />
  <!-- 管理员首页数据看板 -->
  <div v-else class="home-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="4" v-for="(item, index) in statsCards" :key="index">
        <div class="stats-card" :style="{ borderTop: '3px solid ' + item.color }">
          <div class="stats-info">
            <div class="stats-value">{{ item.value }}</div>
            <div class="stats-label">{{ item.label }}</div>
          </div>
          <el-icon :size="36" :color="item.color"><component :is="item.icon" /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 - 上排3个 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">就业状态分布</div>
          <div ref="statusChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">行业分布统计</div>
          <div ref="industryChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">薪资水平分布</div>
          <div ref="salaryChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 - 下排4个 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">专业对口率</div>
          <div ref="majorRelatedChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">各院系就业率</div>
          <div ref="deptChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">就业城市分布</div>
          <div ref="cityChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">近年就业趋势</div>
          <div ref="yearChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'
import { useUserStore } from '../store/user'
import GraduateHome from './GraduateHome.vue'
import CompanyHome from './CompanyHome.vue'

const userStore = useUserStore()
const roleId = computed(() => userStore.user?.roleId)

// 图表DOM引用
const statusChartRef = ref(null)
const industryChartRef = ref(null)
const salaryChartRef = ref(null)
const majorRelatedChartRef = ref(null)
const deptChartRef = ref(null)
const cityChartRef = ref(null)
const yearChartRef = ref(null)

// 图表实例
let charts = []

// 统计卡片数据
const statsCards = ref([
    { label: '毕业生总数', value: 0, icon: 'UserFilled', color: '#1a3c6e' },
    { label: '已就业人数', value: 0, icon: 'Briefcase', color: '#4CAF50' },
    { label: '就业率', value: '0%', icon: 'TrendCharts', color: '#2196F3' },
    { label: '入驻企业', value: 0, icon: 'OfficeBuilding', color: '#00897B' },
    { label: '招聘岗位', value: 0, icon: 'Document', color: '#5C6BC0' },
    { label: '交流话题', value: 0, icon: 'ChatDotRound', color: '#546E7A' }
])

// 配色方案 - 专业商业化蓝色系
const colorPalette = ['#1a3c6e', '#2d5fa0', '#4a7bc7', '#6b9bd2', '#8bb5dd', '#2196F3', '#4CAF50', '#00897B', '#546E7A', '#78909C']

/** 加载概览数据 */
const loadOverview = async () => {
    try {
        const res = await request.get('/api/statistics/overview')
        if (res.code === 200) {
            const data = res.data
            statsCards.value[0].value = data.graduateCount || 0
            statsCards.value[1].value = data.employedCount || 0
            statsCards.value[2].value = data.employmentRate ? data.employmentRate + '%' : '0%'
            statsCards.value[3].value = data.companyCount || 0
            statsCards.value[4].value = data.recruitmentCount || 0
            statsCards.value[5].value = data.topicCount || 0
        }
    } catch (e) {
        console.error('加载概览数据失败', e)
    }
}

/** 初始化饼图 */
const initPieChart = (dom, data, title) => {
    const chart = echarts.init(dom)
    chart.setOption({
        color: colorPalette,
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { bottom: 0, textStyle: { fontSize: 11 } },
        series: [{
            type: 'pie',
            radius: ['40%', '65%'],
            center: ['50%', '45%'],
            data: data,
            label: { show: false },
            emphasis: { label: { show: true, fontSize: 13 } }
        }]
    })
    charts.push(chart)
    return chart
}

/** 初始化柱状图 */
const initBarChart = (dom, names, values, color) => {
    const chart = echarts.init(dom)
    chart.setOption({
        color: [color || '#1a3c6e'],
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
        xAxis: {
            type: 'category',
            data: names,
            axisLabel: { fontSize: 10, rotate: names.length > 5 ? 30 : 0 }
        },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: values, barWidth: '50%', itemStyle: { borderRadius: [4, 4, 0, 0] } }]
    })
    charts.push(chart)
    return chart
}

/** 初始化折线图 */
const initLineChart = (dom, names, values) => {
    const chart = echarts.init(dom)
    chart.setOption({
        color: ['#1a3c6e'],
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
        xAxis: { type: 'category', data: names },
        yAxis: { type: 'value' },
        series: [{ type: 'line', data: values, smooth: true, areaStyle: { opacity: 0.15 } }]
    })
    charts.push(chart)
    return chart
}

/** 加载所有图表数据 */
const loadCharts = async () => {
    try {
        // 就业状态分布（饼图）
        const statusRes = await request.get('/api/employment/stats/status')
        if (statusRes.code === 200 && statusChartRef.value) {
            initPieChart(statusChartRef.value, statusRes.data || [])
        }

        // 行业分布（柱状图）
        const industryRes = await request.get('/api/employment/stats/industry')
        if (industryRes.code === 200 && industryChartRef.value) {
            const names = (industryRes.data || []).map(i => i.name)
            const values = (industryRes.data || []).map(i => i.value)
            initBarChart(industryChartRef.value, names, values, '#2d5fa0')
        }

        // 薪资分布（柱状图）
        const salaryRes = await request.get('/api/employment/stats/salary')
        if (salaryRes.code === 200 && salaryChartRef.value) {
            const names = (salaryRes.data || []).map(i => i.name)
            const values = (salaryRes.data || []).map(i => i.value)
            initBarChart(salaryChartRef.value, names, values, '#4a7bc7')
        }

        // 专业对口率（饼图）
        const majorRes = await request.get('/api/employment/stats/majorRelated')
        if (majorRes.code === 200 && majorRelatedChartRef.value) {
            initPieChart(majorRelatedChartRef.value, majorRes.data || [])
        }

        // 各院系就业率（柱状图）
        const deptRes = await request.get('/api/employment/stats/department')
        if (deptRes.code === 200 && deptChartRef.value) {
            const names = (deptRes.data || []).map(i => i.name)
            const values = (deptRes.data || []).map(i => i.value)
            initBarChart(deptChartRef.value, names, values, '#1a3c6e')
        }

        // 城市分布（饼图）
        const cityRes = await request.get('/api/employment/stats/city')
        if (cityRes.code === 200 && cityChartRef.value) {
            initPieChart(cityChartRef.value, cityRes.data || [])
        }

        // 近年就业趋势（折线图）
        const yearRes = await request.get('/api/employment/stats/year')
        if (yearRes.code === 200 && yearChartRef.value) {
            const names = (yearRes.data || []).map(i => i.name)
            const values = (yearRes.data || []).map(i => i.value)
            initLineChart(yearChartRef.value, names, values)
        }
    } catch (e) {
        console.error('加载图表数据失败', e)
    }
}

/** 窗口大小变化时重绘图表 */
const handleResize = () => {
    charts.forEach(chart => chart.resize())
}

onMounted(async () => {
    // 仅管理员角色加载仪表盘数据
    if (roleId.value && (roleId.value === 4 || roleId.value === 5)) return
    await loadOverview()
    await nextTick()
    await loadCharts()
    window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
    window.removeEventListener('resize', handleResize)
    charts.forEach(chart => chart.dispose())
})
</script>

<style scoped>
.home-container {
  height: calc(100vh - 92px);
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}
.stats-row {
  flex-shrink: 0;
}
.stats-card {
  background: #fff;
  border-radius: 6px;
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.stats-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.chart-row {
  flex: 1;
  min-height: 0;
}
.chart-card {
  background: #fff;
  border-radius: 6px;
  padding: 12px;
  height: 100%;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}
.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;
}
.chart-box {
  flex: 1;
  min-height: 200px;
}
.chart-box-sm {
  flex: 1;
  min-height: 160px;
}
</style>
