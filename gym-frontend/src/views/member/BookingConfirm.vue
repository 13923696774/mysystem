<template>
  <el-dialog
    v-model="dialogVisible"
    :title="title"
    width="500px"
  >
    <div v-if="schedule" class="book-dialog-content">
      <div class="book-info">
        <h3>{{ schedule.courseName }}</h3>
        <div class="info-item">
          <span class="label">教练：</span>
          <span class="value">{{ schedule.coachName }}</span>
        </div>
        <div class="info-item">
          <span class="label">时间：</span>
          <span class="value">{{ formatDateTime(schedule.startTime) }} - {{ formatTime(schedule.endTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">容量：</span>
          <span class="value">{{ schedule.bookedCount }}/{{ schedule.maxCapacity }}</span>
        </div>
      </div>
      
      <!-- 选择会员卡 -->
      <div v-if="membershipCards.length > 0" class="membership-selection">
        <el-form-item label="选择会员卡">
          <el-radio-group v-model="selectedMembershipId">
            <el-radio
              v-for="card in membershipCards"
              :key="card.id"
              :label="card.id"
            >
              <div class="card-info">
                <div class="card-name">{{ card.name }}</div>
                <div class="card-expire">有效期至：{{ formatDate(card.expireDate) }}</div>
                <div class="card-remaining">剩余次数：{{ card.remainingTimes }}</div>
              </div>
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </div>
      
      <!-- 无会员卡提示 -->
      <div v-else class="no-cards">
        <el-alert
          title="您还没有会员卡"
          description="请先购买会员卡后再预约课程"
          type="warning"
          show-icon
        />
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button
          type="primary"
          @click="handleConfirm"
          :disabled="!selectedMembershipId || membershipCards.length === 0"
          :loading="bookingLoading"
        >
          确认预约
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'

// 定义组件属性
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  schedule: {
    type: Object,
    default: null
  },
  membershipCards: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '确认预约'
  }
})

// 定义事件
const emit = defineEmits(['close', 'confirm'])

// 对话框可见性
const dialogVisible = computed({
  get() {
    return props.visible
  },
  set(val) {
    emit('close', val)
  }
})

// 选择的会员卡ID
const selectedMembershipId = ref('')

// 预约加载状态
const bookingLoading = ref(false)

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 格式化时间
const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 格式化日期时间
const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 处理取消
const handleCancel = () => {
  dialogVisible.value = false
}

// 处理确认
const handleConfirm = () => {
  if (!props.schedule || !selectedMembershipId.value) return
  
  emit('confirm', {
    scheduleId: props.schedule.id,
    cardUsedId: selectedMembershipId.value
  })
}
</script>

<style scoped>
.book-dialog-content {
  max-height: 400px;
  overflow-y: auto;
}

.book-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.book-info h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #333;
}

.info-item {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.info-item .label {
  width: 80px;
  color: #606266;
  font-weight: bold;
}

.info-item .value {
  color: #303133;
}

.membership-selection {
  margin-top: 20px;
}

.card-info {
  padding: 10px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  background-color: #fafafa;
  transition: all 0.3s;
}

.card-info:hover {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.card-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.card-expire,
.card-remaining {
  font-size: 12px;
  color: #606266;
  margin-bottom: 2px;
}

.no-cards {
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
