<template>
  <div class="student-message-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Bell /></el-icon>
          消息中心
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="markAllAsRead">
            <el-icon><Reading /></el-icon>
            全部已读
          </el-button>
          <el-button type="danger" size="small" @click="deleteAllMessages">
            <el-icon><Delete /></el-icon>
            清空消息
          </el-button>
        </div>
      </div>

      <!-- 消息内容 -->
      <div class="message-content">
        <!-- 左侧消息分类 -->
        <div class="message-sidebar">
          <el-menu
            :default-active="activeCategory"
            class="message-menu"
            @select="handleCategoryChange"
          >
            <el-menu-item index="all">
              <el-icon><Bell /></el-icon>
              <span>全部消息</span>
              <span v-if="unreadCount > 0" class="unread-badge">{{ unreadCount }}</span>
            </el-menu-item>
            <el-menu-item index="order">
              <el-icon><Document /></el-icon>
              <span>订单通知</span>
              <span v-if="getUnreadCount('order') > 0" class="unread-badge">{{ getUnreadCount('order') }}</span>
            </el-menu-item>
            <el-menu-item index="activity">
              <el-icon><Promotion /></el-icon>
              <span>活动通知</span>
              <span v-if="getUnreadCount('activity') > 0" class="unread-badge">{{ getUnreadCount('activity') }}</span>
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Warning /></el-icon>
              <span>系统通知</span>
              <span v-if="getUnreadCount('system') > 0" class="unread-badge">{{ getUnreadCount('system') }}</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 右侧消息列表 -->
        <div class="message-main">
          <!-- 消息列表 -->
          <div class="message-list">
            <div v-if="loading" class="loading">
              <el-skeleton :rows="5" animated />
            </div>
            <div v-else-if="filteredMessages.length === 0" class="empty-messages">
              <el-empty description="暂无消息" />
            </div>
            <div v-else class="message-item" 
                 v-for="message in filteredMessages" 
                 :key="message.id"
                 :class="{ 'unread': !message.isRead }"
                 @click="selectMessage(message)">
              <div class="message-header">
                <div class="message-type-icon" :class="message.type">
                  <el-icon>
                    <component :is="getMessageIcon(message.type)" />
                  </el-icon>
                </div>
                <div class="message-info">
                  <div class="message-title">{{ message.title }}</div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <div v-if="!message.isRead" class="unread-dot"></div>
              </div>
              <div class="message-preview">{{ message.content }}</div>
            </div>
          </div>
        </div>

        <!-- 消息详情面板 -->
        <div class="message-detail" v-if="selectedMessage">
          <div class="detail-header">
            <h3 class="detail-title">{{ selectedMessage.title }}</h3>
            <div class="detail-actions">
              <el-button type="text" @click="closeDetail">
                <el-icon><Close /></el-icon>
                关闭
              </el-button>
            </div>
          </div>
          <div class="detail-content">
            <div class="detail-meta">
              <span class="detail-type">{{ getMessageTypeText(selectedMessage.type) }}</span>
              <span class="detail-time">{{ formatTime(selectedMessage.createdAt) }}</span>
            </div>
            <div class="detail-body">
              {{ selectedMessage.content }}
            </div>
            <div class="detail-actions">
              <el-button v-if="selectedMessage.action" type="primary" @click="handleAction(selectedMessage.action)">
                <el-icon><ArrowRight /></el-icon>
                {{ selectedMessage.action.text }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Bell, Reading, Delete, Document, Promotion, Warning, 
  Close, ArrowRight, RefreshRight, ChatDotRound 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

const router = useRouter()

// 活跃分类
const activeCategory = ref('all')
// 加载状态
const loading = ref(false)
// 消息列表
const messages = ref([])
// 选中的消息
const selectedMessage = ref(null)
// 未读消息总数
const unreadCount = ref(0)

// 模拟消息数据
const mockMessages = [
  {
    id: 1,
    title: '订单状态更新',
    content: '您的订单 #20260114123456 已发货，预计30分钟后送达，请保持电话畅通。',
    type: 'order',
    isRead: false,
    createdAt: new Date(),
    action: {
      type: 'viewOrder',
      text: '查看订单',
      params: { orderId: 1 }
    }
  },
  {
    id: 2,
    title: '新活动通知',
    content: '校园美食节将于本周五举办，参与活动即可获得丰厚奖励，点击查看详情。',
    type: 'activity',
    isRead: false,
    createdAt: new Date(Date.now() - 3600000),
    action: {
      type: 'viewActivity',
      text: '查看活动',
      params: { activityId: 1 }
    }
  },
  {
    id: 3,
    title: '系统公告',
    content: '平台将于本周日凌晨2:00-4:00进行系统维护，期间部分功能可能受限，敬请谅解。',
    type: 'system',
    isRead: false,
    createdAt: new Date(Date.now() - 7200000)
  },
  {
    id: 4,
    title: '订单已完成',
    content: '您的订单 #20260114123457 已完成，感谢您的使用，期待再次为您服务。',
    type: 'order',
    isRead: true,
    createdAt: new Date(Date.now() - 86400000)
  },
  {
    id: 5,
    title: '积分到账通知',
    content: '您的账户已到账15积分，可用于兑换优惠券或参与活动。',
    type: 'activity',
    isRead: true,
    createdAt: new Date(Date.now() - 172800000)
  }
]

// 过滤后的消息
const filteredMessages = computed(() => {
  if (activeCategory.value === 'all') {
    return messages.value
  }
  return messages.value.filter(message => message.type === activeCategory.value)
})

// 计算未读消息数量
const calculateUnreadCount = () => {
  unreadCount.value = messages.value.filter(message => !message.isRead).length
}

// 获取特定分类的未读消息数量
const getUnreadCount = (type) => {
  return messages.value.filter(message => message.type === type && !message.isRead).length
}

// 获取消息图标
const getMessageIcon = (type) => {
  const icons = {
    order: Document,
    activity: Promotion,
    system: Warning
  }
  return icons[type] || Bell
}

// 获取消息类型文本
const getMessageTypeText = (type) => {
  const typeMap = {
    order: '订单通知',
    activity: '活动通知',
    system: '系统通知'
  }
  return typeMap[type] || '未知类型'
}

// 处理分类变化
const handleCategoryChange = (category) => {
  activeCategory.value = category
  loadMessages()
}

// 加载消息
const loadMessages = () => {
  loading.value = true
  // 实际应从API获取消息列表
  setTimeout(() => {
    messages.value = mockMessages
    calculateUnreadCount()
    loading.value = false
  }, 500)
}

// 选择消息
const selectMessage = (message) => {
  selectedMessage.value = message
  // 标记为已读
  if (!message.isRead) {
    message.isRead = true
    calculateUnreadCount()
  }
}

// 关闭详情
const closeDetail = () => {
  selectedMessage.value = null
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  // 1分钟内显示"刚刚"
  if (diff < 60000) {
    return '刚刚'
  }
  // 1小时内显示"XX分钟前"
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  }
  // 24小时内显示"XX小时前"
  if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  }
  // 7天内显示"XX天前"
  if (diff < 604800000) {
    return `${Math.floor(diff / 86400000)}天前`
  }
  // 超过7天显示完整日期
  return date.toLocaleString('zh-CN')
}

// 标记全部已读
const markAllAsRead = () => {
  messages.value.forEach(message => {
    message.isRead = true
  })
  calculateUnreadCount()
  ElMessage.success('已全部标记为已读')
}

// 删除所有消息
const deleteAllMessages = () => {
  ElMessageBox.confirm('确定要清空所有消息吗？', '清空消息', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    messages.value = []
    calculateUnreadCount()
    ElMessage.success('消息已清空')
  }).catch(() => {
    // 取消清空
  })
}

// 处理消息操作
const handleAction = (action) => {
  switch (action.type) {
    case 'viewOrder':
      ElMessage.success('跳转到订单详情')
      router.push(`/student/order?orderId=${action.params.orderId}`)
      break
    case 'viewActivity':
      ElMessage.success('跳转到活动详情')
      router.push(`/student/activity/${action.params.activityId}`)
      break
    default:
      ElMessage.info('执行操作：' + action.type)
  }
}

// 模拟实时消息推送
let messageInterval
const simulateMessagePush = () => {
  messageInterval = setInterval(() => {
    // 每10秒推送一条模拟消息
    const newMessage = {
      id: messages.value.length + 1,
      title: '新消息推送',
      content: '这是一条模拟的实时消息推送，实际项目中会通过WebSocket实现。',
      type: ['order', 'activity', 'system'][Math.floor(Math.random() * 3)],
      isRead: false,
      createdAt: new Date()
    }
    messages.value.unshift(newMessage)
    calculateUnreadCount()
    ElMessage({
      message: '收到新消息',
      type: 'info',
      duration: 3000
    })
  }, 10000)
}

// 初始化
onMounted(() => {
  loadMessages()
  simulateMessagePush()
})

// 组件卸载
onUnmounted(() => {
  if (messageInterval) {
    clearInterval(messageInterval)
  }
})
</script>

<style scoped>
.student-message-page {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.page-actions {
  display: flex;
  gap: 10px;
}

/* 消息内容 */
.message-content {
  display: grid;
  grid-template-columns: 240px 1fr 1fr;
  gap: 30px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
}

@media (max-width: 1200px) {
  .message-content {
    grid-template-columns: 200px 1fr;
  }
  
  .message-detail {
    display: none;
  }
}

@media (max-width: 768px) {
  .message-content {
    grid-template-columns: 1fr;
  }
  
  .message-sidebar {
    display: none;
  }
}

/* 消息侧边栏 */
.message-sidebar {
  background-color: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
}

.message-menu {
  border: none;
  background-color: transparent;
}

/* 消息列表 */
.message-list {
  height: calc(100vh - 250px);
  overflow-y: auto;
  padding-right: 10px;
}

.message-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
  border-radius: 8px;
  margin-bottom: 8px;
}

.message-item:hover {
  background-color: #f5f7fa;
}

.message-item.unread {
  background-color: #f0f9ff;
  border-left: 4px solid #409eff;
}

.message-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
}

.message-type-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.message-type-icon.order {
  background-color: #409eff;
}

.message-type-icon.activity {
  background-color: #67c23a;
}

.message-type-icon.system {
  background-color: #e6a23c;
}

.message-info {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-time {
  font-size: 12px;
  color: #909399;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
  margin-top: 8px;
}

.message-preview {
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 消息详情 */
.message-detail {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  overflow-y: auto;
  height: calc(100vh - 250px);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.detail-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.detail-actions {
  display: flex;
  gap: 10px;
}

.detail-content {
  color: #606266;
}

.detail-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  font-size: 14px;
}

.detail-type {
  color: #409eff;
  font-weight: 500;
}

.detail-time {
  color: #909399;
}

.detail-body {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 20px;
}

/* 未读徽章 */
.unread-badge {
  background-color: #f56c6c;
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
  margin-left: 8px;
}

/* 加载状态 */
.loading {
  padding: 20px;
}

/* 空消息 */
.empty-messages {
  padding: 40px;
  text-align: center;
}
</style>