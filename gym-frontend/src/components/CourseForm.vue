<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑课程' : '添加课程'"
    width="500px"
  >
    <el-form
      ref="courseFormRef"
      :model="courseForm"
      :rules="formRules"
      label-width="100px"
    >
      <!-- 课程名称 -->
      <el-form-item label="课程名称" prop="name">
        <el-input
          v-model="courseForm.name"
          placeholder="请输入课程名称"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <!-- 教练选择 -->
      <el-form-item label="教练" prop="coachId">
        <el-select
          v-model="courseForm.coachId"
          placeholder="请选择教练"
          style="width: 100%"
        >
          <el-option
            v-for="coach in coaches"
            :key="coach.id"
            :label="coach.name"
            :value="coach.id"
          />
        </el-select>
      </el-form-item>

      <!-- 最大人数 -->
      <el-form-item label="最大人数" prop="maxCapacity">
        <el-input-number
          v-model="courseForm.maxCapacity"
          :min="1"
          :max="100"
          :step="1"
          placeholder="请输入最大人数"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 时长 -->
      <el-form-item label="时长（分钟）" prop="duration">
        <el-input-number
          v-model="courseForm.duration"
          :min="10"
          :max="120"
          :step="5"
          placeholder="请输入时长"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 课程描述 -->
      <el-form-item label="课程描述" prop="description">
        <el-input
          v-model="courseForm.description"
          type="textarea"
          placeholder="请输入课程描述"
          :rows="3"
          maxlength="200"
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
import { courseApi, coachApi } from '../api/course'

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
const courseFormRef = ref(null)

// Coaches list
const coaches = ref([])

// Form data
const courseForm = reactive({
  name: '',
  coachId: '',
  maxCapacity: 10,
  duration: 60,
  description: ''
})

// Form rules
const formRules = reactive({
  name: [
    { required: true, message: '请输入课程名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  coachId: [
    { required: true, message: '请选择教练', trigger: 'change' }
  ],
  maxCapacity: [
    { required: true, message: '请输入最大人数', trigger: 'blur' },
    { type: 'number', min: 1, max: 100, message: '最大人数在 1 到 100 之间', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入时长', trigger: 'blur' },
    { type: 'number', min: 10, max: 120, message: '时长在 10 到 120 分钟之间', trigger: 'blur' }
  ]
})

// Load coaches list
const loadCoaches = async () => {
  try {
    const res = await coachApi.listAll()
    coaches.value = res.records || []
  } catch (error) {
    ElMessage.error('加载教练列表失败')
  }
}

// Reset form
const resetForm = () => {
  if (courseFormRef.value) {
    courseFormRef.value.resetFields()
  }
  Object.assign(courseForm, {
    name: '',
    coachId: '',
    maxCapacity: 10,
    duration: 60,
    description: ''
  })
}

// Handle submit
const handleSubmit = async () => {
  if (!courseFormRef.value) return
  
  await courseFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (props.isEdit) {
          await courseApi.update(props.editData.id, courseForm)
        } else {
          await courseApi.create(courseForm)
        }
        
        ElMessage.success(props.isEdit ? '课程更新成功' : '课程添加成功')
        dialogVisible.value = false
        emit('success')
      } catch (error) {
        ElMessage.error(props.isEdit ? '课程更新失败' : '课程添加失败')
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
      loadCoaches()
      
      if (props.isEdit && props.editData) {
        // Set form data for edit
        Object.assign(courseForm, props.editData)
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