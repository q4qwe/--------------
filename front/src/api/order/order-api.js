// 订单相关API
import { request } from '../common-api.js';

// 创建订单
export function createOrder(orderData) {
  return request.post('/order', orderData);
}

// 分页查询学生订单
export function getStudentOrders(studentId, pageNum = 1, pageSize = 10) {
  return request.get(`/order/student/${studentId}`, {
    params: { pageNum, pageSize }
  });
}

// 获取学生已完成订单（用于评论）
export function getCompletedOrders(studentId) {
  return request.get(`/order/student/${studentId}`, {
    params: { pageNum: 1, pageSize: 100 }
  });
}

// 分页查询商家订单
export function getMerchantOrders(merchantId, status, pageNum = 1, pageSize = 10) {
  return request.get(`/order/merchant/${merchantId}`, {
    params: { status, pageNum, pageSize }
  });
}

// 根据ID查询订单
export function getOrderById(orderId) {
  return request.get(`/order/${orderId}`);
}

// 修改订单状态
export function updateOrderStatus(orderId, status) {
  return request.put(`/order/status/${orderId}`, null, {
    params: { status }
  });
}

// 取消订单
export function cancelOrder(orderId, reason) {
  return request.put(`/order/cancel/${orderId}`, { reason });
}

// 分配配送员
export function assignDeliveryPerson(orderId, deliveryPersonId) {
  return request.put(`/order/delivery/${orderId}`, null, {
    params: { deliveryPersonId }
  });
}