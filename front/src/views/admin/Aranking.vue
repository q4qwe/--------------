<template>
  <div class="admin-ranking">
    <div class="admin-header">
      <h2>排行榜管理</h2>
      <p>管理校园餐厅和菜品排行榜</p>
    </div>
    
    <!-- 排行榜类型切换 -->
    <div class="ranking-tabs">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="餐厅排行榜" name="merchant">
          <div class="ranking-content">
            <!-- 餐厅排行榜筛选 -->
            <div class="ranking-filter">
              <el-select v-model="merchantTimeRange" placeholder="时间范围">
                <el-option label="今日" value="today"></el-option>
                <el-option label="本周" value="week"></el-option>
                <el-option label="本月" value="month"></el-option>
                <el-option label="本季度" value="quarter"></el-option>
                <el-option label="本年" value="year"></el-option>
              </el-select>
              <el-button type="primary" @click="refreshMerchantRanking">刷新数据</el-button>
            </div>
            
            <!-- 餐厅排行榜图表 -->
            <div class="chart-container">
              <h3>餐厅销量排行榜</h3>
              <div ref="merchantChartRef" class="chart"></div>
            </div>
            
            <!-- 餐厅排行榜列表 -->
            <div class="ranking-list">
              <el-table :data="merchantRankingList" style="width: 100%">
                <el-table-column label="排名" width="80">
                  <template #default="scope">
                    <div class="rank-number" :class="getRankClass(scope.$index + 1)">
                      {{ scope.$index + 1 }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="merchantName" label="餐厅名称" width="180" />
                <el-table-column prop="salesVolume" label="销量" width="100" />
                <el-table-column prop="salesAmount" label="销售额" width="120">
                  <template #default="scope">
                    ¥{{ scope.row.salesAmount }}
                  </template>
                </el-table-column>
                <el-table-column prop="orderCount" label="订单数" width="100" />
                <el-table-column prop="avgScore" label="平均评分" width="100">
                  <template #default="scope">
                    <div class="score">
                      <el-rate v-model="scope.row.avgScore" disabled show-score />
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="rankChange" label="排名变化" width="100">
                  <template #default="scope">
                    <div class="rank-change" :class="getRankChangeClass(scope.row.rankChange)">
                      {{ scope.row.rankChange > 0 ? '↑' : scope.row.rankChange < 0 ? '↓' : '→' }}
                      {{ Math.abs(scope.row.rankChange) || 0 }}
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="菜品排行榜" name="product">
          <div class="ranking-content">
            <!-- 菜品排行榜筛选 -->
            <div class="ranking-filter">
              <el-select v-model="productTimeRange" placeholder="时间范围">
                <el-option label="今日" value="today"></el-option>
                <el-option label="本周" value="week"></el-option>
                <el-option label="本月" value="month"></el-option>
                <el-option label="本季度" value="quarter"></el-option>
                <el-option label="本年" value="year"></el-option>
              </el-select>
              <el-select v-model="productCategory" placeholder="菜品分类">
                <el-option label="全部" value=""></el-option>
                <el-option label="主食" value="staple"></el-option>
                <el-option label="小吃" value="snack"></el-option>
                <el-option label="饮品" value="drink"></el-option>
                <el-option label="水果" value="fruit"></el-option>
              </el-select>
              <el-button type="primary" @click="refreshProductRanking">刷新数据</el-button>
            </div>
            
            <!-- 菜品排行榜图表 -->
            <div class="chart-container">
              <h3>菜品销量排行榜</h3>
              <div ref="productChartRef" class="chart"></div>
            </div>
            
            <!-- 菜品排行榜列表 -->
            <div class="ranking-list">
              <el-table :data="productRankingList" style="width: 100%">
                <el-table-column label="排名" width="80">
                  <template #default="scope">
                    <div class="rank-number" :class="getRankClass(scope.$index + 1)">
                      {{ scope.$index + 1 }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="productName" label="菜品名称" width="180" />
                <el-table-column prop="merchantName" label="所属餐厅" width="150" />
                <el-table-column prop="salesVolume" label="销量" width="100" />
                <el-table-column prop="salesAmount" label="销售额" width="120">
                  <template #default="scope">
                    ¥{{ scope.row.salesAmount }}
                  </template>
                </el-table-column>
                <el-table-column prop="price" label="价格" width="100">
                  <template #default="scope">
                    ¥{{ scope.row.price }}
                  </template>
                </el-table-column>
                <el-table-column prop="avgScore" label="平均评分" width="100">
                  <template #default="scope">
                    <div class="score">
                      <el-rate v-model="scope.row.avgScore" disabled show-score />
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="rankChange" label="排名变化" width="100">
                  <template #default="scope">
                    <div class="rank-change" :class="getRankChangeClass(scope.row.rankChange)">
                      {{ scope.row.rankChange > 0 ? '↑' : scope.row.rankChange < 0 ? '↓' : '→' }}
                      {{ Math.abs(scope.row.rankChange) || 0 }}
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="厨师排行榜" name="chef">
          <div class="ranking-content">
            <!-- 厨师排行榜筛选 -->
            <div class="ranking-filter">
              <el-select v-model="chefTimeRange" placeholder="时间范围">
                <el-option label="本月" value="month"></el-option>
                <el-option label="本季度" value="quarter"></el-option>
                <el-option label="本年" value="year"></el-option>
              </el-select>
              <el-button type="primary" @click="refreshChefRanking">刷新数据</el-button>
            </div>
            
            <!-- 厨师排行榜列表 -->
            <div class="ranking-list">
              <el-table :data="chefRankingList" style="width: 100%">
                <el-table-column label="排名" width="80">
                  <template #default="scope">
                    <div class="rank-number" :class="getRankClass(scope.$index + 1)">
                      {{ scope.$index + 1 }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="chefName" label="厨师姓名" width="120" />
                <el-table-column prop="merchantName" label="所属餐厅" width="150" />
                <el-table-column prop="signatureDishes" label="招牌菜品" width="200" />
                <el-table-column prop="totalSales" label="总销量" width="100" />
                <el-table-column prop="avgScore" label="平均评分" width="100">
                  <template #default="scope">
                    <div class="score">
                      <el-rate v-model="scope.row.avgScore" disabled show-score />
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="rankChange" label="排名变化" width="100">
                  <template #default="scope">
                    <div class="rank-change" :class="getRankChangeClass(scope.row.rankChange)">
                      {{ scope.row.rankChange > 0 ? '↑' : scope.row.rankChange < 0 ? '↓' : '→' }}
                      {{ Math.abs(scope.row.rankChange) || 0 }}
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 排行榜设置 -->
    <div class="ranking-settings">
      <h3>排行榜设置</h3>
      <el-card>
        <el-form :model="rankingSettings" label-width="150px">
          <el-form-item label="餐厅排行榜更新频率">
            <el-select v-model="rankingSettings.merchantUpdateFrequency">
              <el-option label="每小时" value="hourly"></el-option>
              <el-option label="每天" value="daily"></el-option>
              <el-option label="每周" value="weekly"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="菜品排行榜更新频率">
            <el-select v-model="rankingSettings.productUpdateFrequency">
              <el-option label="每小时" value="hourly"></el-option>
              <el-option label="每天" value="daily"></el-option>
              <el-option label="每周" value="weekly"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="厨师排行榜更新频率">
            <el-select v-model="rankingSettings.chefUpdateFrequency">
              <el-option label="每天" value="daily"></el-option>
              <el-option label="每周" value="weekly"></el-option>
              <el-option label="每月" value="monthly"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="排行榜显示数量">
            <el-input-number v-model="rankingSettings.displayCount" :min="5" :max="50" :step="5" />
          </el-form-item>
          <el-form-item label="启用实时排行">
            <el-switch v-model="rankingSettings.realTimeRanking" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveRankingSettings">保存设置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'

// 激活的标签页
const activeTab = ref('merchant')

// 时间范围
const merchantTimeRange = ref('month')
const productTimeRange = ref('month')
const chefTimeRange = ref('month')

// 菜品分类
const productCategory = ref('')

// 图表引用
const merchantChartRef = ref(null)
const productChartRef = ref(null)

// 排行榜设置
const rankingSettings = reactive({
  merchantUpdateFrequency: 'daily',
  productUpdateFrequency: 'daily',
  chefUpdateFrequency: 'weekly',
  displayCount: 20,
  realTimeRanking: false
})

// 模拟餐厅排行榜数据
const merchantRankingList = ref([
  { id: 1, merchantName: '快乐餐厅', salesVolume: 1200, salesAmount: 24000, orderCount: 350, avgScore: 4.8, rankChange: 0 },
  { id: 2, merchantName: '美味小厨', salesVolume: 980, salesAmount: 19600, orderCount: 280, avgScore: 4.6, rankChange: 1 },
  { id: 3, merchantName: '校园食堂', salesVolume: 850, salesAmount: 17000, orderCount: 250, avgScore: 4.3, rankChange: -1 },
  { id: 4, merchantName: '麻辣烫', salesVolume: 760, salesAmount: 15200, orderCount: 220, avgScore: 4.5, rankChange: 2 },
  { id: 5, merchantName: '披萨店', salesVolume: 650, salesAmount: 19500, orderCount: 180, avgScore: 4.7, rankChange: -1 },
  { id: 6, merchantName: '奶茶店', salesVolume: 580, salesAmount: 11600, orderCount: 300, avgScore: 4.4, rankChange: 0 },
  { id: 7, merchantName: '炸鸡店', salesVolume: 450, salesAmount: 13500, orderCount: 150, avgScore: 4.2, rankChange: 1 },
  { id: 8, merchantName: '面馆', salesVolume: 420, salesAmount: 8400, orderCount: 140, avgScore: 4.1, rankChange: -2 },
  { id: 9, merchantName: '寿司店', salesVolume: 380, salesAmount: 15200, orderCount: 120, avgScore: 4.6, rankChange: 0 },
  { id: 10, merchantName: '沙拉店', salesVolume: 320, salesAmount: 9600, orderCount: 100, avgScore: 4.3, rankChange: 1 }
])

// 模拟菜品排行榜数据
const productRankingList = ref([
  { id: 1, productName: '红烧肉', merchantName: '快乐餐厅', salesVolume: 320, salesAmount: 9600, price: 30, avgScore: 4.9, rankChange: 0 },
  { id: 2, productName: '宫保鸡丁', merchantName: '美味小厨', salesVolume: 280, salesAmount: 7000, price: 25, avgScore: 4.7, rankChange: 1 },
  { id: 3, productName: '麻辣烫', merchantName: '麻辣烫', salesVolume: 260, salesAmount: 5200, price: 20, avgScore: 4.5, rankChange: -1 },
  { id: 4, productName: '披萨', merchantName: '披萨店', salesVolume: 240, salesAmount: 9600, price: 40, avgScore: 4.8, rankChange: 2 },
  { id: 5, productName: '奶茶', merchantName: '奶茶店', salesVolume: 350, salesAmount: 7000, price: 20, avgScore: 4.4, rankChange: 0 },
  { id: 6, productName: '炸鸡', merchantName: '炸鸡店', salesVolume: 180, salesAmount: 5400, price: 30, avgScore: 4.3, rankChange: -1 },
  { id: 7, productName: '拉面', merchantName: '面馆', salesVolume: 160, salesAmount: 3200, price: 20, avgScore: 4.2, rankChange: 1 },
  { id: 8, productName: '寿司', merchantName: '寿司店', salesVolume: 140, salesAmount: 5600, price: 40, avgScore: 4.6, rankChange: 0 },
  { id: 9, productName: '沙拉', merchantName: '沙拉店', salesVolume: 120, salesAmount: 3600, price: 30, avgScore: 4.3, rankChange: 1 },
  { id: 10, productName: '炒饭', merchantName: '校园食堂', salesVolume: 220, salesAmount: 4400, price: 20, avgScore: 4.1, rankChange: -2 }
])

// 模拟厨师排行榜数据
const chefRankingList = ref([
  { id: 1, chefName: '王大厨', merchantName: '快乐餐厅', signatureDishes: '红烧肉,糖醋排骨', totalSales: 1500, avgScore: 4.9, rankChange: 0 },
  { id: 2, chefName: '李师傅', merchantName: '美味小厨', signatureDishes: '宫保鸡丁,鱼香肉丝', totalSales: 1200, avgScore: 4.7, rankChange: 1 },
  { id: 3, chefName: '张厨师', merchantName: '麻辣烫', signatureDishes: '麻辣烫,麻辣香锅', totalSales: 1000, avgScore: 4.5, rankChange: -1 },
  { id: 4, chefName: '刘师傅', merchantName: '披萨店', signatureDishes: '意式披萨,牛排', totalSales: 900, avgScore: 4.8, rankChange: 2 },
  { id: 5, chefName: '陈大厨', merchantName: '校园食堂', signatureDishes: '炒饭,炒菜', totalSales: 800, avgScore: 4.3, rankChange: 0 }
])

// 初始化图表
onMounted(() => {
  initMerchantChart()
  initProductChart()
})

// 初始化餐厅排行榜图表
function initMerchantChart() {
  if (!merchantChartRef.value) return
  
  const chart = echarts.init(merchantChartRef.value)
  
  const merchantNames = merchantRankingList.value.map(item => item.merchantName)
  const salesVolumes = merchantRankingList.value.map(item => item.salesVolume)
  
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
      data: merchantNames,
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '销量'
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        data: salesVolumes,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#FF6347' },
            { offset: 1, color: '#FF8C00' }
          ])
        },
        label: {
          show: true,
          position: 'top'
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

// 初始化菜品排行榜图表
function initProductChart() {
  if (!productChartRef.value) return
  
  const chart = echarts.init(productChartRef.value)
  
  const productNames = productRankingList.value.map(item => item.productName)
  const salesVolumes = productRankingList.value.map(item => item.salesVolume)
  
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
      data: productNames,
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '销量'
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        data: salesVolumes,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4682B4' },
            { offset: 1, color: '#87CEEB' }
          ])
        },
        label: {
          show: true,
          position: 'top'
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

// 获取排名样式
function getRankClass(rank) {
  if (rank === 1) return 'rank-first'
  if (rank === 2) return 'rank-second'
  if (rank === 3) return 'rank-third'
  return ''
}

// 获取排名变化样式
function getRankChangeClass(change) {
  if (change > 0) return 'rank-up'
  if (change < 0) return 'rank-down'
  return ''
}

// 刷新餐厅排行榜
function refreshMerchantRanking() {
  // 实际项目中这里会调用API刷新数据
  console.log('刷新餐厅排行榜数据:', merchantTimeRange.value)
  // 模拟刷新
  setTimeout(() => {
    initMerchantChart()
  }, 500)
}

// 刷新菜品排行榜
function refreshProductRanking() {
  // 实际项目中这里会调用API刷新数据
  console.log('刷新菜品排行榜数据:', productTimeRange.value, productCategory.value)
  // 模拟刷新
  setTimeout(() => {
    initProductChart()
  }, 500)
}

// 刷新厨师排行榜
function refreshChefRanking() {
  // 实际项目中这里会调用API刷新数据
  console.log('刷新厨师排行榜数据:', chefTimeRange.value)
}

// 保存排行榜设置
function saveRankingSettings() {
  // 实际项目中这里会调用API保存设置
  console.log('保存排行榜设置:', rankingSettings)
  // 模拟保存成功
  alert('设置保存成功！')
}
</script>

<style scoped>
.admin-ranking {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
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

.ranking-tabs {
  margin-bottom: 30px;
}

.ranking-content {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.ranking-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  align-items: center;
}

.chart-container {
  margin-bottom: 30px;
}

.chart-container h3 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 20px 0;
}

.chart {
  height: 400px;
}

.ranking-list {
  margin-top: 20px;
}

.rank-number {
  display: inline-block;
  width: 30px;
  height: 30px;
  line-height: 30px;
  text-align: center;
  border-radius: 50%;
  font-weight: bold;
  color: white;
}

.rank-first {
  background-color: #FFD700;
}

.rank-second {
  background-color: #C0C0C0;
}

.rank-third {
  background-color: #CD7F32;
}

.rank-number:not(.rank-first):not(.rank-second):not(.rank-third) {
  background-color: #909399;
}

.rank-change {
  font-weight: bold;
}

.rank-up {
  color: #67C23A;
}

.rank-down {
  color: #F56C6C;
}

.score {
  display: flex;
  align-items: center;
}

.ranking-settings {
  margin-top: 30px;
}

.ranking-settings h3 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 20px 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .ranking-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .chart {
    height: 300px;
  }
  
  .ranking-list {
    overflow-x: auto;
  }
}
</style>