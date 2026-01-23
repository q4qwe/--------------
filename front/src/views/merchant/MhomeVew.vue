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
          <span class="shop-name">{{ shopInfo.name }}</span>
          <el-tag :type="certStatus.type" size="small">{{ certStatus.text }}</el-tag>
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
            <el-select v-model="trendPeriod" class="trend-select">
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
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Shop, Money, ShoppingCart, User, Star, 
  Mug, Ticket, ChatDotRound, Stamp, DataAnalysis,
  Message as MessageIcon
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

const router = useRouter()

// 当前日期
const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 店铺信息
const shopInfo = ref({
  name: '川味小厨',
  id: 'SH001',
  location: '一食堂二楼',
  contact: '13800138000'
})

// 认证状态
const certStatus = ref({
  type: 'success',
  text: '已认证'
})

// 今日数据
const todayStats = ref({
  sales: 2850,
  salesChange: 12.5,
  orders: 45,
  ordersChange: 8.3,
  customers: 38,
  customersChange: 5.6,
  rating: 4.8,
  ratingChange: 0.2
})

// 趋势周期
const trendPeriod = ref('7d')

// 销售图表
let salesChart = null

// 近期订单
const recentOrders = ref([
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
])

// 近期评论
const recentComments = ref([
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
])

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
      salesChart = new Chart(ctx, {
        type: 'line',
        data: {
          labels: ['1月8日', '1月9日', '1月10日', '1月11日', '1月12日', '1月13日', '1月14日'],
          datasets: [{
            label: '销售额',
            data: [2100, 2350, 1980, 2560, 2200, 2680, 2850],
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
              beginAtZero: false,
              min: 1500
            }
          }
        }
      })
    }
  })
}

// 页面加载时初始化
onMounted(() => {
  initSalesChart()
})
</script>

<style scoped>
.merchant-home-page {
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

.shop-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.shop-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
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
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.overview-card:hover,
.trends-card:hover,
.access-card:hover,
.orders-card:hover,
.comments-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #f0f0f0;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.date {
  font-size: 14px;
  color: #999;
}

.trend-select {
  width: 120px;
}

/* 数据概览样式 */
.data-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: background 0.3s ease;
}

.stat-item:hover {
  background: #e9ecef;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.stat-icon.sales {
  background: #409eff;
}

.stat-icon.orders {
  background: #67c23a;
}

.stat-icon.customers {
  background: #e6a23c;
}

.stat-icon.rating {
  background: #f56c6c;
}

.stat-info {
  flex: 1;
}

.stat-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.stat-value {
  margin: 0 0 3px 0;
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.stat-change {
  margin: 0;
  font-size: 12px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

/* 图表容器样式 */
.chart-container {
  height: 300px;
}

.sales-chart {
  width: 100% !important;
  height: 100% !important;
}

/* 快捷操作样式 */
.access-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
}

.access-item:hover {
  background: #e9ecef;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.access-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 15px;
  transition: background 0.3s ease;
}

.access-item:hover .access-icon {
  background: #66b1ff;
}

.access-item h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.access-item p {
  margin: 0;
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

/* 订单列表样式 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.order-item:hover {
  background: #e9ecef;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e9ecef;
}

.order-id {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.order-content {
  margin-bottom: 15px;
}

.order-dishes {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  margin-bottom: 10px;
}

.order-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-time {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.order-amount {
  margin: 0;
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 评论列表样式 */
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-item:hover {
  background: #e9ecef;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
}

.comment-content {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  margin-bottom: 15px;
  padding: 10px;
  background: white;
  border-radius: 4px;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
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

  .data-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .access-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-container {
    height: 250px;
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
    gap: 10px;
  }

  .trend-select {
    width: 100%;
  }
}
</style>

<script>
// 引入 Chart.js 库
import Chart from 'chart.js/auto'
</script>