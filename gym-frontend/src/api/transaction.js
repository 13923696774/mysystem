import request from '../utils/request'

// 交易相关接口
export const transactionApi = {
  // 会员充值
  recharge(amount, paymentMethod) {
    return request.post('/transactions/recharge', { amount, paymentMethod })
  },
  
  // 获取我的交易记录
  getMyTransactions(type, startDate, endDate) {
    return request.get('/transactions/my', { params: { type, startDate, endDate } })
  },
  
  // 获取交易详情
  getTransactionDetail(orderNo) {
    return request.get(`/transactions/${orderNo}`)
  }
}