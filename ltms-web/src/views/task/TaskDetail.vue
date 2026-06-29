<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" content="任务详情" />

    <el-card v-loading="loading" style="margin-top: 16px">
      <template #header>基本信息</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务编号">{{ detail.taskNo }}</el-descriptions-item>
        <el-descriptions-item label="货物名称">{{ detail.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="物品类型">{{ detail.goodsType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="货物重量">{{ detail.goodsWeight }} kg</el-descriptions-item>
        <el-descriptions-item label="运输公司">{{ detail.transportCompany }}</el-descriptions-item>
        <el-descriptions-item label="发货地址" :span="2">{{ detail.fromAddress }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detail.toAddress }}</el-descriptions-item>
        <el-descriptions-item label="预计发货时间">{{ detail.estimatedShipTime }}</el-descriptions-item>
        <el-descriptions-item label="运输距离">{{ detail.distanceKm }} km</el-descriptions-item>
        <el-descriptions-item label="基础运费">¥{{ detail.baseFreight }}</el-descriptions-item>
        <el-descriptions-item label="总费用">
          <span style="color: #e6a23c; font-weight: bold">¥{{ detail.totalCost || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="statusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分配司机">{{ detail.driverName || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="分配车辆">{{ detail.plateNumber || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="实际发货时间">{{ detail.actualShipTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际送达时间">{{ detail.actualArriveTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 状态更新 -->
      <div style="margin-top: 16px" v-if="detail.status !== '已送达'">
        <el-button v-if="isCompany() && detail.status === '待发货'" type="primary"
          @click="updateStatus('运输中')">开始运输</el-button>
        <el-button v-if="isCompany() && detail.status === '运输中'" type="success"
          @click="updateStatus('已送达')">确认送达</el-button>
      </div>

      <!-- 管理员结算区 -->
      <div style="margin-top: 16px" v-if="isAdmin() && detail.status === '已送达'">
        <el-divider>费用结算</el-divider>
        <el-button type="warning" @click="handleCalculate">计算费用</el-button>
        <el-button type="primary" @click="handleGenerate">生成结算单</el-button>
      </div>

      <!-- 管理员分配区 -->
      <div style="margin-top: 16px" v-if="isAdmin() && detail.status === '待发货'">
        <el-divider>分配司机与车辆</el-divider>
        <el-form inline>
          <el-form-item label="选择司机">
            <el-select v-model="assign.driverId" placeholder="选择空闲司机" clearable style="width: 240px">
              <el-option v-for="d in availableDrivers" :key="d.id"
                :label="`${d.name} (${d.company||'-'})`" :value="d.id" />
            </el-select>
            <div style="font-size:11px;color:#909399;margin-top:2px">
              仅显示 {{ detail.transportCompany || '同公司' }} 的司机
            </div>
          </el-form-item>
          <el-form-item label="选择车辆">
            <el-select v-model="assign.vehicleId" placeholder="选择空闲车辆" clearable style="width: 240px">
              <el-option v-for="v in availableVehicles" :key="v.id"
                :label="`${v.plateNumber} ${v.model} (载重${v.maxLoadKg}kg)`" :value="v.id" />
            </el-select>
            <div style="font-size:11px;color:#909399;margin-top:2px">
              仅显示载重 ≥ {{ detail.goodsWeight || 0 }}kg 的车辆
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleAssign">确认分配</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 状态变更记录 -->
    <el-card style="margin-top: 16px">
      <template #header>状态变更记录</template>
      <el-timeline v-if="detail.statusLogs?.length">
        <el-timeline-item v-for="log in detail.statusLogs" :key="log.createTime"
          :timestamp="log.createTime" placement="top">
          <p>
            状态从 <el-tag size="small">{{ log.fromStatus || '无' }}</el-tag>
            变更为 <el-tag size="small" type="success">{{ log.toStatus }}</el-tag>
          </p>
          <p style="color: #909399; font-size: 12px">
            操作人: {{ log.operatorName || '-' }}
            <span v-if="log.remark"> | 备注: {{ log.remark }}</span>
          </p>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无状态变更记录" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskDetailApi, updateTaskStatusApi, assignDriverApi } from '@/api/task'
import { getAllDriversApi } from '@/api/driver'
import { getAllVehiclesApi } from '@/api/vehicle'
import { calculateCostApi, generateSettlementApi } from '@/api/settlement'
import { isAdmin, isCompany } from '@/utils/auth'

const route = useRoute()
const loading = ref(false)
const detail = ref<any>({})
const drivers = ref<any[]>([])
const vehicles = ref<any[]>([])

const assign = reactive({ driverId: undefined as number | undefined, vehicleId: undefined as number | undefined })

// 根据货物重量 + 公司 过滤可用车辆（载重 >= 货物重量，且同公司）
const availableVehicles = computed(() => {
  const weight = Number(detail.value.goodsWeight) || 0
  const company = detail.value.transportCompany
  return vehicles.value.filter(v =>
    (Number(v.maxLoadKg) || 0) >= weight &&
    (!company || !v.ownerCompany || v.ownerCompany === company)
  )
})

// 根据任务公司过滤可用司机（只显示同公司司机）
const availableDrivers = computed(() => {
  const company = detail.value.transportCompany
  if (!company) return drivers.value
  return drivers.value.filter((d: any) => !d.company || d.company === company)
})

onMounted(async () => {
  const id = Number(route.params.id)
  await loadDetail(id)
  if (isAdmin()) {
    const [d, v] = await Promise.all([getAllDriversApi(), getAllVehiclesApi()])
    drivers.value = d || []
    vehicles.value = v || []
  }
})

async function loadDetail(id: number) {
  loading.value = true
  try {
    detail.value = await getTaskDetailApi(id)
  } finally {
    loading.value = false
  }
}

async function updateStatus(newStatus: string) {
  const label = newStatus === '运输中' ? '开始运输' : '确认送达'
  try {
    await ElMessageBox.confirm(`确定要${label}吗？此操作不可撤销。`, '确认操作', { type: 'warning' })
    await updateTaskStatusApi(detail.value.id, { status: newStatus })
    ElMessage.success('状态更新成功')
    loadDetail(detail.value.id)
  } catch { /* cancelled or error */ }
}

async function handleAssign() {
  if (!assign.driverId && !assign.vehicleId) {
    ElMessage.warning('请至少选择司机或车辆')
    return
  }
  try {
    await assignDriverApi(detail.value.id, assign as any)
    ElMessage.success('分配成功')
    loadDetail(detail.value.id)
  } catch { /* handled */ }
}

async function handleCalculate() {
  try {
    const result = await calculateCostApi(detail.value.id)
    ElMessage.success(`费用计算完成：¥${result.totalCost || result.totalAmount}`)
    loadDetail(detail.value.id)
  } catch { /* handled */ }
}

async function handleGenerate() {
  try {
    await generateSettlementApi(detail.value.id)
    ElMessage.success('结算单已生成，请在费用结算页面查看')
    loadDetail(detail.value.id)
  } catch { /* handled */ }
}

function statusType(status: string) {
  const map: Record<string, string> = { '待发货': 'warning', '运输中': 'primary', '已送达': 'success' }
  return map[status] || 'info'
}
</script>
