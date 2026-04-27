// 校园专区相关API
import { request } from '../common-api.js';

// 获取校园专区列表
export function getCampusZoneList(category = 'all') {
  return request.get('/campus-zone/list', {
    params: { category }
  });
}

// 获取所有显示中的校园专区
export function getAllActiveZones() {
  return request.get('/campus-zone/all');
}