<template>
  <div class="finance-stats-page">
    <h2>财务统计</h2>
    
    <!-- 日期范围选择器 -->
    <div class="date-filter">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        @change="handleDateChange"
      />
      <el-button type="primary" @click="queryStats">查询</el-button>
      <el-button @click="resetFilter">重置</el-button>
    </div>
    
    <!-- 顶部统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card income">
        <div class="card-content">
          <div class="card-title">今日收入</div>
          <div class="card-value">¥{{ todayIncome.toFixed(2) }}</div>
        </div>
      </el-card>
      
      <el-card class="stat-card income">
        <div class="card-content">
          <div class="card-title">本月收入</div>
          <div class="card-value">¥{{ monthIncome.toFixed(2) }}</div>
        </div>
      </el-card>
      
      <el-card class="stat-card balance">
        <div class="card-content">
          <div class="card-title">会员总余额</div>
          <div class="card-value">¥{{ totalBalance.toFixed(2) }}</div>
        </div>
      </el-card>
      
      <el-card class="stat-card total">
        <div class="card-content">
          <div class="card-title">交易笔数</div>
          <div class="card-value">{{ transactionCount }}</div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-section">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>收入趋势图</span>
          </div>
        </template>
        <div ref="incomeTrendChart" class="chart-container"></div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>收入构成</span>
          </div>
        </template>
        <div ref="incomeCompositionChart" class="chart-container"></div>
      </el-card>
    </div>
    
    <!-- 交易明细表格 -->
    <div class="transactions-section">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>交易明细</span>
            <el-button type="primary" size="small" @click="exportExcel">导出Excel</el-button>
          </div>
        </template>
        
        <!-- 表格筛选 -->
        <div class="table-filters">
          <el-select v-model="filterForm.type" placeholder="交易类型" style="width: 120px; margin-right: 10px;">
            <el-option label="全部" value="" />
            <el-option label="充值" value="recharge" />
            <el-option label="消费" value="consumption" />
            <el-option label="退款" value="refund" />
          </el-select>
          
          <el-select v-model="filterForm.status" placeholder="交易状态" style="width: 120px; margin-right: 10px;">
            <el-option label="全部" value="" />
            <el-option label="已完成" value="completed" />
            <el-option label="处理中" value="processing" />
            <el-option label="失败" value="failed" />
          </el-select>
          
          <el-select v-model="filterForm.paymentMethod" placeholder="支付方式" style="width: 120px; margin-right: 10px;">
            <el-option label="全部" value="" />
            <el-option label="微信支付" value="微信支付" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="现金" value="现金" />
          </el-select>
          
          <el-button type="primary" @click="applyFilters">筛选</el-button>
        </div>
        
        <!-- 表格 -->
        <el-table
          :data="transactionsData"
          style="width: 100%"
          stripe
          border
          v-loading="loading"
        >
          <el-table-column prop="createdTime" label="交易时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="memberName" label="会员姓名" width="120" />
          <el-table-column prop="type" label="交易类型" width="100">
            <template #default="scope">
              <el-tag
                :type="getTagType(scope.row.type)"
                size="small"
              >
                {{ getTypeName(scope.row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="scope">
              <span :class="getAmountClass(scope.row.type)">
                {{ scope.row.type === 'recharge' ? '+' : '-' }}¥{{ scope.row.amount.toFixed(2) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="120" />
          <el-table-column prop="status" label="交易状态" width="100">
            <template #default="scope">
              <el-tag
                :type="scope.row.status === 'completed' ? 'success' : scope.row.status === 'processing' ? 'warning' : 'danger'"
                size="small"
              >
                {{ getStatusName(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remarks" label="备注" show-overflow-tooltip />
          <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 日期范围
const dateRange = ref([])

// 统计数据
const todayIncome = ref(1500.00)
const monthIncome = ref(45000.00)
const totalBalance = ref(125000.00)
const transactionCount = ref(1250)

// 加载状态
const loading = ref(false)

// 交易记录数据
const transactionsData = ref([])

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10
})

// 总记录数
const total = ref(0)

// 筛选条件
const filterForm = ref({
  type: '',
  status: '',
  paymentMethod: ''
})

// ECharts实例
let incomeTrendChart = null
let incomeCompositionChart = null

// 格式化日期时间
const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 处理日期变化
const handleDateChange = () => {
  queryStats()
}

// 查询统计数据
const queryStats = () => {
  try {
    loading.value = true
    
    // 模拟数据获取
    setTimeout(() => {
      // 模拟收入趋势数据
      const incomeTrendData = [
        { date: '2026-01-01', income: 800 },
        { date: '2026-01-02', income: 1200 },
        { date: '2026-01-03', income: 950 },
        { date: '2026-01-04', income: 1500 },
        { date: '2026-01-05', income: 1800 },
        { date: '2026-01-06', income: 1300 },
        { date: '2026-01-07', income: 1600 },
        { date: '2026-01-08', income: 1900 },
        { date: '2026-01-09', income: 2100 },
        { date: '2026-01-10', income: 1700 }
      ]
      
      // 模拟收入构成数据
      const incomeCompositionData = [
        { name: '充值', value: 65 },
        { name: '课程消费', value: 25 },
        { name: '其他消费', value: 10 }
      ]
      
      // 模拟交易记录数据
      const mockTransactions = []
      for (let i = 0; i < 50; i++) {
        mockTransactions.push({
          id: i + 1,
          orderNo: `ORD${Date.now() + i}`,
          memberName: `会员${i + 1}`,
          type: i % 3 === 0 ? 'recharge' : i % 3 === 1 ? 'consumption' : 'refund',
          amount: Math.round(Math.random() * 1000),
          paymentMethod: i % 3 === 0 ? '微信支付' : i % 3 === 1 ? '支付宝' : '现金',
          status: Math.random() > 0.1 ? 'completed' : 'processing',
          remarks: i % 3 === 0 ? '会员充值' : i % 3 === 1 ? '课程购买' : '退款',
          createdTime: new Date(Date.now() - i * 3600000).toISOString()
        })
      }
      
      transactionsData.value = mockTransactions
      total.value = mockTransactions.length
      
      // 更新图表
      updateIncomeTrendChart(incomeTrendData)
      updateIncomeCompositionChart(incomeCompositionData)
      
      loading.value = false
    }, 1000)
    
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败，请稍后重试')
    loading.value = false
  }
}

// 重置筛选条件
const resetFilter = () => {
  dateRange.value = []
  filterForm.value = {
    type: '',
    status: '',
    paymentMethod: ''
  }
  pagination.value.currentPage = 1
  queryStats()
}

// 应用筛选条件
const applyFilters = () => {
  pagination.value.currentPage = 1
  queryStats()
}

// 处理页码变化
const handleCurrentChange = (val) => {
  pagination.value.currentPage = val
  queryStats()
}

// 处理每页条数变化
const handleSizeChange = (val) => {
  pagination.value.pageSize = val
  pagination.value.currentPage = 1
  queryStats()
}

// 导出Excel
const exportExcel = () => {
  ElMessage.info('导出功能开发中')
}

// 获取标签类型
const getTagType = (type) => {
  switch (type) {
    case 'recharge': return 'success'
    case 'consumption': return 'danger'
    case 'refund': return 'warning'
    default: return ''
  }
}

// 获取类型名称
const getTypeName = (type) => {
  switch (type) {
    case 'recharge': return '充值'
    case 'consumption': return '消费'
    case 'refund': return '退款'
    default: return type
  }
}

// 获取金额样式类
const getAmountClass = (type) => {
  return type === 'recharge' ? 'amount-recharge' : 'amount-consumption'
}

// 获取状态名称
const getStatusName = (status) => {
  switch (status) {
    case 'completed': return '已完成'
    case 'processing': return '处理中'
    case 'failed': return '失败'
    default: return status
  }
}

// 初始化收入趋势图表
const initIncomeTrendChart = () => {
  const chartDom = document.querySelector('.finance-stats-page .chart-container')
  if (!chartDom) return
  
  incomeTrendChart = echarts.init(chartDom)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: ¥{c}'
    },
    xAxis: {
      type: 'category',
      data: [],
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        data: [],
        type: 'line',
        smooth: true,
        lineStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ]
          }
        }
      }
    ]
  }
  
  incomeTrendChart.setOption(option)
}

// 更新收入趋势图表
const updateIncomeTrendChart = (data) => {
  if (!incomeTrendChart) return
  
  const option = incomeTrendChart.getOption()
  option.xAxis[0].data = data.map(item => item.date)
  option.series[0].data = data.map(item => item.income)
  
  incomeTrendChart.setOption(option)
}

// 初始化收入构成图表
const initIncomeCompositionChart = () => {
  const chartDom = document.querySelectorAll('.finance-stats-page .chart-container')[1]
  if (!chartDom) return
  
  incomeCompositionChart = echarts.init(chartDom)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 10,
      data: []
    },
    series: [
      {
        name: '收入构成',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '18',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: []
      }
    ]
  }
  
  incomeCompositionChart.setOption(option)
}

// 更新收入构成图表
const updateIncomeCompositionChart = (data) => {
  if (!incomeCompositionChart) return
  
  const option = incomeCompositionChart.getOption()
  option.legend[0].data = data.map(item => item.name)
  option.series[0].data = data
  
  incomeCompositionChart.setOption(option)
}

// 响应窗口大小变化
const handleResize = () => {
  if (incomeTrendChart) incomeTrendChart.resize()
  if (incomeCompositionChart) incomeCompositionChart.resize()
}

// 页面挂载
onMounted(() => {
  // 初始化图表
  setTimeout(() => {
    initIncomeTrendChart()
    initIncomeCompositionChart()
    queryStats()
  }, 100)
  
  // 添加窗口大小变化监听
  window.addEventListener('resize', handleResize)
})

// 页面卸载
onUnmounted(() => {
  // 销毁图表实例
  if (incomeTrendChart) incomeTrendChart.dispose()
  if (incomeCompositionChart) incomeCompositionChart.dispose()
  
  // 移除窗口大小变化监听
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.finance-stats-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.date-filter {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-card.income .card-value {
  color: #67c23a;
}

.stat-card.balance .card-value {
  color: #409eff;
}

.stat-card.total .card-value {
  color: #e6a23c;
}

.card-content {
  text-align: center;
  padding: 20px 0;
}

.card-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  height: 350px;
}

.chart-container {
  height: calc(100% - 48px);
  width: 100%;
}

.transactions-section {
  margin-bottom: 30px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-filters {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.amount-recharge {
  color: #67c23a;
  font-weight: bold;
}

.amount-consumption {
  color: #f56c6c;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .date-filter {
    flex-wrap: wrap;
  }
  
  .table-filters {
    flex-wrap: wrap;
  }
}
</style>