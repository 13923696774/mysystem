import request from '../utils/request'

// 排班相关接口
export const scheduleApi = {
  // 获取排班列表（分页、搜索）
  list(params) {
    return request.get('/admin/schedules', { params })
  },
  
  // 添加排班
  create(schedule) {
    return request.post('/admin/schedules', schedule)
  },
  
  // 更新排班
  update(id, schedule) {
    return request.put(`/admin/schedules/${id}`, schedule)
  },
  
  // 删除排班
  delete(id) {
    return request.delete(`/admin/schedules/${id}`)
  }
}

// 课程相关接口（复用）
export const courseApi = {
  // 获取所有课程
  listAll() {
    return request.get('/admin/courses')
  },
  
  // 根据ID获取课程详情
  getById(id) {
    return request.get(`/admin/courses/${id}`)
  }
}

// 教练相关接口（复用）
export const coachApi = {
  // 获取所有教练
  listAll() {
    return request.get('/admin/coaches', { params: { pageNum: 1, pageSize: 100 } })
  }
}

// 会员端排班相关接口
export const memberScheduleApi = {
  // 获取可预约排班（分页、搜索）
  getAvailableSchedules(params) {
    return request.get('/member/schedules', { params })
  }
}
