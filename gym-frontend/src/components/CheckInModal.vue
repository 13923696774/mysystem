<template>
  <el-dialog
    v-model="dialogVisible"
    title="会员签到"
    width="500px"
    @close="handleClose"
  >
    <div v-if="booking" class="checkin-modal">
      <!-- 会员信息 -->
      <el-card shadow="hover" class="info-card member-card">
        <template #header>
          <div class="card-header-title">会员信息</div>
        </template>
        <div class="info-content">
          <div class="info-item">
            <span class="info-label">会员姓名：</span>
            <span class="info-value">{{ booking.memberName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">联系方式：</span>
            <span class="info-value">{{ booking.memberPhone }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">会员卡类型：</span>
            <span class="info-value">{{ booking.cardTypeName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">剩余次数：</span>
            <span class="info-value">{{ booking.cardRemainingCount }}</span>
          </div>
        </div>
      </el-card>

      <!-- 预约详情 -->
      <el-card shadow="hover" class="info-card booking-card">
        <template #header>
          <div class="card-header-title">预约详情</div>
        </template>
        <div class="info-content">
          <div class="info-item">
            <span class="info-label">课程名称：</span>
            <span class="info-value">{{ booking.courseName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">教练：</span>
            <span class="info-value">{{ booking.coachName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">预约时间：</span>
            <span class="info-value">{{ formatDateTime(booking.bookingTime) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">上课时间：</span>
            <span class="info-value">
              {{ formatDateTime(booking.startTime) }} - {{ formatDateTime(booking.endTime) }}
            </span>
          </div>
          <div class="info-item">
            <span class="info-label">预约状态：</span>
            <el-tag type="info" class="status-tag">已预约</el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleConfirmCheckIn">确认签到</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

// 组件属性
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  booking: {
    type: Object,
    default: null
  }
})

// 组件事件
const emit = defineEmits(['close', 'confirmCheckIn'])

// 本地状态
const dialogVisible = ref(props.visible)
const loading = ref(false)

// 监听props变化
watch(
  () => props.visible,
  (newVal) => {
    dialogVisible.value = newVal
  }
)

watch(
  () => dialogVisible.value,
  (newVal) => {
    if (!newVal) {
      handleClose()
    }
  }
)

// 关闭对话框
const handleClose = () => {
  emit('close')
}

// 确认签到
const handleConfirmCheckIn = () => {
  if (!props.booking) return
  
  loading.value = true
  emit('confirmCheckIn', props.booking.id)
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}`
}
</script>

<style scoped>
.checkin-modal {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  width: 100px;
  color: #606266;
  font-weight: 500;
}

.info-value {
  flex: 1;
  color: #303133;
}

.status-tag {
  margin-left: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>