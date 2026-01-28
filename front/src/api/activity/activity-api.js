import axios from 'axios'

// 活动相关 API
export const activityApi = {
  // 获取活动列表
  getActivityList: (category = 'all', status = 'all') => {
    return axios.get('/activity/list', {
      params: { category, status }
    })
  },

  // 获取活动详情
  getActivityDetail: (id) => {
    return axios.get(`/activity/detail/${id}`)
  },

  // 参与活动
  joinActivity: (activityId, userId) => {
    return axios.post('/activity/join', {
      activityId,
      userId
    })
  },

  // 取消参与活动
  cancelJoinActivity: (activityId, userId) => {
    return axios.post('/activity/cancel-join', {
      activityId,
      userId
    })
  },

  // 检查用户是否已参与活动
  checkUserJoined: (activityId, userId) => {
    return axios.get('/activity/check-joined', {
      params: { activityId, userId }
    })
  }
}
