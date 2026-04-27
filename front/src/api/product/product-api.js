// 产品相关API
import { request } from '../common-api.js';

// 分页查询商家商品
export function getMerchantProducts(merchantId, pageNum = 1, pageSize = 10) {
  return request.get(`/product/merchant/${merchantId}`, {
    params: { pageNum, pageSize }
  });
}

// 分页查询热门商品
export function getHotProducts(pageNum = 1, pageSize = 10) {
  return request.get('/product/hot', {
    params: { pageNum, pageSize }
  });
}

// 分页查询分类商品
export function getCategoryProducts(categoryId, pageNum = 1, pageSize = 10) {
  return request.get(`/product/category/${categoryId}`, {
    params: { pageNum, pageSize }
  });
}

// 根据ID查询商品
export function getProductById(productId) {
  return request.get(`/product/${productId}`);
}

// 新增商品
export function addProduct(productData) {
  return request.post('/product', productData);
}

// 修改商品
export function updateProduct(productData) {
  return request.put('/product', productData);
}

// 上下架商品
export function updateProductStatus(productId, status) {
  return request.put(`/product/status/${productId}`, null, {
    params: { status }
  });
}