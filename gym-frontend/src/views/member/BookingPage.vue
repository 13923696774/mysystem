<template>
  <div class="booking-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>课程预约</h2>
    </div>
    
    <!-- 搜索和筛选区域 -->
    <div class="filter-area">
      <div class="filter-row">
        <!-- 视图切换 -->
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="list">列表视图</el-radio-button>
          <el-radio-button label="calendar">日历视图</el-radio-button>
        </el-radio-group>
        
        <!-- 搜索和筛选 -->
        <div class="search-filters">
          <!-- 日期筛选 -->
          <el-date-picker
            v-model="dateFilter"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px; margin-right: 10px;"
          />
          
          <!-- 课程类型筛选 -->
          <el-select
            v-model="courseFilter"
            placeholder="选择课程"
            style="width: 150px; margin-right: 10px;"
            clearable
          >
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            />
          </el-select>
          
          <!-- 搜索按钮 -->
          <el-button type="primary" size="small" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          
          <!-- 重置按钮 -->
          <el-button size="small" @click="handleReset">重置</el-button>
        </div>
      </div>
    </div>
    
    <!-- 课程列表/日历视图 -->
    <div class="content-area">
      <!-- 列表视图 -->
      <div v-if="viewMode === 'list'" class="list-view">
        <el-table
          v-loading="loading"
          :data="schedules.records"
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
          <el-table-column label="已预约/最大容量" width="120">
            <template #default="scope">
              <span :class="{'text-warning': scope.row.bookedCount >= scope.row.maxCapacity * 0.8}">
                {{ scope.row.bookedCount }}/{{ scope.row.maxCapacity }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="剩余名额" width="80">
            <template #default="scope">
              <span :class="{'text-danger': scope.row.bookedCount >= scope.row.maxCapacity}">
                {{ getRemainingSeats(scope.row) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.bookedCount >= scope.row.maxCapacity ? 'danger' : 'success'">
                {{ scope.row.bookedCount >= scope.row.maxCapacity ? '已满' : '可约' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="handleBook(scope.row)"
                :disabled="scope.row.bookedCount >= scope.row.maxCapacity || isBooking"
              >
                <el-icon v-if="!isBooking"><Plus /></el-icon>
                <el-icon v-else><Loading /></el-icon>
                {{ scope.row.bookedCount >= scope.row.maxCapacity ? '已满' : '预约' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 无数据提示 -->
        <el-empty v-if="!loading && schedules.records.length === 0" description="暂无可预约课程" />
      </div>
      
      <!-- 日历视图 -->
      <div v-else class="calendar-view">
        <el-calendar v-model="currentDate">
          <template #dateCell="{ data }">
            <div class="calendar-cell">
              <span class="cell-date">{{ data.day.split('-').slice(2).join('-') }}</span>
              <div class="cell-schedules" v-if="getSchedulesByDate(data.day).length > 0">
                <div
                  v-for="schedule in getSchedulesByDate(data.day)"
                  :key="schedule.id"
                  class="schedule-item"
                  @click="handleBook(schedule)"
                  :class="{'schedule-full': schedule.bookedCount >= schedule.maxCapacity}"
                >
                  <div class="schedule-time">{{ formatTime(schedule.startTime) }}</div>
                  <div class="schedule-name">{{ schedule.courseName }}</div>
                  <div class="schedule-coach">{{ schedule.coachName }}</div>
                  <div class="schedule-capacity">{{ schedule.bookedCount }}/{{ schedule.maxCapacity }}</div>
                </div>
              </div>
            </div>
          </template>
        </el-calendar>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="!loading && schedules.total > 0 && viewMode === 'list'">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="schedules.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 预约确认对话框 -->
    <BookingConfirm
      :visible="bookDialogVisible"
      :schedule="selectedSchedule"
      :membership-cards="membershipCards"
      @close="handleDialogClose"
      @confirm="handleBookingConfirm"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Loading } from '@element-plus/icons-vue'
import { memberScheduleApi } from '../../api/schedule'
import { bookingApi } from '../../api/booking'
import BookingConfirm from './BookingConfirm.vue'

// 加载状态
const loading = ref(false)
const isBooking = ref(false)
const bookingLoading = ref(false)

// 视图模式
const viewMode = ref('list') // 'list' or 'calendar'

// 当前日期（日历视图）
const currentDate = ref(new Date())

// 搜索筛选条件
const dateFilter = ref('')
const courseFilter = ref('')

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20
})

// 课程列表
const courses = ref([])

// 可预约排班
const schedules = ref({
  records: [],
  total: 0,
  size: 20,
  current: 1
})

// 会员卡
const membershipCards = ref([])

// 选中的排班
const selectedSchedule = ref(null)

// 预约对话框
const bookDialogVisible = ref(false)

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

// 获取剩余名额
const getRemainingSeats = (schedule) => {
  return schedule.maxCapacity - schedule.bookedCount
}

// 根据日期获取排班
const getSchedulesByDate = (date) => {
  // 确保records是数组
  const records = Array.isArray(schedules.value.records) ? schedules.value.records : []
  return records.filter(schedule => {
    return schedule && schedule.startTime && schedule.startTime.startsWith(date)
  })
}

// 加载课程列表
const loadCourses = async () => {
  try {
    // 这里假设已经有获取课程列表的接口
    // const response = await courseApi.listAll()
    // courses.value = response.data || []
    // 暂时使用模拟数据
    courses.value = [
      { id: 1, name: '瑜伽' },
      { id: 2, name: '普拉提' },
      { id: 3, name: '动感单车' },
      { id: 4, name: '有氧健身' }
    ]
  } catch (error) {
    console.error('加载课程列表失败:', error)
    ElMessage.error('加载课程列表失败')
  }
}

// 加载会员卡
const loadMembershipCards = async () => {
  try {
    // 这里需要调用获取会员卡号的接口
    // const response = await membershipApi.getMyCards()
    // membershipCards.value = response.data || []
    // 暂时使用模拟数据
    membershipCards.value = [
      {
        id: 1,
        name: '月卡',
        expireDate: '2026-02-10',
        remainingTimes: 12
      },
      {
        id: 2,
        name: '季卡',
        expireDate: '2026-04-10',
        remainingTimes: 30
      }
    ]
  } catch (error) {
    console.error('加载会员卡失败:', error)
    ElMessage.error('加载会员卡失败')
  }
}

// 加载可预约排班
const loadSchedules = async () => {
  loading.value = true
  try {
    const params = {
      ...pagination,
      date: dateFilter.value,
      courseId: courseFilter.value
    }
    
    const response = await memberScheduleApi.getAvailableSchedules(params)
    if (response) {
      // 确保响应包含必要的字段
      schedules.value = {
        records: Array.isArray(response.records) ? response.records : [],
        total: response.total || 0,
        size: response.size || 20,
        current: response.current || 1
      }
    } else {
      ElMessage.error('获取可预约课程失败')
      // 设置默认空数据
      schedules.value = { records: [], total: 0, size: 20, current: 1 }
    }
  } catch (error) {
    console.error('获取可预约课程失败:', error)
    ElMessage.error('获取可预约课程失败')
    // 设置默认空数据
    schedules.value = { records: [], total: 0, size: 20, current: 1 }
  } finally {
    loading.value = false
  }
}

// 处理搜索
const handleSearch = () => {
  pagination.pageNum = 1
  loadSchedules()
}

// 处理重置
const handleReset = () => {
  dateFilter.value = ''
  courseFilter.value = ''
  pagination.pageNum = 1
  loadSchedules()
}

// 处理页码变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadSchedules()
}

// 处理当前页变化
const handleCurrentChange = (current) => {
  pagination.pageNum = current
  loadSchedules()
}

// 处理预约
const handleBook = (schedule) => {
  selectedSchedule.value = { ...schedule }
  bookDialogVisible.value = true
}

// 处理预约确认对话框关闭
const handleDialogClose = (visible) => {
  bookDialogVisible.value = visible
  if (!visible) {
    selectedSchedule.value = null
  }
}

// 处理预约确认
const handleBookingConfirm = async (bookingData) => {
  if (!selectedSchedule.value || !bookingData.cardUsedId) return
  
  bookingLoading.value = true
  try {
    await bookingApi.createBooking(bookingData.scheduleId, bookingData.cardUsedId)
    ElMessage.success('预约成功')
    bookDialogVisible.value = false
    loadSchedules() // 重新加载数据
    // 更新会员卡剩余次数
    const cardIndex = membershipCards.value.findIndex(card => card.id === bookingData.cardUsedId)
    if (cardIndex !== -1) {
      membershipCards.value[cardIndex].remainingTimes--
    }
  } catch (error) {
    console.error('预约失败:', error)
    ElMessage.error('预约失败')
  } finally {
    bookingLoading.value = false
  }
}

// 页面加载时初始化
onMounted(async () => {
  await loadCourses()
  await loadMembershipCards()
  await loadSchedules()
})
</script>

<style scoped>
.booking-page {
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

.filter-area {
  margin-bottom: 20px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
}

.filter-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-filters {
  display: flex;
  align-items: center;
  gap: 10px;
}

.content-area {
  margin-bottom: 20px;
}

.list-view {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.calendar-view {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.calendar-cell {
  position: relative;
  height: 100px;
  display: flex;
  flex-direction: column;
  padding: 5px;
}

.cell-date {
  font-weight: bold;
  margin-bottom: 5px;
}

.cell-schedules {
  overflow-y: auto;
  flex: 1;
}

.schedule-item {
  padding: 4px;
  margin-bottom: 2px;
  background-color: #ecf5ff;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s;
}

.schedule-item:hover {
  background-color: #d0e8ff;
  transform: translateY(-1px);
}

.schedule-item.schedule-full {
  background-color: #fef0f0;
  cursor: not-allowed;
}

.schedule-item.schedule-full:hover {
  background-color: #fef0f0;
  transform: none;
}

.schedule-time {
  color: #606266;
}

.schedule-name {
  font-weight: bold;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.schedule-coach {
  color: #909399;
}

.schedule-capacity {
  color: #67c23a;
}

.schedule-full .schedule-capacity {
  color: #f56c6c;
}

.text-warning {
  color: #e6a23c;
}

.text-danger {
  color: #f56c6c;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .search-filters {
    flex-wrap: wrap;
    align-items: stretch;
  }
  
  .search-filters .el-date-picker,
  .search-filters .el-select {
    width: 100% !important;
    margin-right: 0 !important;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>
