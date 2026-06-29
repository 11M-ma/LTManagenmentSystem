<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑司机' : '添加司机'" width="500px" @close="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" placeholder="司机姓名" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" placeholder="手机号" />
      </el-form-item>
      <el-form-item label="驾驶证号">
        <el-input v-model="form.licenseNo" placeholder="驾驶证号" />
      </el-form-item>
      <el-form-item label="所属公司">
        <el-input v-model="form.company" placeholder="如: 顺丰速运" />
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
import { createDriverApi, updateDriverApi } from '@/api/driver'

const emit = defineEmits(['success'])
const visible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  name: '',
  phone: '',
  licenseNo: '',
  company: '',
  status: '空闲'
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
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
  form.name = ''
  form.phone = ''
  form.licenseNo = ''
  form.company = ''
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
      await updateDriverApi(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createDriverApi({ ...form })
      ElMessage.success('添加成功')
    }
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
