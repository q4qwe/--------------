<template>
  <div class="student-customer-service-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><ChatDotRound /></el-icon>
          客服中心
        </h1>
      </div>

      <!-- 客服内容 -->
      <div class="customer-service-content">
        <!-- 左侧导航 -->
        <div class="customer-service-sidebar">
          <el-menu
            :default-active="activeTab"
            class="customer-service-menu"
            @select="handleTabChange"
          >
            <el-menu-item index="consult">
              <el-icon><ChatDotRound /></el-icon>
              <span>在线咨询</span>
            </el-menu-item>
            <el-menu-item index="faq">
              <el-icon><Document /></el-icon>
              <span>常见问题</span>
            </el-menu-item>
            <el-menu-item index="appeal">
              <el-icon><Warning /></el-icon>
              <span>投诉申诉</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 右侧内容 -->
        <div class="customer-service-main">
          <!-- 在线咨询 -->
          <div v-if="activeTab === 'consult'" class="consult-section">
            <h2 class="section-title">在线咨询</h2>
            <div class="consult-content">
              <div class="consult-info">
                <div class="consult-time">
                  <el-icon><Clock /></el-icon>
                  <span>客服工作时间：周一至周日 9:00-21:00</span>
                </div>
                <div class="consult-channels">
                  <el-card shadow="hover" class="channel-card">
                    <template #header>
                      <div class="channel-header">
                        <h3>实时聊天</h3>
                      </div>
                    </template>
                    <div class="channel-content">
                      <div class="channel-desc">与客服人员进行实时聊天咨询</div>
                      <el-button type="primary" class="chat-btn">
                        <el-icon><ChatDotRound /></el-icon>
                        开始聊天
                      </el-button>
                    </div>
                  </el-card>
                  <el-card shadow="hover" class="channel-card">
                    <template #header>
                      <div class="channel-header">
                        <h3>电话咨询</h3>
                      </div>
                    </template>
                    <div class="channel-content">
                      <div class="channel-desc">拨打客服热线进行咨询</div>
                      <div class="phone-number">400-123-4567</div>
                      <el-button type="primary" class="phone-btn">
                        <el-icon><Phone /></el-icon>
                        立即拨打
                      </el-button>
                    </div>
                  </el-card>
                  <el-card shadow="hover" class="channel-card">
                    <template #header>
                      <div class="channel-header">
                        <h3>邮件咨询</h3>
                      </div>
                    </template>
                    <div class="channel-content">
                      <div class="channel-desc">发送邮件至客服邮箱</div>
                      <div class="email-address">service@example.com</div>
                      <el-button type="primary" class="email-btn">
                        <el-icon><Message /></el-icon>
                        发送邮件
                      </el-button>
                    </div>
                  </el-card>
                </div>
              </div>
            </div>
          </div>

          <!-- 常见问题 -->
          <div v-else-if="activeTab === 'faq'" class="faq-section">
            <h2 class="section-title">常见问题</h2>
            <div class="faq-search">
              <el-input
                v-model="searchQuery"
                placeholder="搜索问题..."
                prefix-icon="Search"
                clearable
              />
            </div>
            <div class="faq-categories">
              <el-radio-group v-model="activeCategory" size="large">
                <el-radio-button value="all">全部</el-radio-button>
                <el-radio-button value="order">订单相关</el-radio-button>
                <el-radio-button value="payment">支付相关</el-radio-button>
                <el-radio-button value="account">账号相关</el-radio-button>
                <el-radio-button value="delivery">配送相关</el-radio-button>
              </el-radio-group>
            </div>
            <div class="faq-list">
              <el-collapse v-model="activeFaq" class="faq-collapse">
                <el-collapse-item
                  v-for="faq in filteredFaq"
                  :key="faq.id"
                  :title="faq.question"
                  :name="faq.id"
                >
                  <div class="faq-answer">{{ faq.answer }}</div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </div>

          <!-- 投诉申诉 -->
          <div v-else-if="activeTab === 'appeal'" class="appeal-section">
            <h2 class="section-title">投诉申诉</h2>
            <div class="appeal-form">
              <el-form :model="appealForm" :rules="appealRules" ref="appealFormRef" label-width="120px">
                <el-form-item label="申诉类型" prop="type">
                  <el-select v-model="appealForm.type" placeholder="请选择申诉类型">
                    <el-option label="订单问题" value="order" />
                    <el-option label="商品质量" value="quality" />
                    <el-option label="服务态度" value="service" />
                    <el-option label="配送问题" value="delivery" />
                    <el-option label="其他问题" value="other" />
                  </el-select>
                </el-form-item>
                <el-form-item label="关联订单" prop="orderId">
                  <el-input v-model="appealForm.orderId" placeholder="请输入关联订单号" />
                </el-form-item>
                <el-form-item label="申诉内容" prop="content">
                  <el-input
                    v-model="appealForm.content"
                    type="textarea"
                    :rows="5"
                    placeholder="请详细描述您的问题"
                  />
                </el-form-item>
                <el-form-item label="上传凭证">
                  <el-upload
                    class="upload-demo"
                    drag
                    multiple
                    action="#"
                    :on-preview="handlePreview"
                    :on-remove="handleRemove"
                    :on-success="handleUploadSuccess"
                    :before-upload="beforeUpload"
                    :limit="3"
                    :on-exceed="handleExceed"
                    :file-list="fileList"
                  >
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                    <template #tip>
                      <div class="el-upload__tip">
                        支持上传图片，单张不超过 2MB，最多上传 3 张
                      </div>
                    </template>
                  </el-upload>
                </el-form-item>
                <el-form-item label="联系方式" prop="contact">
                  <el-input v-model="appealForm.contact" placeholder="请留下您的联系方式，方便我们联系您" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitAppeal">提交申诉</el-button>
                  <el-button @click="resetForm">重置</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
  ChatDotRound,
  Document,
  Warning,
  Clock,
  Phone,
  Message,
  Search,
  UploadFilled,
  CirclePlus
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 活跃标签
const activeTab = ref('consult')

// 处理标签切换
const handleTabChange = (tab) => {
  activeTab.value = tab
}

// FAQ搜索
const searchQuery = ref('')
// 活跃分类
const activeCategory = ref('all')
// 活跃FAQ
const activeFaq = ref([])

// FAQ数据
const faqList = ref([
  {
    id: 1,
    question: '如何查看我的订单？',
    answer: '您可以在个人中心的订单页面查看所有订单，包括待支付、待发货、待收货、已完成和已取消的订单。',
    category: 'order'
  },
  {
    id: 2,
    question: '如何取消订单？',
    answer: '在订单状态为待支付时，您可以直接在订单详情页点击取消订单按钮。如果订单已支付，您需要联系客服进行取消。',
    category: 'order'
  },
  {
    id: 3,
    question: '支付失败怎么办？',
    answer: '支付失败可能是由于网络问题或支付账户余额不足导致的。您可以尝试重新支付，或更换支付方式。如果问题仍然存在，请联系客服。',
    category: 'payment'
  },
  {
    id: 4,
    question: '如何修改密码？',
    answer: '您可以在个人中心的账号安全页面修改登录密码和支付密码。',
    category: 'account'
  },
  {
    id: 5,
    question: '配送时间需要多久？',
    answer: '一般情况下，订单会在30分钟内送达。具体时间可能会因餐厅繁忙程度和距离而有所不同。',
    category: 'delivery'
  }
])

// 过滤后的FAQ
const filteredFaq = computed(() => {
  return faqList.value.filter(faq => {
    const matchesSearch = faq.question.toLowerCase().includes(searchQuery.value.toLowerCase()) || 
                          faq.answer.toLowerCase().includes(searchQuery.value.toLowerCase())
    const matchesCategory = activeCategory.value === 'all' || faq.category === activeCategory.value
    return matchesSearch && matchesCategory
  })
})

// 申诉表单
const appealForm = ref({
  type: '',
  orderId: '',
  content: '',
  contact: ''
})

// 表单验证规则
const appealRules = {
  type: [{ required: true, message: '请选择申诉类型', trigger: 'change' }],
  content: [{ required: true, message: '请填写申诉内容', trigger: 'blur' }],
  contact: [{ required: true, message: '请填写联系方式', trigger: 'blur' }]
}

// 表单引用
const appealFormRef = ref()

// 文件列表
const fileList = ref([])

// 处理文件上传成功
const handleUploadSuccess = (response, file, fileList) => {
  ElMessage.success('文件上传成功')
}

// 处理文件预览
const handlePreview = (file) => {
  console.log('预览文件', file)
}

// 处理文件移除
const handleRemove = (file, fileList) => {
  console.log('移除文件', file, fileList)
}

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('请上传图片文件')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
  }

  return isImage && isLt2M
}

// 处理文件超出限制
const handleExceed = (files, fileList) => {
  ElMessage.error('最多只能上传 3 个文件')
}

// 提交申诉
const submitAppeal = () => {
  appealFormRef.value.validate((valid) => {
    if (valid) {
      ElMessageBox.confirm('确定要提交申诉吗？', '提交申诉', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 模拟提交申诉
        setTimeout(() => {
          ElMessage.success('申诉已提交，我们会尽快处理')
          resetForm()
        }, 1000)
      }).catch(() => {
        // 取消提交
      })
    } else {
      ElMessage.error('请完善表单信息')
      return false
    }
  })
}

// 重置表单
const resetForm = () => {
  appealFormRef.value.resetFields()
  fileList.value = []
}
</script>

<style scoped>
.student-customer-service-page {
  min-height: 100vh;
  background: url('@/assets/banner.jpg') no-repeat center center fixed;
  background-size: cover;
}

.main-content {
  padding: 20px;
  background-color: #f5f7fa;
}

.page-header {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.customer-service-content {
  display: flex;
  gap: 30px;
}

@media (max-width: 992px) {
  .customer-service-content {
    flex-direction: column;
  }
}

/* 左侧导航 */
.customer-service-sidebar {
  width: 240px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

@media (max-width: 992px) {
  .customer-service-sidebar {
    width: 100%;
  }
}

.customer-service-menu {
  border: none;
}

/* 右侧内容 */
.customer-service-main {
  flex: 1;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
}

/* 在线咨询 */
.consult-section {
  .section-title {
    margin: 0 0 30px 0;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    padding-bottom: 10px;
    border-bottom: 2px solid #e6a23c;
  }
}

.consult-info {
  .consult-time {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 16px;
    color: #606266;
    margin-bottom: 30px;
  }
}

.consult-channels {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.channel-card {
  .channel-header {
    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }

  .channel-content {
    text-align: center;
    padding: 20px 0;

    .channel-desc {
      font-size: 16px;
      color: #606266;
      margin-bottom: 20px;
    }

    .phone-number,
    .email-address {
      font-size: 24px;
      font-weight: 600;
      color: #409eff;
      margin-bottom: 20px;
    }

    .chat-btn,
    .phone-btn,
    .email-btn {
      width: 100%;
      max-width: 200px;
    }
  }
}

/* 常见问题 */
.faq-section {
  .section-title {
    margin: 0 0 30px 0;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    padding-bottom: 10px;
    border-bottom: 2px solid #e6a23c;
  }
}

.faq-search {
  margin-bottom: 20px;
  width: 100%;
  max-width: 500px;
}

.faq-categories {
  margin-bottom: 30px;
}

.faq-list {
  .faq-collapse {
    border: none;

    .el-collapse-item {
      margin-bottom: 15px;
      border-radius: 8px;
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

      .el-collapse-item__header {
        font-size: 16px;
        font-weight: 500;
        color: #303133;
        padding: 15px 20px;
        background-color: #f8f9fa;
      }

      .el-collapse-item__content {
        padding: 20px;
        font-size: 15px;
        color: #606266;
        line-height: 1.6;
      }
    }
  }
}

/* 投诉申诉 */
.appeal-section {
  .section-title {
    margin: 0 0 30px 0;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    padding-bottom: 10px;
    border-bottom: 2px solid #e6a23c;
  }
}

.appeal-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  .el-button {
    margin-right: 10px;
  }
}
</style>