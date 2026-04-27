// 地址相关API
import { request } from '../common-api.js';

// 获取地址列表
export function getAddressList() {
  return request.get('/delivery-address');
}

// 添加地址
export function addAddress(addressData) {
  return request.post('/delivery-address', addressData);
}

// 更新地址
export function updateAddress(addressId, addressData) {
  return request.put(`/delivery-address/${addressId}`, addressData);
}

// 删除地址
export function deleteAddress(addressId) {
  return request.delete(`/delivery-address/${addressId}`);
}

// 设置默认地址
export function setDefaultAddress(addressId) {
  return request.put(`/delivery-address/default/${addressId}`);
}