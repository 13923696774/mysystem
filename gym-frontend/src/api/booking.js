import request from '../utils/request'

// 预约相关接口
export const bookingApi = {
  // 创建预约
  createBooking(scheduleId, cardUsedId) {
    return request.post('/bookings/create', { scheduleId, cardUsedId })
  },
  
  // 预约前预检查
  preCheckBooking(scheduleId, cardUsedId) {
    return request.post('/bookings/pre-check', { scheduleId, cardUsedId })
  },
  
  // 取消预约
  cancelBooking(bookingId) {
    return request.put(`/bookings/${bookingId}/cancel`)
  },
  
  // 获取我的预约列表
  getMyBookings(status) {
    return request.get('/bookings/my', { params: { status } })
  },
  
  // 获取所有预约列表（员工/管理员用）
  getAllBookings(params) {
    return request.get('/bookings/all', { params })
  },
  
  // 会员签到
  checkInBooking(bookingId) {
    return request.put(`/bookings/${bookingId}/check-in`)
  }
}