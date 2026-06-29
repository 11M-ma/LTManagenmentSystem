<template>
  <div class="page-container">
    <div class="search-bar">
      <el-date-picker v-model="dateRange" type="month" placeholder="选择月份" value-format="YYYY-MM"
        @change="loadAll" />
      <el-button type="primary" @click="loadAll">生成统计</el-button>
      <el-button v-if="isAdmin()" @click="exportTasks">导出任务报表</el-button>
      <el-button v-if="isAdmin()" @click="exportSettlements">导出结算报表</el-button>
    </div>

    <!-- 任务汇总 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6"><el-card><el-statistic title="任务总数" :value="summary.totalTasks" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="已完成" :value="summary.completedTasks" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="运输中" :value="summary.inTransitTasks" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="待发货" :value="summary.pendingTasks" /></el-card></el-col>
    </el-row>

    <!-- 费用汇总 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="总营收" :value="costSummary.totalRevenue">
            <template #prefix><span style="font-size:20px;color:#409eff">¥</span></template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="已结算" :value="costSummary.totalSettled">
            <template #prefix><span style="font-size:20px;color:#67c23a">¥</span></template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="未结算" :value="costSummary.totalUnsettled">
            <template #prefix><span style="font-size:20px;color:#e6a23c">¥</span></template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>各公司任务数量统计</template>
          <div ref="companyChartRef" style="height: 350px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>任务状态分布</template>
          <div ref="statusChartRef" style="height: 350px" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <el-card>
          <template #header>司机绩效排名</template>
          <div ref="driverChartRef" style="height: 350px" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { isAdmin } from '@/utils/auth'
import { getTaskSummaryApi, getDriverPerformanceApi, exportTasksApi, exportSettlementsApi, getCostSummaryApi } from '@/api/report'

const now = new Date()
const dateRange = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
const companyChartRef = ref<HTMLDivElement>()
const statusChartRef = ref<HTMLDivElement>()
const driverChartRef = ref<HTMLDivElement>()

const summary = reactive({ totalTasks: 0, completedTasks: 0, inTransitTasks: 0, pendingTasks: 0 })
const costSummary = reactive({ totalRevenue: '0.00', totalSettled: '0.00', totalUnsettled: '0.00' })

let companyChart: echarts.ECharts | null = null
let statusChart: echarts.ECharts | null = null
let driverChart: echarts.ECharts | null = null

function initChart(dom: HTMLDivElement, old: echarts.ECharts | null): echarts.ECharts {
  old?.dispose()
  return echarts.init(dom)
}

function handleResize() {
  companyChart?.resize()
  statusChart?.resize()
  driverChart?.resize()
}

onMounted(() => { loadAll(); window.addEventListener('resize', handleResize) })

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  companyChart?.dispose()
  statusChart?.dispose()
  driverChart?.dispose()
})

function parseDate() {
  let year: number | undefined, month: number | undefined
  if (dateRange.value) {
    const parts = dateRange.value.split('-')
    year = Number(parts[0])
    month = Number(parts[1])
  }
  return { year, month }
}

function fmt(n: any): string {
  return (Number(n) || 0).toFixed(2)
}

async function loadAll() {
  const { year, month } = parseDate()
  const params = { year, month }

  // 任务汇总
  try {
    const ts = await getTaskSummaryApi(params)
    const byCompany = ts.byCompany || []
    const byStatus = ts.byStatus || []
    summary.totalTasks = Number(ts.totalTasks) || byCompany.reduce((s: number, c: any) => s + (Number(c.count) || 0), 0)
    summary.completedTasks = byCompany.reduce((s: number, c: any) => s + (Number(c.completed) || 0), 0)
    const inTransit = byStatus.find((s: any) => s.status === '运输中')
    summary.inTransitTasks = Number(inTransit?.count) || 0
    const pending = byStatus.find((s: any) => s.status === '待发货')
    summary.pendingTasks = Number(pending?.count) || 0

    if (companyChartRef.value) {
      companyChart = initChart(companyChartRef.value, companyChart)
      companyChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: byCompany.map((c: any) => c.company), axisLabel: { rotate: 30 } },
        yAxis: { type: 'value', name: '任务数' },
        series: [
          { name: '总任务', type: 'bar', data: byCompany.map((c: any) => Number(c.count) || 0), itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } },
          { name: '已完成', type: 'bar', data: byCompany.map((c: any) => Number(c.completed) || 0), itemStyle: { color: '#67c23a', borderRadius: [4, 4, 0, 0] } }
        ]
      })
    }

    if (statusChartRef.value) {
      statusChart = initChart(statusChartRef.value, statusChart)
      statusChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: '0%' },
        series: [{ type: 'pie', radius: ['40%', '70%'], data: byStatus.map((s: any) => ({ name: s.status, value: Number(s.count) || 0 })) }]
      })
    }
  } catch { /* */ }

  // 费用汇总
  try {
    const cd = await getCostSummaryApi(params)
    if (cd) {
      costSummary.totalRevenue = fmt(cd.totalRevenue)
      costSummary.totalSettled = fmt(cd.totalSettled)
      costSummary.totalUnsettled = fmt(cd.totalUnsettled)
    }
  } catch { /* */ }

  // 司机绩效
  try {
    const perf = await getDriverPerformanceApi(params)
    if (driverChartRef.value) {
      driverChart = initChart(driverChartRef.value, driverChart)
      const drivers = (perf.drivers || []).slice(0, 10)
      driverChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['完成任务', '总里程(km)'] },
        yAxis: { type: 'category', data: drivers.map((d: any) => d.driverName).reverse() },
        xAxis: { type: 'value' },
        series: [
          { name: '完成任务', type: 'bar', data: drivers.map((d: any) => Number(d.completedTasks) || 0).reverse(), itemStyle: { color: '#67c23a' } },
          { name: '总里程(km)', type: 'bar', data: drivers.map((d: any) => Number(d.totalDistance) || 0).reverse(), itemStyle: { color: '#409eff' } }
        ]
      })
    }
  } catch { /* */ }
}

async function exportTasks() {
  try {
    const { year, month } = parseDate()
    const blob = await exportTasksApi({ year, month })
    downloadBlob(blob, `运输任务报表_${dateRange.value || '全部'}.xlsx`)
    ElMessage.success('导出成功')
  } catch { /* */ }
}

async function exportSettlements() {
  try {
    const { year, month } = parseDate()
    const blob = await exportSettlementsApi({ year, month })
    downloadBlob(blob, `费用结算报表_${dateRange.value || '全部'}.xlsx`)
    ElMessage.success('导出成功')
  } catch { /* */ }
}

function downloadBlob(blob: Blob, filename: string) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}
</script>
