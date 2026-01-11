<template>
  <div class="my-bookings">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的预约</h2>
    </div>
    
    <!-- 选项卡 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="tabs-container">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待上课" name="pending" />
      <el-tab-pane label="已签到" name="checkedIn" />
      <el-tab-pane label="已取消" name="canceled" />
    </el-tabs>
    
    <!-- 预约列表 -->
    <div class="bookings-list">
      <el-table
        v-loading="loading"
        :data="bookings"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="courseName" label="课程名称" min-width="120" />
        <el-table-column prop="coachName" label="教练" width="100" />
        <el-table-column label="日期" width="100">
          <template #default="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.startTime) }} - {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'PENDING'"
              type="danger"
              size="small"
              @click="handleCancelBooking(scope.row)"
              :disabled="isCanceling"
            >
              <el-icon v-if="!isCanceling"><Delete /></el-icon>
              <el-icon v-else><Loading /></el-icon>
              取消预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 无数据提示 -->
      <el-empty v-if="!loading && bookings.length === 0" description="暂无预约记录" />
    </div>
    
    <!-- 取消预约确认对话框 -->
    <el-dialog
      v-model="cancelDialogVisible"
      title="确认取消预约"
      width="400px"
    >
      <div class="cancel-dialog-content">
        <p>您确定要取消以下预约吗？</p>
        <div class="booking-detail" v-if="selectedBooking">
          <p>{{ selectedBooking.courseName }}</p>
          <p>{{ formatDateTime(selectedBooking.startTime) }}</p>
          <p>{{ selectedBooking.coachName }}</p>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelDialogVisible = false">取消</el-button>
          <el-button
            type="danger"
            @click="confirmCancel"
            :loading="isCanceling"
          >
            确认取消
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Loading } from '@element-plus/icons-vue'
import { bookingApi } from '../../api/booking'

// 加载状态
const loading = ref(false)
const isCanceling = ref(false)

// 选项卡
const activeTab = ref('all')

// 预约列表
const bookings = ref([])

// 选中的预约
const selectedBooking = ref(null)
const cancelDialogVisible = ref(false)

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

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待上课',
    'CHECKED_IN': '已签到',
    'CANCELED': '已取消'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'CHECKED_IN': 'success',
    'CANCELED': 'info'
  }
  return typeMap[status] || 'info'
}

// 加载预约列表
const loadBookings = async () => {
  loading.value = true
  try {
    let status = ''
    if (activeTab.value !== 'all') {
      // 转换为后端需要的状态值
      const statusMap = {
        'pending': 'PENDING',
        'checkedIn': 'CHECKED_IN',
        'canceled': 'CANCELED'
      }
      status = statusMap[activeTab.value]
    }
    
    const response = await bookingApi.getMyBookings(status)
    bookings.value = response.data || []
  } catch (error) {
    console.error('获取预约列表失败:', error)
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

// 处理选项卡切换
const handleTabChange = () => {
  loadBookings()
}

// 处理取消预约
const handleCancelBooking = (booking) => {
  selectedBooking.value = { ...booking }
  cancelDialogVisible.value = true
}

// 确认取消预约
const confirmCancel = async () => {
  if (!selectedBooking.value) return
  
  isCanceling.value = true
  try {
    await bookingApi.cancelBooking(selectedBooking.value.id)
    ElMessage.success('预约已取消')
    cancelDialogVisible.value = false
    loadBookings() // 重新加载数据
  } catch (error) {
    console.error('取消预约失败:', error)
    ElMessage.error('取消预约失败')
  } finally {
    isCanceling.value = false
  }
}

// 页面加载时初始化
onMounted(() => {
  loadBookings()
})
</script>

<style scoped>
.my-bookings {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 10px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.tabs-container {
  margin-bottom: 20px;
}

.bookings-list {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

/* 取消预约对话框样式 */
.cancel-dialog-content {
  padding: 10px 0;
}

.booking-detail {
  margin-top: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.booking-detail p {
  margin: 5px 0;
  color: #333;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-bookings {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
}
</style>
