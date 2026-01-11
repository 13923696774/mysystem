<template>
  <div ref="chartRef" style="width: 100%; height: 400px;"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '@/api/stats'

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

const emit = defineEmits(['courseClick'])

const updateChart = async () => {
  if (!chartInstance) return
  
  // 获取数据
  try {
    const res = await statsApi.getCourseHeatStats(props.startDate, props.endDate)
    const data = res.data?.courseStats || []
    
    // 配置图表
    const option = {
      title: { text: '课程热度排行榜' },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function(params) {
          const param = params[0]
          return `${param.name}<br/>预约次数: ${param.value}<br/>出勤率: ${(param.data.attendanceRate || 0).toFixed(1)}%`
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'value',
        name: '预约次数'
      },
      yAxis: {
        type: 'category',
        data: data.map(item => item.courseName),
        axisLabel: {
          interval: 0
        }
      },
      series: [
        {
          name: '预约次数',
          type: 'bar',
          data: data.map(item => {
            return {
              value: item.bookingsCount,
              attendanceRate: item.attendanceRate
            }
          }),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#5470c6' },
              { offset: 1, color: '#91cc75' }
            ])
          }
        }
      ]
    }
    
    chartInstance.setOption(option)
    
    // 添加点击事件
    chartInstance.off('click')
    chartInstance.on('click', (params) => {
      emit('courseClick', params.name)
    })
  } catch (error) {
    console.error('获取课程热度数据失败:', error)
  }
}

onMounted(async () => {
  chartInstance = echarts.init(chartRef.value)
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    chartInstance && chartInstance.resize()
  })
  
  // 初始化图表
  await updateChart()
})

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', () => {})
})

// 监听日期变化，更新图表
watch(() => [props.startDate, props.endDate], async () => {
  await updateChart()
}, { deep: true })
</script>
