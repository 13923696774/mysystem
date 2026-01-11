<template>
  <div class="chart-wrapper">
    <!-- 加载状态 -->
    <div v-if="loading" class="chart-loading">
      <el-skeleton :rows="5" animated />
    </div>
    
    <!-- 错误提示 -->
    <div v-else-if="error" class="chart-error">
      <el-alert
        title="数据加载失败"
        type="error"
        description="获取会员增长数据失败，请重试"
        show-icon
        :closable="false"
      >
        <template #default>
          <el-button type="primary" size="small" @click="handleRetry">重试</el-button>
        </template>
      </el-alert>
    </div>
    
    <!-- 图表容器 -->
    <div v-else ref="chartRef" style="width: 100%; height: 400px;"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '@/api/stats'
import { ElSkeleton, ElAlert, ElButton } from 'element-plus'

const chartRef = ref(null)
let chartInstance = null
const props = defineProps({
  startDate: {
    type: String,
    default: ''
  },
  endDate: {
    type: String,
    default: ''
  }
})

// 加载状态
const loading = ref(false)
// 错误状态
const error = ref(false)

// 防抖函数
const debounce = (fn, delay) => {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

const updateChart = async () => {
  if (!chartInstance) return
  
  loading.value = true
  error.value = false
  
  // 获取数据
    try {
      const res = await statsApi.getMemberGrowthStats(props.startDate, props.endDate)
      const data = res.data?.dailyStats || []
    
    // 配置图表
    const option = {
      title: { text: '会员增长趋势' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['新增会员', '总会员数'], top: 30 },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.map(item => {
          // 处理日期格式
          const date = new Date(item.date)
          return `${date.getMonth() + 1}/${date.getDate()}`
        }),
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: [
        { 
          type: 'value', 
          name: '新增会员数',
          axisLine: {
            show: true,
            lineStyle: {
              color: '#5470c6'
            }
          }
        },
        { 
          type: 'value', 
          name: '总会员数',
          position: 'right',
          axisLine: {
            show: true,
            lineStyle: {
              color: '#91cc75'
            }
          }
        }
      ],
      series: [
        {
          name: '新增会员',
          type: 'line',
          smooth: true,
          data: data.map(item => item.newMembers),
          itemStyle: {
            color: '#5470c6'
          }
        },
        {
          name: '总会员数',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: data.map(item => item.totalMembers),
          itemStyle: {
            color: '#91cc75'
          }
        }
      ]
    }
    
    chartInstance.setOption(option)
  } catch (error) {
    console.error('获取会员增长数据失败:', error)
    error.value = true
  } finally {
    loading.value = false
  }
}

// 重试操作
const handleRetry = () => {
  updateChart()
}

// 防抖的resize处理函数
const resizeHandler = debounce(() => {
  chartInstance && chartInstance.resize()
}, 200)

onMounted(async () => {
  chartInstance = echarts.init(chartRef.value)
  
  // 监听窗口大小变化
  window.addEventListener('resize', resizeHandler)
  
  // 初始化图表
  await updateChart()
})

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', resizeHandler)
})

// 监听日期变化，更新图表
watch(() => [props.startDate, props.endDate], async () => {
  await updateChart()
}, { deep: true })
</script>

<style scoped>
.chart-wrapper {
  position: relative;
  width: 100%;
  height: 400px;
}

.chart-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
  z-index: 10;
}

.chart-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 90%;
  z-index: 10;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .chart-wrapper {
    height: 300px;
  }
}

@media (max-width: 480px) {
  .chart-wrapper {
    height: 250px;
  }
}
</style>
