import { request } from '../common-api';

export const studentApi = {
  // 学生登录
  login: (loginData) => {
    return request({
      url: '/user/login',
      method: 'POST',
      data: {
        phone: loginData.username,
        password: loginData.password
      }
    });
  },

  // 学生注册
  register: (registerData) => {
    return request({
      url: '/user/register',
      method: 'POST',
      data: {
        username: registerData.studentId,
        password: registerData.password,
        phone: registerData.phone,
        userType: 1
      }
    });
  },
  // 根据用户ID获取学生信息
  getStudentByUserId: (userId) => {
    return request({
      url: `/student/user/${userId}`,
      method: 'GET'
    });
  },

  // 更新学生信息
  updateStudentInfo: (info) => {
    return request({
      url: '/student',
      method: 'PUT',
      data: info
    });
  },

  // 获取学生订单
  getOrdersByStudentId: (studentId, status, pageNum, pageSize) => {
    return request({
      url: `/order/student/${studentId}`,
      method: 'GET',
      params: {
        status,
        pageNum,
        pageSize
      }
    });
  },

  // 创建订单
  createOrder: (orderData) => {
    return request({
      url: '/order',
      method: 'POST',
      data: orderData
    });
  },

  // 取消订单
  cancelOrder: (orderId, reason) => {
    return request({
      url: `/order/cancel/${orderId}`,
      method: 'PUT',
      data: { reason }
    });
  },

  // 确认收货
  confirmReceipt: (orderId) => {
    return request({
      url: `/order/status/${orderId}`,
      method: 'PUT',
      params: {
        status: 5
      }
    });
  },

  // 获取学生摄入量分析
  getIntakeAnalysis: (studentId) => {
    return request({
      url: `/student/intake/${studentId}`,
      method: 'GET'
    });
  },

  // 提交评论
  submitComment: (commentData) => {
    return request({
      url: '/comment',
      method: 'POST',
      data: commentData
    });
  },

  // 获取商家评论
  getMerchantComments: (merchantId, pageNum, pageSize) => {
    return request({
      url: `/comment/merchant/${merchantId}`,
      method: 'GET',
      params: {
        pageNum,
        pageSize
      }
    });
  },

  // 获取热门商品
  getHotProducts: (pageNum, pageSize) => {
    return request({
      url: '/product/hot',
      method: 'GET',
      params: {
        pageNum,
        pageSize
      }
    });
  },

  // 获取推荐商品
  getRecommendedProducts: (pageNum, pageSize) => {
    return request({
      url: '/product/recommend',
      method: 'GET',
      params: {
        pageNum,
        pageSize
      }
    });
  },

  // 获取分类商品
  getProductsByCategory: (categoryId, pageNum, pageSize) => {
    return request({
      url: `/product/category/${categoryId}`,
      method: 'GET',
      params: {
        pageNum,
        pageSize
      }
    });
  }
};