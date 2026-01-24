<template>
  <div class="merchant-delivery-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Van /></el-icon>
          <el-icon><MapLocation /></el-icon>
          配送管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="refreshDeliveries">
            <el-icon><Refresh /></el-icon>
            刷新配送
          </el-button>
          <el-button type="success" size="small" @click="openAddDeliveryDialog">
            <el-icon><Plus /></el-icon>
            添加配送员
          </el-button>
        </div>
      </div>

      <!-- 配送内容 -->
      <div class="delivery-content">
        <!-- 配送概览 -->
        <div class="delivery-overview">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card total">
                <div class="overview-content">
                  <div class="overview-title">今日订单</div>
                  <div class="overview-value">{{ deliveryStats.total }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card pending">
                <div class="overview-content">
                  <div class="overview-title">待配送</div>
                  <div class="overview-value">{{ deliveryStats.pending }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card delivering">
                <div class="overview-content">
                  <div class="overview-title">配送中</div>
                  <div class="overview-value">{{ deliveryStats.delivering }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card completed">
                <div class="overview-content">
                  <div class="overview-title">已完成</div>
                  <div class="overview-value">{{ deliveryStats.completed }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 配送搜索与筛选 -->
        <div class="delivery-filter">
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item label="订单号">
              <el-input
                v-model="filterForm.orderId"
                placeholder="请输入订单号"
                clearable
                size="large"
              />
            </el-form-item>
            <el-form-item label="配送状态">
              <el-select
                v-model="filterForm.status"
                placeholder="请选择配送状态"
                clearable
                size="large"
              >
                <el-option label="全部" value="" />
                <el-option label="待配送" value="pending" />
                <el-option label="配送中" value="delivering" />
                <el-option label="已完成" value="completed" />
                <el-option label="已取消" value="cancelled" />
              </el-select>
            </el-form-item>
            <el-form-item label="配送员">
              <el-select
                v-model="filterForm.deliveryMan"
                placeholder="请选择配送员"
                clearable
                size="large"
              >
                <el-option label="全部" value="" />
                <el-option label="张三" value="1" />
                <el-option label="李四" value="2" />
                <el-option label="王五" value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleFilter" size="large">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="resetFilter" size="large">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 配送标签页 -->
        <div class="delivery-tabs">
          <el-tabs v-model="activeTab" type="border-card">
            <!-- 配送订单 -->
            <el-tab-pane label="配送订单" name="orders">
              <el-card shadow="hover">
                <el-table
                  v-loading="loading"
                  :data="filteredDeliveries"
                  border
                  style="width: 100%"
                >
                  <el-table-column prop="orderId" label="订单号" width="180" align="center" />
                  <el-table-column prop="customerName" label="客户姓名" width="120" align="center" />
                  <el-table-column prop="customerPhone" label="客户电话" width="150" align="center" />
                  <el-table-column prop="address" label="配送地址" min-width="200" align="center" />
                  <el-table-column prop="deliveryMan" label="配送员" width="120" align="center" />
                  <el-table-column prop="status" label="配送状态" width="120" align="center">
                    <template #default="scope">
                      <el-tag :type="getStatusTagType(scope.row.status)">
                        {{ getStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
                  <el-table-column prop="estimatedTime" label="预计送达" width="180" align="center" />
                  <el-table-column prop="actualTime" label="实际送达" width="180" align="center" />
                  <el-table-column label="操作" width="200" align="center">
                    <template #default="scope">
                      <el-button
                        type="primary"
                        size="small"
                        @click="assignDeliveryMan(scope.row)"
                        :disabled="scope.row.status !== 'pending'"
                      >
                        <el-icon><User /></el-icon>
                        分配配送员
                      </el-button>
                      <el-button
                        :type="scope.row.status === 'pending' ? 'success' : scope.row.status === 'delivering' ? 'warning' : 'info'"
                        size="small"
                        @click="updateDeliveryStatus(scope.row)"
                      >
                        <el-icon>
                          <component :is="getStatusIcon(scope.row.status)" />
                        </el-icon>
                        {{ getNextStatusText(scope.row.status) }}
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>

                <!-- 分页 -->
                <div class="pagination-container">
                  <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="filteredDeliveries.length"
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                  />
                </div>
              </el-card>
            </el-tab-pane>

            <!-- 配送员管理 -->
            <el-tab-pane label="配送员管理" name="deliverymen">
              <el-card shadow="hover">
                <el-table
                  v-loading="loading"
                  :data="deliveryMen"
                  border
                  style="width: 100%"
                >
                  <el-table-column prop="id" label="配送员ID" width="100" align="center" />
                  <el-table-column prop="name" label="配送员姓名" width="120" align="center" />
                  <el-table-column prop="phone" label="手机号码" width="150" align="center" />
                  <el-table-column prop="status" label="在线状态" width="120" align="center">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'online' ? 'success' : 'danger'">
                        {{ scope.row.status === 'online' ? '在线' : '离线' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="todayOrders" label="今日订单" width="120" align="center" />
                  <el-table-column prop="totalOrders" label="累计订单" width="120" align="center" />
                  <el-table-column prop="rating" label="评分" width="100" align="center">
                    <template #default="scope">
                      <el-rate v-model="scope.row.rating" disabled />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="180" align="center">
                    <template #default="scope">
                      <el-button
                        type="primary"
                        size="small"
                        @click="editDeliveryMan(scope.row)"
                      >
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-button>
                      <el-button
                        :type="scope.row.status === 'online' ? 'danger' : 'success'"
                        size="small"
                        @click="toggleDeliveryManStatus(scope.row)"
                      >
                        <el-icon>
                          <component :is="scope.row.status === 'online' ? 'SwitchButton' : 'CirclePlus'" />
                        </el-icon>
                        {{ scope.row.status === 'online' ? '下线' : '上线' }}
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </el-tab-pane>

            <!-- 配送统计 -->
            <el-tab-pane label="配送统计" name="statistics">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card shadow="hover">
                    <template #header>
                      <div class="card-header">
                        <span>配送员订单统计</span>
                      </div>
                    </template>
                    <div class="chart-container">
                      <el-chart>
                        <el-barchart
                          :data="deliveryManStats"
                          x-field="name"
                          y-field="orders"
                          :x-axis="{ title: { text: '配送员' } }"
                          :y-axis="{ title: { text: '订单数' } }"
                        />
                      </el-chart>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card shadow="hover">
                    <template #header>
                      <div class="card-header">
                        <span>配送状态分布</span>
                      </div>
                    </template>
                    <div class="chart-container">
                      <el-chart>
                        <el-piechart
                          :data="deliveryStatusStats"
                          :angle-field="'value'"
                          :color-field="'name'"
                        />
                      </el-chart>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-main>
    <AppFooter />

    <!-- 分配配送员对话框 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="分配配送员"
      width="500px"
    >
      <div class="assign-dialog">
        <h3 class="dialog-title">订单信息</h3>
        <div class="order-info">
          <div class="info-item">
            <span class="info-label">订单号：</span>
            <span class="info-value">{{ currentDelivery.orderId }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">客户姓名：</span>
            <span class="info-value">{{ currentDelivery.customerName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">配送地址：</span>
            <span class="info-value">{{ currentDelivery.address }}</span>
          </div>
        </div>
        <h3 class="dialog-title">选择配送员</h3>
        <el-select v-model="selectedDeliveryMan" placeholder="请选择配送员" class="w-full">
          <el-option
            v-for="man in deliveryMen"
            :key="man.id"
            :label="man.name"
            :value="man.id"
          >
            <div class="delivery-man-option">
              <div class="man-info">
                <div class="man-name">{{ man.name }}</div>
                <div class="man-status" :class="man.status === 'online' ? 'online' : 'offline'">
                  {{ man.status === 'online' ? '在线' : '离线' }}
                </div>
              </div>
              <div class="man-orders">今日订单：{{ man.todayOrders }} | 累计订单：{{ man.totalOrders }}</div>
            </div>
          </el-option>
        </el-select>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="assignDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAssignDeliveryMan">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 添加配送员对话框 -->
    <el-dialog
      v-model="addDeliveryDialogVisible"
      title="添加配送员"
      width="600px"
    >
      <el-form :model="addDeliveryForm" :rules="addDeliveryRules" ref="addDeliveryFormRef" label-width="120px">
        <el-form-item label="配送员姓名" prop="name">
          <el-input v-model="addDeliveryForm.name" placeholder="请输入配送员姓名" />
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="addDeliveryForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="addDeliveryForm.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="addDeliveryForm.gender">
            <el-radio value="男" />
            <el-radio value="女" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="addDeliveryForm.age" :min="18" :max="60" placeholder="请输入年龄" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDeliveryDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAddDeliveryMan">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Van,
  MapLocation,
  Refresh,
  Plus,
  Search,
  RefreshRight,
  User,
  Edit,
  SwitchButton,
  CirclePlus,
  Warning,
  Check,
  Clock
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 加载状态
const loading = ref(false)

// 活跃标签
const activeTab = ref('orders')

// 配送订单数据
const deliveryList = ref([
  {
    id: 1,
    orderId: 'ORDER202401230001',
    customerName: '张三',
    customerPhone: '13800138001',
    address: '学生宿舍1号楼301室',
    deliveryMan: '张三',
    status: 'pending',
    createTime: '2024-01-23 14:30:00',
    estimatedTime: '2024-01-23 15:00:00',
    actualTime: ''
  },
  {
    id: 2,
    orderId: 'ORDER202401230002',
    customerName: '李四',
    customerPhone: '13800138002',
    address: '学生宿舍2号楼402室',
    deliveryMan: '李四',
    status: 'delivering',
    createTime: '2024-01-23 14:25:00',
    estimatedTime: '2024-01-23 14:55:00',
    actualTime: ''
  },
  {
    id: 3,
    orderId: 'ORDER202401230003',
    customerName: '王五',
    customerPhone: '13800138003',
    address: '学生宿舍3号楼503室',
    deliveryMan: '王五',
    status: 'completed',
    createTime: '2024-01-23 14:20:00',
    estimatedTime: '2024-01-23 14:50:00',
    actualTime: '2024-01-23 14:45:00'
  },
  {
    id: 4,
    orderId: 'ORDER202401230004',
    customerName: '赵六',
    customerPhone: '13800138004',
    address: '学生宿舍4号楼604室',
    deliveryMan: '张三',
    status: 'completed',
    createTime: '2024-01-23 14:15:00',
    estimatedTime: '2024-01-23 14:45:00',
    actualTime: '2024-01-23 14:40:00'
  },
  {
    id: 5,
    orderId: 'ORDER202401230005',
    customerName: '孙七',
    customerPhone: '13800138005',
    address: '学生宿舍5号楼705室',
    deliveryMan: '',
    status: 'pending',
    createTime: '2024-01-23 14:10:00',
    estimatedTime: '2024-01-23 14:40:00',
    actualTime: ''
  }
])

// 配送员数据
const deliveryMen = ref([
  {
    id: 1,
    name: '张三',
    phone: '13800138001',
    status: 'online',
    todayOrders: 2,
    totalOrders: 150,
    rating: 4.8
  },
  {
    id: 2,
    name: '李四',
    phone: '13800138002',
    status: 'online',
    todayOrders: 1,
    totalOrders: 120,
    rating: 4.7
  },
  {
    id: 3,
    name: '王五',
    phone: '13800138003',
    status: 'offline',
    todayOrders: 1,
    totalOrders: 100,
    rating: 4.6
  }
])

// 筛选表单
const filterForm = ref({
  orderId: '',
  status: '',
  deliveryMan: ''
})

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

// 计算筛选后的配送订单
const filteredDeliveries = computed(() => {
  let result = deliveryList.value

  // 订单号搜索
  if (filterForm.value.orderId) {
    result = result.filter(item => item.orderId.includes(filterForm.value.orderId))
  }

  // 状态筛选
  if (filterForm.value.status) {
    result = result.filter(item => item.status === filterForm.value.status)
  }

  // 配送员筛选
  if (filterForm.value.deliveryMan) {
    result = result.filter(item => item.deliveryMan === filterForm.value.deliveryMan)
  }

  return result
})

// 计算配送统计
const deliveryStats = computed(() => {
  const total = deliveryList.value.length
  const pending = deliveryList.value.filter(item => item.status === 'pending').length
  const delivering = deliveryList.value.filter(item => item.status === 'delivering').length
  const completed = deliveryList.value.filter(item => item.status === 'completed').length

  return { total, pending, delivering, completed }
})

// 配送员订单统计
const deliveryManStats = computed(() => {
  return deliveryMen.value.map(man => ({
    name: man.name,
    orders: man.todayOrders
  }))
})

// 配送状态分布
const deliveryStatusStats = computed(() => {
  const pending = deliveryList.value.filter(item => item.status === 'pending').length
  const delivering = deliveryList.value.filter(item => item.status === 'delivering').length
  const completed = deliveryList.value.filter(item => item.status === 'completed').length
  const cancelled = deliveryList.value.filter(item => item.status === 'cancelled').length

  return [
    { name: '待配送', value: pending },
    { name: '配送中', value: delivering },
    { name: '已完成', value: completed },
    { name: '已取消', value: cancelled }
  ]
})

// 处理搜索
const handleFilter = () => {
  currentPage.value = 1
}

// 重置搜索
const resetFilter = () => {
  filterForm.value = {
    orderId: '',
    status: '',
    deliveryMan: ''
  }
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
}

// 处理当前页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 刷新配送
const refreshDeliveries = () => {
  loading.value = true
  // 模拟从API获取配送数据
  setTimeout(() => {
    ElMessage.success('配送数据已刷新')
    loading.value = false
  }, 1000)
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = {
    pending: 'warning',
    delivering: 'primary',
    completed: 'success',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    pending: '待配送',
    delivering: '配送中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return texts[status] || '未知状态'
}

// 获取状态图标
const getStatusIcon = (status) => {
  const icons = {
    pending: Clock,
    delivering: Warning,
    completed: Check,
    cancelled: CirclePlus
  }
  return icons[status] || Clock
}

// 获取下一个状态文本
const getNextStatusText = (status) => {
  const texts = {
    pending: '开始配送',
    delivering: '完成配送',
    completed: '查看详情',
    cancelled: '重新配送'
  }
  return texts[status] || '操作'
}

// 分配配送员对话框
const assignDialogVisible = ref(false)
const currentDelivery = ref({})
const selectedDeliveryMan = ref('')

// 打开分配配送员对话框
const assignDeliveryMan = (delivery) => {
  currentDelivery.value = delivery
  selectedDeliveryMan.value = delivery.deliveryMan || ''
  assignDialogVisible.value = true
}

// 保存分配配送员
const saveAssignDeliveryMan = () => {
  if (!selectedDeliveryMan.value) {
    ElMessage.error('请选择配送员')
    return
  }

  // 找到对应的配送员名称
  const deliveryMan = deliveryMen.value.find(man => man.id === selectedDeliveryMan.value)
  if (deliveryMan) {
    // 更新配送订单
    const index = deliveryList.value.findIndex(item => item.id === currentDelivery.value.id)
    if (index !== -1) {
      deliveryList.value[index].deliveryMan = deliveryMan.name
      ElMessage.success('配送员分配成功')
      assignDialogVisible.value = false
    }
  }
}

// 更新配送状态
const updateDeliveryStatus = (delivery) => {
  if (delivery.status === 'pending') {
    // 开始配送
    ElMessageBox.confirm('确定要开始配送此订单吗？', '开始配送', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }).then(() => {
      delivery.status = 'delivering'
      ElMessage.success('开始配送成功')
    }).catch(() => {
      // 取消操作
    })
  } else if (delivery.status === 'delivering') {
    // 完成配送
    ElMessageBox.confirm('确定要完成此订单的配送吗？', '完成配送', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      delivery.status = 'completed'
      delivery.actualTime = new Date().toLocaleString()
      ElMessage.success('配送完成成功')
    }).catch(() => {
      // 取消操作
    })
  }
}

// 添加配送员对话框
const addDeliveryDialogVisible = ref(false)
const addDeliveryForm = ref({
  name: '',
  phone: '',
  idCard: '',
  gender: '男',
  age: 18
})

// 添加配送员规则
const addDeliveryRules = {
  name: [{ required: true, message: '请输入配送员姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }]
}

// 添加配送员表单引用
const addDeliveryFormRef = ref()

// 打开添加配送员对话框
const openAddDeliveryDialog = () => {
  addDeliveryForm.value = {
    name: '',
    phone: '',
    idCard: '',
    gender: '男',
    age: 18
  }
  addDeliveryDialogVisible.value = true
}

// 保存添加配送员
const saveAddDeliveryMan = () => {
  addDeliveryFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟添加配送员
      const newDeliveryMan = {
        id: deliveryMen.value.length + 1,
        name: addDeliveryForm.value.name,
        phone: addDeliveryForm.value.phone,
        status: 'online',
        todayOrders: 0,
        totalOrders: 0,
        rating: 5.0
      }
      deliveryMen.value.push(newDeliveryMan)
      ElMessage.success('配送员添加成功')
      addDeliveryDialogVisible.value = false
    }
  })
}

// 编辑配送员
const editDeliveryMan = (deliveryMan) => {
  ElMessage.info(`编辑配送员：${deliveryMan.name}`)
}

// 切换配送员状态
const toggleDeliveryManStatus = (deliveryMan) => {
  const action = deliveryMan.status === 'online' ? '下线' : '上线'
  ElMessageBox.confirm(`确定要${action}配送员 ${deliveryMan.name} 吗？`, `${action}配送员`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: deliveryMan.status === 'online' ? 'warning' : 'success'
  }).then(() => {
    deliveryMan.status = deliveryMan.status === 'online' ? 'offline' : 'online'
    ElMessage.success(`配送员已${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

// 初始化
onMounted(() => {
  // 加载配送数据
  loadDeliveries()
})

// 加载配送数据
const loadDeliveries = () => {
  loading.value = true
  // 模拟从API获取配送数据
  setTimeout(() => {
    loading.value = false
  }, 500)
}
</script>

<style scoped>
.merchant-delivery-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-content {
  padding: 20px;
  background-color: #f5f7fa;
}

.page-header {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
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

/* 配送概览 */
.delivery-overview {
  margin-bottom: 20px;
}

.overview-card {
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  }
}

.overview-content {
  text-align: center;
  padding: 20px 0;
}

.overview-title {
  font-size: 16px;
  color: #606266;
  margin-bottom: 10px;
}

.overview-value {
  font-size: 32px;
  font-weight: bold;
}

.overview-card.total .overview-value {
  color: #409eff;
}

.overview-card.pending .overview-value {
  color: #e6a23c;
}

.overview-card.delivering .overview-value {
  color: #409eff;
}

.overview-card.completed .overview-value {
  color: #67c23a;
}

/* 配送筛选 */
.delivery-filter {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

/* 配送标签页 */
.delivery-tabs {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

/* 分配配送员对话框 */
.assign-dialog {
  .dialog-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 15px;
    color: #303133;
  }

  .order-info {
    margin-bottom: 20px;
    padding: 15px;
    background-color: #f8f9fa;
    border-radius: 8px;

    .info-item {
      display: flex;
      margin-bottom: 10px;
      align-items: center;

      &:last-child {
        margin-bottom: 0;
      }

      .info-label {
        font-weight: 600;
        color: #606266;
        width: 80px;
        flex-shrink: 0;
      }

      .info-value {
        color: #303133;
        flex: 1;
      }
    }
  }

  .w-full {
    width: 100%;
  }

  .delivery-man-option {
    display: flex;
    flex-direction: column;
    gap: 5px;

    .man-info {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .man-name {
        font-weight: 500;
        color: #303133;
      }

      .man-status {
        font-size: 12px;
        padding: 2px 8px;
        border-radius: 10px;

        &.online {
          background-color: #f0f9eb;
          color: #67c23a;
        }

        &.offline {
          background-color: #fef0f0;
          color: #f56c6c;
        }
      }
    }

    .man-orders {
      font-size: 12px;
      color: #909399;
    }
  }
}

/* 图表容器 */
.chart-container {
  height: 300px;
  margin-top: 20px;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>