<template>
  <div class="booking-management">
    <div class="page-header">
      <h1>预约管理</h1>
      <p class="page-subtitle">管理会员预约和签到记录</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon today-bookings">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">{{ todayStats.totalBookings }}</h3>
            <p class="stat-label">今日预约</p>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon today-checkins">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">{{ todayStats.totalCheckins }}</h3>
            <p class="stat-label">今日签到</p>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon pending-bookings">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">{{ todayStats.pendingBookings }}</h3>
            <p class="stat-label">待签到</p>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon canceled-bookings">
            <el-icon><Close /></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">{{ todayStats.canceledBookings }}</h3>
            <p class="stat-label">已取消</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 今日预约趋势图表 -->
    <el-card shadow="hover" class="chart-card">
      <template #header>
        <div class="chart-header">今日预约趋势</div>
      </template>
      <div id="bookingTrendChart" ref="chartRef" class="chart-container"></div>
    </el-card>

    <!-- 搜索筛选 -->
    <el-card shadow="hover" class="filter-card">
      <div class="filter-form">
        <div class="filter-item">
          <el-label>预约状态</el-label>
          <el-select
            v-model="searchParams.status"
            placeholder="请选择状态"
            clearable
            class="filter-select"
          >
            <el-option label="全部" value=""></el-option>
            <el-option label="已预约" value="booked"></el-option>
            <el-option label="已签到" value="checked-in"></el-option>
            <el-option label="已取消" value="canceled"></el-option>
          </el-select>
        </div>

        <div class="filter-item">
          <el-label>预约日期</el-label>
          <el-date-picker
            v-model="searchParams.date"
            type="date"
            placeholder="选择日期"
            clearable
            format="YYYY-MM-DD"
            class="filter-date"
          />
        </div>

        <div class="filter-item">
          <el-label>会员姓名</el-label>
          <el-input
            v-model="searchParams.memberName"
            placeholder="请输入会员姓名"
            clearable
            class="filter-input"
          />
        </div>

        <div class="filter-buttons">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 预约列表表格 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="table-header">
          <span>预约列表</span>
          <el-button type="text" @click="refreshBookings">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="bookings"
        style="width: 100%"
        stripe
        @row-click="handleRowClick"
      >
        <el-table-column prop="memberName" label="会员姓名" min-width="120" />
        <el-table-column prop="memberPhone" label="联系方式" min-width="150" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="coachName" label="教练" min-width="100" />
        <el-table-column label="预约时间" min-width="180">
          <template #default="scope">{{ formatDateTime(scope.row.bookingTime) }}</template>
        </el-table-column>
        <el-table-column label="上课时间" min-width="200">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }} - {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="120" align="center">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'booked'"
              type="success"
              size="small"
              @click.stop="handleCheckIn(scope.row)"
            >
              <el-icon><Check /></el-icon>
              签到
            </el-button>
            <el-button
              v-else
              type="text"
              size="small"
              disabled
            >
              <el-icon><Check /></el-icon>
              已签到
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalBookings"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 签到对话框 -->
    <CheckInModal
      :visible="checkInModalVisible"
      :booking="selectedBooking"
      @close="handleCheckInModalClose"
      @confirm-check-in="handleConfirmCheckIn"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Check, Clock, Close, Search, Refresh, RefreshRight } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import CheckInModal from '../../components/CheckInModal.vue'
import { bookingApi } from '../../api/booking.js'

// 状态管理
const loading = ref(false)
const bookings = ref([])
const totalBookings = ref(0)
const checkInModalVisible = ref(false)
const selectedBooking = ref(null)
const pollingInterval = ref(null)
const chartRef = ref(null)
let chartInstance = null

// 搜索参数
const searchParams = reactive({
  status: '',
  date: new Date(), // 默认今天
  memberName: ''
})

// 分页参数
const pagination = reactive({
  currentPage: 1,
  pageSize: 20
})

// 统计数据
const todayStats = reactive({
  totalBookings: 0,
  totalCheckins: 0,
  pendingBookings: 0,
  canceledBookings: 0
})

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'booked':
      return 'info'
    case 'checked-in':
      return 'success'
    case 'canceled':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'booked':
      return '已预约'
    case 'checked-in':
      return '已签到'
    case 'canceled':
      return '已取消'
    default:
      return status
  }
}

// 获取预约列表
const fetchBookings = async () => {
  loading.value = true
  try {
    const params = {
      status: searchParams.status,
      date: searchParams.date ? searchParams.date.toISOString().split('T')[0] : '',
      memberName: searchParams.memberName,
      page: pagination.currentPage,
      pageSize: pagination.pageSize
    }

    const response = await bookingApi.getAllBookings(params)
    bookings.value = response.data.records
    totalBookings.value = response.data.total
    
    // 更新统计数据
    updateStats(response.data.records)
    // 更新图表数据
    updateChartData()
  } catch (error) {
    ElMessage.error('获取预约列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 更新统计数据
const updateStats = (bookingList) => {
  const today = new Date().toISOString().split('T')[0]
  // 确保bookingList是一个数组
  const safeBookingList = Array.isArray(bookingList) ? bookingList : []
  const todayBookings = safeBookingList.filter(booking => 
    booking && booking.bookingTime && booking.bookingTime.startsWith(today)
  )

  todayStats.totalBookings = todayBookings.length
  todayStats.totalCheckins = todayBookings.filter(b => b.status === 'checked-in').length
  todayStats.pendingBookings = todayBookings.filter(b => b.status === 'booked').length
  todayStats.canceledBookings = todayBookings.filter(b => b.status === 'canceled').length
}

// 初始化图表
const initChart = () => {
  nextTick(() => {
    if (chartRef.value) {
      chartInstance = echarts.init(chartRef.value)
      updateChartData()
    }
  })
}

// 更新图表数据
const updateChartData = () => {
  if (!chartInstance) return
  
  // 按小时分组统计今日预约
  const hourData = Array(24).fill(0)
  const today = new Date().toISOString().split('T')[0]
  
  bookings.value.forEach(booking => {
    if (booking.bookingTime.startsWith(today)) {
      const hour = new Date(booking.bookingTime).getHours()
      hourData[hour]++
    }
  })

  const option = {
    xAxis: {
      type: 'category',
      data: Array.from({length: 24}, (_, i) => `${i}:00`),
      axisLabel: {
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      name: '预约数',
      minInterval: 1
    },
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return `${params[0].name}<br/>预约数: ${params[0].value}`
      }
    },
    series: [
      {
        data: hourData,
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        itemStyle: {
          color: '#409EFF'
        },
        lineStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 窗口大小变化时调整图表
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchBookings()
}

// 重置
const handleReset = () => {
  searchParams.status = ''
  searchParams.date = new Date()
  searchParams.memberName = ''
  pagination.currentPage = 1
  fetchBookings()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchBookings()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  fetchBookings()
}

// 行点击
const handleRowClick = (row) => {
  selectedBooking.value = row
}

// 刷新预约列表
const refreshBookings = () => {
  fetchBookings()
}

// 打开签到对话框
const handleCheckIn = (booking) => {
  selectedBooking.value = booking
  checkInModalVisible.value = true
}

// 关闭签到对话框
const handleCheckInModalClose = () => {
  checkInModalVisible.value = false
  selectedBooking.value = null
}

// 确认签到
const handleConfirmCheckIn = async (bookingId) => {
  try {
    await bookingApi.checkInBooking(bookingId)
    ElMessage.success('签到成功，获得10积分！')
    checkInModalVisible.value = false
    selectedBooking.value = null
    fetchBookings() // 签到成功后刷新列表
  } catch (error) {
    ElMessage.error('签到失败：' + error.message)
  }
}

// 设置轮询
const setupPolling = () => {
  // 每30秒刷新一次预约列表
  pollingInterval.value = setInterval(() => {
    fetchBookings()
  }, 30000)
}

// 清除轮询
const clearPolling = () => {
  if (pollingInterval.value) {
    clearInterval(pollingInterval.value)
    pollingInterval.value = null
  }
}

// 生命周期钩子
onMounted(() => {
  fetchBookings()
  setupPolling() // 启动轮询
  initChart() // 初始化图表
  window.addEventListener('resize', handleResize) // 监听窗口大小变化
})

onBeforeUnmount(() => {
  clearPolling() // 组件销毁前清除轮询
  window.removeEventListener('resize', handleResize) // 移除窗口大小变化监听
  if (chartInstance) {
    chartInstance.dispose() // 销毁图表实例
    chartInstance = null
  }
})
</script>

<style scoped>
.booking-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 16px;
  color: #606266;
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}

.today-bookings {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409EFF;
}

.today-checkins {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67C23A;
}

.pending-bookings {
  background-color: rgba(230, 162, 60, 0.1);
  color: #E6A23C;
}

.canceled-bookings {
  background-color: rgba(245, 108, 108, 0.1);
  color: #F56C6C;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin: 0;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.filter-card {
  margin-bottom: 30px;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-select, .filter-date, .filter-input {
  width: 180px;
}

.filter-buttons {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.table-card {
  margin-bottom: 30px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 图表样式 */
.chart-card {
  margin-bottom: 30px;
}

.chart-header {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.chart-container {
  width: 100%;
  height: 300px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-buttons {
    margin-left: 0;
    justify-content: center;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    height: 250px;
  }
}
</style>