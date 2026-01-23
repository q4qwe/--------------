import { request } from '../common-api';

export const merchantApi = {
  // 商家登录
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

  // 商家注册
  register: (registerData) => {
    return request({
      url: '/user/register',
      method: 'POST',
      data: {
        username: registerData.merchantId,
        password: registerData.password,
        phone: registerData.phone,
        userType: 2
      }
    });
  },
  // 根据用户ID获取商家信息
  getMerchantByUserId: (userId) => {
    return request({
      url: `/merchant/user/${userId}`,
      method: 'GET'
    });
  },

  // 根据ID获取商家信息
  getMerchantById: (id) => {
    return request({
      url: `/merchant/${id}`,
      method: 'GET'
    });
  },

  // 更新商家信息
  updateMerchantInfo: (info) => {
    return request({
      url: '/merchant',
      method: 'PUT',
      data: info
    });
  },

  // 提交商家认证
  submitCertification: (certData) => {
    return request({
      url: '/merchant/certification',
      method: 'POST',
      data: certData
    });
  },

  // 获取商家认证信息
  getCertificationByMerchantId: (merchantId) => {
    return request({
      url: `/merchant/certification/${merchantId}`,
      method: 'GET'
    });
  },

  // 审核商家认证（管理员）
  reviewCertification: (certId, status, notes, reviewerId) => {
    return request({
      url: `/merchant/certification/review/${certId}`,
      method: 'PUT',
      params: {
        status,
        notes,
        reviewerId
      }
    });
  },

  // 获取商家数据统计
  getMerchantStats: (merchantId) => {
    return request({
      url: `/merchant/stats/${merchantId}`,
      method: 'GET'
    });
  }
};