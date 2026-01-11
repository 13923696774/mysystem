<template>
  <div class="dashboard-container">
    <h1 class="dashboard-title">数据仪表盘</h1>
    
    <!-- 顶部筛选区域 -->
    <el-row class="filter-row" :gutter="20">
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="10">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="large"
          style="width: 100%;"
          @change="handleDateRangeChange"
        />
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
        <el-radio-group v-model="viewType" size="large" @change="handleViewTypeChange">
          <el-radio-button label="day">日</el-radio-button>
          <el-radio-button label="week">周</el-radio-button>
          <el-radio-button label="month">月</el-radio-button>
        </el-radio-group>
      </el-col>
    </el-row>
    
    <!-- 关键指标卡片区域 -->
    <el-row class="metrics-row" :gutter="20">
      <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
        <el-card class="stat-card" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="card-text">
              <div class="card-title">今日新增会员</div>
              <el-skeleton v-if="loading" animated :rows="1" :thickness="'28px'" />
              <div v-else class="card-value">{{ dashboardStats?.newMembersToday || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
        <el-card class="stat-card" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="card-text">
              <div class="card-title">今日预约</div>
              <el-skeleton v-if="loading" animated :rows="1" :thickness="'28px'" />
              <div v-else class="card-value">{{ dashboardStats?.bookingsToday || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
        <el-card class="stat-card" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="card-text">
              <div class="card-title">今日收入</div>
              <el-skeleton v-if="loading" animated :rows="1" :thickness="'28px'" />
              <div v-else class="card-value">¥{{ dashboardStats?.incomeToday?.toFixed(2) || 0.00 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
        <el-card class="stat-card" shadow="hover">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Checked /></el-icon>
            </div>
            <div class="card-text">
              <div class="card-title">今日签到</div>
              <el-skeleton v-if="loading" animated :rows="1" :thickness="'28px'" />
              <div v-else class="card-value">{{ dashboardStats?.checkinsToday || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-card class="chart-container" shadow="hover" style="margin-top: 20px;">
      <el-tabs v-model="activeTab" type="card" stretch>
        <el-tab-pane label="会员增长趋势" name="memberGrowth">
          <MemberGrowthChart :start-date="startDate" :end-date="endDate" />
        </el-tab-pane>
        <el-tab-pane label="课程热度排行" name="courseHeat">
          <CourseHeatChart :start-date="startDate" :end-date="endDate" @course-click="handleCourseClick" />
        </el-tab-pane>
        <el-tab-pane label="收入趋势" name="incomeTrend">
          <IncomeTrendChart :start-date="startDate" :end-date="endDate" />
        </el-tab-pane>
        <el-tab-pane label="出勤率统计" name="attendance">
          <AttendanceChart :start-date="startDate" :end-date="endDate" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { statsApi } from '@/api/stats'
import MemberGrowthChart from '@/components/MemberGrowthChart.vue'
import CourseHeatChart from '@/components/CourseHeatChart.vue'
import IncomeTrendChart from '@/components/IncomeTrendChart.vue'
import AttendanceChart from '@/components/AttendanceChart.vue'
import { User, Calendar, Money, Checked } from '@element-plus/icons-vue'
import { ElMessage, ElSkeleton } from 'element-plus'

// 日期范围
const dateRange = ref([])
const viewType = ref('day') // day, week, month
const activeTab = ref('memberGrowth') // 默认显示会员增长趋势图表

// 加载状态
const loading = ref(false)
const error = ref(false)

// 仪表盘数据
const dashboardStats = ref({})

// 计算开始日期和结束日期
const startDate = computed(() => {
  if (dateRange.value && dateRange.value.length === 2) {
    return dateRange.value[0].toISOString().split('T')[0]
  }
  return ''
})

const endDate = computed(() => {
  if (dateRange.value && dateRange.value.length === 2) {
    return dateRange.value[1].toISOString().split('T')[0]
  }
  return ''
})

// 获取仪表盘数据
const fetchDashboardStats = async () => {
  loading.value = true
  error.value = false
  
  try {
    const res = await statsApi.getDashboardStats()
    dashboardStats.value = res.data || {}
  } catch (err) {
    console.error('获取仪表盘数据失败:', err)
    error.value = true
    ElMessage.error('获取仪表盘数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 日期范围变化
const handleDateRangeChange = () => {
  // 图表组件会自动更新
}

// 视图类型变化
const handleViewTypeChange = () => {
  // 根据视图类型设置默认日期范围
  const today = new Date()
  const start = new Date()
  
  if (viewType.value === 'day') {
    // 今日
    start.setDate(today.getDate())
  } else if (viewType.value === 'week') {
    // 本周
    start.setDate(today.getDate() - today.getDay())
  } else if (viewType.value === 'month') {
    // 本月
    start.setDate(1)
  }
  
  dateRange.value = [start, today]
}

// 课程点击事件
const handleCourseClick = (courseName) => {
  // 可以跳转到课程详情页面或执行其他操作
  console.log('课程点击:', courseName)
  // this.$router.push({ name: 'CourseDetail', params: { name: courseName } })
}

onMounted(() => {
  // 初始化日期范围为今日
  handleViewTypeChange()
  // 获取仪表盘数据
  fetchDashboardStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.dashboard-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.filter-row {
  margin-bottom: 20px;
}

.metrics-row {
  margin-bottom: 30px;
}

/* 关键指标卡片样式 */
.stat-card {
  height: 120px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.card-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.card-icon {
  font-size: 40px;
  color: #409EFF;
  margin-right: 20px;
  padding: 10px;
  background-color: rgba(64, 158, 255, 0.1);
  border-radius: 50%;
}

.card-text {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

/* 图表容器样式 */
.chart-container {
  min-height: 500px;
}

/* 标签页样式 */
:deep(.el-tabs__content) {
  padding-top: 20px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .dashboard-container {
    padding: 10px;
  }
  
  .dashboard-title {
    font-size: 20px;
  }
  
  .stat-card {
    height: 100px;
  }
  
  .card-icon {
    font-size: 30px;
    margin-right: 10px;
  }
  
  .card-value {
    font-size: 24px;
  }
  
  /* 在小屏幕上，标签页文本换行 */
  :deep(.el-tabs__item) {
    white-space: normal;
    height: auto;
    line-height: 1.2;
  }
}

@media (max-width: 480px) {
  .chart-container {
    min-height: 300px;
  }
  
  /* 在超小屏幕上，隐藏部分非关键图表 */
  .hide-on-mobile {
    display: none;
  }
}
</style>
