<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑卡类型' : '添加卡类型'"
    width="500px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
    >
      <!-- 卡类型选择 -->
      <el-form-item label="卡类型" prop="cardType">
        <el-select
          v-model="formData.cardType"
          placeholder="请选择卡类型"
          style="width: 100%"
          @change="handleCardTypeChange"
        >
          <el-option label="日卡" value="day" />
          <el-option label="月卡" value="month" />
          <el-option label="年卡" value="year" />
          <el-option label="次卡" value="time" />
        </el-select>
      </el-form-item>
      
      <!-- 价格 -->
      <el-form-item label="价格" prop="price">
        <el-input-number
          v-model="formData.price"
          :min="0.01"
          :precision="2"
          :step="0.01"
          placeholder="请输入价格"
          style="width: 100%"
        />
      </el-form-item>
      
      <!-- 描述 -->
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入卡类型描述"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
/* eslint-disable no-undef */
import { ref, reactive, computed, watch } from 'vue'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  cardType: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['close', 'save'])

// Dialog visibility
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => {
    if (!val) {
      emit('close')
    }
  }
})

// Form reference
const formRef = ref()

// Is edit mode
const isEdit = computed(() => !!props.cardType)

// 预设卡类型配置
const cardTypeConfig = {
  day: { name: '日卡', validDays: 1, totalTimes: null },
  month: { name: '月卡', validDays: 30, totalTimes: null },
  year: { name: '年卡', validDays: 365, totalTimes: null },
  time: { name: '次卡', validDays: null, totalTimes: 10 }
}

// Form data
const formData = reactive({
  cardType: 'day', // 默认日卡
  name: '',
  price: '',
  validDays: null,
  totalTimes: null,
  description: ''
})

// 处理卡类型变化
const handleCardTypeChange = () => {
  if (formData.cardType) {
    const config = cardTypeConfig[formData.cardType]
    formData.name = config.name
    formData.validDays = config.validDays
    formData.totalTimes = config.totalTimes
    // 根据卡类型自动生成描述
    if (formData.cardType === 'time') {
      formData.description = `${config.totalTimes}次有效，不限制使用时间`
    } else {
      formData.description = `${config.validDays}天有效，无限次使用`
    }
  }
}

// Form rules
const rules = {
  cardType: [
    { required: true, message: '请选择卡类型', trigger: 'change' }
  ],
  name: [
    { required: true, message: '请输入卡类型名称', trigger: 'blur' },
    { min: 1, max: 50, message: '名称长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格必须大于0', trigger: 'blur' }
  ]
}

// Watch for cardType changes to populate form data
watch(
  () => props.cardType,
  (newVal) => {
    if (newVal) {
      Object.assign(formData, newVal)
      // 根据名称设置对应的cardType
      for (const [type, config] of Object.entries(cardTypeConfig)) {
        if (config.name === newVal.name) {
          formData.cardType = type
          break
        }
      }
    } else {
      // Reset form
      formData.cardType = 'day'
      formData.name = ''
      formData.price = ''
      formData.validDays = null
      formData.totalTimes = null
      formData.description = ''
      // 初始化默认卡类型的数据
      handleCardTypeChange()
    }
  },
  { deep: true, immediate: true }
)

// 组件加载时初始化默认卡类型数据
handleCardTypeChange()

// Handle form submission
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    emit('save', { ...formData })
  } catch (error) {
    console.log('表单验证失败:', error)
  }
}

// Handle dialog close
const handleClose = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  emit('close')
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
