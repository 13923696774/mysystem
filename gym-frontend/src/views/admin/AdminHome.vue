<template>
  <div class="admin-home">
    <div class="page-header">
      <h2>管理员首页</h2>
      <p>欢迎回来，{{ userStore.real_name || userStore.username }}！</p>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalMembers }}</div>
            <div class="stat-label">总会员数</div>
          </div>
          <div class="stat-icon member-icon">
              <el-icon><User /></el-icon>
            </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalStaff }}</div>
            <div class="stat-label">员工总数</div>
          </div>
          <div class="stat-icon staff-icon">
            <el-icon><Avatar /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalCourses }}</div>
            <div class="stat-label">课程总数</div>
          </div>
          <div class="stat-icon course-icon">
            <el-icon><Calendar /></el-icon>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-number">{{ totalBookings }}</div>
            <div class="stat-label">今日预约</div>
          </div>
          <div class="stat-icon booking-icon">
            <el-icon><Ticket /></el-icon>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-section">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>会员增长趋势</span>
            <el-select v-model="chartTimeRange" size="small">
              <el-option label="最近7天" value="7" />
              <el-option label="最近30天" value="30" />
              <el-option label="最近90天" value="90" />
            </el-select>
          </div>
        </template>
        <div class="chart-container">
          <div ref="membersChart" class="chart"></div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>课程预约统计</span>
          </div>
        </template>
        <div class="chart-container">
          <div ref="coursesChart" class="chart"></div>
        </div>
      </el-card>
    </div>
    
    <!-- 最近活动 -->
    <div class="activities-section">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <span>最近活动</span>
            <el-link type="primary" href="#">查看全部</el-link>
          </div>
        </template>
        
        <el-timeline>
          <el-timeline-item
            v-for="activity in recentActivities"
            :key="activity.id"
            :timestamp="activity.time"
          >
            <el-card shadow="hover" class="activity-card">
              <div class="activity-content">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-desc">{{ activity.description }}</div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { User, Avatar, Calendar, Ticket } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const userStore = useUserStore()

// 统计数据
const totalMembers = ref(0)
const totalStaff = ref(0)
const totalCourses = ref(0)
const totalBookings = ref(0)

// 从后端获取统计数据
const fetchStats = async () => {
  try {
    const response = await request.get('/api/stats/homepage')
    if (response.code === 200) {
      const stats = response.data
      totalMembers.value = stats.totalMembers
      totalStaff.value = stats.totalStaff
      totalCourses.value = stats.totalCourses
      totalBookings.value = stats.todayBookings
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 图表数据
const chartTimeRange = ref('7')
const membersChart = ref(null)
const coursesChart = ref(null)
let membersChartInstance = null
let coursesChartInstance = null

// 最近活动
const recentActivities = ref([
  { id: 1, time: '2026-01-05 09:30', title: '新会员注册', description: '用户张三注册成为会员' },
  { id: 2, time: '2026-01-05 08:15', title: '课程预约', description: '会员李四预约了动感单车课程' },
  { id: 3, time: '2026-01-04 16:45', title: '员工请假', description: '教练王五申请了明天的病假' },
  { id: 4, time: '2026-01-04 14:20', title: '会员续费', description: '会员赵六续费了年卡' },
  { id: 5, time: '2026-01-04 10:10', title: '新课程上架', description: '新增了瑜伽高级课程' }
])

// 初始化会员增长图表
const initMembersChart = () => {
  if (!membersChart.value) return
  
  membersChartInstance = echarts.init(membersChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['1/1', '1/2', '1/3', '1/4', '1/5', '1/6', '1/7']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '新增会员',
        type: 'bar',
        data: [120, 132, 101, 134, 90, 230, 210],
        itemStyle: {
          color: '#1890ff'
        }
      }
    ]
  }
  
  membersChartInstance.setOption(option)
}

// 初始化课程预约图表
const initCoursesChart = () => {
  if (!coursesChart.value) return
  
  coursesChartInstance = echarts.init(coursesChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '课程预约',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 335, name: '动感单车' },
          { value: 310, name: '瑜伽' },
          { value: 234, name: '力量训练' },
          { value: 135, name: '有氧操' },
          { value: 1548, name: '游泳' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  coursesChartInstance.setOption(option)
}

// 图表自适应
const handleResize = () => {
  membersChartInstance?.resize()
  coursesChartInstance?.resize()
}

onMounted(() => {
  fetchStats()
  initMembersChart()
  initCoursesChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  membersChartInstance?.dispose()
  coursesChartInstance?.dispose()
})
</script>

<style scoped>
.admin-home {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #333;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  height: 100%;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 24px;
}

.member-icon {
  background-color: #e6f7ff;
  color: #1890ff;
}

.staff-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.course-icon {
  background-color: #fff7e6;
  color: #faad14;
}

.booking-icon {
  background-color: #fff2f0;
  color: #f5222d;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: calc(100% - 60px);
}

.chart {
  width: 100%;
  height: 100%;
}

.activities-section {
  margin-bottom: 30px;
}

.activity-card {
  margin-top: 10px;
}

.activity-content {
  padding: 10px;
}

.activity-title {
  font-weight: bold;
  margin-bottom: 5px;
  color: #333;
}

.activity-desc {
  font-size: 14px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    height: 300px;
  }
}
</style>