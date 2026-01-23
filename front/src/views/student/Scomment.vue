<template>
  <div class="comment-container">
    <AppHeader />
    <div class="content-wrapper">
      <h2 class="page-title">评论管理</h2>
    
    <!-- 评论类型切换 -->
    <div class="comment-tabs">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="提交评论" name="submit"></el-tab-pane>
        <el-tab-pane label="查看评论" name="view"></el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 提交评论 -->
    <div v-if="activeTab === 'submit'" class="submit-comment-section">
      <div class="comment-form">
        <h3>提交评论</h3>
        
        <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef">
          <el-form-item label="订单选择" prop="orderId">
            <el-select v-model="commentForm.orderId" placeholder="请选择已完成的订单">
              <el-option 
                v-for="order in completedOrders" 
                :key="order.id" 
                :label="`订单号：${order.orderNo} - ${order.merchantName}`" 
                :value="order.id" 
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="评分" prop="rating">
            <div class="rating-stars">
              <span 
                v-for="i in 5" 
                :key="i" 
                class="star" 
                :class="i <= commentForm.rating ? 'active' : ''"
                @click="commentForm.rating = i"
              >★</span>
              <span class="rating-text">{{ getRatingText(commentForm.rating) }}</span>
            </div>
          </el-form-item>
          
          <el-form-item label="口味评分" prop="tasteRating">
            <el-slider v-model="commentForm.tasteRating" :min="1" :max="5" show-input />
          </el-form-item>
          
          <el-form-item label="包装评分" prop="packageRating">
            <el-slider v-model="commentForm.packageRating" :min="1" :max="5" show-input />
          </el-form-item>
          
          <el-form-item label="配送评分" prop="deliveryRating">
            <el-slider v-model="commentForm.deliveryRating" :min="1" :max="5" show-input />
          </el-form-item>
          
          <el-form-item label="评论内容" prop="content">
            <el-input
              type="textarea"
              v-model="commentForm.content"
              :rows="4"
              placeholder="请详细描述您的用餐体验..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="上传图片">
            <el-upload
              class="image-uploader"
              action="#"
              :show-file-list="true"
              :on-change="handleImageUpload"
              :on-remove="handleImageRemove"
              accept="image/*"
              multiple
            >
              <el-button type="primary">
                <el-icon><Plus /></el-icon> 上传图片
              </el-button>
              <template #tip>
                <div class="upload-tip">
                  最多上传5张图片
                </div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="匿名评论">
            <el-switch v-model="commentForm.isAnonymous" />
          </el-form-item>
          
          <div class="form-actions">
            <el-button @click="resetCommentForm">重置</el-button>
            <el-button type="primary" @click="submitComment" :loading="isSubmitting">
              提交评论
            </el-button>
          </div>
        </el-form>
      </div>
    </div>
    
    <!-- 查看评论 -->
    <div v-if="activeTab === 'view'" class="view-comment-section">
      <div class="comment-filter">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索评论内容"
          prefix-icon="el-icon-search"
          style="width: 300px; margin-right: 20px;"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      
      <div class="comment-list">
        <div v-if="loading" class="loading">
          <el-skeleton :rows="5" animated />
        </div>
        <div v-else-if="comments.length === 0" class="empty">
          <el-empty description="暂无评论" />
        </div>
        <div v-else class="comment-item" v-for="comment in comments" :key="comment.id">
          <div class="comment-header">
            <div class="comment-user">
              <span class="user-name">{{ comment.isAnonymous ? '匿名用户' : comment.studentName }}</span>
              <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            </div>
            <div class="comment-rating">
              <span 
                v-for="i in 5" 
                :key="i" 
                class="star" 
                :class="i <= comment.rating ? 'active' : ''"
              >★</span>
            </div>
          </div>
          
          <div class="comment-content">
            {{ comment.content }}
          </div>
          
          <div class="comment-images" v-if="comment.imageList && comment.imageList.length > 0">
            <el-image
              v-for="(image, index) in comment.imageList"
              :key="index"
              :src="image"
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 10px; margin-top: 10px;"
              :preview-src-list="comment.imageList"
            />
          </div>
          
          <div class="comment-ratings" v-if="comment.tasteRating || comment.packageRating || comment.deliveryRating">
            <div class="rating-item">口味：{{ comment.tasteRating }}分</div>
            <div class="rating-item">包装：{{ comment.packageRating }}分</div>
            <div class="rating-item">配送：{{ comment.deliveryRating }}分</div>
          </div>
          
          <div class="comment-reply" v-if="comment.merchantReply">
            <div class="reply-header">商家回复：</div>
            <div class="reply-content">{{ comment.merchantReply }}</div>
            <div class="reply-time">{{ formatTime(comment.replyTime) }}</div>
          </div>
        </div>
      </div>
      
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { useStudentStore } from '../../stores/user/student-store';
import AppHeader from '../../components/common/AppHeader.vue';
import AppFooter from '../../components/common/AppFooter.vue';

const studentStore = useStudentStore();

// 状态变量
const activeTab = ref('submit');
const isSubmitting = ref(false);
const loading = ref(false);
const comments = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKeyword = ref('');

// 已完成订单列表
const completedOrders = ref([
  {
    id: 1,
    orderNo: '20260114123456',
    merchantName: '红烧肉餐厅',
    createdAt: new Date()
  },
  {
    id: 2,
    orderNo: '20260114123457',
    merchantName: '宫保鸡丁店',
    createdAt: new Date(Date.now() - 86400000)
  }
]);

// 评论表单
const commentForm = reactive({
  orderId: '',
  rating: 5,
  content: '',
  tasteRating: 5,
  packageRating: 5,
  deliveryRating: 5,
  imageList: [],
  isAnonymous: false
});

// 评论表单验证规则
const commentRules = reactive({
  orderId: [{ required: true, message: '请选择订单', trigger: 'blur' }],
  rating: [{ required: true, message: '请选择评分', trigger: 'blur' }],
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' },
    { min: 5, message: '评论内容至少5个字符', trigger: 'blur' }
  ]
});

// 表单引用
const commentFormRef = ref(null);

// 获取评分文本
const getRatingText = (rating) => {
  const ratingMap = {
    1: '很差',
    2: '较差',
    3: '一般',
    4: '满意',
    5: '非常满意'
  };
  return ratingMap[rating] || '';
};

// 处理标签切换
const handleTabChange = (tab) => {
  if (tab.paneName === 'view') {
    getComments();
  }
};

// 处理图片上传
const handleImageUpload = (file, fileList) => {
  if (fileList.length > 5) {
    ElMessage.warning('最多上传5张图片');
    return false;
  }
  // 这里需要调用实际的图片上传接口，暂时模拟
  const reader = new FileReader();
  reader.onload = (e) => {
    commentForm.imageList.push(e.target.result);
  };
  reader.readAsDataURL(file.raw);
};

// 处理图片删除
const handleImageRemove = (file, fileList) => {
  // 找到并删除对应的图片
  const index = commentForm.imageList.findIndex(img => img.includes(file.name));
  if (index > -1) {
    commentForm.imageList.splice(index, 1);
  }
};

// 重置评论表单
const resetCommentForm = () => {
  Object.assign(commentForm, {
    orderId: '',
    rating: 5,
    content: '',
    tasteRating: 5,
    packageRating: 5,
    deliveryRating: 5,
    imageList: [],
    isAnonymous: false
  });
  if (commentFormRef.value) {
    commentFormRef.value.resetFields();
  }
};

// 提交评论
const submitComment = async () => {
  if (!commentFormRef.value) return;
  
  commentFormRef.value.validate(async (valid) => {
    if (valid) {
      isSubmitting.value = true;
      try {
        // 这里需要调用实际的提交评论接口
        ElMessage.success('评论提交成功');
        resetCommentForm();
      } catch (error) {
        ElMessage.error('评论提交失败');
      } finally {
        isSubmitting.value = false;
      }
    }
  });
};

// 获取评论列表
const getComments = async () => {
  loading.value = true;
  try {
    // 这里需要调用实际的获取评论接口，暂时模拟
    const mockComments = [
      {
        id: 1,
        studentName: '张三',
        rating: 5,
        content: '味道很好，送餐速度也很快，下次还会光顾！',
        tasteRating: 5,
        packageRating: 5,
        deliveryRating: 5,
        imageList: [],
        isAnonymous: false,
        createdAt: new Date(),
        merchantReply: '感谢您的好评！我们会继续努力！',
        replyTime: new Date(Date.now() - 3600000)
      },
      {
        id: 2,
        studentName: '李四',
        rating: 4,
        content: '菜品不错，就是包装有点简陋',
        tasteRating: 4,
        packageRating: 3,
        deliveryRating: 4,
        imageList: [],
        isAnonymous: false,
        createdAt: new Date(Date.now() - 86400000),
        merchantReply: '感谢您的反馈，我们会改进包装质量！',
        replyTime: new Date(Date.now() - 79200000)
      }
    ];
    comments.value = mockComments;
    total.value = mockComments.length;
  } catch (error) {
    ElMessage.error('获取评论失败');
  } finally {
    loading.value = false;
  }
};

// 处理搜索
const handleSearch = () => {
  pageNum.value = 1;
  getComments();
};

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  getComments();
};

// 处理分页当前页变化
const handleCurrentChange = (current) => {
  pageNum.value = current;
  getComments();
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN');
};

// 初始化
onMounted(() => {
  // 加载已完成订单
  // 这里需要调用实际的获取已完成订单接口
});
</script>

<style scoped>
.comment-container {
  min-height: 100vh;
  background: url('../../assets/banner.jpg') no-repeat center center;
  background-size: cover;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  flex: 1;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  margin-top: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.comment-tabs {
  margin-bottom: 30px;
}

.submit-comment-section {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.comment-form h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #333;
}

.rating-stars {
  display: flex;
  align-items: center;
  gap: 10px;
}

.star {
  font-size: 24px;
  color: #e6e6e6;
  cursor: pointer;
  transition: color 0.3s;
}

.star.active {
  color: #ffd93d;
}

.rating-text {
  font-size: 14px;
  color: #666;
  margin-left: 10px;
}

.image-uploader {
  margin: 10px 0;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.form-actions {
  margin-top: 30px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.view-comment-section {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.comment-filter {
  margin-bottom: 30px;
  display: flex;
  align-items: center;
}

.comment-list {
  margin-bottom: 30px;
}

.comment-item {
  padding: 20px;
  border-bottom: 1px solid #eee;
  transition: background-color 0.3s;
}

.comment-item:hover {
  background-color: #f9f9f9;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.comment-user {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.user-name {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-rating {
  display: flex;
  gap: 2px;
}

.comment-content {
  font-size: 14px;
  color: #333;
  margin-bottom: 15px;
  line-height: 1.5;
}

.comment-images {
  margin-bottom: 15px;
}

.comment-ratings {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}

.rating-item {
  display: flex;
  align-items: center;
}

.comment-reply {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  margin-top: 15px;
}

.reply-header {
  font-weight: bold;
  margin-bottom: 5px;
  color: #333;
}

.reply-content {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
  line-height: 1.5;
}

.reply-time {
  font-size: 12px;
  color: #999;
  text-align: right;
}

.loading {
  padding: 20px 0;
}

.empty {
  padding: 40px 0;
}

.pagination {
  text-align: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .comment-filter {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .comment-filter .el-input {
    width: 100% !important;
    margin-right: 0 !important;
  }
}
</style>