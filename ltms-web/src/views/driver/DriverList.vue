<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="statusFilter" placeholder="司机状态" clearable style="width:140px" @change="loadData">
        <el-option label="空闲" value="空闲" />
        <el-option label="运输中" value="运输中" />
      </el-select>
      <el-button type="primary" @click="showDialog()">
        <el-icon><Plus /></el-icon> 添加司机
      </el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="licenseNo" label="驾驶证号" width="180" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '空闲' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="company" label="所属公司" min-width="120" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="showDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 16px; display: flex; justify-content: flex-end">
      <el-pagination v-model:current-page="page" v-model:page-size="size" :page-sizes="[10, 20]"
        :total="total" layout="total, sizes, prev, pager, next" @change="loadData" />
    </div>

    <DriverFormDialog ref="dialogRef" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDriverListApi, deleteDriverApi } from '@/api/driver'
import DriverFormDialog from '@/components/driver/DriverFormDialog.vue'

const router = useRouter()
const route = useRoute()
const dialogRef = ref()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const page = ref(Number(route.query.page) || 1)
const size = ref(Number(route.query.size) || 10)
const statusFilter = ref((route.query.status as string) || '')

function syncUrl() {
  const params: Record<string, string> = {}
  if (page.value > 1) params.page = String(page.value)
  if (size.value !== 10) params.size = String(size.value)
  if (statusFilter.value) params.status = statusFilter.value
  router.replace({ query: params })
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  syncUrl()
  try {
    const res = await getDriverListApi({ page: page.value, size: size.value, status: statusFilter.value })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function showDialog(row?: any) {
  dialogRef.value?.open(row)
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确定删除该司机信息吗？', '确认', { type: 'warning' })
    await deleteDriverApi(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* */ }
}
</script>
