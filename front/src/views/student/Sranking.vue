<template>
  <div class="ranking-container">
    <AppHeader />
    <div class="banner">
      <div class="banner-text">
        <h1>校园排行榜</h1>
        <p>品味校园美食，发现人气餐厅</p>
      </div>
    </div>
    
    <div class="container">
      <!-- 排行榜分类 -->
      <div class="ranking-tabs">
        <div 
          class="tab-item" 
          v-for="tab in tabs" 
          :key="tab.id"
          :class="{ active: activeTab === tab.id }"
          @click="activeTab = tab.id"
        >
          {{ tab.name }}
        </div>
      </div>
      
      <div class="ranking-content">
        <!-- 左侧排名列表 -->
        <div class="ranking-list">
          <div 
            class="ranking-item" 
            v-for="(restaurant, index) in rankingList" 
            :key="restaurant.id"
            :class="{ 'top-three': index < 3 }"
            @click="viewRestaurant(restaurant)"
          >
            <div class="ranking-number">
              {{ index + 1 }}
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
              <p class="restaurant-desc">{{ restaurant.description }}</p>
              <div class="restaurant-stats">
                <span class="stat-item">
                  <i class="el-icon-sold-out"></i>
                  {{ restaurant.sales }} 份
                </span>
                <span class="stat-item">
                  <i class="el-icon-time"></i>
                  {{ restaurant.averageTime }} 分钟
                </span>
                <span class="stat-item">
                  <i class="el-icon-price-tag"></i>
                  ¥{{ restaurant.averagePrice }}
                </span>
              </div>
            </div>
            <div class="restaurant-image">
              <img :src="restaurant.imageUrl" :alt="restaurant.name" />
            </div>
          </div>
        </div>
        
        <!-- 右侧图表 -->
        <div class="ranking-chart">
          <div class="chart-card">
            <h3>{{ activeTab === 'total' ? '总销量排行' : activeTab === 'weekly' ? '周销量排行' : '月销量排行' }}</h3>
            <div ref="chartRef" class="chart"></div>
          </div>
          
          <div class="chart-card">
            <h3>销量趋势</h3>
            <div ref="trendChartRef" class="chart"></div>
          </div>
        </div>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'

const router = useRouter()

// 状态管理
const activeTab = ref('total')
const chartRef = ref(null)
const trendChartRef = ref(null)
let chart = null
let trendChart = null

// 标签数据
const tabs = [
  { id: 'total', name: '总排行榜' },
  { id: 'weekly', name: '周榜' },
  { id: 'monthly', name: '月榜' }
]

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
.ranking-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.banner {
  position: relative;
  height: 400px;
  overflow: hidden;
  background: url('../../assets/banner.jpg') no-repeat center center;
  background-size: cover;
}

.banner-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.container {
  flex: 1;
}

.banner-text h1 {
  font-size: 48px;
  margin-bottom: 20px;
  font-weight: bold;
}

.banner-text p {
  font-size: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.ranking-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 40px;
  background-color: white;
  border-radius: 8px;
  padding: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.tab-item {
  padding: 12px 30px;
  margin: 0 15px;
  cursor: pointer;
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 16px;
}

.tab-item:hover {
  background-color: #f0f0f0;
}

.tab-item.active {
  background-color: #667eea;
  color: white;
  font-weight: bold;
}

.ranking-content {
  display: flex;
  gap: 30px;
}

.ranking-list {
  flex: 1;
  background-color: white;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 20px;
  margin-bottom: 15px;
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
  background-color: #f9f9f9;
}

.ranking-item:hover {
  background-color: #f0f0f0;
  transform: translateY(-2px);
}

.ranking-item.top-three {
  background-color: #f0f4ff;
  border: 1px solid #e0e7ff;
}

.ranking-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #e0e0e0;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
  margin-right: 20px;
}

.ranking-item.top-three .ranking-number {
  background-color: #667eea;
  color: white;
}

.restaurant-info {
  flex: 1;
}

.restaurant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.restaurant-header h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.restaurant-rating {
  display: flex;
  align-items: center;
  gap: 5px;
}

.restaurant-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  line-height: 1.5;
}

.restaurant-stats {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #999;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.restaurant-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  margin-left: 20px;
}

.restaurant-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ranking-chart {
  width: 400px;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.chart-card {
  background-color: white;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-card h3 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.chart {
  width: 100%;
  height: 300px;
}

@media (max-width: 1024px) {
  .ranking-content {
    flex-direction: column;
  }
  
  .ranking-chart {
    width: 100%;
  }
  
  .chart {
    height: 400px;
  }
}

@media (max-width: 768px) {
  .banner {
    height: 250px;
  }
  
  .banner-text h1 {
    font-size: 32px;
  }
  
  .banner-text p {
    font-size: 16px;
  }
  
  .container {
    padding: 20px 15px;
  }
  
  .ranking-tabs {
    flex-wrap: wrap;
  }
  
  .tab-item {
    margin: 5px;
    padding: 10px 20px;
    font-size: 14px;
  }
  
  .ranking-list {
    padding: 20px;
  }
  
  .ranking-item {
    flex-direction: column;
    align-items: flex-start;
    padding: 15px;
  }
  
  .ranking-number {
    margin-bottom: 15px;
  }
  
  .restaurant-image {
    width: 100%;
    height: 150px;
    margin-left: 0;
    margin-top: 15px;
  }
  
  .restaurant-stats {
    flex-wrap: wrap;
    gap: 10px;
  }
}
</style>