import request from '../utils/request'

// 卡类型相关接口
export const cardTypeApi = {
  // 获取所有卡类型
  listAll() {
    return request.get('/api/card-types')
  },
  
  // 添加卡类型
  add(cardType) {
    return request.post('/api/card-types', cardType)
  },
  
  // 更新卡类型
  update(id, cardType) {
    return request.put(`/api/card-types/${id}`, cardType)
  },
  
  // 删除卡类型
  delete(id) {
    return request.delete(`/api/card-types/${id}`)
  }
}
