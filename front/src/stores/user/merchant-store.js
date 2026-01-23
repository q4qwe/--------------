import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { merchantApi } from '../../api/user/merchant-api';

export function useMerchantStore() {
  const merchantInfo = ref(null);
  const certInfo = ref(null);
  const router = useRouter();

  // 获取商家信息
  const getMerchantInfo = async (userId) => {
    try {
      const response = await merchantApi.getMerchantByUserId(userId);
      if (response.success) {
        merchantInfo.value = response.data;
        return response;
      }
      return response;
    } catch (error) {
      console.error('获取商家信息失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  // 更新商家信息
  const updateMerchantInfo = async (info) => {
    try {
      const response = await merchantApi.updateMerchantInfo(info);
      if (response.success) {
        merchantInfo.value = response.data;
      }
      return response;
    } catch (error) {
      console.error('更新商家信息失败', error);
      return { success: false, message: '更新失败' };
    }
  };

  // 提交认证
  const submitCertification = async (certData) => {
    try {
      const response = await merchantApi.submitCertification({
        merchantId: merchantInfo.value.id,
        ...certData
      });
      return response;
    } catch (error) {
      console.error('提交认证失败', error);
      return { success: false, message: '提交失败' };
    }
  };

  // 获取认证信息
  const getCertification = async (merchantId) => {
    try {
      const response = await merchantApi.getCertificationByMerchantId(merchantId);
      if (response.success) {
        certInfo.value = response.data;
      }
      return response;
    } catch (error) {
      console.error('获取认证信息失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  // 获取商家数据统计
  const getMerchantStats = async (merchantId) => {
    try {
      const response = await merchantApi.getMerchantStats(merchantId);
      return response;
    } catch (error) {
      console.error('获取数据统计失败', error);
      return { success: false, message: '获取失败' };
    }
  };

  return {
    merchantInfo,
    certInfo,
    getMerchantInfo,
    updateMerchantInfo,
    submitCertification,
    getCertification,
    getMerchantStats
  };
}