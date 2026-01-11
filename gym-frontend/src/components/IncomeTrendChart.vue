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
    const res = await statsApi.getIncomeTrend(props.startDate, props.endDate)
    const data = res.data?.dailyStats || []
    
    // 配置图表
    const option = {
      title: { text: '收入趋势' },
      tooltip: {
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>'
          params.forEach(param => {
            result += `${param.marker}${param.seriesName}: ${param.value.toFixed(2)}元<br/>`
          })
          return result
        }
      },
      legend: { 
        data: ['充值金额', '消费金额', '净收入'],
        top: 30
      },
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
      yAxis: {
        type: 'value',
        name: '金额(元)'
      },
      series: [
        {
          name: '充值金额',
          type: 'line',
          smooth: true,
          data: data.map(item => item.rechargeAmount || 0),
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(145, 204, 117, 0.5)' },
              { offset: 1, color: 'rgba(145, 204, 117, 0.1)' }
            ])
          },
          itemStyle: {
            color: '#91cc75'
          },
          emphasis: {
            focus: 'series'
          }
        },
        {
          name: '消费金额',
          type: 'line',
          smooth: true,
          data: data.map(item => item.consumeAmount || 0),
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(251, 118, 123, 0.5)' },
              { offset: 1, color: 'rgba(251, 118, 123, 0.1)' }
            ])
          },
          itemStyle: {
            color: '#fb767b'
          },
          emphasis: {
            focus: 'series'
          }
        },
        {
          name: '净收入',
          type: 'line',
          smooth: true,
          data: data.map(item => item.netIncome || 0),
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(237, 189, 108, 0.5)' },
              { offset: 1, color: 'rgba(237, 189, 108, 0.1)' }
            ])
          },
          itemStyle: {
            color: '#edbd6c'
          },
          emphasis: {
            focus: 'series'
          }
        }
      ]
    }
    
    chartInstance.setOption(option)
  } catch (error) {
    console.error('获取收入趋势数据失败:', error)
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
