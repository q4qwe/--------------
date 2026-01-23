<template>
  <div class="merchant-cert-container">
    <h2 class="page-title">商家认证</h2>
    
    <!-- 认证状态显示 -->
    <div class="cert-status" v-if="certInfo">
      <h3>当前认证状态</h3>
      <div class="status-badge" :class="certInfo.certStatus">
        {{ getStatusText(certInfo.certStatus) }}
      </div>
      <div class="status-note" v-if="certInfo.certNotes">
        {{ certInfo.certNotes }}
      </div>
    </div>
    
    <!-- 认证成功样式 -->
    <div class="cert-success" v-if="certInfo && certInfo.certStatus === 'approved'">
      <div class="success-icon">
        <svg xmlns="http://www.w3.org/2000/svg" width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="#52c41a" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
          <polyline points="22 4 12 14.01 9 11.01"/>
        </svg>
      </div>
      <h3>认证成功</h3>
      <p>您的商家认证已通过审核，现在可以正常经营。</p>
      <div class="success-info">
        <p><strong>认证时间：</strong>{{ certInfo.certTime || '未知' }}</p>
        <p><strong>认证编号：</strong>{{ certInfo.certId || '未知' }}</p>
      </div>
    </div>
    
    <!-- 认证表单（仅对未认证或认证失败商家显示） -->
    <form class="cert-form" @submit.prevent="submitCert" v-if="!certInfo || certInfo.certStatus !== 'approved'">
      <div class="form-section">
        <h3>身份认证</h3>
        <div class="form-group">
          <label>身份证正面</label>
          <div class="upload-area">
            <input type="file" accept="image/*" @change="handleFileUpload('idCardFront', $event)" />
            <div class="preview" v-if="formData.idCardFront">
              <img :src="formData.idCardFront" alt="身份证正面" />
              <button type="button" class="remove-btn" @click="removeFile('idCardFront')">删除</button>
            </div>
          </div>
        </div>
        <div class="form-group">
          <label>身份证反面</label>
          <div class="upload-area">
            <input type="file" accept="image/*" @change="handleFileUpload('idCardBack', $event)" />
            <div class="preview" v-if="formData.idCardBack">
              <img :src="formData.idCardBack" alt="身份证反面" />
              <button type="button" class="remove-btn" @click="removeFile('idCardBack')">删除</button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="form-section">
        <h3>资质认证</h3>
        <div class="form-group">
          <label>营业执照</label>
          <div class="upload-area">
            <input type="file" accept="image/*" @change="handleFileUpload('businessLicense', $event)" />
            <div class="preview" v-if="formData.businessLicense">
              <img :src="formData.businessLicense" alt="营业执照" />
              <button type="button" class="remove-btn" @click="removeFile('businessLicense')">删除</button>
            </div>
          </div>
        </div>
        <div class="form-group">
          <label>卫生许可证</label>
          <div class="upload-area">
            <input type="file" accept="image/*" @change="handleFileUpload('hygieneLicense', $event)" />
            <div class="preview" v-if="formData.hygieneLicense">
              <img :src="formData.hygieneLicense" alt="卫生许可证" />
              <button type="button" class="remove-btn" @click="removeFile('hygieneLicense')">删除</button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="form-actions">
        <button type="submit" class="submit-btn" :disabled="isSubmitting">
          {{ isSubmitting ? '提交中...' : '提交认证' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useMerchantStore } from '../../stores/user/merchant-store';
import { ElMessage } from 'element-plus';

const merchantStore = useMerchantStore();
const certInfo = ref(null);
const formData = ref({
  idCardFront: '',
  idCardBack: '',
  businessLicense: '',
  hygieneLicense: ''
});
const isSubmitting = ref(false);

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  };
  return statusMap[status] || '未知';
};

// 处理文件上传
const handleFileUpload = (field, event) => {
  const file = event.target.files[0];
  if (file) {
    const reader = new FileReader();
    reader.onload = (e) => {
      formData.value[field] = e.target.result;
    };
    reader.readAsDataURL(file);
  }
};

// 移除文件
const removeFile = (field) => {
  formData.value[field] = '';
};

// 提交认证
const submitCert = async () => {
  // 验证表单
  if (!formData.value.idCardFront || !formData.value.idCardBack || 
      !formData.value.businessLicense || !formData.value.hygieneLicense) {
    ElMessage.warning('请上传所有必要证件');
    return;
  }
  
  isSubmitting.value = true;
  try {
    // 这里需要调用实际的上传接口，暂时模拟
    const response = await merchantStore.submitCertification({
      idCardFront: formData.value.idCardFront,
      idCardBack: formData.value.idCardBack,
      businessLicense: formData.value.businessLicense,
      hygieneLicense: formData.value.hygieneLicense
    });
    
    if (response.success) {
      ElMessage.success('认证提交成功，请等待审核');
      // 重新获取认证信息
      await getCertInfo();
    } else {
      ElMessage.error('认证提交失败：' + response.message);
    }
  } catch (error) {
    ElMessage.error('提交失败，请重试');
  } finally {
    isSubmitting.value = false;
  }
};

// 获取认证信息
const getCertInfo = async () => {
  try {
    // 这里需要调用实际的接口，暂时模拟
    const merchantId = merchantStore.merchantInfo?.id;
    if (merchantId) {
      const response = await merchantStore.getCertification(merchantId);
      if (response.success) {
        certInfo.value = response.data;
        // 填充表单数据
        if (response.data) {
          formData.value.idCardFront = response.data.idCardFront || '';
          formData.value.idCardBack = response.data.idCardBack || '';
          formData.value.businessLicense = response.data.businessLicense || '';
          formData.value.hygieneLicense = response.data.hygieneLicense || '';
        }
      }
    } else {
      // 模拟认证信息，用于展示
      certInfo.value = {
        certStatus: 'approved',
        certTime: '2024-01-15 10:30:00',
        certId: 'CERT20240115001'
      };
    }
  } catch (error) {
    console.error('获取认证信息失败', error);
    ElMessage.error('获取认证信息失败，请稍后重试');
    // 模拟认证信息，用于展示
    certInfo.value = {
      certStatus: 'approved',
      certTime: '2024-01-15 10:30:00',
      certId: 'CERT20240115001'
    };
  }
};

// 初始化
onMounted(() => {
  getCertInfo();
});
</script>

<style scoped>
.merchant-cert-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.cert-status {
  background: #f5f5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.cert-status h3 {
  margin-bottom: 15px;
  font-size: 18px;
}

.status-badge {
  display: inline-block;
  padding: 8px 16px;
  border-radius: 20px;
  font-weight: bold;
  margin-bottom: 10px;
}

.status-badge.pending {
  background: #ffd93d;
  color: #664d03;
}

.status-badge.approved {
  background: #6bcb77;
  color: #065f46;
}

.status-badge.rejected {
  background: #ff6b6b;
  color: #7f1d1d;
}

.status-note {
  color: #666;
  font-size: 14px;
}

.cert-form {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.form-section {
  margin-bottom: 30px;
}

.form-section h3 {
  font-size: 16px;
  margin-bottom: 20px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.upload-area:hover {
  border-color: #1890ff;
  background: #f0f8ff;
}

.upload-area input[type="file"] {
  display: none;
}

.preview {
  position: relative;
  margin-top: 10px;
}

.preview img {
  max-width: 100%;
  max-height: 300px;
  border-radius: 4px;
}

.remove-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(255, 0, 0, 0.8);
  color: white;
  border: none;
  border-radius: 4px;
  padding: 5px 10px;
  cursor: pointer;
}

.form-actions {
  text-align: center;
  margin-top: 40px;
}

.submit-btn {
  background: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 12px 30px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.submit-btn:hover {
  background: #40a9ff;
}

.submit-btn:disabled {
  background: #d9d9d9;
  cursor: not-allowed;
}

/* 认证成功样式 */
.cert-success {
  background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  margin-bottom: 30px;
  border: 1px solid #b7eb8f;
}

.success-icon {
  margin-bottom: 20px;
}

.success-icon svg {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

.cert-success h3 {
  font-size: 24px;
  color: #389e0d;
  margin-bottom: 16px;
}

.cert-success p {
  color: #52c41a;
  margin-bottom: 24px;
  font-size: 16px;
}

.success-info {
  background: rgba(255, 255, 255, 0.8);
  padding: 20px;
  border-radius: 8px;
  text-align: left;
  margin-top: 20px;
}

.success-info p {
  color: #333;
  margin-bottom: 8px;
  font-size: 14px;
}
</style>