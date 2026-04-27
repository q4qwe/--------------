// 分类相关API
import { request } from '../common-api.js';

// 获取所有分类
export function getAllCategories() {
  return request.get('/category');
}

// 根据ID获取分类
export function getCategoryById(categoryId) {
  return request.get(`/category/${categoryId}`);
}