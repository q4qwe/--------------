<template>
  <div class="ranking-container">
    <AppHeader />
    
    <div class="container">
      <!-- 排行榜标题 -->
      <div class="page-header">
        <h1 class="main-title">🏆 校园排行榜</h1>
        <p class="subtitle">品味校园美食，发现人气餐厅</p>
      </div>
      
      <!-- 排行榜分类 -->
      <div class="ranking-tabs">
        <div 
          class="tab-item" 
          v-for="tab in tabs" 
          :key="tab.id"
          :class="{ active: activeTab === tab.id }"
          @click="activeTab = tab.id"
        >
          <el-icon :size="18"><component :is="tab.icon" /></el-icon>
          {{ tab.name }}
        </div>
      </div>
      
      <!-- 排行榜头部 -->
      <div class="ranking-header">
        <div class="header-info">
          <h2 class="header-title">{{ getHeaderTitle() }}</h2>
          <p class="header-subtitle">数据更新时间：{{ currentDate }}</p>
        </div>
        <div class="header-trophy">
          <div class="trophy-icon">🏆</div>
        </div>
      </div>
      
      <!-- 前三位排行榜 -->
      <div class="top-three-container">
        <!-- 第二名 -->
        <div 
          class="top-item rank-2" 
          v-if="rankingList.length > 1"
          @click="viewRestaurant(rankingList[1])"
        >
          <div class="rank-badge">
            <div class="rank-number">2</div>
            <div class="rank-medal silver"></div>
          </div>
          <div class="restaurant-avatar">
            <img :src="rankingList[1].imageUrl" :alt="rankingList[1].name" />
          </div>
          <h3 class="restaurant-name">{{ rankingList[1].name }}</h3>
          <div class="restaurant-rating">
            <el-rate 
              v-model="rankingList[1].rating" 
              disabled 
              size="small"
            />
            <span>{{ rankingList[1].rating.toFixed(1) }}</span>
          </div>
          <div class="restaurant-stats">
            <div class="stat-item">
              <el-icon :size="18"><Goods /></el-icon>
              {{ rankingList[1].sales }} 份
            </div>
            <div class="stat-item">
              <el-icon :size="18"><Star /></el-icon>
              评分 {{ rankingList[1].rating.toFixed(1) }}
            </div>
          </div>
          <div class="rank-change" :class="getRankChangeClass(1)">
            {{ getRankChange(1) > 0 ? '↑' : getRankChange(1) < 0 ? '↓' : '→' }} {{ Math.abs(getRankChange(1)) }}
          </div>
        </div>
        
        <!-- 第一名 -->
        <div 
          class="top-item rank-1" 
          v-if="rankingList.length > 0"
          @click="viewRestaurant(rankingList[0])"
        >
          <div class="rank-badge">
            <div class="rank-number">1</div>
            <div class="rank-medal gold"></div>
          </div>
          <div class="restaurant-avatar">
            <img :src="rankingList[0].imageUrl" :alt="rankingList[0].name" />
            <div class="crown-icon">👑</div>
          </div>
          <h3 class="restaurant-name">{{ rankingList[0].name }}</h3>
          <div class="restaurant-rating">
            <el-rate 
              v-model="rankingList[0].rating" 
              disabled 
              size="small"
            />
            <span>{{ rankingList[0].rating.toFixed(1) }}</span>
          </div>
          <div class="restaurant-stats">
            <div class="stat-item">
              <el-icon :size="18"><Goods /></el-icon>
              {{ rankingList[0].sales }} 份
            </div>
            <div class="stat-item">
              <el-icon :size="18"><Star /></el-icon>
              评分 {{ rankingList[0].rating.toFixed(1) }}
            </div>
          </div>
          <div class="rank-change" :class="getRankChangeClass(0)">
            {{ getRankChange(0) > 0 ? '↑' : getRankChange(0) < 0 ? '↓' : '→' }} {{ Math.abs(getRankChange(0)) }}
          </div>
        </div>
        
        <!-- 第三名 -->
        <div 
          class="top-item rank-3" 
          v-if="rankingList.length > 2"
          @click="viewRestaurant(rankingList[2])"
        >
          <div class="rank-badge">
            <div class="rank-number">3</div>
            <div class="rank-medal bronze"></div>
          </div>
          <div class="restaurant-avatar">
            <img :src="rankingList[2].imageUrl" :alt="rankingList[2].name" />
          </div>
          <h3 class="restaurant-name">{{ rankingList[2].name }}</h3>
          <div class="restaurant-rating">
            <el-rate 
              v-model="rankingList[2].rating" 
              disabled 
              size="small"
            />
            <span>{{ rankingList[2].rating.toFixed(1) }}</span>
          </div>
          <div class="restaurant-stats">
            <div class="stat-item">
              <el-icon :size="18"><Goods /></el-icon>
              {{ rankingList[2].sales }} 份
            </div>
            <div class="stat-item">
              <el-icon :size="18"><Star /></el-icon>
              评分 {{ rankingList[2].rating.toFixed(1) }}
            </div>
          </div>
          <div class="rank-change" :class="getRankChangeClass(2)">
            {{ getRankChange(2) > 0 ? '↑' : getRankChange(2) < 0 ? '↓' : '→' }} {{ Math.abs(getRankChange(2)) }}
          </div>
        </div>
      </div>
      
      <!-- 完整排行榜 -->
      <div class="full-ranking">
        <div class="ranking-title">
          <h3>完整排行榜</h3>
          <div class="ranking-count">共 {{ rankingList.length }} 家餐厅</div>
        </div>
        <div class="ranking-list">
          <div 
            class="ranking-item" 
            v-for="(restaurant, index) in rankingList" 
            :key="restaurant.id"
            @click="viewRestaurant(restaurant)"
            :class="{ 'highlight': index < 3 }"
          >
            <div class="ranking-number" :class="{ 
              'top-rank gold': index === 0, 
              'top-rank silver': index === 1, 
              'top-rank bronze': index === 2 
            }">
              <template v-if="index < 3">
                <div class="rank-icon">{{ index === 0 ? '🏆' : index === 1 ? '🥈' : '🥉' }}</div>
              </template>
              <template v-else>{{ index + 1 }}</template>
            </div>
            <div class="restaurant-avatar-small">
              <img :src="restaurant.imageUrl" :alt="restaurant.name" />
            </div>
            <div class="restaurant-info">
              <div class="restaurant-header">
                <h3>{{ restaurant.name }}</h3>
                <div class="restaurant-rating">
                  <el-rate 
                    v-model="restaurant.rating" 
                    disabled 
                    size="small"
                  />
                  <span>{{ restaurant.rating.toFixed(1) }}</span>
                </div>
              </div>
              <div class="restaurant-stats">
                <span class="stat-item">
                  <el-icon :size="16"><Goods /></el-icon>
                  {{ restaurant.sales }} 份
                </span>
                <span class="stat-item">
                  <el-icon :size="16"><Timer /></el-icon>
                  {{ restaurant.averageTime }} 分钟
                </span>
                <span class="stat-item">
                  <el-icon :size="16"><Money /></el-icon>
                  ¥{{ restaurant.averagePrice }}
                </span>
                <span class="stat-item">
                  <el-icon :size="16"><ArrowUp v-if="getRankChange(index) > 0" /><ArrowDown v-else-if="getRankChange(index) < 0" /><Minus v-else /></el-icon>
                  {{ Math.abs(getRankChange(index)) }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 图表区域 -->
      <div class="ranking-chart">
        <div class="chart-card">
          <h3>🏆 {{ getChartTitle() }}</h3>
          <div ref="chartRef" class="chart"></div>
        </div>
        
        <div class="chart-card">
          <h3>📈 销量趋势</h3>
          <div ref="trendChartRef" class="chart"></div>
        </div>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Trophy, Medal, Star, Goods, Timer, Money, 
  ArrowUp, ArrowDown, Minus, Calendar, Clock
} from '@element-plus/icons-vue'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'

const router = useRouter()

// 状态管理
const activeTab = ref('total')
const chartRef = ref(null)
const trendChartRef = ref(null)
let chart = null
let trendChart = null

// 当前日期
const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
})

// 标签数据
const tabs = [
  { id: 'total', name: '总排行榜', icon: Trophy },
  { id: 'weekly', name: '周榜', icon: Calendar },
  { id: 'monthly', name: '月榜', icon: Clock }
]

// 获取排行榜标题
const getHeaderTitle = () => {
  const titles = {
    total: '🏆 餐厅总销量排行',
    weekly: '📅 本周餐厅销量排行',
    monthly: '📆 本月餐厅销量排行'
  }
  return titles[activeTab.value]
}

// 获取图表标题
const getChartTitle = () => {
  const titles = {
    total: '总销量排行',
    weekly: '周销量排行',
    monthly: '月销量排行'
  }
  return titles[activeTab.value]
}

// 排名数据
const rankingList = ref([
  {
    id: 1,
    name: '东区食堂一楼',
    description: '提供各种风味美食，以川菜和粤菜为主',
    sales: 12345,
    rating: 4.8,
    averageTime: 15,
    averagePrice: 15.5,
    imageUrl: '../../assets/baozhilaofan.jpg'
  },
  {
    id: 2,
    name: '西区食堂二楼',
    description: '校园人气餐厅，以快餐和小吃为主',
    sales: 10987,
    rating: 4.6,
    averageTime: 12,
    averagePrice: 12.8,
    imageUrl: '../../assets/huoyanniupai.jpg'
  },
  {
    id: 3,
    name: '北区食堂',
    description: '环境优雅，提供套餐和特色菜品',
    sales: 9876,
    rating: 4.7,
    averageTime: 18,
    averagePrice: 18.5,
    imageUrl: '../../assets/qingzhengdazhaxie.jpg'
  },
  {
    id: 4,
    name: '南区食堂',
    description: '经济实惠，品种丰富',
    sales: 8765,
    rating: 4.4,
    averageTime: 10,
    averagePrice: 10.2,
    imageUrl: '../../assets/malaxiao.jpg'
  },
  {
    id: 5,
    name: '中心食堂',
    description: '校园核心餐厅，各种美食应有尽有',
    sales: 7654,
    rating: 4.5,
    averageTime: 14,
    averagePrice: 14.8,
    imageUrl: '../../assets/xianglaxie.jpg'
  },
  {
    id: 6,
    name: '留学生食堂',
    description: '提供国际化美食，口味多样',
    sales: 6543,
    rating: 4.9,
    averageTime: 20,
    averagePrice: 25.5,
    imageUrl: '../../assets/sushi.png'
  },
  {
    id: 7,
    name: '教师食堂',
    description: '环境安静，菜品精致',
    sales: 5432,
    rating: 4.7,
    averageTime: 16,
    averagePrice: 19.8,
    imageUrl: '../../assets/heisonglupisa.jpg'
  },
  {
    id: 8,
    name: '清真食堂',
    description: '提供清真美食，口味正宗',
    sales: 4321,
    rating: 4.6,
    averageTime: 13,
    averagePrice: 13.5,
    imageUrl: '../../assets/cishenpinpan.jpg'
  }
])

// 查看餐厅详情
const viewRestaurant = (restaurant) => {
  ElMessage.info(`查看 ${restaurant.name} 的详情`)
}

// 获取排名变化
const getRankChange = (index) => {
  // 模拟排名变化数据
  const changes = [0, 1, -1, 2, -2, 0, 3, -1]
  return changes[index] || 0
}

// 获取排名变化类名
const getRankChangeClass = (index) => {
  const change = getRankChange(index)
  if (change > 0) return 'rank-up'
  if (change < 0) return 'rank-down'
  return 'rank-same'
}

// 初始化图表
const initChart = () => {
  if (chartRef.value) {
    chart = echarts.init(chartRef.value)
    updateChart()
  }
  
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    updateTrendChart()
  }
}

// 更新图表
const updateChart = () => {
  const data = rankingList.value.slice(0, 6).map(item => ({
    name: item.name,
    value: item.sales
  }))
  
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
      type: 'category',
      data: data.map(item => item.name),
      axisLabel: {
        rotate: 45,
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      name: '销量'
    },
    series: [{
      data: data.map(item => item.value),
      type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#764ba2' },
            { offset: 1, color: '#667eea' }
          ])
        }
      }
    }]
  }
  
  chart.setOption(option)
}

// 更新趋势图表
const updateTrendChart = () => {
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['东区食堂', '西区食堂', '北区食堂']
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
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value',
      name: '销量'
    },
    series: [
      {
        name: '东区食堂',
        type: 'line',
        stack: 'Total',
        data: [1200, 1900, 1500, 1800, 2100, 2500, 2300],
        lineStyle: {
          color: '#667eea'
        }
      },
      {
        name: '西区食堂',
        type: 'line',
        stack: 'Total',
        data: [1000, 1600, 1300, 1500, 1800, 2200, 2000],
        lineStyle: {
          color: '#f093fb'
        }
      },
      {
        name: '北区食堂',
        type: 'line',
        stack: 'Total',
        data: [800, 1200, 1000, 1300, 1600, 1900, 1800],
        lineStyle: {
          color: '#4facfe'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 监听窗口大小变化
const handleResize = () => {
  if (chart) {
    chart.resize()
  }
  if (trendChart) {
    trendChart.resize()
  }
}

// 监听标签变化
watch(activeTab, () => {
  // 这里可以根据不同标签加载不同的数据
  nextTick(() => {
    updateChart()
    updateTrendChart()
  })
})

// 组件挂载
onMounted(() => {
  nextTick(() => {
    initChart()
  })
  window.addEventListener('resize', handleResize)
})
</script>

<style scoped>
/* 基础样式 */
:root {
  --primary-color: #ff7f50;
  --secondary-color: #ff6b6b;
  --background-color: #faf8f5;
  --card-background: #ffffff;
  --text-color: #333333;
  --text-light: #6c757d;
  --border-color: #e9ecef;
  --accent-color: #4ecdc4;
  
  /* 渐变效果 */
  --gold-gradient: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  --silver-gradient: linear-gradient(135deg, #c0c0c0 0%, #e0e0e0 100%);
  --bronze-gradient: linear-gradient(135deg, #cd7f32 0%, #e6a866 100%);
  --purple-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  --blue-gradient: linear-gradient(135deg, #667eea 0%, #4facfe 100%);
  --green-gradient: linear-gradient(135deg, #56ab2f 0%, #a8e6cf 100%);
  --light-gradient: linear-gradient(135deg, #ffffff 0%, #faf8f5 100%);
  --primary-gradient: linear-gradient(135deg, #ff7f50 0%, #ff6b6b 100%);
  
  /* 阴影效果 */
  --shadow-gold: 0 0 20px rgba(255, 215, 0, 0.2);
  --shadow-silver: 0 0 20px rgba(192, 192, 192, 0.2);
  --shadow-bronze: 0 0 20px rgba(205, 127, 50, 0.2);
  --shadow-card: 0 8px 24px rgba(0, 0, 0, 0.06);
  --shadow-glow: 0 0 30px rgba(255, 127, 80, 0.3);
}

.ranking-container {
  min-height: 100vh;
  background: var(--background-color);
  display: flex;
  flex-direction: column;
  color: var(--text-color);
  position: relative;
  overflow: hidden;
}

.ranking-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 127, 80, 0.05) 0%, rgba(78, 205, 196, 0.05) 100%);
  z-index: 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  flex: 1;
  position: relative;
  z-index: 1;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 40px;
  padding-bottom: 20px;
  border-bottom: 2px solid var(--border-color);
  background: var(--light-gradient);
  padding: 30px;
  border-radius: 15px;
  box-shadow: var(--shadow-card);
}

.main-title {
  font-size: 42px;
  font-weight: bold;
  color: var(--primary-color);
  margin: 0 0 10px;
  letter-spacing: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
}

.subtitle {
  font-size: 18px;
  color: var(--text-light);
  margin: 0;
  font-style: italic;
}

/* 排行榜分类 */
.ranking-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 50px;
  flex-wrap: wrap;
  gap: 20px;
}

.tab-item {
  padding: 14px 32px;
  background-color: var(--card-background);
  border: 2px solid var(--border-color);
  border-radius: 50px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 16px;
  color: var(--text-light);
  font-weight: 500;
  box-shadow: var(--shadow-card);
  display: flex;
  align-items: center;
  gap: 10px;
  backdrop-filter: blur(10px);
}

.tab-item:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-5px);
  box-shadow: var(--shadow-gold);
  background: rgba(255, 215, 0, 0.05);
}

.tab-item.active {
  background: var(--gold-gradient);
  color: #000;
  border-color: var(--primary-color);
  font-weight: bold;
  box-shadow: var(--shadow-gold);
  transform: translateY(-5px) scale(1.05);
}

/* 排行榜头部 */
.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: var(--card-background);
  padding: 30px 40px;
  border-radius: 15px;
  margin-bottom: 50px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(10px);
  background: var(--light-gradient);
}

.header-info {
  flex: 1;
}

.header-title {
  font-size: 32px;
  font-weight: bold;
  color: var(--primary-color);
  margin: 0 0 10px;
  letter-spacing: 1px;
  text-shadow: 0 0 10px rgba(255, 215, 0, 0.3);
}

.header-subtitle {
  font-size: 14px;
  color: var(--text-light);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-trophy {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.trophy-icon {
  font-size: 80px;
  filter: drop-shadow(0 0 15px rgba(255, 215, 0, 0.6));
}

/* 前三位排行榜 */
.top-three-container {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 60px;
  align-items: flex-end;
  height: 450px;
  position: relative;
}

.top-item {
  background-color: var(--card-background);
  border: 2px solid var(--border-color);
  border-radius: 20px;
  padding: 35px 30px 30px;
  text-align: center;
  width: 280px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-card);
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(10px);
  background: var(--card-background);
}

/* 前三名特殊布局 */
.top-item.rank-1 {
  height: 100%;
  align-self: flex-start;
  border-color: #ffd700;
  box-shadow: var(--shadow-gold);
  transform: scale(1.1);
  z-index: 10;
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.1) 0%, var(--card-background) 100%);
}

.top-item.rank-2 {
  height: 90%;
  border-color: #c0c0c0;
  box-shadow: var(--shadow-silver);
  z-index: 5;
  background: linear-gradient(135deg, rgba(192, 192, 192, 0.1) 0%, var(--card-background) 100%);
}

.top-item.rank-3 {
  height: 80%;
  border-color: #cd7f32;
  box-shadow: var(--shadow-bronze);
  background: linear-gradient(135deg, rgba(205, 127, 50, 0.1) 0%, var(--card-background) 100%);
}

.top-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: var(--purple-gradient);
  transform: scaleX(0);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.top-item:hover {
  transform: translateY(-10px) scale(1.1);
  box-shadow: var(--shadow-gold);
  border-color: var(--primary-color);
  z-index: 20;
}

.top-item.rank-1:hover {
  transform: translateY(-10px) scale(1.15);
}

.top-item:hover::before {
  transform: scaleX(1);
}

/* 排名徽章 */
.rank-badge {
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
}

.rank-number {
  position: relative;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  color: #000;
  z-index: 1;
  box-shadow: var(--shadow-gold);
}

.rank-1 .rank-number {
  background: var(--gold-gradient);
}

.rank-2 .rank-number {
  background: var(--silver-gradient);
}

.rank-3 .rank-number {
  background: var(--bronze-gradient);
}

/* 奖牌设计 */
.rank-medal {
  position: absolute;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  opacity: 0.3;
  animation: rotate 10s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.rank-medal.gold {
  background: var(--gold-gradient);
  box-shadow: 0 0 30px rgba(255, 215, 0, 0.6);
}

.rank-medal.silver {
  background: var(--silver-gradient);
  box-shadow: 0 0 30px rgba(192, 192, 192, 0.6);
}

.rank-medal.bronze {
  background: var(--bronze-gradient);
  box-shadow: 0 0 30px rgba(205, 127, 50, 0.6);
}

/* 皇冠图标 */
.crown-icon {
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 30px;
  color: var(--primary-color);
  text-shadow: 0 0 15px rgba(255, 215, 0, 0.8);
  animation: float 3s ease-in-out infinite;
  z-index: 5;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

/* 餐厅头像 */
.restaurant-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  margin: 40px auto 25px;
  border: 4px solid var(--primary-color);
  box-shadow: var(--shadow-gold);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.rank-1 .restaurant-avatar {
  border-color: #ffd700;
  box-shadow: 0 0 30px rgba(255, 215, 0, 0.6);
}

.rank-2 .restaurant-avatar {
  border-color: #c0c0c0;
  box-shadow: 0 0 30px rgba(192, 192, 192, 0.6);
}

.rank-3 .restaurant-avatar {
  border-color: #cd7f32;
  box-shadow: 0 0 30px rgba(205, 127, 50, 0.6);
}

.top-item:hover .restaurant-avatar {
  transform: scale(1.2) rotate(5deg);
  box-shadow: 0 0 40px rgba(255, 215, 0, 0.8);
  border-color: var(--primary-color);
}

.restaurant-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.top-item:hover .restaurant-avatar img {
  transform: scale(1.1);
}

/* 餐厅名称 */
.restaurant-name {
  font-size: 22px;
  font-weight: bold;
  color: var(--text-color);
  margin: 0 0 20px;
  text-shadow: 0 0 10px rgba(255, 255, 255, 0.2);
  letter-spacing: 0.5px;
}

/* 餐厅评分 */
.restaurant-rating {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 20px;
}

.restaurant-rating .el-rate {
  --el-rate-icon-checked-color: var(--primary-color);
  --el-rate-icon-unchecked-color: #444;
  --el-rate-icon-size: 20px;
}

.restaurant-rating span {
  font-size: 18px;
  font-weight: bold;
  color: var(--primary-color);
  text-shadow: 0 0 10px rgba(255, 215, 0, 0.5);
}

/* 餐厅统计信息 */
.restaurant-stats {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: var(--text-light);
  background: rgba(128, 128, 128, 0.05);
  padding: 10px 16px;
  border-radius: 25px;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.stat-item:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: rgba(255, 127, 80, 0.1);
  transform: translateY(-3px);
}

.stat-item .el-icon {
  color: var(--primary-color);
  font-size: 18px;
}

/* 排名变化 */
.rank-change {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: auto;
  padding: 12px 24px;
  border-radius: 25px;
  font-size: 16px;
  font-weight: bold;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.rank-change.rank-up {
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.3);
  box-shadow: 0 0 15px rgba(34, 197, 94, 0.2);
}

.rank-change.rank-down {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.3);
  box-shadow: 0 0 15px rgba(239, 68, 68, 0.2);
}

.rank-change.rank-same {
  color: var(--text-light);
  background: rgba(128, 128, 128, 0.1);
  border: 1px solid rgba(128, 128, 128, 0.3);
}

/* 完整排行榜 */
.full-ranking {
  background-color: var(--card-background);
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  overflow: hidden;
  margin-bottom: 50px;
  backdrop-filter: blur(10px);
  background: var(--card-background);
}

.ranking-title {
  padding: 25px 40px;
  background: var(--gold-gradient);
  color: #000;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 3px solid var(--primary-color);
}

.ranking-title h3 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 12px;
}

.ranking-count {
  font-size: 16px;
  font-weight: 500;
  opacity: 0.8;
}

.ranking-list {
  padding: 0;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 25px 40px;
  border-bottom: 1px solid var(--border-color);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  background-color: transparent;
  position: relative;
  overflow: hidden;
}

.ranking-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  width: 4px;
  background: var(--purple-gradient);
  transform: scaleY(0);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.ranking-item:hover::before {
  transform: scaleY(1);
}

.ranking-item:last-child {
  border-bottom: none;
}

.ranking-item:hover {
  background-color: rgba(255, 215, 0, 0.05);
  transform: translateX(10px);
  box-shadow: inset 0 0 20px rgba(255, 215, 0, 0.1);
}

.ranking-item.highlight {
  background: linear-gradient(90deg, rgba(255, 215, 0, 0.1) 0%, transparent 100%);
  border-bottom: 1px solid var(--primary-color);
}

/* 排名数字 */
.ranking-number {
  position: relative;
  width: 50px;
  height: 50px;
  font-size: 18px;
  font-weight: bold;
  color: var(--text-light);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 25px;
  border-radius: 50%;
  background: rgba(128, 128, 128, 0.05);
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.ranking-number.top-rank {
  background: var(--gold-gradient);
  box-shadow: var(--shadow-gold);
  color: #000;
  border: none;
  transform: scale(1.1);
}

.ranking-number.top-rank.gold {
  background: var(--gold-gradient);
  box-shadow: var(--shadow-gold);
}

.ranking-number.top-rank.silver {
  background: var(--silver-gradient);
  box-shadow: var(--shadow-silver);
}

.ranking-number.top-rank.bronze {
  background: var(--bronze-gradient);
  box-shadow: var(--shadow-bronze);
}

.rank-icon {
  font-size: 24px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

/* 餐厅小头像 */
.restaurant-avatar-small {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 25px;
  border: 2px solid var(--border-color);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.ranking-item:hover .restaurant-avatar-small {
  border-color: var(--primary-color);
  transform: scale(1.2) rotate(5deg);
  box-shadow: var(--shadow-gold);
}

.restaurant-avatar-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.ranking-item:hover .restaurant-avatar-small img {
  transform: scale(1.1);
}

/* 餐厅信息 */
.restaurant-info {
  flex: 1;
}

.restaurant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  background: transparent;
  padding: 0;
  border: none;
  box-shadow: none;
}

.restaurant-header h3 {
  font-size: 20px;
  font-weight: bold;
  color: var(--text-color);
  margin: 0;
  transition: color 0.3s ease;
}

.ranking-item:hover .restaurant-header h3 {
  color: var(--primary-color);
  text-shadow: 0 0 10px rgba(255, 127, 80, 0.3);
}

/* 餐厅详细统计 */
.restaurant-stats {
  display: flex;
  gap: 30px;
  font-size: 14px;
  color: var(--text-light);
  flex-wrap: wrap;
  margin: 0;
}

.ranking-item .stat-item {
  background: rgba(128, 128, 128, 0.05);
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  margin: 0;
}

.ranking-item .stat-item:hover {
  background: rgba(255, 127, 80, 0.1);
  transform: none;
}

.ranking-item .stat-item .el-icon {
  font-size: 16px;
  color: var(--primary-color);
}

/* 图表区域 */
.ranking-chart {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 30px;
  margin-top: 50px;
}

.chart-card {
  background-color: var(--card-background);
  border-radius: 20px;
  padding: 35px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(10px);
  background: var(--card-background);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.chart-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: var(--blue-gradient);
}

.chart-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-gold);
  border-color: var(--primary-color);
}

.chart-card h3 {
  margin: 0 0 30px;
  font-size: 20px;
  font-weight: bold;
  color: var(--primary-color);
  text-align: center;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  text-shadow: 0 0 10px rgba(255, 215, 0, 0.5);
}

.chart {
  width: 100%;
  height: 350px;
  transition: all 0.3s ease;
}

.chart-card:hover .chart {
  transform: scale(1.02);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .top-three-container {
    height: 400px;
  }
  
  .top-item {
    width: 250px;
  }
  
  .restaurant-stats {
    gap: 15px;
  }
  
  .ranking-chart {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 992px) {
  .ranking-header {
    flex-direction: column;
    text-align: center;
    gap: 25px;
    padding: 25px 30px;
  }
  
  .top-three-container {
    height: auto;
    flex-direction: column;
    align-items: center;
  }
  
  .top-item {
    width: 100%;
    max-width: 320px;
    height: auto !important;
    margin-bottom: 50px;
  }
  
  .top-item:last-child {
    margin-bottom: 0;
  }
  
  .top-item.rank-1 {
    transform: scale(1);
  }
  
  .top-item.rank-1:hover {
    transform: translateY(-10px) scale(1.05);
  }
  
  .restaurant-stats {
    gap: 10px;
  }
}

@media (max-width: 768px) {
  .container {
    padding: 20px 15px;
  }
  
  .main-title {
    font-size: 32px;
    flex-direction: column;
    gap: 10px;
  }
  
  .subtitle {
    font-size: 16px;
  }
  
  .ranking-tabs {
    gap: 10px;
  }
  
  .tab-item {
    padding: 12px 24px;
    font-size: 14px;
  }
  
  .ranking-header {
    padding: 20px;
  }
  
  .header-title {
    font-size: 26px;
  }
  
  .header-trophy {
    width: 100px;
    height: 100px;
  }
  
  .trophy-icon {
    font-size: 60px;
  }
  
  .ranking-item {
    flex-direction: column;
    align-items: flex-start;
    padding: 20px;
    gap: 15px;
  }
  
  .ranking-number {
    margin-right: 0;
    align-self: center;
  }
  
  .restaurant-avatar-small {
    margin-right: 0;
    align-self: center;
  }
  
  .restaurant-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    width: 100%;
  }
  
  .restaurant-info {
    width: 100%;
  }
  
  .restaurant-stats {
    width: 100%;
    flex-direction: column;
    gap: 10px;
  }
  
  .ranking-item .stat-item {
    width: 100%;
    justify-content: center;
  }
  
  .chart-card {
    padding: 20px;
  }
  
  .chart {
    height: 300px;
  }
  
  .ranking-chart {
    grid-template-columns: 1fr;
    gap: 20px;
  }
}

@media (max-width: 576px) {
  .main-title {
    font-size: 28px;
  }
  
  .ranking-title {
    padding: 20px;
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }
  
  .ranking-item {
    padding: 15px;
  }
  
  .ranking-chart {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    padding: 15px;
  }
  
  .chart {
    height: 250px;
  }
}
</style>