import { request } from '../common-api';

export const adminApi = {
  // 管理员登录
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

  // 获取所有学生用户
  getStudents: (pageNum, pageSize, keyword) => {
    return request({
      url: '/admin/students',
      method: 'GET',
      params: {
        pageNum,
        pageSize,
        keyword
      }
    });
  },

  // 获取所有商家
  getMerchants: (pageNum, pageSize, keyword) => {
    return request({
      url: '/admin/merchants',
      method: 'GET',
      params: {
        pageNum,
        pageSize,
        keyword
      }
    });
  },

  // 审核商家认证
  reviewMerchantCert: (certId, status, remark) => {
    return request({
      url: `/admin/merchant/cert/${certId}`,
      method: 'PUT',
      data: {
        status,
        remark
      }
    });
  },

  // 禁用/启用商家
  toggleMerchantStatus: (merchantId, status) => {
    return request({
      url: `/admin/merchant/status/${merchantId}`,
      method: 'PUT',
      params: {
        status
      }
    });
  },

  // 禁用/启用学生用户
  toggleStudentStatus: (studentId, status) => {
    return request({
      url: `/admin/student/status/${studentId}`,
      method: 'PUT',
      params: {
        status
      }
    });
  },

  // 获取系统统计数据
  getSystemStats: () => {
    return request({
      url: '/admin/stats',
      method: 'GET'
    });
  }
};