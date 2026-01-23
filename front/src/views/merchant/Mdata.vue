<template>
  <div class="merchant-data-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><DataAnalysis /></el-icon>
          数据分析
        </h1>
        <div class="page-actions">
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
          <el-dropdown @command="handleTimeRange">
            <el-button type="primary">
              <span>{{ timeRangeLabel }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="today">今日</el-dropdown-item>
                <el-dropdown-item command="week">本周</el-dropdown-item>
                <el-dropdown-item command="month">本月</el-dropdown-item>
                <el-dropdown-item command="quarter">本季度</el-dropdown-item>
                <el-dropdown-item command="year">本年</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 关键指标卡片 -->
      <div class="data-stats">
        <div class="stats-card">
          <div class="stat-item">
            <div class="stat-icon income"><Currency /></div>
            <div class="stat-content">
              <div class="stat-number">{{ totalIncome }}</div>
              <div class="stat-label">总收入</div>
              <div class="stat-change" :class="incomeChange >= 0 ? 'positive' : 'negative'">
                <el-icon>{{ incomeChange >= 0 ? <ArrowUp /> : <ArrowDown /> }}</el-icon>
                {{ Math.abs(incomeChange) }}%
              </div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon order"><Ticket /></div>
            <div class="stat-content">
              <div class="stat-number">{{ totalOrders }}</div>
              <div class="stat-label">订单量</div>
              <div class="stat-change" :class="orderChange >= 0 ? 'positive' : 'negative'">
                <el-icon>{{ orderChange >= 0 ? <ArrowUp /> : <ArrowDown /> }}</el-icon>
                {{ Math.abs(orderChange) }}%
              </div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon customer"><User /></div>
            <div class="stat-content">
              <div class="stat-number">{{ totalCustomers }}</div>
              <div class="stat-label">消费人数</div>
              <div class="stat-change" :class="customerChange >= 0 ? 'positive' : 'negative'">
                <el-icon>{{ customerChange >= 0 ? <ArrowUp /> : <ArrowDown /> }}</el-icon>
                {{ Math.abs(customerChange) }}%
              </div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon avg"><Star /></div>
            <div class="stat-content">
              <div class="stat-number">{{ avgOrderAmount }}</div>
              <div class="stat-label">客单价</div>
              <div class="stat-change" :class="avgChange >= 0 ? 'positive' : 'negative'">
                <el-icon>{{ avgChange >= 0 ? <ArrowUp /> : <ArrowDown /> }}</el-icon>
                {{ Math.abs(avgChange) }}%
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-section">
        <!-- 销售趋势图 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3>销售趋势</h3>
            <div class="chart-actions">
              <el-radio-group v-model="salesChartType" @change="updateSalesChart">
                <el-radio-button label="line">折线图</el-radio-button>
                <el-radio-button label="bar">柱状图</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="chart-container">
            <div ref="salesChartRef" class="chart"></div>
          </div>
        </div>

        <!-- 热门菜品与销售占比 -->
        <div class="chart-row">
          <!-- 热门菜品 -->
          <div class="chart-card half">
            <div class="chart-header">
              <h3>热门菜品 TOP10</h3>
            </div>
            <div class="chart-container">
              <div ref="hotDishesChartRef" class="chart"></div>
            </div>
          </div>

          <!-- 销售占比 -->
          <div class="chart-card half">
            <div class="chart-header">
              <h3>销售分类占比</h3>
            </div>
            <div class="chart-container">
              <div ref="salesCategoryChartRef" class="chart"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 订单明细 -->
      <div class="order-details">
        <div class="chart-card">
          <div class="chart-header">
            <h3>近期订单</h3>
          </div>
          <div class="table-container">
            <el-table :data="recentOrders" stripe style="width: 100%">
              <el-table-column prop="orderId" label="订单ID" width="180" />
              <el-table-column prop="createTime" label="下单时间" width="180" />
              <el-table-column prop="totalAmount" label="订单金额" width="120" formatter="{{row.totalAmount}}元" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { 
  DataAnalysis, Refresh, ArrowDown, Currency,
  Ticket, User, Star, ArrowUp
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { ElMessage } from 'element-plus'

// 时间范围
const timeRange = ref('today')
const timeRangeLabel = computed(() => {
  const labels = {
    today: '今日',
    week: '本周',
    month: '本月',
    quarter: '本季度',
    year: '本年'
  }
  return labels[timeRange.value] || '今日'
})

// 图表类型
const salesChartType = ref('line')

// 统计数据
const totalIncome = ref(12580.5)
const totalOrders = ref(320)
const totalCustomers = ref(210)
const avgOrderAmount = ref(39.31)
const incomeChange = ref(15.2)
const orderChange = ref(8.5)
const customerChange = ref(12.3)
const avgChange = ref(4.8)

// 图表引用
const salesChartRef = ref(null)
const hotDishesChartRef = ref(null)
const salesCategoryChartRef = ref(null)

// 图表实例
let salesChart = null
let hotDishesChart = null
let salesCategoryChart = null

// 近期订单
const recentOrders = ref([
  { orderId: '202401230001', createTime: '2024-01-23 14:30', totalAmount: 58.0, status: 'completed' },
  { orderId: '202401230002', createTime: '2024-01-23 14:25', totalAmount: 35.0, status: 'completed' },
  { orderId: '202401230003', createTime: '2024-01-23 14:20', totalAmount: 42.5, status: 'completed' },
  { orderId: '202401230004', createTime: '2024-01-23 14:15', totalAmount: 68.0, status: 'completed' },
  { orderId: '202401230005', createTime: '2024-01-23 14:10', totalAmount: 28.0, status: 'processing' },
  { orderId: '202401230006', createTime: '2024-01-23 14:05', totalAmount: 45.5, status: 'completed' },
  { orderId: '202401230007', createTime: '2024-01-23 14:00', totalAmount: 32.0, status: 'completed' },
  { orderId: '202401230008', createTime: '2024-01-23 13:55', totalAmount: 55.0, status: 'completed' },
  { orderId: '202401230009', createTime: '2024-01-23 13:50', totalAmount: 48.0, status: 'completed' },
  { orderId: '202401230010', createTime: '2024-01-23 13:45', totalAmount: 38.5, status: 'completed' }
])

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    processing: 'info',
    completed: 'success',
    canceled: 'danger',
    refunded: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    canceled: '已取消',
    refunded: '已退款'
  }
  return texts[status] || '未知状态'
}

// 处理时间范围选择
const handleTimeRange = (command) => {
  timeRange.value = command
  refreshData()
}

// 刷新数据
const refreshData = () => {
  ElMessage.success('数据已刷新')
  // 模拟数据刷新，实际应调用API
  updateAllCharts()
}

// 初始化销售趋势图
const initSalesChart = () => {
  if (salesChartRef.value) {
    salesChart = echarts.init(salesChartRef.value)
    updateSalesChart()
  }
}

// 更新销售趋势图
const updateSalesChart = () => {
  if (!salesChart) return

  const days = ['1月17日', '1月18日', '1月19日', '1月20日', '1月21日', '1月22日', '1月23日']
  const data = [8500, 9200, 10500, 8800, 11200, 12000, 12580]

  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['销售额']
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
      data: days
    },
    yAxis: {
      type: 'value',
      name: '销售额 (元)'
    },
    series: [
      {
        name: '销售额',
        type: salesChartType.value,
        data: data,
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        }
      }
    ]
  }

  salesChart.setOption(option)
}

// 初始化热门菜品图
const initHotDishesChart = () => {
  if (hotDishesChartRef.value) {
    hotDishesChart = echarts.init(hotDishesChartRef.value)
    updateHotDishesChart()
  }
}

// 更新热门菜品图
const updateHotDishesChart = () => {
  if (!hotDishesChart) return

  const dishes = ['红烧肉', '宫保鸡丁', '鱼香肉丝', '麻婆豆腐', '糖醋排骨', '回锅肉', '水煮鱼', '东坡肉', '毛血旺', '酸辣土豆丝']
  const sales = [128, 115, 98, 89, 85, 78, 72, 68, 65, 60]

  const option = {
    title: {
      show: false
    },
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
      type: 'value',
      name: '销量'
    },
    yAxis: {
      type: 'category',
      data: dishes,
      axisLabel: {
        interval: 0,
        rotate: 0
      }
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        data: sales,
        itemStyle: {
          color: '#E6A23C'
        }
      }
    ]
  }

  hotDishesChart.setOption(option)
}

// 初始化销售分类占比图
const initSalesCategoryChart = () => {
  if (salesCategoryChartRef.value) {
    salesCategoryChart = echarts.init(salesCategoryChartRef.value)
    updateSalesCategoryChart()
  }
}

// 更新销售分类占比图
const updateSalesCategoryChart = () => {
  if (!salesCategoryChart) return

  const categories = [
    { name: '主食', value: 4200 },
    { name: '菜品', value: 5800 },
    { name: '汤品', value: 1200 },
    { name: '小吃', value: 850 },
    { name: '饮品', value: 530.5 }
  ]

  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      formatter: (name) => {
        const item = categories.find(c => c.name === name)
        const total = categories.reduce((sum, c) => sum + c.value, 0)
        const percentage = ((item.value / total) * 100).toFixed(1)
        return `${name}: ${percentage}%`
      }
    },
    series: [
      {
        name: '销售分类',
        type: 'pie',
        radius: '50%',
        data: categories,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  salesCategoryChart.setOption(option)
}

// 更新所有图表
const updateAllCharts = () => {
  updateSalesChart()
  updateHotDishesChart()
  updateSalesCategoryChart()
}

// 监听窗口大小变化，自适应调整图表
const handleResize = () => {
  salesChart && salesChart.resize()
  hotDishesChart && hotDishesChart.resize()
  salesCategoryChart && salesCategoryChart.resize()
}

// 生命周期钩子
onMounted(() => {
  // 初始化图表
  initSalesChart()
  initHotDishesChart()
  initSalesCategoryChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

// 组件卸载前清理
watch(() => {}, () => {
  window.removeEventListener('resize', handleResize)
  salesChart && salesChart.dispose()
  hotDishesChart && hotDishesChart.dispose()
  salesCategoryChart && salesCategoryChart.dispose()
}, { flush: 'post' })
</script>

<style scoped>
.merchant-data-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-content {
  padding: 20px;
  background-color: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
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

.data-stats {
  margin-bottom: 20px;
}

.stats-card {
  display: flex;
  gap: 20px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stat-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border-radius: 8px;
  background-color: #f8f9fa;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px 0 rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.stat-icon.income {
  background-color: #67C23A;
}

.stat-icon.order {
  background-color: #409EFF;
}

.stat-icon.customer {
  background-color: #E6A23C;
}

.stat-icon.avg {
  background-color: #F56C6C;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-top: 5px;
}

.stat-change {
  font-size: 12px;
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.stat-change.positive {
  color: #67C23A;
}

.stat-change.negative {
  color: #F56C6C;
}

.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.chart-row {
  display: flex;
  gap: 20px;
}

.chart-card.half {
  flex: 1;
  margin-bottom: 0;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.chart-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

.order-details {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.table-container {
  overflow-x: auto;
}

@media (max-width: 1200px) {
  .chart-row {
    flex-direction: column;
  }
  
  .chart-card.half {
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .stats-card {
    flex-direction: column;
  }
  
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}
</style>