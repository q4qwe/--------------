// 评论相关API
import { request } from '../common-api.js';

// 提交评论
export function submitComment(commentData) {
  return request.post('/comment', commentData);
}

// 获取商家评论列表（分页）
export function getMerchantComments(merchantId, pageNum = 1, pageSize = 10) {
  return request.get(`/comment/merchant/${merchantId}`, {
    params: { pageNum, pageSize }
  });
}

// 商家回复评论
export function replyComment(commentId, replyContent) {
  return request.put(`/comment/reply/${commentId}`, { replyContent });
}

// 获取学生评论列表
export function getStudentComments(studentId, pageNum = 1, pageSize = 10) {
  return request.get('/comment/student', {
    params: { studentId, pageNum, pageSize }
  });
}