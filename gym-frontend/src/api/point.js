import request from '../utils/request'

// 积分相关接口
export const pointApi = {
  // 签到获取积分
  signIn() {
    return request.post('/points/signin')
  },
  
  // 获取我的积分
  getMyPoints() {
    return request.get('/points/my')
  },
  
  // 兑换礼品
  exchangeGift(giftId) {
    return request.post(`/points/exchange/${giftId}`)
  },
  
  // 获取积分记录
  getPointRecords() {
    return request.get('/points/records')
  }
}