import request from '../utils/request'

// 课程相关接口
export const courseApi = {
  // 获取课程列表（分页、搜索）
  list(params) {
    return request.get('/admin/courses', { params })
  },
  
  // 添加课程
  create(course) {
    return request.post('/admin/courses', course)
  },
  
  // 更新课程
  update(id, course) {
    return request.put(`/admin/courses/${id}`, course)
  },
  
  // 删除课程
  delete(id) {
    return request.delete(`/admin/courses/${id}`)
  }
}

// 教练相关接口（复用）
export const coachApi = {
  // 获取所有教练
  listAll() {
    return request.get('/admin/coaches', { params: { pageNum: 1, pageSize: 100 } })
  }
}