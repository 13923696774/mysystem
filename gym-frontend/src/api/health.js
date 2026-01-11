import request from '../utils/request'

// 健康数据相关接口
export const healthApi = {
  // 录入健康数据
  addRecord(memberId, weight, bodyFat, recordDate) {
    return request.post('/health/record', { memberId, weight, bodyFat, recordDate })
  },
  
  // 获取我的健康记录
  getMyRecords() {
    return request.get('/health/my')
  },
  
  // 获取会员健康记录（员工/管理员用）
  getMemberRecords(memberId) {
    return request.get(`/health/records/${memberId}`)
  },
  
  // 获取健康趋势数据
  getHealthTrend(memberId) {
    return request.get(`/health/trend/${memberId}`)
  }
}