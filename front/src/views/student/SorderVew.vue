<template>
  <div class="order-container">
    <AppHeader />
    <el-main class="main-content">
      <h2 class="page-title">我的订单</h2>
    
    <!-- 订单状态筛选 -->
    <div class="order-filter">
      <el-tabs v-model="activeStatus" @tab-click="handleStatusChange">
        <el-tab-pane label="全部" name="all"></el-tab-pane>
        <el-tab-pane label="待支付" name="1"></el-tab-pane>
        <el-tab-pane label="待接单" name="2"></el-tab-pane>
        <el-tab-pane label="待配送" name="3"></el-tab-pane>
        <el-tab-pane label="待收货" name="4"></el-tab-pane>
        <el-tab-pane label="已完成" name="5"></el-tab-pane>
        <el-tab-pane label="已取消" name="6"></el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 订单列表 -->
    <div class="order-list">
      <div v-if="loading" class="loading">
        <el-skeleton :rows="3" animated />
      </div>
      <div v-else-if="orders.length === 0" class="empty">
        <el-empty description="暂无订单" />
      </div>
      <div v-else class="order-item" v-for="order in orders" :key="order.id">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ formatTime(order.createdAt) }}</span>
          </div>
          <div class="order-status" :class="getStatusClass(order.orderStatus)">
            {{ getStatusText(order.orderStatus) }}
          </div>
        </div>
        
        <div class="order-content">
          <div class="order-items" v-for="(item, index) in order.orderItems" :key="index">
            <div class="item-info">
              <span class="item-name">{{ item.productName }}</span>
              <span class="item-quantity">x{{ item.quantity }}</span>
              <span class="item-price">¥{{ item.unitPrice.toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <div class="order-footer">
          <div class="order-amount">
            共{{ order.orderItems?.length || 0 }}件商品 合计：¥{{ order.actualAmount.toFixed(2) }}
          </div>
          <div class="order-actions">
            <el-button v-if="order.orderStatus === 1" type="primary" size="small" @click="payOrder(order.id)">
              立即支付
            </el-button>
            <el-button v-if="order.orderStatus === 1" size="small" @click="cancelOrder(order.id)">
              取消订单
            </el-button>
            <el-button v-if="order.orderStatus === 4" type="primary" size="small" @click="confirmReceipt(order.id)">
              确认收货
            </el-button>
            <el-button v-if="order.orderStatus === 5" size="small" @click="viewComment(order.id)">
              查看评价
            </el-button>
            <el-button v-if="order.orderStatus === 5 && !order.hasComment" size="small" @click="goToComment(order.id)">
              去评价
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 取消订单弹窗 -->
    <el-dialog v-model="cancelDialogVisible" title="取消订单">
      <el-form :model="cancelForm">
        <el-form-item label="取消原因">
          <el-input
            v-model="cancelForm.reason"
            type="textarea"
            rows="3"
            placeholder="请输入取消原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCancel">确认取消</el-button>
      </template>
    </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useStudentStore } from '../../stores/user/student-store';
import { ElMessage } from 'element-plus';
import AppHeader from '@/components/common/AppHeader.vue';
import AppFooter from '@/components/common/AppFooter.vue';

const router = useRouter();
const studentStore = useStudentStore();

// 状态变量
const activeStatus = ref('all');
const orders = ref([]);
const loading = ref(false);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);

// 取消订单弹窗
const cancelDialogVisible = ref(false);
const cancelForm = ref({ reason: '' });
const currentOrderId = ref(null);

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '待支付',
    2: '待接单',
    3: '待配送',
    4: '待收货',
    5: '已完成',
    6: '已取消'
  };
  return statusMap[status] || '未知';
};

// 获取状态样式
const getStatusClass = (status) => {
  const classMap = {
    1: 'status-pending',
    2: 'status-processing',
    3: 'status-delivery',
    4: 'status-shipping',
    5: 'status-completed',
    6: 'status-cancelled'
  };
  return classMap[status] || '';
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN');
};

// 处理状态变化
const handleStatusChange = (tab) => {
  pageNum.value = 1;
  fetchOrders();
};

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  fetchOrders();
};

// 处理分页当前页变化
const handleCurrentChange = (current) => {
  pageNum.value = current;
  fetchOrders();
};

// 获取订单列表
const fetchOrders = async () => {
  loading.value = true;
  try {
    // 这里需要调用实际的订单接口，暂时模拟
    const studentId = 1; // 假设当前学生ID
    const status = activeStatus.value === 'all' ? null : parseInt(activeStatus.value);
    
    // 模拟数据
    const mockOrders = [
      {
        id: 1,
        orderNo: '20260114123456',
        studentId: 1,
        merchantId: 1,
        totalAmount: 25.00,
        discountAmount: 3.00,
        deliveryFee: 2.00,
        actualAmount: 24.00,
        deliveryAddress: 'XX宿舍楼101',
        contactName: '张三',
        contactPhone: '13800138001',
        orderStatus: 4,
        createdAt: new Date(),
        orderItems: [
          { productName: '红烧肉', quantity: 1, unitPrice: 20.00 },
          { productName: '米饭', quantity: 1, unitPrice: 3.00 }
        ]
      },
      {
        id: 2,
        orderNo: '20260114123457',
        studentId: 1,
        merchantId: 2,
        totalAmount: 18.00,
        discountAmount: 0.00,
        deliveryFee: 2.00,
        actualAmount: 20.00,
        deliveryAddress: 'XX宿舍楼101',
        contactName: '张三',
        contactPhone: '13800138001',
        orderStatus: 5,
        createdAt: new Date(Date.now() - 86400000),
        orderItems: [
          { productName: '宫保鸡丁', quantity: 1, unitPrice: 16.00 },
          { productName: '米饭', quantity: 1, unitPrice: 2.00 }
        ],
        hasComment: false
      }
    ];
    
    // 过滤状态
    const filteredOrders = status ? mockOrders.filter(o => o.orderStatus === status) : mockOrders;
    orders.value = filteredOrders;
    total.value = filteredOrders.length;
  } catch (error) {
    ElMessage.error('获取订单失败');
  } finally {
    loading.value = false;
  }
};

// 支付订单
const payOrder = (orderId) => {
  // 这里需要调用支付接口
  ElMessage.info('跳转到支付页面');
};

// 取消订单
const cancelOrder = (orderId) => {
  currentOrderId.value = orderId;
  cancelDialogVisible.value = true;
};

// 提交取消
const submitCancel = async () => {
  if (!cancelForm.value.reason) {
    ElMessage.warning('请输入取消原因');
    return;
  }
  
  try {
    // 这里需要调用取消订单接口
    ElMessage.success('订单已取消');
    cancelDialogVisible.value = false;
    cancelForm.value.reason = '';
    // 重新获取订单列表
    fetchOrders();
  } catch (error) {
    ElMessage.error('取消失败，请重试');
  }
};

// 确认收货
const confirmReceipt = async (orderId) => {
  try {
    // 这里需要调用确认收货接口
    ElMessage.success('收货成功');
    // 重新获取订单列表
    fetchOrders();
  } catch (error) {
    ElMessage.error('确认失败，请重试');
  }
};

// 查看评价
const viewComment = (orderId) => {
  // 跳转到评价详情
  router.push(`/student/comment?orderId=${orderId}`);
};

// 去评价
const goToComment = (orderId) => {
  // 跳转到评价页面
  router.push(`/student/comment?orderId=${orderId}&action=add`);
};

// 初始化
onMounted(() => {
  fetchOrders();
});
</script>

<style scoped>
.order-container {
  min-height: 100vh;
  background: #f8f9fa;
  position: relative;
}

.order-container::before {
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
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.order-filter {
  margin-bottom: 30px;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.order-list {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.order-item {
  border-bottom: 1px solid #eee;
  padding: 20px 0;
}

.order-item:last-child {
  border-bottom: none;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.order-info {
  display: flex;
  gap: 20px;
}

.order-no {
  font-size: 14px;
  color: #666;
}

.order-time {
  font-size: 14px;
  color: #999;
}

.order-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-processing {
  background: #cce7ff;
  color: #004085;
}

.status-delivery {
  background: #d1ecf1;
  color: #0c5460;
}

.status-shipping {
  background: #e7f3ff;
  color: #0066cc;
}

.status-completed {
  background: #d4edda;
  color: #155724;
}

.status-cancelled {
  background: #f8d7da;
  color: #721c24;
}

.order-content {
  margin-bottom: 15px;
}

.order-items {
  margin-bottom: 10px;
}

.item-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.item-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.item-quantity {
  font-size: 14px;
  color: #666;
}

.item-price {
  font-size: 14px;
  color: #333;
  font-weight: bold;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px dashed #eee;
}

.order-amount {
  font-size: 14px;
  color: #333;
}

.order-amount strong {
  color: #ff4d4f;
  font-size: 16px;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 30px;
  text-align: center;
}

.loading {
  padding: 20px 0;
}

.empty {
  padding: 40px 0;
}
</style>