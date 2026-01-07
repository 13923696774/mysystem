<template>
  <div class="staff-home">
    <div class="page-header">
      <h1>员工首页</h1>
      <p class="welcome-message">欢迎回来，{{ userInfo?.username }}</p>
    </div>
    
    <div class="stats-grid">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon today-bookings">
            <el-icon><component :is="ElIconCalendar"></component></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">24</h3>
            <p class="stat-label">今日预约</p>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon ongoing-courses">
            <el-icon><component :is="ElIconReading"></component></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">8</h3>
            <p class="stat-label">进行中课程</p>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon pending-members">
            <el-icon><component :is="ElIconUserFilled"></component></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">12</h3>
            <p class="stat-label">待处理会员</p>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon today-revenue">
            <el-icon><component :is="ElIconMoney"></component></el-icon>
          </div>
          <div class="stat-info">
            <h3 class="stat-value">¥5,678</h3>
            <p class="stat-label">今日营收</p>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="content-row">
      <el-card shadow="hover" class="content-card schedule-card">
        <template #header>
          <div class="card-header">
            <span>今日课程安排</span>
            <el-button type="primary" size="small" @click="goToSchedule">查看全部</el-button>
          </div>
        </template>
        
        <div class="schedule-list">
          <div 
            v-for="(course, index) in todayCourses" 
            :key="index" 
            class="schedule-item"
          >
            <div class="schedule-time">
              <span class="time-start">{{ course.startTime }}</span>
              <span class="time-separator">-</span>
              <span class="time-end">{{ course.endTime }}</span>
            </div>
            
            <div class="schedule-info">
              <div class="course-name">{{ course.name }}</div>
              <div class="course-teacher">教练: {{ course.teacher }}</div>
              <div class="course-room">教室: {{ course.room }}</div>
            </div>
            
            <div class="schedule-status">
              <el-tag :type="course.status === 'ongoing' ? 'success' : 'info'">
                {{ course.status === 'ongoing' ? '进行中' : '未开始' }}
              </el-tag>
              <el-button 
                type="text" 
                size="small" 
                class="attendance-btn"
                @click="takeAttendance()"
              >
                <el-icon><component :is="ElIconList"></component></el-icon>
                签到
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="content-card recent-bookings">
        <template #header>
          <div class="card-header">
            <span>最近预约</span>
            <el-button type="text" size="small">查看全部</el-button>
          </div>
        </template>
        
        <el-table :data="recentBookings" border style="width: 100%">
          <el-table-column prop="memberName" label="会员" min-width="120"></el-table-column>
          <el-table-column prop="courseName" label="课程" min-width="150"></el-table-column>
          <el-table-column prop="bookingTime" label="预约时间" min-width="120"></el-table-column>
          <el-table-column prop="status" label="状态" min-width="100">
            <template #default="scope">
              <el-tag :type="getBookingStatusType(scope.row.status)">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="100" align="center">
            <template #default>
              <el-button type="text" size="small" @click="handleBooking()">
                处理
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
    
    <div class="content-row">
      <el-card shadow="hover" class="content-card pending-tasks">
        <template #header>
          <div class="card-header">
            <span>待办事项</span>
            <el-button type="text" size="small">查看全部</el-button>
          </div>
        </template>
        
        <div class="task-list">
          <el-checkbox-group v-model="checkedTasks">
            <div v-for="(task, index) in pendingTasks" :key="index" class="task-item">
              <el-checkbox :label="task.id">{{ task.content }}</el-checkbox>
              <el-tag :type="task.priority === 'high' ? 'danger' : task.priority === 'medium' ? 'warning' : 'info'">
                {{ task.priority === 'high' ? '高' : task.priority === 'medium' ? '中' : '低' }}
              </el-tag>
            </div>
          </el-checkbox-group>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { 
  ElIconCalendar, 
  ElIconReading, 
  ElIconUserFilled, 
  ElIconMoney, 
  ElIconList,
  ElIconArrowRight
} from '@element-plus/icons-vue'

export default {
  name: 'StaffHome',
  components: {
    ElIconCalendar,
    ElIconReading,
    ElIconUserFilled,
    ElIconMoney,
    ElIconList,
    ElIconArrowRight
  },
  data() {
    return {
      userInfo: null,
      todayCourses: [
        {
          id: 1,
          name: '动感单车',
          teacher: '张教练',
          room: 'A-01',
          startTime: '09:00',
          endTime: '10:00',
          status: 'ongoing'
        },
        {
          id: 2,
          name: '瑜伽课程',
          teacher: '李教练',
          room: 'B-02',
          startTime: '10:30',
          endTime: '11:30',
          status: 'upcoming'
        },
        {
          id: 3,
          name: '力量训练',
          teacher: '王教练',
          room: 'C-03',
          startTime: '14:00',
          endTime: '15:00',
          status: 'upcoming'
        },
        {
          id: 4,
          name: '普拉提',
          teacher: '赵教练',
          room: 'B-02',
          startTime: '16:00',
          endTime: '17:00',
          status: 'upcoming'
        }
      ],
      recentBookings: [
        {
          memberName: '张三',
          courseName: '动感单车',
          bookingTime: '2026-01-05 08:30',
          status: '已预约'
        },
        {
          memberName: '李四',
          courseName: '瑜伽课程',
          bookingTime: '2026-01-05 09:15',
          status: '已预约'
        },
        {
          memberName: '王五',
          courseName: '力量训练',
          bookingTime: '2026-01-05 10:00',
          status: '已取消'
        },
        {
          memberName: '赵六',
          courseName: '普拉提',
          bookingTime: '2026-01-05 11:30',
          status: '已预约'
        }
      ],
      pendingTasks: [
        {
          id: 1,
          content: '确认新会员的注册信息',
          priority: 'high'
        },
        {
          id: 2,
          content: '更新本周课程表',
          priority: 'medium'
        },
        {
          id: 3,
          content: '整理健身器材',
          priority: 'low'
        },
        {
          id: 4,
          content: '准备下周的促销活动',
          priority: 'medium'
        }
      ],
      checkedTasks: []
    }
  },
  mounted() {
    // 从localStorage获取用户信息
    this.userInfo = JSON.parse(localStorage.getItem('userInfo'))
  },
  methods: {
    goToSchedule() {
      this.$router.push('/staff/schedules')
    },
    takeAttendance() {
      this.$message.success('签到功能开发中')
    },
    getBookingStatusType(status) {
      switch (status) {
        case '已预约':
          return 'info'
        case '已取消':
          return 'danger'
        case '已完成':
          return 'success'
        default:
          return 'info'
      }
    },
    handleBooking() {
      this.$message.success('处理预约功能开发中')
    }
  }
}
</script>

<style scoped>
.staff-home {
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

.welcome-message {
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

.ongoing-courses {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67C23A;
}

.pending-members {
  background-color: rgba(230, 162, 60, 0.1);
  color: #E6A23C;
}

.today-revenue {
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

.content-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.content-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.schedule-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.schedule-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #f9f9f9;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.schedule-item:hover {
  background-color: #f0f2f5;
}

.schedule-time {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 20px;
  min-width: 80px;
}

.time-start {
  font-weight: bold;
  color: #303133;
}

.time-separator {
  color: #909399;
  margin: 2px 0;
}

.time-end {
  color: #606266;
}

.schedule-info {
  flex: 1;
}

.course-name {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.course-teacher,
.course-room {
  font-size: 12px;
  color: #606266;
}

.schedule-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.attendance-btn {
  padding: 0;
  font-size: 12px;
  color: #409EFF;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .content-row {
    grid-template-columns: 1fr;
  }
  
  .schedule-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .schedule-time {
    flex-direction: row;
    gap: 5px;
    min-width: auto;
    margin-right: 0;
  }
}
</style>