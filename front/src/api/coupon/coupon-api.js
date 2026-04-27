// 优惠券相关API
import { request } from '../common-api.js';

// 获取商家优惠券列表
export function getMerchantCoupons(merchantId) {
  return request.get(`/coupon/merchant/${merchantId}`);
}

// 获取用户可用优惠券
export function getUserAvailableCoupons(userId) {
  return request.get(`/coupon/available/${userId}`);
}

// 获取用户可领取优惠券
export function getAvailableToObtainCoupons(userId) {
  return request.get(`/coupon/obtainable/${userId}`);
}

// 领取优惠券
export function obtainCoupon(userId, couponId) {
  return request.post('/coupon/obtain', {
    userId,
    couponId
  });
}

// 创建优惠券
export function createCoupon(couponData) {
  return request.post('/coupon', couponData);
}

// 更新优惠券
export function updateCoupon(couponData) {
  return request.put('/coupon', couponData);
}

// 停用优惠券
export function disableCoupon(couponId) {
  return request.put(`/coupon/disable/${couponId}`);
}