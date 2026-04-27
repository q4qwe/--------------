// 校园活动相关API
import { request } from '../common-api.js';

// 获取活动列表
export function getActivityList(category = 'all', status = 'all') {
  return request.get('/activity/list', {
    params: { category, status }
  });
}

// 获取活动详情
export function getActivityDetail(activityId) {
  return request.get(`/activity/detail/${activityId}`);
}

// 参与活动
export function joinActivity(activityId, userId) {
  return request.post('/activity/join', null, {
    params: { activityId, userId }
  });
}

// 取消参与活动
export function cancelJoinActivity(activityId, userId) {
  return request.post('/activity/cancel-join', null, {
    params: { activityId, userId }
  });
}

// 获取用户参与的活动列表
export function getUserParticipations(userId) {
  return request.get('/activity/user-participations', {
    params: { userId }
  });
}

// 检查用户是否已参与活动
export function checkUserJoined(activityId, userId) {
  return request.get('/activity/check-joined', {
    params: { activityId, userId }
  });
}