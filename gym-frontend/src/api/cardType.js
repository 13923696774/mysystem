import request from '../utils/request'

// 卡类型相关接口
export const cardTypeApi = {
  // 获取所有卡类型
  listAll() {
    return request.get('/admin/card-types')
  },
  
  // 添加卡类型
  add(cardType) {
    return request.post('/admin/card-types', cardType)
  },
  
  // 更新卡类型
  update(id, cardType) {
    return request.put(`/admin/card-types/${id}`, cardType)
  },
  
  // 删除卡类型
  delete(id) {
    return request.delete(`/admin/card-types/${id}`)
  }
}
