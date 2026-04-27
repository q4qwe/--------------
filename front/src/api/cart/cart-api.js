// 购物车相关API
import { request } from '../common-api.js';

// 获取购物车列表
export function getCartItems() {
  return request.get('/cart');
}

// 添加商品到购物车
export function addToCart(productId, quantity = 1) {
  return request.post('/cart', {
    productId,
    quantity
  });
}

// 更新购物车商品数量
export function updateCartItem(cartItemId, quantity) {
  return request.put(`/cart/${cartItemId}`, {
    quantity
  });
}

// 删除购物车商品
export function removeCartItem(cartItemId) {
  return request.delete(`/cart/${cartItemId}`);
}

// 清空购物车
export function clearCart() {
  return request.delete('/cart');
}

// 获取购物车数量
export function getCartCount() {
  return request.get('/cart/count');
}