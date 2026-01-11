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

const updateChart = async () => {
  if (!chartInstance) return
  
  // 获取数据
  try {
    const res = await statsApi.getAttendanceStats(props.startDate, props.endDate)
    const data = res.data || []
    
    // 计算总的预约数和签到数
    let totalBookings = 0
    let checkedInCount = 0
    
    data.forEach(item => {
      totalBookings += item.totalBookings
      checkedInCount += item.checkedInCount
    })
    
    const attendanceRate = totalBookings > 0 ? (checkedInCount / totalBookings) * 100 : 0
    
    // 配置图表
    const option = {
      title: { 
        text: '出勤率统计',
        subtext: `${attendanceRate.toFixed(1)}%`,
        left: 'center',
        top: '50%',
        textStyle: {
          fontSize: 20
        },
        subtextStyle: {
          fontSize: 32,
          color: '#5470c6'
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        bottom: 20
      },
      series: [
        {
          name: '出勤率',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          center: ['50%', '50%'],
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: [
            {
              value: checkedInCount,
              name: '已签到',
              itemStyle: {
                color: '#91cc75'
              }
            },
            {
              value: totalBookings - checkedInCount,
              name: '未签到',
              itemStyle: {
                color: '#fb767b'
              }
            }
          ]
        }
      ]
    }
    
    chartInstance.setOption(option)
  } catch (error) {
    console.error('获取出勤率数据失败:', error)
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
