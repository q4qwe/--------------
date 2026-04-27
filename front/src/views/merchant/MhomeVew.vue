<template>
  <div class="merchant-home-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Shop /></el-icon>
          商家管理中心
        </h1>
        <div class="shop-info">
          <span class="shop-name">{{ shopInfo.name || '加载中...' }}</span>
          <el-tag :type="certStatus.type" size="small">{{ certStatus.text }}</el-tag>
          <el-button type="primary" size="small" icon="Refresh" @click="refreshData">
            刷新数据
          </el-button>
        </div>
      </div>

      <!-- 数据概览卡片 -->
      <div class="data-overview">
        <div class="overview-card">
          <div class="card-header">
            <h3>今日概览</h3>
            <span class="date">{{ currentDate }}</span>
          </div>
          <div class="data-stats">
            <div class="stat-item">
              <div class="stat-icon sales">
                <el-icon><Money /></el-icon>
              </div>
              <div class="stat-info">
                <h4>今日销售额</h4>
                <p class="stat-value">¥{{ todayStats.sales }}</p>
                <p class="stat-change" :class="todayStats.salesChange >= 0 ? 'positive' : 'negative'">
                  {{ todayStats.salesChange >= 0 ? '+' : '' }}{{ todayStats.salesChange }}%
                </p>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon orders">
                <el-icon><ShoppingCart /></el-icon>
              </div>
              <div class="stat-info">
                <h4>今日订单</h4>
                <p class="stat-value">{{ todayStats.orders }}</p>
                <p class="stat-change" :class="todayStats.ordersChange >= 0 ? 'positive' : 'negative'">
                  {{ todayStats.ordersChange >= 0 ? '+' : '' }}{{ todayStats.ordersChange }}%
                </p>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon customers">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <h4>今日顾客</h4>
                <p class="stat-value">{{ todayStats.customers }}</p>
                <p class="stat-change" :class="todayStats.customersChange >= 0 ? 'positive' : 'negative'">
                  {{ todayStats.customersChange >= 0 ? '+' : '' }}{{ todayStats.customersChange }}%
                </p>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon rating">
                <el-icon><Star /></el-icon>
              </div>
              <div class="stat-info">
                <h4>店铺评分</h4>
                <p class="stat-value">{{ todayStats.rating }}</p>
                <p class="stat-change" :class="todayStats.ratingChange >= 0 ? 'positive' : 'negative'">
                  {{ todayStats.ratingChange >= 0 ? '+' : '' }}{{ todayStats.ratingChange }}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 销售趋势图表 -->
      <div class="sales-trends">
        <div class="trends-card">
          <div class="card-header">
            <h3>销售趋势</h3>
            <el-select v-model="trendPeriod" class="trend-select" @change="handleTrendPeriodChange">
              <el-option label="近7天" value="7d" />
              <el-option label="近30天" value="30d" />
              <el-option label="近90天" value="90d" />
            </el-select>
          </div>
          <div class="chart-container">
            <canvas ref="salesChart" class="sales-chart"></canvas>
          </div>
        </div>
      </div>

      <!-- 功能快捷入口 -->
      <div class="quick-access">
        <div class="access-card">
          <div class="card-header">
            <h3>快捷操作</h3>
          </div>
          <div class="access-grid">
            <div class="access-item" @click="navigateTo('/merchant/dish')">
              <div class="access-icon">
                <el-icon><Mug /></el-icon>
              </div>
              <h4>菜品管理</h4>
              <p>添加、编辑、删除菜品</p>
            </div>
            <div class="access-item" @click="navigateTo('/merchant/order')">
              <div class="access-icon">
                <el-icon><Ticket /></el-icon>
              </div>
              <h4>订单管理</h4>
              <p>处理订单、更新状态</p>
            </div>
            <div class="access-item" @click="navigateTo('/merchant/comment')">
              <div class="access-icon">
                <el-icon><ChatDotRound /></el-icon>
              </div>
              <h4>评论管理</h4>
              <p>查看、回复顾客评论</p>
            </div>
            <div class="access-item" @click="navigateTo('/merchant/cert')">
              <div class="access-icon">
                <el-icon><Stamp /></el-icon>
              </div>
              <h4>资质认证</h4>
              <p>提交、更新认证信息</p>
            </div>
            <div class="access-item" @click="navigateTo('/merchant/data')">
              <div class="access-icon">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <h4>数据统计</h4>
              <p>详细销售数据分析</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 近期订单 -->
      <div class="recent-orders">
        <div class="orders-card">
          <div class="card-header">
            <h3>近期订单</h3>
            <el-button type="primary" text @click="navigateTo('/merchant/order')">
              查看全部
            </el-button>
          </div>
          <div class="orders-list">
            <div class="order-item" v-for="order in recentOrders" :key="order.id">
              <div class="order-header">
                <span class="order-id">订单号: {{ order.id }}</span>
                <el-tag :type="order.status.type" size="small">{{ order.status.text }}</el-tag>
              </div>
              <div class="order-content">
                <div class="order-dishes">
                  <span v-for="(dish, index) in order.dishes" :key="index">
                    {{ dish.name }} × {{ dish.quantity }}{{ index < order.dishes.length - 1 ? '，' : '' }}
                  </span>
                </div>
                <div class="order-info">
                  <p class="order-time">{{ order.time }}</p>
                  <p class="order-amount">¥{{ order.amount }}</p>
                </div>
              </div>
              <div class="order-actions">
                <el-button 
                  v-if="order.status.text === '待处理'" 
                  type="primary" 
                  size="small"
                  @click="handleOrder(order.id)"
                >
                  处理订单
                </el-button>
                <el-button 
                  v-else-if="order.status.text === '待配送'" 
                  type="success" 
                  size="small"
                  @click="assignDelivery(order.id)"
                >
                  分配配送
                </el-button>
                <el-button 
                  v-else 
                  type="info" 
                  size="small"
                  @click="viewOrderDetail(order.id)"
                >
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 顾客评论 -->
      <div class="customer-comments">
        <div class="comments-card">
          <div class="card-header">
            <h3>顾客评论</h3>
            <el-button type="primary" text @click="navigateTo('/merchant/comment')">
              查看全部
            </el-button>
          </div>
          <div class="comments-list">
            <div class="comment-item" v-for="comment in recentComments" :key="comment.id">
              <div class="comment-header">
                <div class="user-info">
                  <span class="user-name">{{ comment.user }}</span>
                  <el-rate v-model="comment.rating" disabled :max="5" show-score />
                </div>
                <span class="comment-time">{{ comment.time }}</span>
              </div>
              <div class="comment-content">
                {{ comment.content }}
              </div>
              <div class="comment-actions">
                <el-button 
                  v-if="!comment.replied" 
                  type="primary" 
                  size="small"
                  @click="replyComment(comment.id)"
                >
                  回复
                </el-button>
                <el-button 
                  v-else 
                  type="info" 
                  size="small"
                  disabled
                >
                  已回复
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-main>
    
    <!-- AI小助手 -->
    <div class="ai-assistant" @click="toggleAssistant">
      <el-icon class="ai-icon"><ChatLineRound /></el-icon>
    </div>
    
    <!-- AI助手对话框 -->
    <el-drawer
      v-model="assistantVisible"
      title="AI智能助手"
      direction="rtl"
      size="30%"
    >
      <div class="ai-chat">
        <div class="chat-messages">
          <div
            v-for="(message, index) in chatMessages"
            :key="index"
            :class="['message', message.type === 'user' ? 'user-message' : 'ai-message']"
          >
            <div class="message-content">{{ message.content }}</div>
          </div>
        </div>
        <div class="chat-input">
          <el-input
            v-model="aiInput"
            placeholder="输入您的问题..."
            @keyup.enter="sendMessage"
            clearable
          />
          <el-button type="primary" @click="sendMessage">发送</el-button>
        </div>
      </div>
    </el-drawer>
    
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Shop, Money, ShoppingCart, User, Star, 
  Mug, Ticket, ChatDotRound, Stamp, DataAnalysis,
  Message as MessageIcon, ChatLineRound, Refresh
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { request } from '@/api/common-api'
import { merchantApi } from '@/api/user/merchant-api'

const router = useRouter()

// 加载状态
const loading = ref(false)

// 当前日期
const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 店铺信息
const shopInfo = ref({
  name: '',
  id: '',
  location: '',
  contact: ''
})

// 认证状态
const certStatus = ref({
  type: 'info',
  text: '加载中...'
})

// 今日数据
const todayStats = ref({
  sales: 0,
  salesChange: 0,
  orders: 0,
  ordersChange: 0,
  customers: 0,
  customersChange: 0,
  rating: 0,
  ratingChange: 0
})

// 趋势周期
const trendPeriod = ref('7d')

// 销售图表
let salesChart = null

// 近期订单
const recentOrders = ref([])

// 近期评论
const recentComments = ref([])

// 销售趋势数据
const salesTrendData = ref({
  labels: [],
  data: []
})

// AI小助手相关数据
const assistantVisible = ref(false)
const aiInput = ref('')
const chatMessages = ref([
  { type: 'ai', content: '你好！我是商家管理中心的AI助手，有什么可以帮助你的吗？' }
])

// 切换AI助手显示
const toggleAssistant = () => {
  assistantVisible.value = !assistantVisible.value
}

// 发送消息给AI
const sendMessage = () => {
  if (!aiInput.value.trim()) return
  
  // 添加用户消息
  chatMessages.value.push({ type: 'user', content: aiInput.value })
  
  // 模拟AI响应
  setTimeout(() => {
    let response = ''
    const input = aiInput.value.toLowerCase()
    
    // 销售数据相关问题
    if (input.includes('销售额') || input.includes('销售')) {
      response = `今日销售额为¥${todayStats.value.sales.toFixed(2)}，较昨日${todayStats.value.salesChange >= 0 ? '增长' : '下降'}了${Math.abs(todayStats.value.salesChange).toFixed(1)}%。`
    } else if (input.includes('订单') || input.includes('订单量')) {
      response = `今日订单量为${todayStats.value.orders}单，较昨日${todayStats.value.ordersChange >= 0 ? '增长' : '下降'}了${Math.abs(todayStats.value.ordersChange).toFixed(1)}%。近期共有${recentOrders.value.length}个订单，其中待处理${recentOrders.value.filter(o => o.status?.text === '待处理').length}个，待配送${recentOrders.value.filter(o => o.status?.text === '待配送').length}个。`
    } else if (input.includes('顾客') || input.includes('客流量')) {
      response = `今日顾客数为${todayStats.value.customers}人，较昨日${todayStats.value.customersChange >= 0 ? '增长' : '下降'}了${Math.abs(todayStats.value.customersChange).toFixed(1)}%。`
    } else if (input.includes('评分') || input.includes('口碑')) {
      response = `店铺当前评分为${todayStats.value.rating.toFixed(1)}分，较昨日${todayStats.value.ratingChange >= 0 ? '上升' : '下降'}了${Math.abs(todayStats.value.ratingChange).toFixed(1)}分。`
    }
    
    // 订单相关问题
    else if (input.includes('待处理')) {
      const pendingOrders = recentOrders.value.filter(o => o.status?.text === '待处理')
      response = `当前有${pendingOrders.length}个待处理订单，建议及时处理以提高顾客满意度。`
    } else if (input.includes('待配送')) {
      const deliveryOrders = recentOrders.value.filter(o => o.status?.text === '待配送')
      response = `当前有${deliveryOrders.length}个待配送订单，建议尽快安排配送以确保餐品新鲜。`
    }
    
    // 评论相关问题
    else if (input.includes('评论') || input.includes('反馈')) {
      const unrepliedComments = recentComments.value.filter(c => !c.replied)
      response = `近期共有${recentComments.value.length}条评论，其中未回复${unrepliedComments.length}条。建议及时回复顾客评论，以提升店铺口碑。`
    }
    
    // 店铺信息相关问题
    else if (input.includes('店铺') || input.includes('信息')) {
      response = `店铺名称：${shopInfo.value.name || '加载中'}，位置：${shopInfo.value.location || '加载中'}，联系电话：${shopInfo.value.contact || '加载中'}。`
    }
    
    // 销售趋势相关问题
    else if (input.includes('趋势') || input.includes('销售趋势')) {
      if (salesTrendData.value.data.length > 0) {
        const latestSales = salesTrendData.value.data[salesTrendData.value.data.length - 1]
        const previousSales = salesTrendData.value.data[salesTrendData.value.data.length - 2] || 0
        const change = ((latestSales - previousSales) / previousSales * 100).toFixed(1)
        response = `根据${trendPeriod.value === '7d' ? '近7天' : trendPeriod.value === '30d' ? '近30天' : '近90天'}的销售趋势，最新销售额为¥${latestSales.toFixed(2)}，较前一天${change >= 0 ? '增长' : '下降'}了${Math.abs(change)}%。`
      } else {
        response = '销售趋势数据正在加载中，请稍后再试。'
      }
    }
    
    // 业务建议
    else if (input.includes('建议') || input.includes('优化')) {
      let suggestions = []
      if (todayStats.value.rating < 4.5) {
        suggestions.push('提高菜品质量和服务水平，以提升店铺评分')
      }
      if (recentComments.value.filter(c => !c.replied).length > 0) {
        suggestions.push('及时回复顾客评论，增强与顾客的互动')
      }
      if (todayStats.value.salesChange < 0) {
        suggestions.push('考虑推出促销活动，吸引更多顾客')
      }
      if (suggestions.length > 0) {
        response = '根据当前数据，建议你：' + suggestions.join('；') + '。'
      } else {
        response = '当前业务运营良好，继续保持现有策略，建议关注销售趋势变化，及时调整经营策略。'
      }
    }
    
    // 帮助信息
    else if (input.includes('帮助') || input.includes('功能')) {
      response = '我可以帮你查询销售数据、订单信息、顾客反馈等，还可以提供业务建议。你可以问我："今天销售额是多少？"、"有多少待处理订单？"、"如何提高店铺评分？"等问题。'
    }
    
    // 其他问题
    else {
      response = '感谢你的咨询，我会尽快为你解答！如果你有关于销售、订单、顾客或店铺运营的问题，都可以问我哦。'
    }
    
    chatMessages.value.push({ type: 'ai', content: response })
  }, 1000)
  
  aiInput.value = ''
}

// 获取店铺信息
const fetchShopInfo = async () => {
  try {
    const response = await request({
      url: '/merchant/info',
      method: 'GET'
    })
    shopInfo.value = response.data
    certStatus.value = {
      type: response.data.certified ? 'success' : 'warning',
      text: response.data.certified ? '已认证' : '未认证'
    }
  } catch (error) {
    console.error('获取店铺信息失败:', error)
    // 使用模拟数据
    shopInfo.value = {
      name: '川味小厨',
      id: 'SH001',
      location: '一食堂二楼',
      contact: '13800138000',
      certified: true
    }
    certStatus.value = {
      type: 'success',
      text: '已认证'
    }
  }
}

// 获取今日数据
const fetchTodayStats = async () => {
  try {
    const response = await request({
      url: '/merchant/stats/today',
      method: 'GET'
    })
    todayStats.value = response.data
  } catch (error) {
    console.error('获取今日数据失败:', error)
    // 使用模拟数据
    todayStats.value = {
      sales: 2850,
      salesChange: 12.5,
      orders: 45,
      ordersChange: 8.3,
      customers: 38,
      customersChange: 5.6,
      rating: 4.8,
      ratingChange: 0.2
    }
  }
}

// 获取近期订单
const fetchRecentOrders = async () => {
  try {
    const response = await request({
      url: '/order/recent',
      method: 'GET',
      params: { limit: 3 }
    })
    recentOrders.value = response.data
  } catch (error) {
    console.error('获取近期订单失败:', error)
    // 使用模拟数据
    recentOrders.value = [
      {
        id: 'ORD20240114001',
        time: '今天 12:30',
        amount: 88,
        status: { type: 'warning', text: '待处理' },
        dishes: [
          { name: '麻婆豆腐', quantity: 1 },
          { name: '回锅肉', quantity: 1 },
          { name: '米饭', quantity: 2 }
        ]
      },
      {
        id: 'ORD20240114002',
        time: '今天 11:45',
        amount: 128,
        status: { type: 'info', text: '待配送' },
        dishes: [
          { name: '水煮鱼', quantity: 1 },
          { name: '宫保鸡丁', quantity: 1 },
          { name: '米饭', quantity: 2 }
        ]
      },
      {
        id: 'ORD20240114003',
        time: '今天 10:30',
        amount: 68,
        status: { type: 'success', text: '已完成' },
        dishes: [
          { name: '鱼香肉丝', quantity: 1 },
          { name: '米饭', quantity: 1 }
        ]
      }
    ]
  }
}

// 获取近期评论
const fetchRecentComments = async () => {
  try {
    const response = await request({
      url: '/comment/recent',
      method: 'GET',
      params: { limit: 3 }
    })
    recentComments.value = response.data
  } catch (error) {
    console.error('获取近期评论失败:', error)
    // 使用模拟数据
    recentComments.value = [
      {
        id: 'COM001',
        user: '小明',
        rating: 5,
        time: '昨天 18:30',
        content: '味道非常好，服务也很周到，下次还会再来！',
        replied: false
      },
      {
        id: 'COM002',
        user: '小红',
        rating: 4,
        time: '昨天 12:45',
        content: '麻婆豆腐很正宗，就是稍微有点辣',
        replied: true
      },
      {
        id: 'COM003',
        user: '小李',
        rating: 5,
        time: '前天 19:20',
        content: '水煮鱼做得很入味，鱼肉鲜嫩，推荐！',
        replied: false
      }
    ]
  }
}

// 获取销售趋势
const fetchSalesTrend = async () => {
  try {
    const response = await request({
      url: '/merchant/stats/sales',
      method: 'GET',
      params: { period: trendPeriod.value }
    })
    salesTrendData.value = response.data
    initSalesChart()
  } catch (error) {
    console.error('获取销售趋势失败:', error)
    // 使用模拟数据
    const days = trendPeriod.value === '7d' ? 7 : trendPeriod.value === '30d' ? 30 : 90
    const labels = []
    const data = []
    const today = new Date()
    
    for (let i = days - 1; i >= 0; i--) {
      const date = new Date(today)
      date.setDate(date.getDate() - i)
      labels.push(`${date.getMonth() + 1}月${date.getDate()}日`)
      data.push(Math.floor(Math.random() * 1000) + 2000)
    }
    
    salesTrendData.value = { labels, data }
    initSalesChart()
  }
}

// 监听趋势周期变化
const handleTrendPeriodChange = () => {
  fetchSalesTrend()
}

// 刷新数据
const refreshData = async () => {
  loading.value = true
  try {
    await Promise.all([
      fetchShopInfo(),
      fetchTodayStats(),
      fetchRecentOrders(),
      fetchRecentComments(),
      fetchSalesTrend()
    ])
    ElMessage.success('数据已更新')
  } finally {
    loading.value = false
  }
}

// 定时刷新数据
const setupAutoRefresh = () => {
  // 每5分钟自动刷新一次数据
  setInterval(() => {
    refreshData()
  }, 5 * 60 * 1000)
}

// 导航方法
const navigateTo = (path) => {
  router.push(path)
}

// 处理订单
const handleOrder = (orderId) => {
  // 这里可以添加处理订单的逻辑
  ElMessage.success(`订单 ${orderId} 已处理`)
}

// 分配配送
const assignDelivery = (orderId) => {
  // 这里可以添加分配配送的逻辑
  ElMessage.success(`订单 ${orderId} 已分配配送`)
}

// 查看订单详情
const viewOrderDetail = (orderId) => {
  // 这里可以添加查看订单详情的逻辑
  ElMessage.info(`查看订单 ${orderId} 详情`)
}

// 回复评论
const replyComment = (commentId) => {
  // 这里可以添加回复评论的逻辑
  ElMessage.success(`回复评论 ${commentId}`)
}

// 初始化销售图表
const initSalesChart = () => {
  nextTick(() => {
    if (document.querySelector('.sales-chart')) {
      const ctx = document.querySelector('.sales-chart').getContext('2d')
      
      // 销毁现有图表
      if (salesChart) {
        salesChart.destroy()
      }
      
      salesChart = new Chart(ctx, {
        type: 'line',
        data: {
          labels: salesTrendData.value.labels.length > 0 ? salesTrendData.value.labels : ['1月8日', '1月9日', '1月10日', '1月11日', '1月12日', '1月13日', '1月14日'],
          datasets: [{
            label: '销售额',
            data: salesTrendData.value.data.length > 0 ? salesTrendData.value.data : [2100, 2350, 1980, 2560, 2200, 2680, 2850],
            borderColor: '#409eff',
            backgroundColor: 'rgba(64, 158, 255, 0.1)',
            tension: 0.4,
            fill: true
          }]
        },
        options: {
          responsive: true,
          plugins: {
            legend: {
              display: false
            }
          },
          scales: {
            y: {
              beginAtZero: true
            }
          }
        }
      })
    }
  })
}

// 页面加载时初始化
onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([
      fetchShopInfo(),
      fetchTodayStats(),
      fetchRecentOrders(),
      fetchRecentComments(),
      fetchSalesTrend()
    ])
    // 启用定时刷新
    setupAutoRefresh()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.merchant-home-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f4f8, #e2e8f0);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title .el-icon {
  font-size: 32px;
  color: #409eff;
}

.shop-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.shop-name {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.data-overview,
.sales-trends,
.quick-access,
.recent-orders,
.customer-comments {
  margin-bottom: 30px;
}

.overview-card,
.trends-card,
.access-card,
.orders-card,
.comments-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
}

.overview-card:hover,
.trends-card:hover,
.access-card:hover,
.orders-card:hover,
.comments-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: #409eff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f1f5f9;
}

.card-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.date {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.trend-select {
  width: 140px;
  border-radius: 8px;
}

.trend-select .el-select__wrapper {
  border-radius: 8px;
}

.shop-info .el-button {
  border-radius: 8px;
  font-weight: 500;
}

.shop-info .el-tag {
  font-size: 14px;
  padding: 4px 12px;
  border-radius: 16px;
}

/* 数据概览样式 */
.data-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
}

.stat-item:hover {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.stat-item:hover .stat-icon {
  transform: scale(1.05);
}

.stat-icon.sales {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.stat-icon.orders {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.stat-icon.customers {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.stat-icon.rating {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.stat-info {
  flex: 1;
}

.stat-info h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  margin: 0 0 4px 0;
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-change {
  margin: 0;
  font-size: 13px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

.stat-change.positive::before {
  content: '↑';
  font-size: 12px;
}

.stat-change.negative::before {
  content: '↓';
  font-size: 12px;
}

/* 图表容器样式 */
.chart-container {
  height: 350px;
  position: relative;
  background: #f8fafc;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.sales-chart {
  width: 100% !important;
  height: 100% !important;
}

/* 快捷操作样式 */
.access-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
}

.access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
  border: 1px solid #e2e8f0;
  position: relative;
  overflow: hidden;
}

.access-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.access-item:hover {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: #409eff;
}

.access-item:hover::before {
  transform: scaleX(1);
}

.access-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 20px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.access-item:hover .access-icon {
  background: linear-gradient(135deg, #66b1ff, #409eff);
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.access-item h4 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  z-index: 1;
  position: relative;
}

.access-item p {
  margin: 0;
  font-size: 14px;
  color: #64748b;
  line-height: 1.5;
  z-index: 1;
  position: relative;
}

/* 订单列表样式 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
  position: relative;
  overflow: hidden;
}

.order-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, #409eff, #66b1ff);
  border-radius: 12px 0 0 12px;
}

.order-item:hover {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #409eff;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
}

.order-id {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.order-content {
  margin-bottom: 20px;
}

.order-dishes {
  font-size: 14px;
  color: #64748b;
  line-height: 1.5;
  margin-bottom: 12px;
  padding: 12px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.order-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-time {
  margin: 0;
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
}

.order-amount {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.order-actions .el-button {
  border-radius: 8px;
  font-weight: 500;
}

/* 评论列表样式 */
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
  position: relative;
  overflow: hidden;
}

.comment-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, #67c23a, #85ce61);
  border-radius: 12px 0 0 12px;
}

.comment-item:hover {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #67c23a;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.comment-time {
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
}

.comment-content {
  font-size: 14px;
  color: #64748b;
  line-height: 1.5;
  margin-bottom: 20px;
  padding: 16px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  position: relative;
}

.comment-content::before {
  content: '';
  position: absolute;
  top: -8px;
  left: 20px;
  width: 0;
  height: 0;
  border-left: 8px solid transparent;
  border-right: 8px solid transparent;
  border-bottom: 8px solid white;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
}

.comment-actions .el-button {
  border-radius: 8px;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 15px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
  }

  .page-title {
    font-size: 24px;
  }

  .page-title .el-icon {
    font-size: 28px;
  }

  .data-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .access-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .chart-container {
    height: 300px;
    padding: 16px;
  }

  .stat-item {
    padding: 16px;
    gap: 16px;
  }

  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }

  .stat-value {
    font-size: 20px;
  }

  .access-item {
    padding: 20px;
  }

  .access-icon {
    width: 60px;
    height: 60px;
    font-size: 24px;
    margin-bottom: 16px;
  }

  .access-item h4 {
    font-size: 16px;
  }

  .order-item,
  .comment-item {
    padding: 16px;
  }
}

@media (max-width: 480px) {
  .data-stats {
    grid-template-columns: 1fr;
  }

  .access-grid {
    grid-template-columns: 1fr;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .trend-select {
    width: 100%;
  }

  .shop-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .order-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .order-actions .el-button {
    width: 100%;
  }
}

/* AI助手样式 */
.ai-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  z-index: 1000;
  border: 3px solid white;
}

.ai-assistant:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4);
}

.ai-icon {
  font-size: 24px;
  color: white;
}

.ai-chat {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.message {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 18px;
  word-wrap: break-word;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.user-message {
  align-self: flex-end;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-message {
  align-self: flex-start;
  background: #f8f9fa;
  color: #333;
  border-bottom-left-radius: 4px;
  border: 1px solid #e0e0e0;
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-top: 1px solid #e0e0e0;
  margin-top: 10px;
}

.chat-input .el-input {
  flex: 1;
}

.chat-input .el-button {
  border-radius: 8px;
  font-weight: 500;
}

/* 加载状态样式 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-content {
  text-align: center;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.loading-spinner {
  font-size: 32px;
  color: #409eff;
  margin-bottom: 12px;
}

.loading-text {
  font-size: 16px;
  color: #64748b;
  font-weight: 500;
}
</style>

<script>
// 引入 Chart.js 库
import Chart from 'chart.js/auto'
</script>