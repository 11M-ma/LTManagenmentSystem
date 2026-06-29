<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑运输任务' : '创建运输任务'" width="750px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">

      <!-- ===== 运输公司 ===== -->
      <el-form-item label="运输公司" prop="transportCompany">
        <el-select v-model="form.transportCompany" placeholder="请选择运输公司" style="width: 100%"
          @change="onCompanyChange">
          <el-option v-for="c in companies" :key="c.value" :label="c.label" :value="c.value" />
        </el-select>
        <div v-if="selectedCompany" style="margin-top:4px;color:#909399;font-size:12px">
          支持 {{ selectedCompany.weightMin }}-{{ selectedCompany.weightMax }}kg，类型：{{ selectedCompany.types.join('、') }}
        </div>
      </el-form-item>

      <!-- ===== 货物清单（批量） ===== -->
      <el-form-item label="货物清单">
        <div style="width:100%">
          <div v-for="(item, idx) in form.goodsList" :key="idx" style="display:flex;gap:8px;margin-bottom:8px;align-items:center">
            <el-input v-model="item.name" placeholder="货物名称" style="width:160px" size="default" />
            <el-select v-model="item.weightRange" placeholder="重量范围" style="width:140px" @change="onGoodsChange">
              <el-option v-for="r in weightRanges" :key="r.label" :label="r.label" :value="r.label" />
            </el-select>
            <el-select v-model="item.type" placeholder="类型" style="width:130px" :disabled="!availableTypes.length" @change="onGoodsChange">
              <el-option v-for="t in availableTypes" :key="t.value" :label="t.label" :value="t.value" />
            </el-select>
            <span style="font-size:12px;white-space:nowrap;color:#67c23a">¥{{ item.price || 0 }}</span>
            <el-button :icon="Delete" circle size="small" @click="removeGoods(idx)" :disabled="form.goodsList.length<=1" />
          </div>
          <el-button type="primary" link @click="addGoods">
            <el-icon><Plus /></el-icon> 添加货物
          </el-button>
        </div>
      </el-form-item>

      <!-- ===== 发货地址（省/市/区） ===== -->
      <el-form-item label="发货地区" prop="fromRegion">
        <el-cascader v-model="form.fromRegion" :options="regionOptions" placeholder="省 / 市 / 区"
          style="width:100%" filterable clearable @change="calcDistance" />
      </el-form-item>
      <el-form-item label="发货详细地址">
        <el-input v-model="form.fromAddress" placeholder="街道/门牌号/楼栋" />
      </el-form-item>

      <!-- ===== 收货地址（省/市/区） ===== -->
      <el-form-item label="收货地区" prop="toRegion">
        <el-cascader v-model="form.toRegion" :options="regionOptions" placeholder="省 / 市 / 区"
          style="width:100%" filterable clearable @change="calcDistance" />
      </el-form-item>
      <el-form-item label="收货详细地址">
        <el-input v-model="form.toAddress" placeholder="街道/门牌号/楼栋" />
      </el-form-item>

      <!-- 距离提示 -->
      <el-form-item v-if="form.distanceKm" label=" ">
        <el-alert type="success" :closable="false" show-icon>
          <template #title>
            预估距离: {{ form.distanceKm }} km
            ({{ form.fromRegion?.[1] || '?' }} → {{ form.toRegion?.[1] || '?' }})
          </template>
        </el-alert>
      </el-form-item>

      <!-- ===== 预计发货时间 ===== -->
      <el-form-item label="预计发货时间" prop="estimatedShipTime">
        <el-date-picker v-model="form.estimatedShipTime" type="datetime" placeholder="选择发货时间"
          style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>

      <!-- ===== 费用预估 ===== -->
      <el-form-item v-if="estimatedCost > 0" label="费用预估">
        <div style="width:100%">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="基础运费">¥{{ baseFreight }}</el-descriptions-item>
            <el-descriptions-item label="距离费用">¥{{ distanceFee }} ({{ form.distanceKm }}km × 2元)</el-descriptions-item>
            <el-descriptions-item label="货物总重">~{{ totalWeight }}kg</el-descriptions-item>
            <el-descriptions-item label="重量费用">¥{{ totalWeightFee }}</el-descriptions-item>
            <el-descriptions-item label="货物明细">
              <span v-for="(g, i) in form.goodsList" :key="i">
                {{ g.name }}({{ g.weightRange }}/{{ g.type }})<span v-if="i<form.goodsList.length-1">, </span>
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="预估总费用">
              <span style="color:#e6a23c;font-weight:bold;font-size:18px">¥{{ estimatedCost }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-form-item>

    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { createTaskApi, updateTaskApi } from '@/api/task'

// ==================== 配置数据 ====================
interface CompanyConfig { value: string; label: string; weightMin: number; weightMax: number; types: string[] }

const companies: CompanyConfig[] = [
  { value: '顺丰速运', label: '顺丰速运', weightMin: 10, weightMax: 5000, types: ['电子产品', '食品饮料', '医疗器械', '日用品'] },
  { value: '德邦物流', label: '德邦物流', weightMin: 50, weightMax: 10000, types: ['食品饮料', '日用品', '建材', '家具'] },
  { value: '京东物流', label: '京东物流', weightMin: 1, weightMax: 3000, types: ['电子产品', '日用品', '图书', '食品饮料'] },
  { value: '中通快递', label: '中通快递', weightMin: 1, weightMax: 500, types: ['日用品', '服装', '图书', '食品饮料'] },
  { value: '圆通速递', label: '圆通速递', weightMin: 1, weightMax: 1000, types: ['日用品', '服装', '图书'] },
  { value: '韵达速递', label: '韵达速递', weightMin: 1, weightMax: 300, types: ['服装', '图书', '日用品'] },
]

const itemRates: Record<string, number> = {
  '电子产品': 5, '食品饮料': 3, '医疗器械': 8, '日用品': 2,
  '服装': 2.5, '图书': 1.5, '建材': 4, '家具': 6,
}

// 省市区级联数据
type CascaderOption = { value: string; label: string; children?: CascaderOption[] }
const regionOptions: CascaderOption[] = [
  { value: '北京', label: '北京市', children: [
    { value: '北京', label: '北京市', children: [
      { value: '朝阳区', label: '朝阳区' }, { value: '海淀区', label: '海淀区' }, { value: '西城区', label: '西城区' },
      { value: '东城区', label: '东城区' }, { value: '丰台区', label: '丰台区' }, { value: '大兴区', label: '大兴区' },
      { value: '通州区', label: '通州区' }, { value: '顺义区', label: '顺义区' }, { value: '昌平区', label: '昌平区' },
    ]}
  ]},
  { value: '上海', label: '上海市', children: [
    { value: '上海', label: '上海市', children: [
      { value: '浦东新区', label: '浦东新区' }, { value: '徐汇区', label: '徐汇区' }, { value: '静安区', label: '静安区' },
      { value: '黄浦区', label: '黄浦区' }, { value: '闵行区', label: '闵行区' }, { value: '嘉定区', label: '嘉定区' },
    ]}
  ]},
  { value: '广东', label: '广东省', children: [
    { value: '广州', label: '广州市', children: [
      { value: '天河区', label: '天河区' }, { value: '白云区', label: '白云区' }, { value: '越秀区', label: '越秀区' },
      { value: '番禺区', label: '番禺区' }, { value: '海珠区', label: '海珠区' },
    ]},
    { value: '深圳', label: '深圳市', children: [
      { value: '南山区', label: '南山区' }, { value: '福田区', label: '福田区' }, { value: '宝安区', label: '宝安区' },
      { value: '龙岗区', label: '龙岗区' }, { value: '罗湖区', label: '罗湖区' },
    ]},
    { value: '佛山', label: '佛山市', children: [{ value: '禅城区', label: '禅城区' }, { value: '南海区', label: '南海区' }]},
    { value: '东莞', label: '东莞市', children: [{ value: '莞城', label: '莞城' }]},
  ]},
  { value: '浙江', label: '浙江省', children: [
    { value: '杭州', label: '杭州市', children: [
      { value: '西湖区', label: '西湖区' }, { value: '滨江区', label: '滨江区' }, { value: '余杭区', label: '余杭区' },
      { value: '拱墅区', label: '拱墅区' },
    ]},
    { value: '宁波', label: '宁波市', children: [{ value: '海曙区', label: '海曙区' }, { value: '鄞州区', label: '鄞州区' }]},
  ]},
  { value: '江苏', label: '江苏省', children: [
    { value: '南京', label: '南京市', children: [
      { value: '江宁区', label: '江宁区' }, { value: '鼓楼区', label: '鼓楼区' }, { value: '栖霞区', label: '栖霞区' },
    ]},
    { value: '苏州', label: '苏州市', children: [{ value: '工业园区', label: '工业园区' }, { value: '姑苏区', label: '姑苏区' }]},
  ]},
  { value: '山东', label: '山东省', children: [
    { value: '济南', label: '济南市', children: [
      { value: '历下区', label: '历下区' }, { value: '市中区', label: '市中区' }, { value: '天桥区', label: '天桥区' },
    ]},
    { value: '青岛', label: '青岛市', children: [
      { value: '市南区', label: '市南区' }, { value: '市北区', label: '市北区' }, { value: '崂山区', label: '崂山区' },
    ]},
    { value: '烟台', label: '烟台市', children: [{ value: '芝罘区', label: '芝罘区' }]},
  ]},
  { value: '湖北', label: '湖北省', children: [
    { value: '武汉', label: '武汉市', children: [
      { value: '洪山区', label: '洪山区' }, { value: '武昌区', label: '武昌区' }, { value: '青山区', label: '青山区' },
    ]},
  ]},
  { value: '四川', label: '四川省', children: [
    { value: '成都', label: '成都市', children: [
      { value: '锦江区', label: '锦江区' }, { value: '武侯区', label: '武侯区' }, { value: '高新区', label: '高新区' },
    ]},
  ]},
  { value: '重庆', label: '重庆市', children: [
    { value: '重庆', label: '重庆市', children: [
      { value: '渝中区', label: '渝中区' }, { value: '江北区', label: '江北区' }, { value: '渝北区', label: '渝北区' },
    ]},
  ]},
  { value: '天津', label: '天津市', children: [
    { value: '天津', label: '天津市', children: [
      { value: '和平区', label: '和平区' }, { value: '南开区', label: '南开区' }, { value: '河西区', label: '河西区' },
    ]},
  ]},
  { value: '河南', label: '河南省', children: [
    { value: '郑州', label: '郑州市', children: [
      { value: '金水区', label: '金水区' }, { value: '中原区', label: '中原区' }, { value: '郑东新区', label: '郑东新区' },
    ]},
  ]},
  { value: '陕西', label: '陕西省', children: [
    { value: '西安', label: '西安市', children: [
      { value: '雁塔区', label: '雁塔区' }, { value: '碑林区', label: '碑林区' }, { value: '未央区', label: '未央区' },
    ]},
  ]},
  { value: '湖南', label: '湖南省', children: [
    { value: '长沙', label: '长沙市', children: [
      { value: '岳麓区', label: '岳麓区' }, { value: '芙蓉区', label: '芙蓉区' }, { value: '天心区', label: '天心区' },
    ]},
  ]},
  { value: '河北', label: '河北省', children: [
    { value: '石家庄', label: '石家庄市', children: [{ value: '长安区', label: '长安区' }, { value: '桥西区', label: '桥西区' }]},
  ]},
  { value: '福建', label: '福建省', children: [
    { value: '厦门', label: '厦门市', children: [{ value: '思明区', label: '思明区' }, { value: '湖里区', label: '湖里区' }]},
    { value: '福州', label: '福州市', children: [{ value: '鼓楼区', label: '鼓楼区' }]},
  ]},
  { value: '安徽', label: '安徽省', children: [
    { value: '合肥', label: '合肥市', children: [{ value: '蜀山区', label: '蜀山区' }, { value: '包河区', label: '包河区' }]},
  ]},
  { value: '辽宁', label: '辽宁省', children: [
    { value: '沈阳', label: '沈阳市', children: [{ value: '和平区', label: '和平区' }, { value: '铁西区', label: '铁西区' }]},
    { value: '大连', label: '大连市', children: [{ value: '中山区', label: '中山区' }, { value: '沙河口区', label: '沙河口区' }]},
  ]},
]

// 城市间距离矩阵（按城市名，单位km）
const cityDistances: Record<string, Record<string, number>> = {
  '北京': { '上海': 1210, '广州': 2130, '深圳': 2200, '杭州': 1280, '南京': 1020, '武汉': 1150, '成都': 1800, '重庆': 1760, '天津': 120, '苏州': 1100, '西安': 1100, '长沙': 1480, '郑州': 690, '青岛': 670, '济南': 420, '大连': 840, '厦门': 2060, '合肥': 1030, '沈阳': 700, '石家庄': 280 },
  '上海': { '北京': 1210, '广州': 1450, '深圳': 1510, '杭州': 170, '南京': 300, '武汉': 820, '成都': 1950, '重庆': 1700, '天津': 1080, '苏州': 100, '西安': 1380, '长沙': 1050, '郑州': 950, '青岛': 750, '济南': 830, '厦门': 880, '合肥': 470, '宁波': 220, '福州': 620 },
  '济南': { '北京': 420, '上海': 830, '广州': 1850, '深圳': 1920, '杭州': 880, '南京': 650, '武汉': 780, '成都': 1600, '青岛': 370, '天津': 330, '石家庄': 310, '郑州': 440, '合肥': 580, '西安': 900, '沈阳': 960, '大连': 530, '太原': 540 },
}

// 重量范围
interface WeightRange { label: string; min: number; max: number; mid: number }
const allWeightRanges: WeightRange[] = [
  { label: '1-10kg', min: 1, max: 10, mid: 5 },
  { label: '10-50kg', min: 10, max: 50, mid: 30 },
  { label: '50-100kg', min: 50, max: 100, mid: 75 },
  { label: '100-300kg', min: 100, max: 300, mid: 200 },
  { label: '300-500kg', min: 300, max: 500, mid: 400 },
  { label: '500-1000kg', min: 500, max: 1000, mid: 750 },
  { label: '1000-3000kg', min: 1000, max: 3000, mid: 2000 },
  { label: '3000-5000kg', min: 3000, max: 5000, mid: 4000 },
  { label: '5000-10000kg', min: 5000, max: 10000, mid: 7500 },
]

// ==================== 表单 ====================
const emit = defineEmits(['success'])
const visible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const submitting = ref(false)

interface GoodsItem { name: string; weightRange: string; type: string; price: number }

const form = reactive({
  goodsList: [{ name: '', weightRange: '', type: '', price: 0 }] as GoodsItem[],
  transportCompany: '',
  fromRegion: [] as string[],
  toRegion: [] as string[],
  fromAddress: '',
  toAddress: '',
  estimatedShipTime: '',
  distanceKm: undefined as number | undefined,
})

const rules: FormRules = {
  transportCompany: [{ required: true, message: '请选择运输公司', trigger: 'change' }],
  fromRegion: [{ required: true, message: '请选择发货地区', trigger: 'change' }],
  toRegion: [{ required: true, message: '请选择收货地区', trigger: 'change' }],
  estimatedShipTime: [{ required: true, message: '请选择预计发货时间', trigger: 'change' }],
}

// ==================== 计算属性 ====================
const selectedCompany = computed(() => companies.find(c => c.value === form.transportCompany))

const weightRanges = computed(() => {
  if (!selectedCompany.value) return allWeightRanges
  return allWeightRanges.filter(r =>
    r.max <= (selectedCompany.value?.weightMax || 99999) && r.min >= (selectedCompany.value?.weightMin || 0)
  )
})

const availableTypes = computed(() => {
  if (!selectedCompany.value) return []
  let types = selectedCompany.value.types
  // 重量段限制类型
  const anyGoods = form.goodsList.find(g => g.weightRange)
  if (anyGoods) {
    const range = allWeightRanges.find(r => r.label === anyGoods.weightRange)
    if (range && range.max > 5000) {
      types = types.filter(t => ['建材', '家具', '食品饮料', '日用品'].includes(t))
    }
  }
  return types.map(t => ({ value: t, label: `${t} (¥${itemRates[t]}/kg)`, rate: itemRates[t] }))
})

const baseFreight = computed(() => {
  const map: Record<string, number> = { '顺丰速运': 500, '德邦物流': 800, '京东物流': 300, '中通快递': 200, '圆通速递': 200, '韵达速递': 150 }
  return map[form.transportCompany] || 200
})

const distanceFee = computed(() => (form.distanceKm || 0) * 2)

const totalWeight = computed(() => {
  let total = 0
  form.goodsList.forEach(g => {
    const range = allWeightRanges.find(r => r.label === g.weightRange)
    if (range) total += range.mid
  })
  return total
})

const totalWeightFee = computed(() => {
  let fee = 0
  form.goodsList.forEach(g => {
    const range = allWeightRanges.find(r => r.label === g.weightRange)
    const rate = itemRates[g.type] || 2
    if (range) fee += range.mid * rate
  })
  return Math.round(fee * 100) / 100
})

const estimatedCost = computed(() => {
  if (!form.distanceKm || totalWeight.value === 0 || !form.goodsList.some(g => g.type)) return 0
  return Math.round((baseFreight.value + distanceFee.value + totalWeightFee.value) * 100) / 100
})

// ==================== 方法 ====================
function onCompanyChange() {
  form.goodsList = [{ name: '', weightRange: '', type: '', price: 0 }]
  form.distanceKm = undefined
}

function onGoodsChange() {
  form.goodsList.forEach(g => {
    const range = allWeightRanges.find(r => r.label === g.weightRange)
    const rate = itemRates[g.type] || 2
    g.price = range ? Math.round(range.mid * rate * 100) / 100 : 0
  })
}

function addGoods() {
  form.goodsList.push({ name: '', weightRange: '', type: '', price: 0 })
}

function removeGoods(idx: number) {
  form.goodsList.splice(idx, 1)
}

function calcDistance() {
  // 从级联选择器中取第2级（城市名）
  const fromCity = form.fromRegion?.[1] || ''
  const toCity = form.toRegion?.[1] || ''
  if (!fromCity || !toCity) return
  if (fromCity === toCity) {
    form.distanceKm = 30
    return
  }
  const row = cityDistances[fromCity] || cityDistances[toCity]
  if (row) {
    form.distanceKm = row[toCity] || row[fromCity] || 500
  } else {
    form.distanceKm = 500
  }
}

// ==================== 打开/关闭 ====================
function open(row?: any) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    form.transportCompany = row.transportCompany || ''
    // 编辑时：地址直接保留原文，级联选择器置空
    form.fromRegion = []
    form.toRegion = []
    form.fromAddress = row.fromAddress || ''
    form.toAddress = row.toAddress || ''
    form.estimatedShipTime = row.estimatedShipTime || ''
    form.distanceKm = row.distanceKm
    const goodsStr = row.goodsName || ''
    const items = goodsStr.split('；').filter(Boolean)
    if (items.length > 0) {
      form.goodsList = items.map((item: string) => {
        const match = item.match(/^(.+?)\((.+?)\/(.+?)\)$/)
        if (match) {
          return { name: match[1].trim(), weightRange: match[2].trim(), type: match[3].trim(), price: 0 }
        }
        return { name: item.trim(), weightRange: '', type: row.goodsType || '', price: 0 }
      })
    } else {
      form.goodsList = [{ name: row.goodsName || '', weightRange: '', type: row.goodsType || '', price: 0 }]
    }
    onGoodsChange()
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  visible.value = true
}

function resetForm() {
  form.goodsList = [{ name: '', weightRange: '', type: '', price: 0 }]
  form.transportCompany = ''
  form.fromRegion = []
  form.toRegion = []
  form.fromAddress = ''
  form.toAddress = ''
  form.estimatedShipTime = ''
  form.distanceKm = undefined
}

function handleClose() {
  formRef.value?.resetFields()
  resetForm()
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!form.goodsList.some(g => g.name && g.weightRange && g.type)) {
    ElMessage.warning('请至少填写一个完整的货物信息')
    return
  }

  submitting.value = true
  try {
    // 批量货物合并为 goodsName（多个用；分隔）
    const goodsNames = form.goodsList.filter(g => g.name).map(g =>
      `${g.name}(${g.weightRange}/${g.type})`
    ).join('；')
    const goodsTypes = [...new Set(form.goodsList.filter(g => g.type).map(g => g.type))].join('；')

    // 拼接完整地址：省/市/区 + 详细地址
    const fromFull = [...form.fromRegion, form.fromAddress].filter(Boolean).join(' ')
    const toFull = [...form.toRegion, form.toAddress].filter(Boolean).join(' ')

    const data: any = {
      goodsName: goodsNames,
      goodsType: goodsTypes,
      goodsWeight: totalWeight.value,
      transportCompany: form.transportCompany,
      fromAddress: fromFull,
      toAddress: toFull,
      estimatedShipTime: form.estimatedShipTime,
      distanceKm: form.distanceKm,
      baseFreight: estimatedCost.value,
    }

    if (isEdit.value && editId.value) {
      await updateTaskApi(editId.value, data)
      ElMessage.success('任务更新成功')
    } else {
      await createTaskApi(data)
      ElMessage.success('任务创建成功')
    }
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
