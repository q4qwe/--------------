<template>
  <div class="intake-analysis-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Food /></el-icon>
          营养摄入分析
        </h1>
        <p class="page-subtitle">了解您的饮食结构，科学管理健康</p>
      </div>

      <!-- 营养概览卡片 -->
      <div class="nutrition-overview">
        <div class="overview-card">
          <div class="card-header">
            <h3>今日营养摄入</h3>
            <span class="date">{{ currentDate }}</span>
          </div>
          <div class="nutrition-stats">
            <div class="stat-item">
              <el-progress 
                type="dashboard" 
                :percentage="todayNutrition.calories.percentage" 
                :color="todayNutrition.calories.color"
                :format="formatNutrition"
                :dashboard-radius="80"
              />
              <div class="stat-info">
                <h4>卡路里</h4>
                <p>{{ todayNutrition.calories.value }} / {{ todayNutrition.calories.target }} kcal</p>
              </div>
            </div>
            <div class="stat-item">
              <el-progress 
                type="dashboard" 
                :percentage="todayNutrition.protein.percentage" 
                :color="todayNutrition.protein.color"
                :format="formatNutrition"
                :dashboard-radius="80"
              />
              <div class="stat-info">
                <h4>蛋白质</h4>
                <p>{{ todayNutrition.protein.value }} / {{ todayNutrition.protein.target }} g</p>
              </div>
            </div>
            <div class="stat-item">
              <el-progress 
                type="dashboard" 
                :percentage="todayNutrition.carbs.percentage" 
                :color="todayNutrition.carbs.color"
                :format="formatNutrition"
                :dashboard-radius="80"
              />
              <div class="stat-info">
                <h4>碳水化合物</h4>
                <p>{{ todayNutrition.carbs.value }} / {{ todayNutrition.carbs.target }} g</p>
              </div>
            </div>
            <div class="stat-item">
              <el-progress 
                type="dashboard" 
                :percentage="todayNutrition.fat.percentage" 
                :color="todayNutrition.fat.color"
                :format="formatNutrition"
                :dashboard-radius="80"
              />
              <div class="stat-info">
                <h4>脂肪</h4>
                <p>{{ todayNutrition.fat.value }} / {{ todayNutrition.fat.target }} g</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 营养趋势图表 -->
      <div class="nutrition-trends">
        <div class="trend-card">
          <div class="card-header">
            <h3>本周营养趋势</h3>
            <el-select v-model="trendType" class="trend-select">
              <el-option label="卡路里" value="calories" />
              <el-option label="蛋白质" value="protein" />
              <el-option label="碳水化合物" value="carbs" />
              <el-option label="脂肪" value="fat" />
            </el-select>
          </div>
          <div class="chart-container">
            <canvas ref="trendChart" class="trend-chart"></canvas>
          </div>
        </div>
      </div>

      <!-- 饮食结构分析 -->
      <div class="diet-structure">
        <div class="structure-card">
          <div class="card-header">
            <h3>饮食结构分析</h3>
          </div>
          <div class="structure-content">
            <div class="pie-chart-container">
              <canvas ref="structureChart" class="structure-chart"></canvas>
            </div>
            <div class="food-category-list">
              <div class="category-item" v-for="category in foodCategories" :key="category.name">
                <div class="category-info">
                  <div class="category-color" :style="{ backgroundColor: category.color }"></div>
                  <span class="category-name">{{ category.name }}</span>
                </div>
                <div class="category-stats">
                  <span class="percentage">{{ category.percentage }}%</span>
                  <span class="amount">{{ category.amount }}g</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 健康建议 -->
      <div class="health-suggestions">
        <div class="suggestions-card">
          <div class="card-header">
            <h3>健康建议</h3>
          </div>
          <div class="suggestions-list">
            <div class="suggestion-item" v-for="(suggestion, index) in healthSuggestions" :key="index">
              <div class="suggestion-icon" :class="suggestion.type">
                <el-icon v-if="suggestion.type === 'info'"><InfoFilled /></el-icon>
                <el-icon v-else-if="suggestion.type === 'warning'"><WarningFilled /></el-icon>
                <el-icon v-else-if="suggestion.type === 'success'"><Check /></el-icon>
              </div>
              <div class="suggestion-content">
                <h4>{{ suggestion.title }}</h4>
                <p>{{ suggestion.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 历史记录 -->
      <div class="history-section">
        <div class="history-card">
          <div class="card-header">
            <h3>最近点餐记录</h3>
          </div>
          <div class="history-list">
            <div class="history-item" v-for="record in recentOrders" :key="record.id">
              <div class="order-info">
                <h4>{{ record.dishName }}</h4>
                <p class="order-details">{{ record.restaurant }} · {{ record.time }}</p>
              </div>
              <div class="nutrition-info">
                <span class="calories">{{ record.calories }} kcal</span>
                <el-tag size="small" type="info">{{ record.category }}</el-tag>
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
import { Food, InfoFilled, WarningFilled, Check } from '@element-plus/icons-vue'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 当前日期
const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 今日营养数据
const todayNutrition = ref({
  calories: { value: 1850, target: 2000, percentage: 92, color: '#67c23a' },
  protein: { value: 65, target: 70, percentage: 93, color: '#409eff' },
  carbs: { value: 220, target: 250, percentage: 88, color: '#e6a23c' },
  fat: { value: 45, target: 65, percentage: 69, color: '#f56c6c' }
})

// 趋势类型
const trendType = ref('calories')

// 食物分类数据
const foodCategories = ref([
  { name: '主食', percentage: 40, amount: 320, color: '#409eff' },
  { name: '蔬菜', percentage: 25, amount: 200, color: '#67c23a' },
  { name: '肉类', percentage: 15, amount: 120, color: '#f56c6c' },
  { name: '水果', percentage: 10, amount: 80, color: '#e6a23c' },
  { name: '其他', percentage: 10, amount: 80, color: '#909399' }
])

// 健康建议
const healthSuggestions = ref([
  {
    type: 'info',
    title: '营养均衡',
    description: '您的饮食结构基本合理，建议继续保持多样化的食物选择。'
  },
  {
    type: 'warning',
    title: '蛋白质摄入略低',
    description: '建议适当增加优质蛋白质的摄入，如鸡蛋、牛奶、鱼类等。'
  },
  {
    type: 'success',
    title: '脂肪摄入合理',
    description: '您的脂肪摄入量在健康范围内，继续保持。'
  },
  {
    type: 'info',
    title: '增加膳食纤维',
    description: '建议多吃粗粮和蔬菜，增加膳食纤维的摄入，促进肠道健康。'
  }
])

// 最近点餐记录
const recentOrders = ref([
  { id: 1, dishName: '黄焖鸡米饭', restaurant: '一食堂', time: '今天 12:30', calories: 450, category: '主食' },
  { id: 2, dishName: '麻辣香锅', restaurant: '二食堂', time: '昨天 18:45', calories: 520, category: '混合' },
  { id: 3, dishName: '重庆小面', restaurant: '一食堂', time: '昨天 12:15', calories: 380, category: '主食' },
  { id: 4, dishName: '烤肉拌饭', restaurant: '三食堂', time: '前天 12:45', calories: 420, category: '主食' },
  { id: 5, dishName: '麻辣烫', restaurant: '二食堂', time: '前天 18:30', calories: 480, category: '混合' }
])

// 格式化营养数据
const formatNutrition = (percentage) => {
  return ''
}

// 趋势图表
let trendChart = null
let structureChart = null

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    // 初始化趋势图表
    if (document.querySelector('.trend-chart')) {
      const ctx = document.querySelector('.trend-chart').getContext('2d')
      trendChart = new Chart(ctx, {
        type: 'line',
        data: {
          labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
          datasets: [{
            label: '卡路里摄入',
            data: [1800, 1950, 1750, 2000, 1850, 2100, 1850],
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

    // 初始化结构图表
    if (document.querySelector('.structure-chart')) {
      const ctx = document.querySelector('.structure-chart').getContext('2d')
      structureChart = new Chart(ctx, {
        type: 'pie',
        data: {
          labels: foodCategories.value.map(cat => cat.name),
          datasets: [{
            data: foodCategories.value.map(cat => cat.percentage),
            backgroundColor: foodCategories.value.map(cat => cat.color),
            borderWidth: 0
          }]
        },
        options: {
          responsive: true,
          plugins: {
            legend: {
              display: false
            }
          }
        }
      })
    }
  })
}

// 页面加载时初始化
onMounted(() => {
  initCharts()
})
</script>

<style scoped>
.intake-analysis-page {
  min-height: 100vh;
  background: #f8f9fa;
  position: relative;
}

.intake-analysis-page::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('@/assets/banner.jpg');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  background-repeat: no-repeat;
  z-index: 0;
  opacity: 0.1;
}

.main-content {
  position: relative;
  z-index: 1;
}

.main-content {
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.page-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.page-subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
}

.nutrition-overview,
.nutrition-trends,
.diet-structure,
.health-suggestions,
.history-section {
  margin-bottom: 30px;
}

.overview-card,
.trend-card,
.structure-card,
.suggestions-card,
.history-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.overview-card:hover,
.trend-card:hover,
.structure-card:hover,
.suggestions-card:hover,
.history-card:hover {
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

/* 营养概览样式 */
.nutrition-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: background 0.3s ease;
}

.stat-item:hover {
  background: #e9ecef;
}

.stat-info {
  text-align: center;
  margin-top: 15px;
}

.stat-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.stat-info p {
  margin: 0;
  font-size: 12px;
  color: #999;
}

/* 图表容器样式 */
.chart-container {
  height: 300px;
}

.trend-chart,
.structure-chart {
  width: 100% !important;
  height: 100% !important;
}

/* 饮食结构样式 */
.structure-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.pie-chart-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.food-category-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.category-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
}

.category-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-color {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.category-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.category-stats {
  display: flex;
  gap: 15px;
  font-size: 14px;
  color: #666;
}

.percentage {
  font-weight: 600;
}

.amount {
  color: #999;
}

/* 健康建议样式 */
.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.suggestion-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.suggestion-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
}

.suggestion-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.suggestion-icon.info {
  background: #e6f7ff;
  color: #1890ff;
}

.suggestion-icon.warning {
  background: #fff7e6;
  color: #faad14;
}

.suggestion-icon.success {
  background: #f6ffed;
  color: #52c41a;
}

.suggestion-content h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.suggestion-content p {
  margin: 0;
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

/* 历史记录样式 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.history-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
}

.order-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.order-details {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.nutrition-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.calories {
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 15px;
  }

  .page-title {
    font-size: 24px;
  }

  .nutrition-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .structure-content {
    grid-template-columns: 1fr;
  }

  .pie-chart-container {
    height: 250px;
  }

  .chart-container {
    height: 250px;
  }
}

@media (max-width: 480px) {
  .nutrition-stats {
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