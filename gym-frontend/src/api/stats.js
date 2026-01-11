import request from '../utils/request'

// 统计相关接口
export const statsApi = {
  // 获取会员增长统计
  getMemberGrowthStats(startDate, endDate) {
    return request.get('/stats/member-growth', { params: { startDate, endDate } })
  },
  
  // 获取课程热度统计
  getCourseHeatStats(startDate, endDate) {
    return request.get('/stats/course-heat', { params: { startDate, endDate } })
  },
  
  // 获取收入趋势统计
  getIncomeTrend(startDate, endDate) {
    return request.get('/stats/income-trend', { params: { startDate, endDate } })
  },
  
  // 获取出勤率统计
  getAttendanceStats(startDate, endDate) {
    return request.get('/stats/attendance', { params: { startDate, endDate } })
  },
  
  // 获取仪表盘统计数据
  getDashboardStats() {
    return request.get('/stats/dashboard')
  }
}
