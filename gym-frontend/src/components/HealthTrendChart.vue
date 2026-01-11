<template>
  <div class="health-trend-chart" ref="chartRef"></div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted } from 'vue'
import echarts from '../utils/echartsUtil'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  chartType: {
    type: String,
    default: 'line', // line or bar
    validator: (value) => ['line', 'bar'].includes(value)
  }
})

const chartRef = ref(null)
let chart = null

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  chart = echarts.init(chartRef.value)
  
  // 监听窗口大小变化，调整图表大小
  window.addEventListener('resize', () => {
    chart && chart.resize()
  })
  
  updateChart()
}

// 更新图表
const updateChart = () => {
  if (!chart || !props.data || props.data.length === 0) return
  
  // 处理数据
  const dates = props.data.map(item => item.recordDate)
  const weights = props.data.map(item => item.weight)
  const bodyFats = props.data.map(item => item.bodyFat)
  
  // 图表配置
  const option = {
    title: {
      text: '健康数据趋势',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = `${params[0].axisValue}<br/>`
        params.forEach(param => {
          const value = param.seriesName === '体重' ? `${param.value} kg` : `${param.value} %`
          result += `${param.marker}${param.seriesName}: ${value}<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['体重', '体脂率'],
      top: 30
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    toolbox: {
      feature: {
        saveAsImage: {}
      }
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '体重 (kg)',
        position: 'left',
        axisLine: {
          show: true,
          lineStyle: {
            color: '#5470c6'
          }
        },
        axisLabel: {
          formatter: '{value}'
        }
      },
      {
        type: 'value',
        name: '体脂率 (%)',
        position: 'right',
        axisLine: {
          show: true,
          lineStyle: {
            color: '#91cc75'
          }
        },
        axisLabel: {
          formatter: '{value}%'
        }
      }
    ],
    series: [
      {
        name: '体重',
        type: props.chartType,
        data: weights,
        yAxisIndex: 0,
        smooth: true,
        itemStyle: {
          color: '#5470c6'
        },
        areaStyle: {
          opacity: 0.3
        }
      },
      {
        name: '体脂率',
        type: props.chartType,
        data: bodyFats,
        yAxisIndex: 1,
        smooth: true,
        itemStyle: {
          color: '#91cc75'
        },
        areaStyle: {
          opacity: 0.3
        }
      }
    ]
  }
  
  chart.setOption(option)
}

// 监听数据变化，更新图表
watch(
  () => props.data,
  () => {
    updateChart()
  },
  { deep: true }
)

// 监听图表类型变化，更新图表
watch(
  () => props.chartType,
  () => {
    updateChart()
  }
)

onMounted(() => {
  initChart()
})

onUnmounted(() => {
  // 销毁图表实例
  if (chart) {
    chart.dispose()
    chart = null
  }
  // 移除窗口大小变化监听
  window.removeEventListener('resize', () => {
    chart && chart.resize()
  })
})
</script>

<style scoped>
.health-trend-chart {
  width: 100%;
  height: 400px;
}
</style>