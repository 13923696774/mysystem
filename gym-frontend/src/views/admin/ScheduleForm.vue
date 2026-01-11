<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑排班' : '添加排班'"
    width="600px"
  >
    <el-form
      ref="scheduleFormRef"
      :model="scheduleForm"
      :rules="formRules"
      label-width="120px"
    >
      <!-- 课程选择 -->
      <el-form-item label="选择课程" prop="courseId">
        <el-select
          v-model="scheduleForm.courseId"
          placeholder="请选择课程"
          style="width: 100%"
          @change="handleCourseChange"
        >
          <el-option
            v-for="course in courses"
            :key="course.id"
            :label="course.name"
            :value="course.id"
          >
            <div>
              <span>课程名称：{{ course.name }}</span>
            </div>
            <div>
              <small>时长：{{ course.duration }}分钟，最大人数：{{ course.maxCapacity }}</small>
            </div>
          </el-option>
        </el-select>
      </el-form-item>

      <!-- 教练选择 -->
      <el-form-item label="选择教练" prop="coachId">
        <el-select
          v-model="scheduleForm.coachId"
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

      <!-- 开始时间 -->
      <el-form-item label="开始时间" prop="startTime">
        <el-date-picker
          v-model="scheduleForm.startTime"
          type="datetime"
          placeholder="请选择开始时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm"
          style="width: 100%"
          :disabled-date="disabledDate"
          :disabled-hours="disabledHours"
        />
      </el-form-item>

      <!-- 结束时间 -->
      <el-form-item label="结束时间" prop="endTime">
        <el-date-picker
          v-model="scheduleForm.endTime"
          type="datetime"
          placeholder="请选择结束时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm"
          style="width: 100%"
          :disabled-date="disabledDate"
          :disabled-hours="disabledHours"
        />
      </el-form-item>

      <!-- 最大容量 -->
      <el-form-item label="最大容量" prop="maxCapacity">
        <el-input-number
          v-model="scheduleForm.maxCapacity"
          :min="1"
          :max="100"
          :step="1"
          placeholder="请输入最大容量"
          style="width: 100%"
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
import { scheduleApi, courseApi, coachApi } from '../../api/schedule'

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
const scheduleFormRef = ref(null)

// Courses list
const courses = ref([])

// Coaches list
const coaches = ref([])

// Form data
const scheduleForm = reactive({
  courseId: '',
  coachId: '',
  startTime: '',
  endTime: '',
  maxCapacity: 10
})

// Form rules
const formRules = reactive({
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  coachId: [
    { required: true, message: '请选择教练', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'blur' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value && scheduleForm.startTime) {
          if (new Date(value) <= new Date(scheduleForm.startTime)) {
            callback(new Error('结束时间必须大于开始时间'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  maxCapacity: [
    { required: true, message: '请输入最大容量', trigger: 'blur' },
    { type: 'number', min: 1, max: 100, message: '最大容量在 1 到 100 之间', trigger: 'blur' }
  ]
})

// Load courses list
const loadCourses = async () => {
  try {
    const res = await courseApi.listAll()
    courses.value = res.data || []
  } catch (error) {
    ElMessage.error('加载课程列表失败')
  }
}

// Load coaches list
const loadCoaches = async () => {
  try {
    const res = await coachApi.listAll()
    coaches.value = res.records || []
  } catch (error) {
    ElMessage.error('加载教练列表失败')
  }
}

// Handle course change
const handleCourseChange = async (courseId) => {
  if (courseId) {
    try {
      // 获取课程详情
      const course = courses.value.find(c => c.id === courseId)
      if (course) {
        // 自动填充课程信息
        scheduleForm.maxCapacity = course.maxCapacity
        
        // 如果开始时间已设置，自动计算结束时间
        if (scheduleForm.startTime) {
          const startTime = new Date(scheduleForm.startTime)
          const endTime = new Date(startTime.getTime() + course.duration * 60 * 1000)
          scheduleForm.endTime = endTime.toISOString().slice(0, 16)
        }
      }
    } catch (error) {
      console.error('获取课程详情失败:', error)
    }
  }
}

// Reset form
const resetForm = () => {
  if (scheduleFormRef.value) {
    scheduleFormRef.value.resetFields()
  }
  Object.assign(scheduleForm, {
    courseId: '',
    coachId: '',
    startTime: '',
    endTime: '',
    maxCapacity: 10
  })
}

// Handle submit
const handleSubmit = async () => {
  if (!scheduleFormRef.value) return
  
  await scheduleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (props.isEdit) {
          await scheduleApi.update(props.editData.id, scheduleForm)
        } else {
          await scheduleApi.create(scheduleForm)
        }
        
        ElMessage.success(props.isEdit ? '排班更新成功' : '排班添加成功')
        dialogVisible.value = false
        emit('success')
      } catch (error) {
        ElMessage.error(props.isEdit ? '排班更新失败' : '排班添加失败')
      }
    }
  })
}

// 禁用过去的日期
const disabledDate = (time) => {
  // 可以选择今天及以后的日期
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 禁用不合理的小时（只允许8:00-22:00）
const disabledHours = () => {
  const hours = []
  for (let i = 0; i < 8; i++) {
    hours.push(i)
  }
  for (let i = 22; i < 24; i++) {
    hours.push(i)
  }
  return hours
}

// Watch visible prop
watch(
  () => props.visible,
  (newVal) => {
    dialogVisible.value = newVal
    if (newVal) {
      loadCourses()
      loadCoaches()
      
      if (props.isEdit && props.editData) {
        // Set form data for edit
        Object.assign(scheduleForm, props.editData)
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
