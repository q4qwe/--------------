<template>
  <div class="merchant-order-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Ticket /></el-icon>
          订单管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" @click="refreshOrders">
            <el-icon><Refresh /></el-icon>
            刷新订单
          </el-button>
        </div>
      </div>

      <!-- 订单统计 -->
      <div class="order-stats">
        <div class="stats-card">
          <div class="stat-item">
            <div class="stat-number">{{ totalOrders }}</div>
            <div class="stat-label">全部订单</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ pendingOrders }}</div>
            <div class="stat-label">待处理</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ deliveringOrders }}</div>
            <div class="stat-label">待配送</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ completedOrders }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </div>
      </div>

      <!-- 搜索和筛选 -->
      <div class="order-filter">
        <div class="filter-card">
          <div class="filter-row">
            <div class="filter-item">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索订单号、顾客姓名"
                prefix-icon="Search"
                @keyup.enter="handleSearch"
              >
                <template #append>
                  <el-button @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </div>
            <div class="filter-item">
              <el-select v-model="statusFilter" placeholder="订单状态" @change="handleFilter">
                <el-option label="全部" value="" />
                <el-option label="待处理" value="pending" />
                <el-option label="待配送" value="delivering" />
                <el-option label="已完成" value="completed" />
                <el-option label="已取消" value="cancelled" />
              </el-select>
            </div>
            <div class="filter-item">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                @change="handleFilter"
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 订单列表 -->
      <div class="order-list">
        <div class="list-card">
          <el-table
            :data="filteredOrders"
            style="width: 100%"
            border
            stripe
            @row-click="viewOrderDetail"
          >
            <el-table-column prop="id" label="订单号" width="180" />
            <el-table-column label="顾客信息" width="200">
              <template #default="scope">
                <div class="customer-info">
                  <div class="customer-name">{{ scope.row.customer.name }}</div>
                  <div class="customer-phone">{{ scope.row.customer.phone }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="订单内容" min-width="300">
              <template #default="scope">
                <div class="order-dishes">
                  <div 
                    v-for="(dish, index) in scope.row.dishes" 
                    :key="index"
                    class="dish-item"
                  >
                    {{ dish.name }} × {{ dish.quantity }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="订单金额" width="100">
              <template #default="scope">
                <span class="order-amount">¥{{ scope.row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="下单时间" width="180">
              <template #default="scope">
                {{ scope.row.createTime }}
              </template>
            </el-table-column>
            <el-table-column label="订单状态" width="120">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <div class="order-actions">
                  <el-button 
                    v-if="scope.row.status === 'pending'" 
                    type="primary" 
                    size="small"
                    @click.stop="handleOrder(scope.row)"
                  >
                    处理订单
                  </el-button>
                  <el-button 
                    v-else-if="scope.row.status === 'delivering'" 
                    type="success" 
                    size="small"
                    @click.stop="assignDelivery(scope.row)"
                  >
                    分配配送
                  </el-button>
                  <el-button 
                    v-else 
                    type="info" 
                    size="small"
                    @click.stop="viewOrderDetail(scope.row)"
                  >
                    查看详情
                  </el-button>
                  <el-button 
                    v-if="scope.row.status === 'pending'" 
                    type="danger" 
                    size="small"
                    @click.stop="cancelOrder(scope.row.id)"
                  >
                    取消订单
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredOrders.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 订单详情对话框 -->
      <el-dialog
        v-model="showDetailDialog"
        title="订单详情"
        width="700px"
        destroy-on-close
      >
        <div v-if="selectedOrder" class="order-detail">
          <div class="detail-section">
            <h3 class="section-title">基本信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">订单号：</span>
                <span class="detail-value">{{ selectedOrder.id }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">订单状态：</span>
                <el-tag :type="getStatusType(selectedOrder.status)">
                  {{ getStatusText(selectedOrder.status) }}
                </el-tag>
              </div>
              <div class="detail-item">
                <span class="detail-label">下单时间：</span>
                <span class="detail-value">{{ selectedOrder.createTime }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">顾客信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">姓名：</span>
                <span class="detail-value">{{ selectedOrder.customer.name }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">电话：</span>
                <span class="detail-value">{{ selectedOrder.customer.phone }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">地址：</span>
                <span class="detail-value">{{ selectedOrder.customer.address }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">订单内容</h3>
            <el-table :data="selectedOrder.dishes" style="width: 100%">
              <el-table-column prop="name" label="菜品名称" />
              <el-table-column prop="quantity" label="数量" width="80" />
              <el-table-column prop="price" label="单价" width="100">
                <template #default="scope">
                  ¥{{ scope.row.price }}
                </template>
              </el-table-column>
              <el-table-column label="小计" width="100">
                <template #default="scope">
                  ¥{{ scope.row.price * scope.row.quantity }}
                </template>
              </el-table-column>
            </el-table>
          </div>

          <div class="detail-section">
            <h3 class="section-title">费用明细</h3>
            <div class="cost-details">
              <div class="cost-row">
                <span class="cost-label">商品总额：</span>
                <span class="cost-value">¥{{ selectedOrder.amount }}</span>
              </div>
              <div class="cost-row">
                <span class="cost-label">配送费：</span>
                <span class="cost-value">¥{{ selectedOrder.deliveryFee }}</span>
              </div>
              <div class="cost-row total">
                <span class="cost-label">总计：</span>
                <span class="cost-value">¥{{ selectedOrder.totalAmount }}</span>
              </div>
            </div>
          </div>

          <div v-if="selectedOrder.notes" class="detail-section">
            <h3 class="section-title">顾客备注</h3>
            <div class="order-notes">{{ selectedOrder.notes }}</div>
          </div>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showDetailDialog = false">关闭</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 分配配送对话框 -->
      <el-dialog
        v-model="showDeliveryDialog"
        title="分配配送"
        width="500px"
        destroy-on-close
      >
        <div class="delivery-form">
          <el-form :model="deliveryForm" label-width="100px">
            <el-form-item label="订单号">
              <el-input v-model="deliveryForm.orderId" disabled />
            </el-form-item>
            <el-form-item label="配送员">
              <el-select v-model="deliveryForm.deliveryPerson" placeholder="选择配送员" required>
                <el-option 
                  v-for="person in deliveryPersons" 
                  :key="person.id" 
                  :label="person.name" 
                  :value="person.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="预计送达时间">
              <el-time-picker
                v-model="deliveryForm.estimatedTime"
                placeholder="选择时间"
                format="HH:mm"
                value-format="HH:mm"
                required
              />
            </el-form-item>
            <el-form-item label="备注">
              <el-input
                v-model="deliveryForm.notes"
                type="textarea"
                placeholder="添加备注信息"
              />
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showDeliveryDialog = false">取消</el-button>
            <el-button type="primary" @click="confirmDelivery">确认分配</el-button>
          </span>
        </template>
      </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Ticket, Refresh, Search, 
  Clock, User, MapLocation, Phone 
} from '@element-plus/icons-vue'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { getMerchantOrders, getOrderById, updateOrderStatus, cancelOrder as cancelOrderApi, assignDeliveryPerson } from '@/api/order/order-api.js'
import { useMerchantStore } from '@/stores/user/merchant-store.js'

// 订单数据
const merchantStore = useMerchantStore()
const orders = ref([])
const searchKeyword = ref('')
const statusFilter = ref('')
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

// 对话框状态
const showDetailDialog = ref(false)
const showDeliveryDialog = ref(false)
const selectedOrder = ref(null)

// 配送表单
const deliveryForm = ref({
  orderId: '',
  deliveryPerson: '',
  estimatedTime: '',
  notes: ''
})

// 配送员列表
const deliveryPersons = ref([
  { id: 1, name: '张三', phone: '13800138001' },
  { id: 2, name: '李四', phone: '13800138002' },
  { id: 3, name: '王五', phone: '13800138003' }
])

// 计算属性：筛选后的订单
const filteredOrders = computed(() => {
  let result = [...orders.value]
  
  // 状态筛选
  if (statusFilter.value) {
    result = result.filter(order => order.status === statusFilter.value)
  }
  
  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(order => 
      order.id.toLowerCase().includes(keyword) ||
      order.customer.name.toLowerCase().includes(keyword)
    )
  }
  
  // 日期筛选
  if (dateRange.value && dateRange.value.length === 2) {
    const startDate = new Date(dateRange.value[0])
    const endDate = new Date(dateRange.value[1])
    endDate.setHours(23, 59, 59, 999)
    
    result = result.filter(order => {
      const orderDate = new Date(order.createTime)
      return orderDate >= startDate && orderDate <= endDate
    })
  }
  
  return result
})

// 订单统计
const totalOrders = computed(() => orders.value.length)
const pendingOrders = computed(() => orders.value.filter(o => o.status === 'pending').length)
const deliveringOrders = computed(() => orders.value.filter(o => o.status === 'delivering').length)
const completedOrders = computed(() => orders.value.filter(o => o.status === 'completed').length)

// 订单状态映射
const getStatusType = (status) => {
  const statusMap = {
    pending: 'warning',
    delivering: 'info',
    completed: 'success',
    cancelled: 'danger'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    pending: '待处理',
    delivering: '待配送',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 刷新订单
const refreshOrders = () => {
  // 模拟从API获取订单数据
  loadOrders()
}

// 加载订单数据
const loadOrders = async () => {
  loading.value = true
  try {
    const merchantId = merchantStore.merchantInfo?.id || 1 // 默认值，实际应该从store中获取
    const response = await getMerchantOrders(
      merchantId,
      statusFilter.value || undefined,
      currentPage.value,
      pageSize.value
    )
    
    if (response.data.success) {
      orders.value = response.data.data.records || response.data.data.list || []
    } else {
      ElMessage.error('获取订单列表失败')
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败')
    // 模拟数据作为 fallback
    orders.value = [
      {
        id: 'ORD20240114001',
        customer: {
          name: '小明',
          phone: '13800138000',
          address: '学生宿舍1号楼301'
        },
        dishes: [
          { name: '麻婆豆腐', quantity: 1, price: 38 },
          { name: '回锅肉', quantity: 1, price: 48 },
          { name: '米饭', quantity: 2, price: 2 }
        ],
        amount: 88,
        deliveryFee: 5,
        totalAmount: 93,
        status: 'pending',
        createTime: '2024-01-14 12:30:45',
        notes: '少辣，多放葱花'
      },
      {
        id: 'ORD20240114002',
        customer: {
          name: '小红',
          phone: '13900139000',
          address: '学生宿舍2号楼402'
        },
        dishes: [
          { name: '水煮鱼', quantity: 1, price: 88 },
          { name: '宫保鸡丁', quantity: 1, price: 48 },
          { name: '米饭', quantity: 2, price: 2 }
        ],
        amount: 128,
        deliveryFee: 5,
        totalAmount: 133,
        status: 'delivering',
        createTime: '2024-01-14 11:45:22'
      },
      {
        id: 'ORD20240114003',
        customer: {
          name: '小李',
          phone: '13700137000',
          address: '学生宿舍3号楼203'
        },
        dishes: [
          { name: '鱼香肉丝', quantity: 1, price: 48 },
          { name: '米饭', quantity: 1, price: 2 }
        ],
        amount: 50,
        deliveryFee: 5,
        totalAmount: 55,
        status: 'completed',
        createTime: '2024-01-14 10:30:15'
      },
      {
        id: 'ORD20240113001',
        customer: {
          name: '小张',
          phone: '13600136000',
          address: '学生宿舍4号楼504'
        },
        dishes: [
          { name: '辣子鸡', quantity: 1, price: 68 },
          { name: '酸辣土豆丝', quantity: 1, price: 22 },
          { name: '米饭', quantity: 2, price: 2 }
        ],
        amount: 92,
        deliveryFee: 5,
        totalAmount: 97,
        status: 'completed',
        createTime: '2024-01-13 19:20:33'
      },
      {
        id: 'ORD20240113002',
        customer: {
          name: '小王',
          phone: '13500135000',
          address: '学生宿舍5号楼105'
        },
        dishes: [
          { name: '毛血旺', quantity: 1, price: 78 },
          { name: '米饭', quantity: 2, price: 2 }
        ],
        amount: 80,
        deliveryFee: 5,
        totalAmount: 85,
        status: 'cancelled',
        createTime: '2024-01-13 18:15:47',
        notes: '不要太辣'
      }
    ]
  } finally {
    loading.value = false
  }
}

// 搜索订单
const handleSearch = () => {
  currentPage.value = 1
}

// 筛选订单
const handleFilter = () => {
  currentPage.value = 1
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 处理订单
const handleOrder = async (order) => {
  try {
    const response = await updateOrderStatus(order.id, 'delivering')
    if (response.data.success) {
      order.status = 'delivering'
      ElMessage.success(`订单 ${order.id} 已处理，等待配送`)
    } else {
      ElMessage.error('处理订单失败')
    }
  } catch (error) {
    console.error('处理订单失败:', error)
    ElMessage.error('处理订单失败')
    // 模拟处理成功
    order.status = 'delivering'
    ElMessage.success(`订单 ${order.id} 已处理，等待配送`)
  }
}

// 分配配送
const assignDelivery = (order) => {
  deliveryForm.value.orderId = order.id
  showDeliveryDialog.value = true
}

// 确认配送分配
const confirmDelivery = async () => {
  try {
    const response = await assignDeliveryPerson(deliveryForm.value.orderId, deliveryForm.value.deliveryPerson)
    if (response.data.success) {
      const order = orders.value.find(o => o.id === deliveryForm.value.orderId)
      if (order) {
        order.status = 'completed'
        ElMessage.success(`订单 ${order.id} 已分配配送`)
        showDeliveryDialog.value = false
        // 重置表单
        deliveryForm.value = {
          orderId: '',
          deliveryPerson: '',
          estimatedTime: '',
          notes: ''
        }
      }
    } else {
      ElMessage.error('分配配送失败')
    }
  } catch (error) {
    console.error('分配配送失败:', error)
    ElMessage.error('分配配送失败')
    // 模拟分配成功
    const order = orders.value.find(o => o.id === deliveryForm.value.orderId)
    if (order) {
      order.status = 'completed'
      ElMessage.success(`订单 ${order.id} 已分配配送`)
      showDeliveryDialog.value = false
      // 重置表单
      deliveryForm.value = {
        orderId: '',
        deliveryPerson: '',
        estimatedTime: '',
        notes: ''
      }
    }
  }
}

// 取消订单
const cancelOrder = (orderId) => {
  ElMessageBox.confirm('确定要取消这个订单吗？', '取消订单', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await cancelOrderApi(orderId, '商家取消')
      if (response.data.success) {
        const order = orders.value.find(o => o.id === orderId)
        if (order) {
          order.status = 'cancelled'
          ElMessage.success(`订单 ${orderId} 已取消`)
        }
      } else {
        ElMessage.error('取消订单失败')
      }
    } catch (error) {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
      // 模拟取消成功
      const order = orders.value.find(o => o.id === orderId)
      if (order) {
        order.status = 'cancelled'
        ElMessage.success(`订单 ${orderId} 已取消`)
      }
    }
  }).catch(() => {
    // 取消操作
  })
}

// 查看订单详情
const viewOrderDetail = (order) => {
  selectedOrder.value = order
  showDetailDialog.value = true
}

// 页面加载时初始化
onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.merchant-order-page {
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

.page-actions {
  display: flex;
  gap: 10px;
}

/* 订单统计样式 */
.order-stats {
  margin-bottom: 30px;
}

.stats-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 20px;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #e9ecef;
  transform: translateY(-2px);
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

/* 筛选区域样式 */
.order-filter {
  margin-bottom: 30px;
}

.filter-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.filter-row {
  display: flex;
  gap: 15px;
  align-items: end;
}

.filter-item {
  flex: 1;
}

/* 订单列表样式 */
.order-list {
  margin-bottom: 30px;
}

.list-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 订单操作样式 */
.order-actions {
  display: flex;
  gap: 8px;
}

.order-amount {
  font-weight: bold;
  color: #f56c6c;
}

.dish-item {
  margin-bottom: 5px;
  font-size: 14px;
  color: #666;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 订单详情样式 */
.order-detail {
  padding: 10px 0;
}

.detail-section {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e9ecef;
}

.detail-section:last-child {
  border-bottom: none;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 15px 0;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

.detail-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 10px;
}

.detail-item {
  flex: 1;
  min-width: 200px;
}

.detail-label {
  font-size: 14px;
  color: #666;
  margin-right: 10px;
}

.detail-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

/* 费用明细样式 */
.cost-details {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
}

.cost-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e9ecef;
}

.cost-row:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.cost-row.total {
  font-weight: bold;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 2px dashed #e9ecef;
  border-bottom: none;
}

.cost-label {
  font-size: 14px;
  color: #666;
}

.cost-value {
  font-size: 14px;
  color: #333;
}

.cost-row.total .cost-value {
  color: #f56c6c;
}

/* 订单备注样式 */
.order-notes {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

/* 配送表单样式 */
.delivery-form {
  padding: 10px 0;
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

  .stats-card {
    flex-direction: column;
  }

  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-item {
    width: 100%;
  }

  .detail-row {
    flex-direction: column;
    gap: 10px;
  }

  .detail-item {
    min-width: 100%;
  }

  .order-actions {
    flex-direction: column;
    gap: 5px;
  }
}
</style>