<template>
  <div class="dashboard">
    <!-- ===== 统计卡片 ===== -->
    <el-row :gutter="12">
      <el-col :span="3" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" :style="{borderTop:'3px solid '+card.color}">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{color:card.color}">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ===== 图表 + 最近任务 ===== -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="isAdmin() ? 12 : 24">
        <el-card><template #header>任务状态分布</template>
          <div ref="pieChartRef" style="height:280px" />
        </el-card>
      </el-col>
      <el-col :span="12" v-if="isAdmin()">
        <el-card><template #header>各公司任务数量</template>
          <div ref="barChartRef" style="height:280px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- ===== 最近任务 + 待处理 ===== -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="14">
        <el-card>
          <template #header>
            <span>最近任务</span>
            <el-button size="small" style="float:right" @click="$router.push('/tasks')">查看全部</el-button>
          </template>
          <el-table :data="recentTasks" size="small" @row-click="goTask" style="cursor:pointer">
            <el-table-column prop="taskNo" label="编号" width="140" />
            <el-table-column prop="goodsName" label="货物" min-width="140" show-overflow-tooltip />
            <el-table-column prop="transportCompany" label="公司" width="90" v-if="isAdmin()" />
            <el-table-column label="状态" width="80">
              <template #default="{row}">
                <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header>待处理提醒</template>
          <div class="reminders">
            <div class="remind-item" v-for="r in reminders" :key="r.text" @click="r.link && $router.push(r.link)">
              <el-icon :size="20" :color="r.color"><component :is="r.icon" /></el-icon>
              <span>{{ r.text }}</span>
              <el-tag :type="r.tagType" size="small" style="margin-left:auto">{{ r.count }}</el-tag>
            </div>
            <el-empty v-if="!reminders.length" description="暂无待处理事项" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getTaskSummaryApi, getCostSummaryApi } from '@/api/report'
import { getTaskListApi } from '@/api/task'
import { getVehicleListApi } from '@/api/vehicle'
import { getSettlementListApi } from '@/api/settlement'
import { isAdmin } from '@/utils/auth'
import { WarningFilled, List, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const pieChartRef = ref<HTMLDivElement>()
const barChartRef = ref<HTMLDivElement>()

function initChart(dom: HTMLDivElement, old: echarts.ECharts | null): echarts.ECharts {
  old?.dispose()
  return echarts.init(dom)
}
let pieChart: echarts.ECharts | null = null
let barChart: echarts.ECharts | null = null

// ===== 统计卡片 =====
interface StatCard { label: string; value: number; color: string; adminOnly?: boolean }
const statCards = ref<StatCard[]>([])

// ===== 最近任务 =====
const recentTasks = ref<any[]>([])

// ===== 待处理提醒 =====
const reminders = ref<{ text: string; count: number; color: string; icon: any; tagType: string; link?: string }[]>([])

function statusType(s: string) {
  const m: Record<string,string> = { '待发货':'warning', '运输中':'primary', '已送达':'success' }
  return m[s] || 'info'
}

function goTask(row: any) {
  router.push('/tasks/' + row.id)
}

function handleResize() { pieChart?.resize(); barChart?.resize() }

onMounted(async () => {
  await loadAll()
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose(); barChart?.dispose()
})

async function loadAll() {
  const [all, pending, transit, delivered] = await Promise.all([
    getTaskListApi({page:1,size:1}),
    getTaskListApi({page:1,size:1,status:'待发货'}),
    getTaskListApi({page:1,size:1,status:'运输中'}),
    getTaskListApi({page:1,size:1,status:'已送达'}),
  ])

  // 待分配：待发货且未分配司机
  let unassigned = 0
  try {
    const pendingList = await getTaskListApi({page:1,size:200,status:'待发货'})
    unassigned = (pendingList.records||[]).filter((t:any) => !t.driverId).length
  } catch { /* */ }

  // 待结算：已送达但未生成结算单
  let unsettledTaskCount = 0
  try {
    const deliveredList = await getTaskListApi({page:1,size:200,status:'已送达'})
    const settlements = await getSettlementListApi({page:1,size:9999})
    const settledIds = new Set((settlements.records||[]).map((s:any) => s.taskId))
    unsettledTaskCount = (deliveredList.records||[]).filter((t:any) => !settledIds.has(t.id)).length
  } catch { /* */ }

  // 空闲车辆
  let idleVehicles = 0
  if (isAdmin()) {
    try { const v = await getVehicleListApi({page:1,size:1,status:'空闲'}); idleVehicles = v.total||0 } catch { /* */ }
  }

  // 本月收入
  let monthRevenue = 0
  try {
    const now = new Date()
    const cost = await getCostSummaryApi({year: now.getFullYear(), month: now.getMonth()+1})
    monthRevenue = Number(cost?.totalRevenue || 0)
  } catch { /* */ }

  // 组装卡片
  const cards: StatCard[] = [
    { label:'任务总数', value: all.total||0, color:'#409eff' },
    { label:'待发货', value: pending.total||0, color:'#e6a23c' },
    { label:'运输中', value: transit.total||0, color:'#1890ff' },
    { label:'已送达', value: delivered.total||0, color:'#67c23a' },
  ]
  if (isAdmin()) {
    cards.push({ label:'待分配', value: unassigned, color:'#f56c6c' })
    cards.push({ label:'待结算', value: unsettledTaskCount, color:'#ff7a45' })
    cards.push({ label:'本月收入', value: monthRevenue, color:'#409eff' })
    cards.push({ label:'空闲车辆', value: idleVehicles, color:'#67c23a' })
  } else {
    cards.push({ label:'待结算', value: unsettledTaskCount, color:'#ff7a45' })
    cards.push({ label:'本月收入', value: monthRevenue, color:'#409eff' })
  }
  statCards.value = cards

  // 最近任务
  try {
    const recent = await getTaskListApi({page:1,size:8})
    recentTasks.value = (recent.records||[]).map((t:any) => ({
      ...t, createTime: t.createTime?.substring(0,10)
    }))
  } catch { /* */ }

  // 提醒
  const rems: typeof reminders.value = []
  if (isAdmin() && unassigned > 0) {
    rems.push({ text:'任务待分配司机车辆', count:unassigned, color:'#f56c6c', icon:WarningFilled, tagType:'danger', link:'/tasks' })
  }
  if (isAdmin() && unsettledTaskCount > 0) {
    rems.push({ text:'已送达任务待生成结算单', count:unsettledTaskCount, color:'#ff7a45', icon:Clock, tagType:'warning', link:'/settlements' })
  }
  if (!isAdmin() && pending.total && pending.total > 0) {
    rems.push({ text:'待发货任务需开始运输', count:pending.total||0, color:'#e6a23c', icon:List, tagType:'warning', link:'/tasks' })
  }
  reminders.value = rems

  // 图表
  await loadCharts()
}

async function loadCharts() {
  const now = new Date()
  const params = { year: now.getFullYear(), month: now.getMonth()+1, period:'month' }
  try {
    const data = await getTaskSummaryApi(params)
    if (pieChartRef.value) {
      pieChart = initChart(pieChartRef.value, pieChart)
      pieChart.setOption({
        tooltip:{trigger:'item'}, legend:{bottom:'0%'},
        series:[{type:'pie',radius:['40%','70%'],
          data:(data.byStatus||[]).map((s:any)=>({name:s.status,value:Number(s.count)||0}))}]
      })
    }
    if (barChartRef.value && isAdmin()) {
      barChart = initChart(barChartRef.value, barChart)
      barChart.setOption({
        tooltip:{trigger:'axis'},
        xAxis:{type:'category',data:(data.byCompany||[]).map((c:any)=>c.company),axisLabel:{rotate:30}},
        yAxis:{type:'value',name:'任务数'},
        series:[
          {name:'总任务',type:'bar',data:(data.byCompany||[]).map((c:any)=>Number(c.count)||0),itemStyle:{color:'#409eff',borderRadius:[4,4,0,0]}},
          {name:'已完成',type:'bar',data:(data.byCompany||[]).map((c:any)=>Number(c.completed)||0),itemStyle:{color:'#67c23a',borderRadius:[4,4,0,0]}},
        ]
      })
    }
  } catch { /* */ }
}
</script>

<style scoped>
.stat-label { font-size:12px; color:#909399; margin-bottom:4px }
.stat-value { font-size:28px; font-weight:bold }
.stat-card { text-align:center }
.reminders { display:flex; flex-direction:column; gap:12px }
.remind-item { display:flex; align-items:center; gap:8px; padding:8px 12px; background:#f5f7fa; border-radius:6px; cursor:pointer }
.remind-item:hover { background:#ecf5ff }
</style>
