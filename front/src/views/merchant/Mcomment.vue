<template>
  <div class="merchant-comment-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><ChatDotRound /></el-icon>
          评论管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" @click="refreshComments">
            <el-icon><Refresh /></el-icon>
            刷新评论
          </el-button>
        </div>
      </div>

      <!-- 评论统计 -->
      <div class="comment-stats">
        <div class="stats-card">
          <div class="stat-item">
            <div class="stat-number">{{ totalComments }}</div>
            <div class="stat-label">全部评论</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ pendingComments }}</div>
            <div class="stat-label">未回复</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ avgRating }}</div>
            <div class="stat-label">平均评分</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ replyRate }}%</div>
            <div class="stat-label">回复率</div>
          </div>
        </div>
      </div>

      <!-- 搜索和筛选 -->
      <div class="comment-filter">
        <div class="filter-card">
          <div class="filter-row">
            <div class="filter-item">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索评论内容、顾客姓名"
                prefix-icon="Search"
                @keyup.enter="handleSearch"
              >
                <template #append>
                  <el-button @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </div>
            <div class="filter-item">
              <el-select v-model="ratingFilter" placeholder="评分筛选" @change="handleFilter">
                <el-option label="全部" value="" />
                <el-option label="5星" value="5" />
                <el-option label="4星" value="4" />
                <el-option label="3星" value="3" />
                <el-option label="2星" value="2" />
                <el-option label="1星" value="1" />
              </el-select>
            </div>
            <div class="filter-item">
              <el-select v-model="replyFilter" placeholder="回复状态" @change="handleFilter">
                <el-option label="全部" value="" />
                <el-option label="已回复" value="replied" />
                <el-option label="未回复" value="unreplied" />
              </el-select>
            </div>
          </div>
        </div>
      </div>

      <!-- 评论列表 -->
      <div class="comment-list">
        <div class="list-card">
          <el-table
            :data="filteredComments"
            style="width: 100%"
            border
            stripe
          >
            <el-table-column label="评论信息" min-width="400">
              <template #default="scope">
                <div class="comment-info">
                  <div class="comment-header">
                    <div class="user-info">
                      <span class="user-name">{{ scope.row.user }}</span>
                      <el-rate v-model="scope.row.rating" disabled show-score />
                      <span class="comment-time">{{ scope.row.time }}</span>
                    </div>
                  </div>
                  <div class="comment-content">
                    {{ scope.row.content }}
                  </div>
                  <div v-if="scope.row.reply" class="comment-reply">
                    <div class="reply-header">
                      <span class="reply-label">商家回复：</span>
                    </div>
                    <div class="reply-content">{{ scope.row.reply.content }}</div>
                    <div class="reply-time">{{ scope.row.reply.time }}</div>
                  </div>
                  <div v-if="scope.row.images && scope.row.images.length > 0" class="comment-images">
                    <img 
                      v-for="(image, index) in scope.row.images" 
                      :key="index"
                      :src="image" 
                      alt="评论图片"
                      class="comment-image"
                      @click="previewImage(scope.row.images, index)"
                    />
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="相关商品" min-width="200">
              <template #default="scope">
                <div class="related-dishes">
                  <div 
                    v-for="(dish, index) in scope.row.dishes" 
                    :key="index"
                    class="dish-item"
                  >
                    {{ dish.name }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <div class="comment-actions">
                  <el-button 
                    v-if="!scope.row.reply" 
                    type="primary" 
                    size="small"
                    @click="replyComment(scope.row)"
                  >
                    回复
                  </el-button>
                  <el-button 
                    v-else 
                    type="info" 
                    size="small"
                    @click="editReply(scope.row)"
                  >
                    编辑回复
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small"
                    @click="deleteComment(scope.row.id)"
                  >
                    删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredComments.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 回复对话框 -->
      <el-dialog
        v-model="showReplyDialog"
        :title="editingComment ? '编辑回复' : '回复评论'"
        width="600px"
        destroy-on-close
      >
        <div class="reply-form">
          <div v-if="selectedComment" class="comment-preview">
            <div class="preview-header">
              <span class="preview-label">评论内容：</span>
            </div>
            <div class="preview-content">{{ selectedComment.content }}</div>
            <div class="preview-meta">
              <span class="preview-user">{{ selectedComment.user }}</span>
              <span class="preview-time">{{ selectedComment.time }}</span>
            </div>
          </div>
          <el-form :model="replyForm" label-width="80px">
            <el-form-item label="回复内容" required>
              <el-input
                v-model="replyForm.content"
                type="textarea"
                placeholder="请输入回复内容"
                :rows="4"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
            <el-form-item label="回复类型">
              <el-radio-group v-model="replyForm.type">
                <el-radio value="public">公开回复</el-radio>
                <el-radio value="private">私信回复</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showReplyDialog = false">取消</el-button>
            <el-button type="primary" @click="confirmReply">确认回复</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 图片预览 -->
      <el-image-viewer
        v-if="showImageViewer"
        :url-list="previewImages"
        :initial-index="previewIndex"
        @close="showImageViewer = false"
      />
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { 
  ChatDotRound, Refresh, Search,
  User, Clock, Star, Message 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 评论数据
const comments = ref([])
const searchKeyword = ref('')
const ratingFilter = ref('')
const replyFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 对话框状态
const showReplyDialog = ref(false)
const selectedComment = ref(null)
const editingComment = ref(false)
const replyForm = ref({
  content: '',
  type: 'public'
})

// 图片预览
const showImageViewer = ref(false)
const previewImages = ref([])
const previewIndex = ref(0)

// 计算属性：筛选后的评论
const filteredComments = computed(() => {
  let result = [...comments.value]
  
  // 评分筛选
  if (ratingFilter.value) {
    result = result.filter(comment => comment.rating === parseInt(ratingFilter.value))
  }
  
  // 回复状态筛选
  if (replyFilter.value) {
    if (replyFilter.value === 'replied') {
      result = result.filter(comment => comment.reply)
    } else {
      result = result.filter(comment => !comment.reply)
    }
  }
  
  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(comment => 
      comment.content.toLowerCase().includes(keyword) ||
      comment.user.toLowerCase().includes(keyword)
    )
  }
  
  return result
})

// 评论统计
const totalComments = computed(() => comments.value.length)
const pendingComments = computed(() => comments.value.filter(c => !c.reply).length)
const avgRating = computed(() => {
  if (comments.value.length === 0) return 0
  const sum = comments.value.reduce((total, comment) => total + comment.rating, 0)
  return (sum / comments.value.length).toFixed(1)
})
const replyRate = computed(() => {
  if (comments.value.length === 0) return 0
  const replied = comments.value.filter(c => c.reply).length
  return Math.round((replied / comments.value.length) * 100)
})

// 刷新评论
const refreshComments = () => {
  loadComments()
}

// 加载评论数据
const loadComments = () => {
  // 模拟评论数据
  comments.value = [
    {
      id: 1,
      user: '小明',
      rating: 5,
      time: '2024-01-14 12:30:45',
      content: '味道非常好，服务也很周到，下次还会再来！',
      dishes: ['麻婆豆腐', '回锅肉', '米饭'],
      images: [
        'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80',
        'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80'
      ],
      reply: null
    },
    {
      id: 2,
      user: '小红',
      rating: 4,
      time: '2024-01-14 11:45:22',
      content: '麻婆豆腐很正宗，就是稍微有点辣',
      dishes: ['麻婆豆腐', '米饭'],
      images: [],
      reply: {
        content: '感谢您的反馈，我们会根据您的建议调整辣度，欢迎再次光临！',
        time: '2024-01-14 13:20:15'
      }
    },
    {
      id: 3,
      user: '小李',
      rating: 5,
      time: '2024-01-14 10:30:15',
      content: '水煮鱼做得很入味，鱼肉鲜嫩，推荐！',
      dishes: ['水煮鱼', '米饭'],
      images: [
        'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80'
      ],
      reply: null
    },
    {
      id: 4,
      user: '小张',
      rating: 3,
      time: '2024-01-13 19:20:33',
      content: '辣子鸡味道不错，就是份量有点少',
      dishes: ['辣子鸡', '酸辣土豆丝', '米饭'],
      images: [],
      reply: {
        content: '您好，感谢您的反馈，我们会注意份量问题，给您带来更好的用餐体验！',
        time: '2024-01-13 20:15:47'
      }
    },
    {
      id: 5,
      user: '小王',
      rating: 4,
      time: '2024-01-13 18:15:47',
      content: '毛血旺很正宗，环境也不错',
      dishes: ['毛血旺', '米饭'],
      images: [],
      reply: null
    }
  ]
}

// 搜索评论
const handleSearch = () => {
  currentPage.value = 1
}

// 筛选评论
const handleFilter = () => {
  currentPage.value = 1
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 回复评论
const replyComment = (comment) => {
  selectedComment.value = comment
  replyForm.value = {
    content: '',
    type: 'public'
  }
  editingComment.value = false
  showReplyDialog.value = true
}

// 编辑回复
const editReply = (comment) => {
  selectedComment.value = comment
  replyForm.value = {
    content: comment.reply.content,
    type: 'public'
  }
  editingComment.value = true
  showReplyDialog.value = true
}

// 确认回复
const confirmReply = () => {
  if (!selectedComment.value) return
  
  // 模拟回复评论
  if (editingComment.value) {
    // 编辑现有回复
    selectedComment.value.reply = {
      content: replyForm.value.content,
      time: new Date().toLocaleString()
    }
    ElMessage.success('回复已更新')
  } else {
    // 新增回复
    selectedComment.value.reply = {
      content: replyForm.value.content,
      time: new Date().toLocaleString()
    }
    ElMessage.success('回复成功')
  }
  
  showReplyDialog.value = false
  // 重置表单
  selectedComment.value = null
  replyForm.value = {
    content: '',
    type: 'public'
  }
  editingComment.value = false
}

// 删除评论
const deleteComment = (commentId) => {
  ElMessageBox.confirm('确定要删除这个评论吗？', '删除评论', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = comments.value.findIndex(c => c.id === commentId)
    if (index !== -1) {
      comments.value.splice(index, 1)
      ElMessage.success('评论已删除')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 预览图片
const previewImage = (images, index) => {
  previewImages.value = images
  previewIndex.value = index
  showImageViewer.value = true
}

// 页面加载时初始化
onMounted(() => {
  loadComments()
})
</script>

<style scoped>
.merchant-comment-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
}

.main-content {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-actions {
  display: flex;
  gap: 10px;
}

/* 评论统计样式 */
.comment-stats {
  margin-bottom: 30px;
}

.stats-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 20px;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #e9ecef;
  transform: translateY(-2px);
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

/* 筛选区域样式 */
.comment-filter {
  margin-bottom: 30px;
}

.filter-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.filter-row {
  display: flex;
  gap: 15px;
  align-items: end;
}

.filter-item {
  flex: 1;
}

/* 评论列表样式 */
.comment-list {
  margin-bottom: 30px;
}

.list-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 评论信息样式 */
.comment-info {
  padding: 10px 0;
}

.comment-header {
  margin-bottom: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
  margin-left: auto;
}

.comment-content {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 15px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
}

/* 回复样式 */
.comment-reply {
  margin-top: 15px;
  padding: 15px;
  background: #e6f7ff;
  border-radius: 4px;
  border-left: 4px solid #1890ff;
}

.reply-header {
  margin-bottom: 5px;
}

.reply-label {
  font-size: 13px;
  font-weight: 500;
  color: #1890ff;
}

.reply-content {
  font-size: 14px;
  color: #333;
  line-height: 1.4;
  margin-bottom: 5px;
}

.reply-time {
  font-size: 12px;
  color: #999;
}

/* 评论图片样式 */
.comment-images {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.comment-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.comment-image:hover {
  transform: scale(1.05);
}

/* 相关商品样式 */
.related-dishes {
  padding: 10px 0;
}

.dish-item {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

/* 评论操作样式 */
.comment-actions {
  display: flex;
  gap: 8px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 回复表单样式 */
.reply-form {
  padding: 10px 0;
}

.comment-preview {
  margin-bottom: 20px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
}

.preview-header {
  margin-bottom: 8px;
}

.preview-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.preview-content {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  margin-bottom: 10px;
}

.preview-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 15px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .stats-card {
    flex-direction: column;
  }

  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-item {
    width: 100%;
  }

  .comment-actions {
    flex-direction: column;
    gap: 5px;
  }

  .user-info {
    flex-wrap: wrap;
  }

  .comment-time {
    margin-left: 0;
    margin-top: 5px;
  }
}
</style>