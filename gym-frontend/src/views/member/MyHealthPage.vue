<template>
  <div class="my-health-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的健康记录</h2>
    </div>
    
    <!-- 筛选和控制区域 -->
    <div class="control-bar">
      <!-- 日期筛选 -->
      <div class="date-filter">
        <span class="filter-label">日期范围：</span>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
        />
      </div>
      
      <!-- 图表类型切换 -->
      <div class="chart-type-switch">
        <span class="filter-label">图表类型：</span>
        <el-radio-group v-model="chartType" @change="handleChartTypeChange">
          <el-radio-button label="line">折线图</el-radio-button>
          <el-radio-button label="bar">柱状图</el-radio-button>
        </el-radio-group>
      </div>
      
      <!-- 刷新按钮 -->
      <el-button type="primary" @click="loadHealthData" :loading="loading">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>
    
    <!-- 健康趋势图 -->
    <div class="chart-container">
      <HealthTrendChart :data="chartData" :chart-type="chartType" />
    </div>
    
    <!-- 健康数据表格 -->
    <div class="data-table">
      <el-table
        v-loading="loading"
        :data="healthRecords"
        style="width: 100%"
        stripe
        border
      >
        <el-table-column prop="recordDate" label="记录日期" min-width="120" align="center" />
        <el-table-column prop="weight" label="体重 (kg)" min-width="100" align="right" />
        <el-table-column prop="bodyFat" label="体脂率 (%)" min-width="100" align="right" />
      </el-table>
      
      <!-- 无数据提示 -->
      <el-empty v-if="!loading && healthRecords.length === 0" description="暂无健康记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { healthApi } from '../../api/health'
import HealthTrendChart from '../../components/HealthTrendChart.vue'

// 加载状态
const loading = ref(false)

// 图表类型
const chartType = ref('line')

// 日期范围
const dateRange = ref([])

// 健康记录数据
const healthRecords = ref([])

// 图表数据
const chartData = ref([])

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

// 加载健康数据
const loadHealthData = async () => {
  loading.value = true
  try {
    // 调用API获取健康记录
    const response = await healthApi.getMyRecords()
    healthRecords.value = response.data || []
    
    // 准备图表数据
    prepareChartData(healthRecords.value)
  } catch (error) {
    console.error('获取健康记录失败:', error)
    ElMessage.error('获取健康记录失败')
    
    // 使用模拟数据
    useMockData()
  } finally {
    loading.value = false
  }
}

// 准备图表数据
const prepareChartData = (records) => {
  if (!records || records.length === 0) {
    chartData.value = []
    return
  }
  
  // 按日期排序
  const sortedRecords = [...records].sort((a, b) => {
    return new Date(a.recordDate) - new Date(b.recordDate)
  })
  
  // 转换为图表需要的格式
  chartData.value = sortedRecords.map(record => ({
    recordDate: formatDate(record.recordDate),
    weight: record.weight,
    bodyFat: record.bodyFat
  }))
}

// 处理日期范围变化
const handleDateChange = (range) => {
  if (!range || range.length !== 2) {
    // 没有选择日期范围，显示全部数据
    prepareChartData(healthRecords.value)
    return
  }
  
  // 筛选数据
  const filteredRecords = healthRecords.value.filter(record => {
    const recordDate = new Date(record.recordDate)
    return recordDate >= range[0] && recordDate <= range[1]
  })
  
  prepareChartData(filteredRecords)
}

// 处理图表类型变化
const handleChartTypeChange = () => {
  // 图表类型变化会自动通过props传递给HealthTrendChart组件
}

// 使用模拟数据
const useMockData = () => {
  // 生成过去30天的模拟数据
  const mockRecords = []
  const today = new Date()
  
  for (let i = 29; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(today.getDate() - i)
    
    mockRecords.push({
      id: i + 1,
      memberId: 1,
      recordDate: date,
      weight: 70 + (Math.random() * 5 - 2.5), // 70kg左右波动
      bodyFat: 22 + (Math.random() * 3 - 1.5), // 22%左右波动
      operatorId: 2,
      createTime: new Date(date.setHours(10, 0, 0))
    })
  }
  
  healthRecords.value = mockRecords
  prepareChartData(mockRecords)
}

// 页面加载时初始化
onMounted(() => {
  loadHealthData()
})
</script>

<style scoped>
.my-health-page {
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

.control-bar {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  color: #606266;
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chart-type-switch {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chart-container {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  background-color: #fafafa;
}

.data-table {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-health-page {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
  
  .control-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .date-filter,
  .chart-type-switch {
    width: 100%;
  }
  
  .chart-container {
    padding: 10px;
  }
}
</style>