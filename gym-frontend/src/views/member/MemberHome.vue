<template>
  <div class="member-home">
    <div class="page-header">
      <h1>会员首页</h1>
      <p class="welcome-message">欢迎回来，{{ userInfo?.username }}</p>
    </div>
    
    <div class="card-section">
      <el-card shadow="hover" class="member-info-card">
        <div class="member-info">
          <el-avatar :size="100" class="member-avatar">
            {{ userInfo?.username?.charAt(0).toUpperCase() }}
          </el-avatar>
          
          <div class="member-details">
            <h2 class="member-name">{{ userInfo?.username }}</h2>
            <p class="member-level">{{ memberLevel }}</p>
            <div class="member-stats">
              <div class="stat-item">
                <span class="stat-label">剩余课程</span>
                <span class="stat-value">{{ remainingCourses }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">健身次数</span>
                <span class="stat-value">{{ fitnessCount }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">积分</span>
                <span class="stat-value">{{ points }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">今日签到</span>
                <span class="stat-value" :class="isSignedInToday ? 'signed-in' : 'not-signed-in'">
                  {{ isSignedInToday ? '已签到' : '未签到' }}
                </span>
              </div>
              <div class="stat-item">
                <span class="stat-label">本月签到</span>
                <span class="stat-value">{{ getCurrentMonthSignInDays() }}天</span>
              </div>
            </div>
            
            <div class="member-actions">
              <el-button type="primary" size="medium" @click="goToProfile">个人中心</el-button>
              <el-button type="success" size="medium" @click="goToPurchase">购买课程</el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="content-row">
      <el-card shadow="hover" class="content-card upcoming-courses">
        <template #header>
          <div class="card-header">
            <span>我的课程</span>
            <el-button type="text" size="small" @click="goToMyCourses">查看全部</el-button>
          </div>
        </template>
        
        <div class="course-list">
          <div 
            v-for="(course, index) in upcomingCourses" 
            :key="index" 
            class="course-item"
          >
            <div class="course-info">
              <div class="course-time">
                <span class="course-date">{{ course.date }}</span>
                <span class="course-time-range">{{ course.time }}</span>
              </div>
              <div class="course-details">
                <h3 class="course-name">{{ course.name }}</h3>
                <p class="course-teacher">教练: {{ course.teacher }}</p>
              </div>
            </div>
            
            <div class="course-actions">
              <el-button 
                :type="course.status === 'ongoing' ? 'success' : 'primary'"
                size="small"
                @click="enterCourse()"
                v-if="course.status === 'ongoing'"
              >
                进入课程
              </el-button>
              <el-button 
                :type="course.status === 'upcoming' ? 'primary' : 'info'"
                size="small"
                @click="cancelCourse()"
                v-if="course.status === 'upcoming'"
              >
                取消预约
              </el-button>
              <el-button 
                type="info"
                size="small"
                @click="viewRecord()"
                v-if="course.status === 'completed'"
              >
                查看记录
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="content-card recommended-courses">
        <template #header>
          <div class="card-header">
            <span>推荐课程</span>
            <el-button type="text" size="small" @click="goToAllCourses">查看全部</el-button>
          </div>
        </template>
        
        <div class="recommended-list">
          <div 
            v-for="(course, index) in recommendedCourses" 
            :key="index" 
            class="recommended-item"
          >
            <div class="recommended-info">
              <h3 class="recommended-name">{{ course.name }}</h3>
              <p class="recommended-teacher">教练: {{ course.teacher }}</p>
              <p class="recommended-time">{{ course.time }}</p>
              <p class="recommended-price">¥{{ course.price }}/节</p>
            </div>
            <el-button type="primary" size="small" @click="bookCourse()">
              立即预约
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="content-row">
      <el-card shadow="hover" class="content-card fitness-progress">
        <template #header>
          <div class="card-header">
            <span>健身进度</span>
            <el-select v-model="progressTimeRange" placeholder="选择时间" size="small">
              <el-option label="本周" value="week"></el-option>
              <el-option label="本月" value="month"></el-option>
              <el-option label="本年" value="year"></el-option>
            </el-select>
          </div>
        </template>
        
        <div class="progress-content">
          <div class="progress-chart">
            <div ref="progressChart" class="chart"></div>
          </div>
          <div class="progress-stats">
            <div class="progress-stat-item">
              <div class="stat-title">总时长</div>
              <div class="stat-value">{{ totalDuration }}</div>
              <div class="stat-description">分钟</div>
            </div>
            <div class="progress-stat-item">
              <div class="stat-title">平均时长</div>
              <div class="stat-value">{{ averageDuration }}</div>
              <div class="stat-description">分钟/次</div>
            </div>
            <div class="progress-stat-item">
              <div class="stat-title">完成率</div>
              <div class="stat-value">{{ completionRate }}</div>
              <div class="stat-description">%</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="content-row">
      <el-card shadow="hover" class="content-card recent-activities">
        <template #header>
          <div class="card-header">
            <span>最近动态</span>
            <el-button type="text" size="small" @click="goToActivities">查看全部</el-button>
          </div>
        </template>
        
        <el-timeline>
          <el-timeline-item v-for="(activity, index) in recentActivities" :key="index" :timestamp="activity.time">
            <div class="activity-content">
              <el-icon class="activity-icon">
                <component :is="activity.icon"></component>
              </el-icon>
              <span class="activity-text">{{ activity.content }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>
  </div>
</template>

<script>
import { 
  Calendar, 
  Reading, 
  User, 
  Timer, 
  Money,
  Star,
  CirclePlus,
  Check,
  Document
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
// eslint-disable-next-line no-unused-vars
import { pointApi } from '../../api/point'

export default {
  name: 'MemberHome',
  components: {
    Calendar,
    Reading,
    User,
    Timer,
    Money,
    Star,
    CirclePlus,
    Check,
    Document
  },
  data() {
    return {
      userInfo: null,
      memberLevel: '黄金会员',
      remainingCourses: 12,
      fitnessCount: 45,
      points: 1280,
      isSignedInToday: false, // 今日是否已签到
      signedDates: [], // 已签到日期列表
      currentDate: new Date(), // 当前日期
      upcomingCourses: [
        {
          id: 1,
          name: '动感单车',
          teacher: '张教练',
          date: '2026-01-06',
          time: '09:00-10:00',
          status: 'upcoming'
        },
        {
          id: 2,
          name: '瑜伽课程',
          teacher: '李教练',
          date: '2026-01-07',
          time: '14:00-15:00',
          status: 'upcoming'
        },
        {
          id: 3,
          name: '力量训练',
          teacher: '王教练',
          date: '2026-01-08',
          time: '16:00-17:00',
          status: 'upcoming'
        }
      ],
      recommendedCourses: [
        {
          id: 101,
          name: '普拉提',
          teacher: '赵教练',
          time: '每周二、四 19:00-20:00',
          price: 120
        },
        {
          id: 102,
          name: '游泳课程',
          teacher: '孙教练',
          time: '每周一、三 18:00-19:00',
          price: 150
        },
        {
          id: 103,
          name: '有氧操',
          teacher: '周教练',
          time: '每周五 19:30-20:30',
          price: 100
        }
      ],
      progressTimeRange: 'month',
      totalDuration: '12.5',
      averageDuration: '60',
      completionRate: '85',
      recentActivities: [
        { time: '2026-01-05 14:30', content: '您的健身次数已累计45次', icon: Check },
        { time: '2026-01-05 11:20', content: '成功预约了动感单车课程', icon: Calendar },
        { time: '2026-01-05 09:15', content: '获得了50积分奖励', icon: Star },
        { time: '2026-01-04 16:45', content: '完成了瑜伽课程', icon: Document },
        { time: '2026-01-04 14:20', content: '购买了10节课程', icon: Money }
      ]
    }
  },
  mounted() {
    // 从localStorage获取用户信息
    this.userInfo = JSON.parse(localStorage.getItem('userInfo'))
    // 初始化健身进度图表
    this.initProgressChart()
    // 加载签到记录
    this.loadSignInRecords()
    // 监听窗口大小变化
    window.addEventListener('resize', this.resizeChart)
  },
  beforeUnmount() {
    // 移除事件监听
    window.removeEventListener('resize', this.resizeChart)
    // 销毁图表实例
    if (this.progressChart) {
      this.progressChart.dispose()
    }
  },
  methods: {
    // 获取当前日期的字符串格式 (YYYY-MM-DD)
    getCurrentDateString() {
      const date = new Date()
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    
    // 检查日期是否已签到
    isSignedInDate(date) {
      return this.signedDates.includes(date)
    },
    
    // 计算本月签到天数
    getCurrentMonthSignInDays() {
      const currentMonth = this.getCurrentDateString().substring(0, 7) // YYYY-MM
      return this.signedDates.filter(date => date.startsWith(currentMonth)).length
    },
    
    // 加载签到记录
    loadSignInRecords() {
      try {
        // 使用模拟数据
        const todayString = this.getCurrentDateString()
        this.signedDates = [
          todayString,
          `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 1).padStart(2, '0')}`,
          `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 3).padStart(2, '0')}`,
          `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 5).padStart(2, '0')}`,
          `${todayString.substring(0, 8)}15`,
          `${todayString.substring(0, 8)}10`
        ]
        this.isSignedInToday = this.signedDates.includes(todayString)
      } catch (error) {
        console.error('获取签到记录失败', error)
        // 使用模拟数据
        const todayString = this.getCurrentDateString()
        this.signedDates = [
          todayString,
          `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 1).padStart(2, '0')}`,
          `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 3).padStart(2, '0')}`
        ]
        this.isSignedInToday = this.signedDates.includes(todayString)
      }
    },
    
    goToProfile() {
      this.$router.push('/member/profile')
    },
    goToPurchase() {
      this.$message.success('购买课程功能开发中')
    },
    goToMyCourses() {
      this.$router.push('/member/my-courses')
    },
    goToAllCourses() {
      this.$router.push('/member/courses')
    },
    goToActivities() {
      this.$router.push('/member/activities')
    },
    enterCourse() {
      this.$message.success('进入课程功能开发中')
    },
    cancelCourse() {
      this.$confirm('确定要取消预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('取消预约成功')
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    viewRecord() {
      this.$message.success('查看记录功能开发中')
    },
    bookCourse() {
      this.$message.success('预约课程功能开发中')
    },
    initProgressChart() {
      // 初始化健身进度图表
      const chartDom = this.$refs.progressChart
      this.progressChart = echarts.init(chartDom)
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c}次'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '健身次数',
            type: 'pie',
            radius: '70%',
            data: [
              { value: 12, name: '动感单车' },
              { value: 8, name: '瑜伽' },
              { value: 15, name: '力量训练' },
              { value: 10, name: '其他' }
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
      
      this.progressChart.setOption(option)
    },
    resizeChart() {
      if (this.progressChart) {
        this.progressChart.resize()
      }
    }
  }
}
</script>

<style scoped>
.member-home {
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

.card-section {
  margin-bottom: 30px;
}

.member-info-card {
  transition: transform 0.2s;
}

.member-info-card:hover {
  transform: translateY(-5px);
}

.member-info {
  display: flex;
  align-items: center;
}

.member-avatar {
  margin-right: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.member-details {
  flex: 1;
}

.member-name {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.member-level {
  color: #E6A23C;
  font-size: 16px;
  margin-bottom: 20px;
}

.member-stats {
  display: flex;
  gap: 40px;
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.stat-value.signed-in {
  color: #67c23a;
}

.stat-value.not-signed-in {
  color: #f56c6c;
}

.member-actions {
  display: flex;
  gap: 15px;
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

.course-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.course-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.course-item:hover {
  background-color: #f0f2f5;
}

.course-info {
  flex: 1;
}

.course-time {
  display: flex;
  flex-direction: column;
  margin-bottom: 8px;
}

.course-date {
  font-weight: bold;
  color: #303133;
}

.course-time-range {
  color: #606266;
  font-size: 14px;
}

.course-details {
  display: flex;
  flex-direction: column;
}

.course-name {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.course-teacher {
  font-size: 14px;
  color: #606266;
}

.course-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.recommended-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.recommended-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.recommended-item:hover {
  background-color: #f0f2f5;
}

.recommended-info {
  flex: 1;
}

.recommended-name {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.recommended-teacher,
.recommended-time {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.recommended-price {
  font-weight: bold;
  color: #F56C6C;
}

.progress-content {
  display: flex;
  gap: 30px;
}

.progress-chart {
  flex: 1;
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

.progress-stats {
  display: flex;
  flex-direction: column;
  justify-content: space-around;
  min-width: 150px;
}

.progress-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.progress-stat-item .stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-description {
  font-size: 12px;
  color: #909399;
}

.activity-content {
  display: flex;
  align-items: center;
}

.activity-icon {
  margin-right: 12px;
  color: #409EFF;
}

.activity-text {
  font-size: 14px;
  color: #303133;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .member-info {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .member-avatar {
    margin-right: 0;
    margin-bottom: 20px;
  }
  
  .member-stats {
    justify-content: center;
    gap: 20px;
  }
  
  .content-row {
    grid-template-columns: 1fr;
  }
  
  .course-item,
  .recommended-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .course-actions {
    flex-direction: row;
    align-self: stretch;
    justify-content: flex-end;
  }
  
  .progress-content {
    flex-direction: column;
  }
  
  .progress-stats {
    flex-direction: row;
    justify-content: space-around;
    margin-top: 20px;
  }
}
</style>