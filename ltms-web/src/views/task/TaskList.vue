<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索任务编号/货物名称" clearable style="width: 200px"
        @keyup.enter="handleSearch" />
      <el-select v-model="query.status" placeholder="任务状态" clearable style="width: 130px"
        @change="handleSearch">
        <el-option label="待发货" value="待发货" />
        <el-option label="运输中" value="运输中" />
        <el-option label="已送达" value="已送达" />
      </el-select>
      <el-select v-if="isAdmin()" v-model="query.transportCompany" placeholder="运输公司" clearable style="width: 160px"
        @change="handleSearch">
        <el-option label="顺丰速运" value="顺丰速运" />
        <el-option label="德邦物流" value="德邦物流" />
        <el-option label="京东物流" value="京东物流" />
        <el-option label="中通快递" value="中通快递" />
        <el-option label="圆通速递" value="圆通速递" />
        <el-option label="韵达速递" value="韵达速递" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="showCreateDialog" v-if="isAdmin()">
        <el-icon><Plus /></el-icon> 创建任务
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="taskNo" label="任务编号" width="160" />
      <el-table-column prop="goodsName" label="货物名称" min-width="120" />
      <el-table-column prop="goodsType" label="类型" width="100" />
      <el-table-column prop="fromAddress" label="发货地址" min-width="160" show-overflow-tooltip />
      <el-table-column prop="toAddress" label="收货地址" min-width="160" show-overflow-tooltip />
      <el-table-column prop="transportCompany" label="运输公司" width="120" />
      <el-table-column prop="estimatedShipTime" label="预计发货" width="160" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="totalCost" label="费用(元)" width="100">
        <template #default="{ row }">
          {{ row.totalCost ? '¥' + row.totalCost : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="goDetail(row.id)">详情</el-button>
          <el-button v-if="isAdmin() && row.status === '待发货'" size="small" type="primary"
            @click="showEditDialog(row)">编辑</el-button>
          <el-button v-if="isAdmin() && row.status === '待发货'" size="small" type="danger"
            @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin-top: 16px; display: flex; justify-content: flex-end">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
        @change="loadData" />
    </div>

    <!-- 创建/编辑对话框 -->
    <TaskFormDialog ref="formDialogRef" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskListApi, deleteTaskApi } from '@/api/task'
import { isAdmin } from '@/utils/auth'
import TaskFormDialog from '@/components/task/TaskFormDialog.vue'

const router = useRouter()
const route = useRoute()
const formDialogRef = ref()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const query = reactive({
  page: Number(route.query.page) || 1,
  size: Number(route.query.size) || 10,
  status: (route.query.status as string) || '',
  keyword: (route.query.keyword as string) || '',
  transportCompany: (route.query.transportCompany as string) || '',
})

// 同步筛选条件到 URL
function syncUrl() {
  const params: Record<string, string> = {}
  if (query.page > 1) params.page = String(query.page)
  if (query.size !== 10) params.size = String(query.size)
  if (query.status) params.status = query.status
  if (query.keyword) params.keyword = query.keyword
  if (query.transportCompany) params.transportCompany = query.transportCompany
  router.replace({ query: params })
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  syncUrl()
  try {
    const res = await getTaskListApi(query)
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  syncUrl()
  loadData()
}

function resetSearch() {
  query.keyword = ''
  query.status = ''
  query.transportCompany = ''
  handleSearch()
}

function showCreateDialog() {
  formDialogRef.value?.open()
}

function showEditDialog(row: any) {
  formDialogRef.value?.open(row)
}

function goDetail(id: number) {
  router.push(`/tasks/${id}`)
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确定要删除该任务吗？', '确认删除', { type: 'warning' })
    await deleteTaskApi(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* cancelled */ }
}

function statusType(status: string) {
  const map: Record<string, string> = {
    '待发货': 'warning',
    '运输中': 'primary',
    '已送达': 'success'
  }
  return map[status] || 'info'
}
</script>
