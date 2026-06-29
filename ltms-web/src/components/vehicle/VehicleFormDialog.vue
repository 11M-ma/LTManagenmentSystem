<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑车辆' : '录入车辆'" width="500px" @close="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="车牌号" prop="plateNumber">
        <el-input v-model="form.plateNumber" placeholder="如: 鲁A12345" />
      </el-form-item>
      <el-form-item label="车型/品牌">
        <el-input v-model="form.model" placeholder="如: 东风天龙" />
      </el-form-item>
      <el-form-item label="车辆类型">
        <el-select v-model="form.vehicleType" placeholder="选择类型" style="width:100%">
          <el-option label="厢式货车" value="厢式货车" />
          <el-option label="平板货车" value="平板货车" />
          <el-option label="冷藏车" value="冷藏车" />
          <el-option label="高栏车" value="高栏车" />
        </el-select>
      </el-form-item>
      <el-form-item label="最大载重(kg)">
        <el-input-number v-model="form.maxLoadKg" :min="0" :precision="0" style="width:100%" />
      </el-form-item>
      <el-form-item label="所属公司">
        <el-input v-model="form.ownerCompany" placeholder="如: 顺丰速运" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio value="空闲">空闲</el-radio>
          <el-radio value="运输中">运输中</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { createVehicleApi, updateVehicleApi } from '@/api/vehicle'

const emit = defineEmits(['success'])
const visible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  plateNumber: '',
  model: '',
  vehicleType: '',
  maxLoadKg: undefined as number | undefined,
  ownerCompany: '',
  status: '空闲'
})

const rules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

function open(row?: any) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, row)
  } else {
    isEdit.value = false
    editId.value = null
    resetFields()
  }
  visible.value = true
}

function resetFields() {
  form.plateNumber = ''
  form.model = ''
  form.vehicleType = ''
  form.maxLoadKg = undefined
  form.ownerCompany = ''
  form.status = '空闲'
}

function resetForm() {
  formRef.value?.resetFields()
  resetFields()
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value && editId.value) {
      await updateVehicleApi(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createVehicleApi({ ...form })
      ElMessage.success('录入成功')
    }
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
