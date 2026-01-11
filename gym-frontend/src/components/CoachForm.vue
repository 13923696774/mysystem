<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑教练' : '添加教练'"
    width="500px"
  >
    <el-form
      ref="coachFormRef"
      :model="coachForm"
      :rules="formRules"
      label-width="100px"
    >
      <!-- 姓名 -->
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="coachForm.name"
          placeholder="请输入姓名"
          maxlength="20"
          show-word-limit
        />
      </el-form-item>

      <!-- 手机号 -->
      <el-form-item label="手机号" prop="phone">
        <el-input
          v-model="coachForm.phone"
          placeholder="请输入手机号"
          maxlength="11"
          show-word-limit
        />
      </el-form-item>

      <!-- 专长 -->
      <el-form-item label="专长" prop="specialty">
        <el-input
          v-model="coachForm.specialty"
          placeholder="请输入专长"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">
          {{ isEdit ? '保存' : '添加' }}
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { coachApi } from '../api/coach'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  isEdit: {
    type: Boolean,
    default: false
  },
  editData: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['close', 'success'])

// Dialog visible
const dialogVisible = ref(false)

// Form ref
const coachFormRef = ref(null)

// Form data
const coachForm = reactive({
  name: '',
  phone: '',
  specialty: ''
})

// Phone validation
const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback()
  } else {
    const phoneReg = /^1[3-9]\d{9}$/
    if (phoneReg.test(value)) {
      callback()
    } else {
      callback(new Error('请输入正确的手机号码格式'))
    }
  }
}

// Form rules
const formRules = reactive({
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  specialty: [
    { max: 50, message: '长度不能超过 50 个字符', trigger: 'blur' }
  ]
})

// Reset form
const resetForm = () => {
  if (coachFormRef.value) {
    coachFormRef.value.resetFields()
  }
  Object.assign(coachForm, {
    name: '',
    phone: '',
    specialty: ''
  })
}

// Handle submit
const handleSubmit = async () => {
  if (!coachFormRef.value) return
  
  await coachFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (props.isEdit) {
          await coachApi.update(props.editData.id, coachForm)
        } else {
          await coachApi.create(coachForm)
        }
        
        ElMessage.success(props.isEdit ? '教练更新成功' : '教练添加成功')
        dialogVisible.value = false
        emit('success')
      } catch (error) {
        ElMessage.error(props.isEdit ? '教练更新失败' : '教练添加失败')
      }
    }
  })
}

// Watch visible prop
watch(
  () => props.visible,
  (newVal) => {
    dialogVisible.value = newVal
    if (newVal) {
      if (props.isEdit && props.editData) {
        // Set form data for edit
        Object.assign(coachForm, props.editData)
      } else {
        // Reset form for add
        resetForm()
      }
    }
  },
  { immediate: true }
)

// Watch dialog visible
watch(
  () => dialogVisible.value,
  (newVal) => {
    if (!newVal) {
      emit('close')
    }
  }
)
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
