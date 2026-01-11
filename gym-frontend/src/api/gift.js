import request from '../utils/request'

// 礼品相关接口
export const giftApi = {
  // 获取礼品列表
  listGifts() {
    return request.get('/gifts')
  },
  
  // 获取礼品详情
  getGiftDetail(giftId) {
    return request.get(`/gifts/${giftId}`)
  },
  
  // 添加礼品（管理员）
  addGift(gift) {
    return request.post('/admin/gifts', gift)
  },
  
  // 更新礼品（管理员）
  updateGift(giftId, gift) {
    return request.put(`/admin/gifts/${giftId}`, gift)
  },
  
  // 删除礼品（管理员）
  deleteGift(giftId) {
    return request.delete(`/admin/gifts/${giftId}`)
  },
  
  // 更新礼品状态（上架/下架）
  updateGiftStatus(giftId, isActive) {
    return request.patch(`/admin/gifts/${giftId}/status`, { isActive })
  },
  
  // 更新库存
  updateStock(giftId, stock) {
    return request.patch(`/admin/gifts/${giftId}/stock`, { stock })
  }
}