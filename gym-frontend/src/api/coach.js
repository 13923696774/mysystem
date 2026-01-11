import request from '../utils/request'

export const coachApi = {
  // 获取教练列表
  list(params) {
    return request.get('/admin/coaches', { params })
  },
  // 获取所有教练列表（用于下拉选择）
  listAll() {
    return request.get('/admin/coaches', { params: { pageNum: 1, pageSize: 100 } })
  },
  // 创建教练
  create(coach) {
    return request.post('/admin/coaches', coach)
  },
  // 更新教练
  update(id, coach) {
    return request.put(`/admin/coaches/${id}`, coach)
  },
  // 删除教练
  delete(id) {
    return request.delete(`/admin/coaches/${id}`)
  }
}