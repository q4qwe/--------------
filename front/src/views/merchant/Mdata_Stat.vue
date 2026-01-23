<template>
  <div class="merchant-data-container">
    <h2 class="page-title">数据统计</h2>
    
    <!-- 时间筛选 -->
    <div class="time-filter">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        @change="handleDateChange"
      />
      <el-button type="primary" @click="refreshData">刷新数据</el-button>
    </div>
    
    <!-- 今日概览 -->
    <div class="overview-section">
      <h3>今日概览</h3>
      <div class="overview-cards">
        <div class="overview-card">
          <div class="card-header">
            <span class="card-title">今日订单数</span>
            <span class="card-icon">📊</span>
          </div>
          <div class="card-body">
            <span class="card-value">{{ todayStats.orderCount }}</span>
            <span class="card-change" :class="todayStats.orderChange >= 0 ? 'positive' : 'negative'">
              {{ todayStats.orderChange >= 0 ? '+' : '' }}{{ todayStats.orderChange }}%
            </span>
          </div>
        </div>
        
        <div class="overview-card">
          <div class="card-header">
            <span class="card-title">今日销售额</span>
            <span class="card-icon">💰</span>
          </div>
          <div class="card-body">
            <span class="card-value">¥{{ todayStats.salesAmount.toFixed(2) }}</span>
            <span class="card-change" :class="todayStats.salesChange >= 0 ? 'positive' : 'negative'">
              {{ todayStats.salesChange >= 0 ? '+' : '' }}{{ todayStats.salesChange }}%
            </span>
          </div>
        </div>
        
        <div class="overview-card">
          <div class="card-header">
            <span class="card-title">今日客单价</span>
            <span class="card-icon">👤</span>
          </div>
          <div class="card-body">
            <span class="card-value">¥{{ todayStats.averageOrder.toFixed(2) }}</span>
            <span class="card-change" :class="todayStats.averageChange >= 0 ? 'positive' : 'negative'">
              {{ todayStats.averageChange >= 0 ? '+' : '' }}{{ todayStats.averageChange }}%
            </span>
          </div>
        </div>
        
        <div class="overview-card">
          <div class="card-header">
            <span class="card-title">今日新增用户</span>
            <span class="card-icon">👥</span>
          </div>
          <div class="card-body">
            <span class="card-value">{{ todayStats.newUsers }}</span>
            <span class="card-change" :class="todayStats.newUsersChange >= 0 ? 'positive' : 'negative'">
              {{ todayStats.newUsersChange >= 0 ? '+' : '' }}{{ todayStats.newUsersChange }}%
            </span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 销量趋势 -->
    <div class="chart-section">
      <h3>销量趋势</h3>
      <div class="chart-container">
        <div ref="salesChart" class="chart"></div>
      </div>
    </div>
    
    <!-- 商品销量排行 -->
    <div class="chart-section">
      <h3>商品销量排行</h3>
      <div class="chart-container">
        <div ref="productChart" class="chart"></div>
      </div>
    </div>
    
    <!-- 订单状态分布 -->
    <div class="chart-section">
      <h3>订单状态分布</h3>
      <div class="chart-container">
        <div ref="orderStatusChart" class="chart"></div>
      </div>
    </div>
    
    <!-- 学生反馈统计 -->
    <div class="feedback-section">
      <h3>学生反馈统计</h3>
      <div class="feedback-stats">
        <div class="feedback-item">
          <span class="feedback-label">平均评分：</span>
          <span class="feedback-value">{{ feedbackStats.averageRating }}分</span>
        </div>
        <div class="feedback-item">
          <span class="feedback-label">好评率：</span>
          <span class="feedback-value">{{ feedbackStats.goodRate }}%</span>
        </div>
        <div class="feedback-item">
          <span class="feedback-label">评论数：</span>
          <span class="feedback-value">{{ feedbackStats.commentCount }}条</span>
        </div>
        <div class="feedback-item">
          <span class="feedback-label">未回复评论：</span>
          <span class="feedback-value">{{ feedbackStats.unrepliedCount }}条</span>
        </div>
      </div>
      
      <!-- 最新评论 -->
      <div class="latest-comments">
        <h4>最新评论</h4>
        <div class="comment-item" v-for="comment in latestComments" :key="comment.id">
          <div class="comment-header">
            <span class="comment-user">{{ comment.studentName }}</span>
            <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            <div class="comment-rating">
              <span v-for="i in 5" :key="i" class="star" :class="i <= comment.rating ? 'filled' : ''">★</span>
            </div>
          </div>
          <div class="comment-content">{{ comment.content }}</div>
          <div class="comment-reply" v-if="comment.merchantReply">
            <span class="reply-label">商家回复：</span>
            <span class="reply-content">{{ comment.merchantReply }}</span>
          </div>
          <el-button v-else size="small" type="primary" @click="replyComment(comment.id)">
            回复
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue';
import { useMerchantStore } from '../../stores/user/merchant-store';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';

const merchantStore = useMerchantStore();

// 状态变量
const dateRange = ref([]);
const loading = ref(false);

// 今日统计数据
const todayStats = ref({
  orderCount: 128,
  orderChange: 15.6,
  salesAmount: 3280.50,
  salesChange: 12.3,
  averageOrder: 25.63,
  averageChange: -2.1,
  newUsers: 23,
  newUsersChange: 8.7
});

// 反馈统计数据
const feedbackStats = ref({
  averageRating: 4.5,
  goodRate: 85,
  commentCount: 328,
  unrepliedCount: 12
});

// 最新评论
const latestComments = ref([
  {
    id: 1,
    studentName: '张三',
    rating: 5,
    content: '味道很好，送餐速度也很快，下次还会光顾！',
    createdAt: new Date(),
    merchantReply: null
  },
  {
    id: 2,
    studentName: '李四',
    rating: 4,
    content: '菜品不错，就是包装有点简陋',
    createdAt: new Date(Date.now() - 3600000),
    merchantReply: '感谢您的反馈，我们会改进包装质量！'
  },
  {
    id: 3,
    studentName: '王五',
    rating: 3,
    content: '味道一般，价格有点贵',
    createdAt: new Date(Date.now() - 7200000),
    merchantReply: null
  }
]);

// 图表引用
const salesChart = ref(null);
const productChart = ref(null);
const orderStatusChart = ref(null);

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN');
};

// 处理日期变化
const handleDateChange = () => {
  refreshData();
};

// 刷新数据
const refreshData = async () => {
  loading.value = true;
  try {
    // 这里需要调用实际的数据接口，暂时模拟
    // const response = await merchantStore.getMerchantStats(merchantId);
    // if (response.success) {
    //   todayStats.value = response.data.todayStats;
    //   feedbackStats.value = response.data.feedbackStats;
    //   latestComments.value = response.data.latestComments;
    // }
    
    // 模拟数据加载
    setTimeout(() => {
      ElMessage.success('数据刷新成功');
      initCharts();
    }, 1000);
  } catch (error) {
    ElMessage.error('数据刷新失败');
  } finally {
    loading.value = false;
  }
};

// 回复评论
const replyComment = (commentId) => {
  // 跳转到评论回复页面
  console.log('回复评论:', commentId);
};

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    initSalesChart();
    initProductChart();
    initOrderStatusChart();
  });
};

// 初始化销量趋势图表
const initSalesChart = () => {
  if (!salesChart.value) return;
  
  const chart = echarts.init(salesChart.value);
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: ¥{c}'
    },
    xAxis: {
      type: 'category',
      data: ['1月1日', '1月2日', '1月3日', '1月4日', '1月5日', '1月6日', '1月7日']
    },
    yAxis: {
      type: 'value',
      name: '销售额（元）'
    },
    series: [{
      data: [2800, 3200, 2900, 3500, 3100, 3800, 3280],
      type: 'line',
      smooth: true,
      areaStyle: {
        color: 'rgba(84, 112, 198, 0.3)'
      },
      lineStyle: {
        width: 3,
        color: '#5470c6'
      },
      itemStyle: {
        color: '#5470c6'
      }
    }]
  };
  chart.setOption(option);
  
  // 窗口大小变化时重新渲染图表
  window.addEventListener('resize', () => {
    chart.resize();
  });
};

// 初始化商品销量排行图表
const initProductChart = () => {
  if (!productChart.value) return;
  
  const chart = echarts.init(productChart.value);
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'value',
      name: '销量（份）'
    },
    yAxis: {
      type: 'category',
      data: ['红烧肉', '宫保鸡丁', '鱼香肉丝', '糖醋排骨', '麻婆豆腐', '水煮鱼', '回锅肉'],
      axisLabel: {
        interval: 0,
        rotate: 0
      }
    },
    series: [{
      data: [128, 105, 98, 86, 78, 65, 52],
      type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#ff7f50' },
          { offset: 1, color: '#ff4500' }
        ])
      }
    }]
  };
  chart.setOption(option);
  
  // 窗口大小变化时重新渲染图表
  window.addEventListener('resize', () => {
    chart.resize();
  });
};

// 初始化订单状态分布图表
const initOrderStatusChart = () => {
  if (!orderStatusChart.value) return;
  
  const chart = echarts.init(orderStatusChart.value);
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: ['待支付', '待接单', '待配送', '待收货', '已完成', '已取消']
    },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 12, name: '待支付' },
        { value: 18, name: '待接单' },
        { value: 25, name: '待配送' },
        { value: 30, name: '待收货' },
        { value: 128, name: '已完成' },
        { value: 8, name: '已取消' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  };
  chart.setOption(option);
  
  // 窗口大小变化时重新渲染图表
  window.addEventListener('resize', () => {
    chart.resize();
  });
};

// 初始化
onMounted(() => {
  // 设置默认日期范围为最近7天
  const end = new Date();
  const start = new Date();
  start.setDate(start.getDate() - 6);
  dateRange.value = [start, end];
  
  refreshData();
});
</script>

<style scoped>
.merchant-data-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.time-filter {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  align-items: center;
}

.overview-section {
  margin-bottom: 40px;
}

.overview-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #333;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.overview-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.overview-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.card-title {
  font-size: 14px;
  color: #666;
}

.card-icon {
  font-size: 20px;
}

.card-body {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.card-change {
  font-size: 14px;
  font-weight: bold;
}

.card-change.positive {
  color: #67c23a;
}

.card-change.negative {
  color: #f56c6c;
}

.chart-section {
  margin-bottom: 40px;
}

.chart-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #333;
}

.chart-container {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.chart {
  width: 100%;
  height: 400px;
}

.feedback-section {
  margin-bottom: 40px;
}

.feedback-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #333;
}

.feedback-stats {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.feedback-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.feedback-label {
  font-size: 14px;
  color: #666;
}

.feedback-value {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.latest-comments {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.latest-comments h4 {
  font-size: 16px;
  margin-bottom: 20px;
  color: #333;
}

.comment-item {
  padding: 15px 0;
  border-bottom: 1px dashed #eee;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.comment-user {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-rating {
  display: flex;
  gap: 2px;
}

.star {
  color: #e6e6e6;
  font-size: 14px;
}

.star.filled {
  color: #ffd93d;
}

.comment-content {
  font-size: 14px;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.5;
}

.comment-reply {
  font-size: 14px;
  color: #666;
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  margin-top: 10px;
}

.reply-label {
  font-weight: bold;
  margin-right: 5px;
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .time-filter {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .feedback-stats {
    flex-direction: column;
    gap: 15px;
  }
}
</style>