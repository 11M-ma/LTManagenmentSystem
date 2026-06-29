<template>
  <div class="page-container">
    <!-- 管理员操作区 -->
    <div class="action-bar" v-if="isAdmin()">
      <span style="margin-right:8px;color:#606266">选择任务：</span>
      <el-select v-model="selectedTaskId" placeholder="选择已送达的任务" style="width:320px" filterable>
        <el-option v-for="t in completedTasks" :key="t.id"
          :label="`#${t.id} ${t.taskNo} - ${t.goodsName} (${t.transportCompany})`"
          :value="t.id" />
      </el-select>
      <el-button type="warning" :disabled="!selectedTaskId" @click="handleCalculate">计算费用</el-button>
      <el-button type="primary" :disabled="!selectedTaskId" @click="handleGenerate">生成结算单</el-button>
      <el-divider direction="vertical" />
    </div>
    <!-- 结算状态筛选（所有人可见） -->
    <div class="search-bar">
      <el-select v-model="query.settled" placeholder="结算状态" clearable style="width:140px" @change="handleSearch">
        <el-option label="未结算" :value="0" />
        <el-option label="已结算" :value="1" />
      </el-select>
      <el-button @click="handleSearch">查询</el-button>
    </div>

    <!-- 汇总卡片（基于全部数据） -->
    <el-row :gutter="16" style="margin-bottom:12px" v-if="allSettlements.length">
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="结算单总数" :value="allSettlements.length" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="未结算金额" :value="unsettledTotal">
            <template #prefix><span style="font-size:20px;color:#e6a23c">¥</span></template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="已结算金额" :value="settledTotal">
            <template #prefix><span style="font-size:20px;color:#67c23a">¥</span></template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="settlementNo" label="结算单号" width="160" />
      <el-table-column prop="taskId" label="任务ID" width="80" />
      <el-table-column prop="baseFreight" label="基础运费" width="110">
        <template #default="{row}">¥{{ Number(row.baseFreight||0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="distanceFee" label="距离费用" width="110">
        <template #default="{row}">¥{{ Number(row.distanceFee||0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="weightFee" label="重量费用" width="110">
        <template #default="{row}">¥{{ Number(row.weightFee||0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="总金额" width="130">
        <template #default="{row}">
          <span style="color:#e6a23c;font-weight:bold">¥{{ Number(row.totalAmount||0).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.settled===1?'success':'warning'" size="small">
            {{ row.settled===1?'已结算':'未结算' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="settledTime" label="结算时间" width="160" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{row}">
          <el-button v-if="isAdmin() && row.settled===0" size="small" type="success" @click="handleConfirm(row)">
            确认结算
          </el-button>
          <span v-else style="color:#67c23a;font-size:12px">已完成</span>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && tableData.length===0" description="暂无结算单数据">
      <p style="color:#909399">选择已送达任务 → 计算费用 → 生成结算单</p>
    </el-empty>

    <div v-if="total>0" style="margin-top:16px;display:flex;justify-content:flex-end">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[10,20]" :total="total" layout="total,sizes,prev,pager,next" @change="loadPage" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSettlementListApi, confirmSettlementApi, calculateCostApi, generateSettlementApi } from '@/api/settlement'
import { getTaskListApi } from '@/api/task'
import { isAdmin } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const tableData = ref<any[]>([])
const allSettlements = ref<any[]>([])
const total = ref(0)
const completedTasks = ref<any[]>([])
const selectedTaskId = ref<number | undefined>(undefined)
const query = reactive({
  page: Number(route.query.page) || 1,
  size: Number(route.query.size) || 10,
  settled: route.query.settled !== undefined ? Number(route.query.settled) : undefined as number | undefined
})

function syncUrl() {
  const params: Record<string, string> = {}
  if (query.page > 1) params.page = String(query.page)
  if (query.size !== 10) params.size = String(query.size)
  if (query.settled !== undefined) params.settled = String(query.settled)
  router.replace({ query: params })
}

// 汇总金额（从全部数据计算）
const unsettledTotal = computed(() => {
  const sum = allSettlements.value
    .filter(r => r.settled === 0)
    .reduce((s, r) => s + Number(r.totalAmount || 0), 0)
  return Number(sum.toFixed(2))
})
const settledTotal = computed(() => {
  const sum = allSettlements.value
    .filter(r => r.settled === 1)
    .reduce((s, r) => s + Number(r.totalAmount || 0), 0)
  return Number(sum.toFixed(2))
})

onMounted(() => { loadAll(); loadCompletedTasks() })

async function loadAll() {
  // 获取全部结算单用于汇总
  try {
    const res = await getSettlementListApi({ page: 1, size: 9999 })
    allSettlements.value = res.records || []
  } catch { /* */ }
}

async function loadPage() {
  loading.value = true
  syncUrl()
  try {
    const res = await getSettlementListApi(query)
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}

async function loadCompletedTasks() {
  try {
    const [tasksRes, settlementsRes] = await Promise.all([
      getTaskListApi({ page: 1, size: 100, status: '已送达' }),
      getSettlementListApi({ page: 1, size: 9999 })
    ])
    const settledIds = new Set((settlementsRes.records || []).map((s: any) => s.taskId))
    completedTasks.value = (tasksRes.records || []).filter((t: any) => !settledIds.has(t.id))
  } catch { /* */ }
}

function onTaskSelect() {
  // 选中任务后不做额外操作
}

function handleSearch() { query.page = 1; syncUrl(); loadPage() }

async function handleCalculate() {
  if (!selectedTaskId.value) { ElMessage.warning('请选择任务'); return }
  try {
    const result = await calculateCostApi(selectedTaskId.value)
    ElMessage.success(`费用计算完成: ¥${result.totalCost || result.totalAmount}`)
    loadAll(); loadPage()
  } catch { /* */ }
}

async function handleGenerate() {
  if (!selectedTaskId.value) { ElMessage.warning('请选择任务'); return }
  try {
    await generateSettlementApi(selectedTaskId.value)
    ElMessage.success('结算单已生成')
    selectedTaskId.value = undefined
    loadAll(); loadPage(); loadCompletedTasks()
  } catch { /* */ }
}

async function handleConfirm(row: any) {
  try {
    await ElMessageBox.confirm('确认该笔费用已结算？', '确认结算', { type: 'warning' })
    await confirmSettlementApi(row.id)
    ElMessage.success('结算确认成功')
    loadAll(); loadPage()
  } catch { /* */ }
}
</script>
