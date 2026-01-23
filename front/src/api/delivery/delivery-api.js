// 配送相关API
import request from '../common-api'

// 配送员管理
export const deliveryPersonApi = {
  // 获取配送员列表
  getList: (params) => request.get('/api/delivery/person', { params }),
  // 获取配送员详情
  getDetail: (id) => request.get(`/api/delivery/person/${id}`),
  // 新增配送员
  add: (data) => request.post('/api/delivery/person', data),
  // 更新配送员
  update: (id, data) => request.put(`/api/delivery/person/${id}`, data),
  // 删除配送员
  delete: (id) => request.delete(`/api/delivery/person/${id}`)
}

// 配送状态管理
export const deliveryStatusApi = {
  // 更新配送状态
  updateStatus: (orderId, status) => request.put(`/api/delivery/status/${orderId}`, {}, {
    params: { status }
  }),
  // 获取配送员订单
  getOrders: (deliveryPersonId, params) => request.get(`/api/delivery/orders/${deliveryPersonId}`, { params })
}

// 配送地址管理
export const deliveryAddressApi = {
  // 获取地址列表
  getList: (studentId) => request.get(`/api/address/student/${studentId}`),
  // 新增地址
  add: (data) => request.post('/api/address', data),
  // 更新地址
  update: (id, data) => request.put(`/api/address/${id}`, data),
  // 删除地址
  delete: (id) => request.delete(`/api/address/${id}`),
  // 设置默认地址
  setDefault: (id) => request.put(`/api/address/default/${id}`)
}
