<template>
  <div class="sign-in-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>每日签到</h2>
    </div>
    
    <div class="content-wrapper">
      <!-- 签到主区域 -->
      <el-card shadow="hover" class="sign-in-card">
        <div class="sign-in-content">
          <div class="sign-in-status">
            <el-icon :class="{ 'signed-icon': isSignedIn }">
              <component :is="isSignedIn ? Check : Calendar" />
            </el-icon>
            <h3>{{ isSignedIn ? '今日已签到' : '今日未签到' }}</h3>
            <p class="points-info">签到可获得 <span class="points-number">10</span> 积分</p>
          </div>
          
          <el-button 
            type="primary" 
            size="large" 
            @click="handleSignIn" 
            :disabled="isSignedIn || signing"
            :loading="signing"
            class="sign-in-btn"
          >
            {{ isSignedIn ? '已签到' : '立即签到' }}
          </el-button>
        </div>
      </el-card>
      
      <!-- 签到日历 -->
      <el-card shadow="hover" class="calendar-card">
        <template #header>
          <div class="card-header">
            <span>本月签到记录</span>
          </div>
        </template>
        
        <div class="calendar-wrapper">
          <el-calendar v-model="currentDate">
            <!-- 自定义日期单元格 -->
            <template #date-cell="{ data }">
              <div class="calendar-date-cell">
                <div :class="getDateClass(data)">
                  {{ data.day.split('-').pop() }}
                </div>
                <div v-if="isSignedInDate(data.day)" class="signed-mark">
                  <el-icon><Check /></el-icon>
                </div>
              </div>
            </template>
          </el-calendar>
        </div>
      </el-card>
      
      <!-- 签到规则 -->
      <el-card shadow="hover" class="rules-card">
        <template #header>
          <div class="card-header">
            <span>签到规则</span>
          </div>
        </template>
        
        <div class="rules-content">
          <el-timeline>
            <el-timeline-item timestamp="每日签到">
              每日签到可获得<span class="highlight">10</span>积分
            </el-timeline-item>
            <el-timeline-item timestamp="连续签到">
              连续签到7天额外奖励<span class="highlight">50</span>积分
            </el-timeline-item>
            <el-timeline-item timestamp="积分有效期">
              积分自获得之日起12个月内有效
            </el-timeline-item>
            <el-timeline-item timestamp="积分用途">
              可在积分商城兑换礼品
            </el-timeline-item>
          </el-timeline>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Check } from '@element-plus/icons-vue'
import { pointApi } from '../../api/point'

// 当前日期
const currentDate = ref(new Date())

// 签到状态
const isSignedIn = ref(false)
const signing = ref(false)
const signedDates = ref([]) // 已签到日期列表

// 获取当前日期的字符串格式 (YYYY-MM-DD)
const getCurrentDateString = () => {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 检查日期是否已签到
const isSignedInDate = (date) => {
  return signedDates.value.includes(date)
}

// 获取日期单元格的样式类
const getDateClass = (data) => {
  const dateString = data.day
  const today = getCurrentDateString()
  
  let className = 'date-number'
  if (dateString === today) {
    className += ' today'
  }
  if (isSignedInDate(dateString)) {
    className += ' signed'
  }
  if (new Date(dateString) > new Date(today)) {
    className += ' future'
  }
  
  return className
}

// 处理签到
const handleSignIn = async () => {
  signing.value = true
  try {
    const response = await pointApi.signIn()
    isSignedIn.value = true
    const today = getCurrentDateString()
    signedDates.value.push(today)
    ElMessage.success(`签到成功！获得${response.data}积分`)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '签到失败')
  } finally {
    signing.value = false
  }
}

// 加载签到记录
const loadSignInRecords = async () => {
  try {
    // 使用模拟数据
    const todayString = getCurrentDateString()
    signedDates.value = [
      todayString,
      `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 1).padStart(2, '0')}`,
      `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 3).padStart(2, '0')}`,
      `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 5).padStart(2, '0')}`,
      `${todayString.substring(0, 8)}15`,
      `${todayString.substring(0, 8)}10`
    ]
    isSignedIn.value = signedDates.value.includes(todayString)
  } catch (error) {
    ElMessage.error('获取签到记录失败')
    // 使用模拟数据
    const todayString = getCurrentDateString()
    signedDates.value = [
      todayString,
      `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 1).padStart(2, '0')}`,
      `${todayString.substring(0, 8)}${String(parseInt(todayString.substring(8)) - 3).padStart(2, '0')}`
    ]
    isSignedIn.value = signedDates.value.includes(todayString)
  }
}

// 页面加载时初始化
onMounted(() => {
  loadSignInRecords()
})
</script>

<style scoped>
.sign-in-page {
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

.content-wrapper {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 20px;
  margin-bottom: 20px;
}

.sign-in-card {
  text-align: center;
}

.sign-in-content {
  padding: 40px 0;
}

.sign-in-status {
  margin-bottom: 30px;
}

.sign-in-status .el-icon {
  font-size: 80px;
  color: #606266;
  margin-bottom: 20px;
}

.sign-in-status .signed-icon {
  color: #67c23a;
}

.sign-in-status h3 {
  font-size: 24px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #333;
}

.points-info {
  margin: 0;
  color: #606266;
}

.points-number {
  color: #e6a23c;
  font-weight: bold;
  font-size: 18px;
}

.sign-in-btn {
  padding: 12px 40px;
  font-size: 18px;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
}

.sign-in-btn:disabled {
  background: #909399;
  cursor: not-allowed;
}

.calendar-card {
  grid-column: span 2;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.calendar-wrapper {
  padding: 10px 0;
}

.calendar-date-cell {
  position: relative;
  height: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.date-number {
  font-size: 14px;
  color: #303133;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.date-number.today {
  background-color: #ecf5ff;
  color: #409eff;
  font-weight: bold;
}

.date-number.signed {
  background-color: #f0f9eb;
  color: #67c23a;
}

.date-number.future {
  color: #c0c4cc;
}

.signed-mark {
  position: absolute;
  bottom: 5px;
  font-size: 12px;
  color: #67c23a;
}

.rules-card {
  grid-column: span 2;
}

.rules-content {
  padding: 10px 0;
}

.el-timeline-item {
  padding-bottom: 20px;
}

.highlight {
  color: #e6a23c;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sign-in-page {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
  
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .sign-in-card,
  .calendar-card,
  .rules-card {
    grid-column: span 1;
  }
  
  .sign-in-status .el-icon {
    font-size: 60px;
  }
  
  .sign-in-status h3 {
    font-size: 20px;
  }
  
  .calendar-date-cell {
    height: 50px;
  }
}
</style>