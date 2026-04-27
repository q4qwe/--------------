<template>
  <div class="admin-home">
    <AppHeader />
    <el-main class="main-content">
      <div class="admin-header">
        <h2>管理员控制台</h2>
        <p>欢迎回来，管理员！</p>
      </div>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stats-card">
        <div class="stats-icon users-icon"></div>
        <div class="stats-info">
          <h3>{{ userCount }}</h3>
          <p>学生用户</p>
        </div>
      </div>
      <div class="stats-card">
        <div class="stats-icon merchants-icon"></div>
        <div class="stats-info">
          <h3>{{ merchantCount }}</h3>
          <p>商家数量</p>
        </div>
      </div>
      <div class="stats-card">
        <div class="stats-icon orders-icon"></div>
        <div class="stats-info">
          <h3>{{ todayOrders }}</h3>
          <p>今日订单</p>
        </div>
      </div>
      <div class="stats-card">
        <div class="stats-icon sales-icon"></div>
        <div class="stats-info">
          <h3>¥{{ todaySales }}</h3>
          <p>今日销售额</p>
        </div>
      </div>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-section">
      <div class="chart-container">
        <h3>近7日订单趋势</h3>
        <div ref="orderChartRef" class="chart"></div>
      </div>
      <div class="chart-container">
        <h3>商家销量排行</h3>
        <div ref="merchantChartRef" class="chart"></div>
      </div>
    </div>
    
    <!-- 最近操作 -->
    <div class="recent-activities">
      <h3>最近操作</h3>
      <div class="activity-list">
        <div v-for="(activity, index) in recentActivities" :key="index" class="activity-item">
          <div class="activity-time">{{ activity.time }}</div>
          <div class="activity-content">{{ activity.content }}</div>
        </div>
      </div>
    </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { adminApi } from '@/api/user/admin-api.js'

// 统计数据
const userCount = ref(1258)
const merchantCount = ref(42)
const todayOrders = ref(356)
const todaySales = ref(12850)
const loading = ref(false)

// 图表引用
const orderChartRef = ref(null)
const merchantChartRef = ref(null)

// 最近操作
const recentActivities = ref([
  { time: '2024-01-14 15:30', content: '审核通过了商家 "美味小厨" 的认证申请' },
  { time: '2024-01-14 14:20', content: '删除了学生用户 "张三" 的账号' },
  { time: '2024-01-14 13:15', content: '更新了活动 "新年优惠" 的信息' },
  { time: '2024-01-14 12:00', content: '发布了新的校园活动' },
  { time: '2024-01-14 10:45', content: '处理了商家 "快乐餐厅" 的投诉' }
])

// 初始化图表
onMounted(() => {
  initOrderChart()
  initMerchantChart()
  loadSystemStats()
})

// 加载系统统计数据
const loadSystemStats = async () => {
  loading.value = true
  try {
    const response = await adminApi.getSystemStats()
    if (response.data.success) {
      const stats = response.data.data
      userCount.value = stats.studentCount || 0
      merchantCount.value = stats.merchantCount || 0
      todayOrders.value = stats.todayOrderCount || 0
      todaySales.value = stats.todaySalesAmount || 0
    }
  } catch (error) {
    console.error('获取系统统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 初始化订单趋势图
function initOrderChart() {
  const chart = echarts.init(orderChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月8日', '1月9日', '1月10日', '1月11日', '1月12日', '1月13日', '1月14日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '订单数',
        type: 'line',
        stack: 'Total',
        data: [280, 320, 350, 310, 330, 340, 356],
        areaStyle: {
          color: 'rgba(100, 149, 237, 0.2)'
        },
        lineStyle: {
          color: '#6495ED'
        }
      }
    ]
  }
  
  chart.setOption(option)
  
  // 响应式
  window.addEventListener('resize', () => {
    chart.resize()
  })
}

// 初始化商家销量排行图
function initMerchantChart() {
  const chart = echarts.init(merchantChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: ['快乐餐厅', '美味小厨', '校园食堂', '麻辣烫', '披萨店', '奶茶店', '炸鸡店']
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        data: [120, 98, 85, 76, 65, 58, 45],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#FF6347' },
            { offset: 1, color: '#FF8C00' }
          ])
        }
      }
    ]
  }
  
  chart.setOption(option)
  
  // 响应式
  window.addEventListener('resize', () => {
    chart.resize()
  })
}
</script>

<style scoped>
.admin-home {
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-content {
  padding: 20px;
  margin-top: 0;
}

.admin-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.admin-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 10px;
}

.admin-header p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stats-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-5px);
}

.stats-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  margin-right: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.users-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.merchants-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.orders-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.sales-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.stats-info h3 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 5px 0;
}

.stats-info p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-container h3 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 20px 0;
}

.chart {
  height: 300px;
}

.recent-activities {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.recent-activities h3 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 20px 0;
}

.activity-list {
  max-height: 300px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  justify-content: space-between;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-time {
  font-size: 14px;
  color: #909399;
  min-width: 120px;
}

.activity-content {
  font-size: 14px;
  color: #303133;
  flex: 1;
  margin-left: 20px;
}

/* 响应式 */
@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    min-width: unset;
  }
}
</style>