import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { studentApi } from '../../api/user/student-api';

export function useStudentStore() {
  const studentInfo = ref(null);
  const router = useRouter();

  // 获取学生信息
  const getStudentInfo = async (userId) => {
    try {
      const response = await studentApi.getStudentByUserId(userId);
      if (response.success) {
        studentInfo.value = response.data;
        return response;
      }
      return response;
    } catch (error) {
      console.error('获取学生信息失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  // 更新学生信息
  const updateStudentInfo = async (info) => {
    try {
      const response = await studentApi.updateStudentInfo(info);
      if (response.success) {
        studentInfo.value = response.data;
      }
      return response;
    } catch (error) {
      console.error('更新学生信息失败', error);
      return { success: false, message: '更新失败' };
    }
  };

  // 获取学生订单
  const getStudentOrders = async (studentId, status, pageNum, pageSize) => {
    try {
      const response = await studentApi.getOrdersByStudentId(studentId, status, pageNum, pageSize);
      return response;
    } catch (error) {
      console.error('获取订单失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  // 创建订单
  const createOrder = async (orderData) => {
    try {
      const response = await studentApi.createOrder(orderData);
      return response;
    } catch (error) {
      console.error('创建订单失败', error);
      return { success: false, message: '创建失败' };
    }
  };

  // 取消订单
  const cancelOrder = async (orderId, reason) => {
    try {
      const response = await studentApi.cancelOrder(orderId, reason);
      return response;
    } catch (error) {
      console.error('取消订单失败', error);
      return { success: false, message: '取消失败' };
    }
  };

  // 确认收货
  const confirmReceipt = async (orderId) => {
    try {
      const response = await studentApi.confirmReceipt(orderId);
      return response;
    } catch (error) {
      console.error('确认收货失败', error);
      return { success: false, message: '确认失败' };
    }
  };

  // 获取学生摄入量分析
  const getIntakeAnalysis = async (studentId) => {
    try {
      const response = await studentApi.getIntakeAnalysis(studentId);
      return response;
    } catch (error) {
      console.error('获取摄入量分析失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  return {
    studentInfo,
    getStudentInfo,
    updateStudentInfo,
    getStudentOrders,
    createOrder,
    cancelOrder,
    confirmReceipt,
    getIntakeAnalysis
  };
}