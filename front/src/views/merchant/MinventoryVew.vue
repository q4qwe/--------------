<template>
  <div class="merchant-inventory-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Goods /></el-icon>
          库存管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="refreshInventory">
            <el-icon><Refresh /></el-icon>
            刷新库存
          </el-button>
          <el-button type="success" size="small" @click="batchImport">
            <el-icon><Upload /></el-icon>
            批量导入
          </el-button>
        </div>
      </div>

      <!-- 库存内容 -->
      <div class="inventory-content">
        <!-- 库存概览 -->
        <div class="inventory-overview">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card total">
                <div class="overview-content">
                  <div class="overview-title">总库存商品</div>
                  <div class="overview-value">{{ inventoryStats.total }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card normal">
                <div class="overview-content">
                  <div class="overview-title">正常库存</div>
                  <div class="overview-value">{{ inventoryStats.normal }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card warning">
                <div class="overview-content">
                  <div class="overview-title">库存预警</div>
                  <div class="overview-value">{{ inventoryStats.warning }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="overview-card danger">
                <div class="overview-content">
                  <div class="overview-title">已下架商品</div>
                  <div class="overview-value">{{ inventoryStats.offline }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 库存搜索与筛选 -->
        <div class="inventory-filter">
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item label="商品名称">
              <el-input
                v-model="filterForm.keyword"
                placeholder="请输入商品名称"
                clearable
                size="large"
              />
            </el-form-item>
            <el-form-item label="库存状态">
              <el-select
                v-model="filterForm.status"
                placeholder="请选择库存状态"
                clearable
                size="large"
              >
                <el-option label="全部" value="" />
                <el-option label="正常" value="normal" />
                <el-option label="预警" value="warning" />
                <el-option label="已下架" value="offline" />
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

        <!-- 库存列表 -->
        <div class="inventory-list">
          <el-card shadow="hover">
            <el-table
              v-loading="loading"
              :data="filteredInventory"
              border
              style="width: 100%"
              :row-class-name="tableRowClassName"
            >
              <el-table-column prop="id" label="商品ID" width="100" align="center" />
              <el-table-column prop="name" label="商品名称" min-width="150">
                <template #default="scope">
                  <div class="dish-info">
                    <img :src="scope.row.image" alt="商品图片" class="dish-image" />
                    <span class="dish-name">{{ scope.row.name }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="商品分类" width="120" align="center" />
              <el-table-column prop="currentStock" label="当前库存" width="120" align="center">
                <template #default="scope">
                  <div :class="getStockClass(scope.row.currentStock, scope.row.warningStock)">
                    {{ scope.row.currentStock }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="warningStock" label="预警库存" width="120" align="center" />
              <el-table-column prop="unit" label="单位" width="80" align="center" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="updatedAt" label="更新时间" width="180" align="center" />
              <el-table-column label="操作" width="200" align="center">
                <template #default="scope">
                  <el-button
                    type="primary"
                    size="small"
                    @click="updateStock(scope.row)"
                    :disabled="scope.row.status === 'offline'"
                  >
                    <el-icon><Edit /></el-icon>
                    修改库存
                  </el-button>
                  <el-button
                    :type="scope.row.status === 'online' ? 'danger' : 'success'"
                    size="small"
                    @click="toggleStatus(scope.row)"
                  >
                    <el-icon>
                      <component :is="scope.row.status === 'online' ? 'SwitchButton' : 'CirclePlus'" />
                    </el-icon>
                    {{ scope.row.status === 'online' ? '下架' : '上架' }}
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
                :total="filteredInventory.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </el-card>
        </div>
      </div>
    </el-main>
    <AppFooter />

    <!-- 修改库存对话框 -->
    <el-dialog
      v-model="updateDialogVisible"
      title="修改库存"
      width="500px"
    >
      <el-form :model="currentInventory" :rules="updateRules" ref="updateFormRef" label-width="120px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="currentInventory.name" disabled />
        </el-form-item>
        <el-form-item label="当前库存" prop="currentStock">
          <el-input-number
            v-model="currentInventory.currentStock"
            :min="0"
            :step="1"
            placeholder="请输入当前库存"
          />
        </el-form-item>
        <el-form-item label="预警库存" prop="warningStock">
          <el-input-number
            v-model="currentInventory.warningStock"
            :min="0"
            :step="1"
            placeholder="请输入预警库存"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="updateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStockUpdate">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Goods,
  Refresh,
  Upload,
  Search,
  RefreshRight,
  Edit,
  SwitchButton,
  CirclePlus
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 加载状态
const loading = ref(false)

// 库存数据
const inventoryList = ref([
  {
    id: 1,
    name: '宫保鸡丁',
    category: '热菜',
    currentStock: 120,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img0.baidu.com/it/u=1091809881,2293626996&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:30:00'
  },
  {
    id: 2,
    name: '鱼香肉丝',
    category: '热菜',
    currentStock: 85,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img2.baidu.com/it/u=1782202165,3859352161&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:25:00'
  },
  {
    id: 3,
    name: '麻婆豆腐',
    category: '热菜',
    currentStock: 45,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img1.baidu.com/it/u=2872976992,3621615748&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:20:00'
  },
  {
    id: 4,
    name: '糖醋里脊',
    category: '热菜',
    currentStock: 20,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img2.baidu.com/it/u=2489854320,2880045256&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:15:00'
  },
  {
    id: 5,
    name: '红烧肉',
    category: '热菜',
    currentStock: 60,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img0.baidu.com/it/u=3088236297,2663157725&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:10:00'
  },
  {
    id: 6,
    name: '清蒸鱼',
    category: '热菜',
    currentStock: 15,
    warningStock: 50,
    unit: '份',
    status: 'warning',
    image: 'https://img0.baidu.com/it/u=1419801855,3863256976&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:05:00'
  },
  {
    id: 7,
    name: '炒青菜',
    category: '素菜',
    currentStock: 100,
    warningStock: 50,
    unit: '份',
    status: 'online',
    image: 'https://img0.baidu.com/it/u=2368034780,3569085304&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 14:00:00'
  },
  {
    id: 8,
    name: '米饭',
    category: '主食',
    currentStock: 500,
    warningStock: 100,
    unit: '份',
    status: 'online',
    image: 'https://img2.baidu.com/it/u=322633231,3265608185&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 13:55:00'
  },
  {
    id: 9,
    name: '鸡蛋汤',
    category: '汤品',
    currentStock: 30,
    warningStock: 50,
    unit: '份',
    status: 'warning',
    image: 'https://img2.baidu.com/it/u=1681692833,3140483115&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 13:50:00'
  },
  {
    id: 10,
    name: '可乐',
    category: '饮料',
    currentStock: 0,
    warningStock: 20,
    unit: '瓶',
    status: 'offline',
    image: 'https://img2.baidu.com/it/u=3569517072,3019486109&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    updatedAt: '2024-01-23 13:45:00'
  }
])

// 筛选表单
const filterForm = ref({
  keyword: '',
  status: ''
})

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

// 计算筛选后的库存
const filteredInventory = computed(() => {
  let result = inventoryList.value

  // 关键词搜索
  if (filterForm.value.keyword) {
    const keyword = filterForm.value.keyword.toLowerCase()
    result = result.filter(item => item.name.toLowerCase().includes(keyword))
  }

  // 状态筛选
  if (filterForm.value.status) {
    if (filterForm.value.status === 'normal') {
      result = result.filter(item => item.currentStock >= item.warningStock && item.status === 'online')
    } else if (filterForm.value.status === 'warning') {
      result = result.filter(item => item.currentStock < item.warningStock && item.status === 'online')
    } else if (filterForm.value.status === 'offline') {
      result = result.filter(item => item.status === 'offline')
    }
  }

  return result
})

// 计算库存统计
const inventoryStats = computed(() => {
  const total = inventoryList.value.length
  const normal = inventoryList.value.filter(item => item.currentStock >= item.warningStock && item.status === 'online').length
  const warning = inventoryList.value.filter(item => item.currentStock < item.warningStock && item.status === 'online').length
  const offline = inventoryList.value.filter(item => item.status === 'offline').length

  return { total, normal, warning, offline }
})

// 处理搜索
const handleFilter = () => {
  currentPage.value = 1
}

// 重置搜索
const resetFilter = () => {
  filterForm.value = {
    keyword: '',
    status: ''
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

// 刷新库存
const refreshInventory = () => {
  loading.value = true
  // 模拟从API获取库存数据
  setTimeout(() => {
    ElMessage.success('库存已刷新')
    loading.value = false
  }, 1000)
}

// 批量导入
const batchImport = () => {
  ElMessage.info('批量导入功能开发中')
}

// 获取库存状态类名
const getStockClass = (currentStock, warningStock) => {
  if (currentStock === 0) {
    return 'stock-empty'
  } else if (currentStock < warningStock) {
    return 'stock-warning'
  } else {
    return 'stock-normal'
  }
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  if (status === 'online') {
    return 'success'
  } else if (status === 'warning') {
    return 'warning'
  } else {
    return 'danger'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  if (status === 'online') {
    return '正常'
  } else if (status === 'warning') {
    return '预警'
  } else {
    return '已下架'
  }
}

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.currentStock < row.warningStock && row.status === 'online') {
    return 'warning-row'
  } else if (row.status === 'offline') {
    return 'offline-row'
  }
  return ''
}

// 修改库存对话框
const updateDialogVisible = ref(false)
const currentInventory = ref({})
const updateFormRef = ref()

// 修改库存规则
const updateRules = {
  currentStock: [{ required: true, message: '请输入当前库存', trigger: 'blur' }],
  warningStock: [{ required: true, message: '请输入预警库存', trigger: 'blur' }]
}

// 更新库存
const updateStock = (row) => {
  currentInventory.value = JSON.parse(JSON.stringify(row))
  updateDialogVisible.value = true
}

// 保存库存更新
const saveStockUpdate = () => {
  updateFormRef.value.validate((valid) => {
    if (valid) {
      // 找到对应的库存项并更新
      const index = inventoryList.value.findIndex(item => item.id === currentInventory.value.id)
      if (index !== -1) {
        inventoryList.value[index] = { ...inventoryList.value[index], ...currentInventory.value }
        inventoryList.value[index].updatedAt = new Date().toLocaleString()
        
        // 检查是否需要自动下架
        if (inventoryList.value[index].currentStock <= 0) {
          inventoryList.value[index].status = 'offline'
          ElMessage.warning(`商品 ${inventoryList.value[index].name} 库存为0，已自动下架`)
        }
        
        ElMessage.success('库存更新成功')
        updateDialogVisible.value = false
      }
    }
  })
}

// 切换商品状态
const toggleStatus = (row) => {
  const action = row.status === 'online' ? '下架' : '上架'
  ElMessageBox.confirm(`确定要${action}商品 ${row.name} 吗？`, `${action}商品`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: row.status === 'online' ? 'warning' : 'success'
  }).then(() => {
    row.status = row.status === 'online' ? 'offline' : 'online'
    row.updatedAt = new Date().toLocaleString()
    ElMessage.success(`商品已${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

// 初始化
onMounted(() => {
  // 检查库存预警
  checkInventoryWarning()
})

// 检查库存预警
const checkInventoryWarning = () => {
  const warningItems = inventoryList.value.filter(item => item.currentStock < item.warningStock && item.status === 'online')
  if (warningItems.length > 0) {
    ElMessage.warning(`有 ${warningItems.length} 个商品库存不足，请及时补充`)
  }
}
</script>

<style scoped>
.merchant-inventory-page {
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

/* 库存概览 */
.inventory-overview {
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

.overview-card.normal .overview-value {
  color: #67c23a;
}

.overview-card.warning .overview-value {
  color: #e6a23c;
}

.overview-card.danger .overview-value {
  color: #f56c6c;
}

/* 库存筛选 */
.inventory-filter {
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
}

/* 库存列表 */
.inventory-list {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.dish-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dish-image {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.dish-name {
  font-weight: 500;
  color: #303133;
}

/* 库存状态样式 */
.stock-normal {
  color: #67c23a;
  font-weight: bold;
}

.stock-warning {
  color: #e6a23c;
  font-weight: bold;
}

.stock-empty {
  color: #f56c6c;
  font-weight: bold;
}

/* 表格行样式 */
.warning-row {
  background-color: rgba(230, 162, 60, 0.1);
}

.offline-row {
  background-color: rgba(245, 108, 108, 0.1);
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}
</style>