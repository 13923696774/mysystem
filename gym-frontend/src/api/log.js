import request from '../utils/request'

// 日志相关接口
export const logApi = {
  // 获取操作日志列表
  getOperationLogs(queryParams) {
    return request.get('/logs/operation', { params: queryParams })
  },
  
  // 获取操作类型列表
  getOperationTypes() {
    return request.get('/logs/operation/types')
  },
  
  // 删除操作日志
  deleteLog(id) {
    return request.delete(`/logs/operation/${id}`)
  }
}