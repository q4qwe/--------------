<template>
  <div class="admin-canteen-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Shop /></el-icon>
          餐厅管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" @click="addCanteen">
            <el-icon><Plus /></el-icon>
            添加餐厅
          </el-button>
          <el-button type="primary" @click="refreshCanteens">
            <el-icon><Refresh /></el-icon>
            刷新餐厅
          </el-button>
        </div>
      </div>

      <!-- 餐厅统计 -->
      <div class="canteen-stats">
        <div class="stats-card">
          <div class="stat-item">
            <div class="stat-number">{{ totalCanteens }}</div>
            <div class="stat-label">全部餐厅</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ activeCanteens }}</div>
            <div class="stat-label">正常营业</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ pendingCanteens }}</div>
            <div class="stat-label">待审核</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ avgRating }}</div>
            <div class="stat-label">平均评分</div>
          </div>
        </div>
      </div>

      <!-- 搜索和筛选 -->
      <div class="canteen-filter">
        <div class="filter-card">
          <div class="filter-row">
            <div class="filter-item">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索餐厅名称、地址"
                prefix-icon="Search"
                @keyup.enter="handleSearch"
              >
                <template #append>
                  <el-button @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </div>
            <div class="filter-item">
              <el-select v-model="statusFilter" placeholder="餐厅状态" @change="handleFilter">
                <el-option label="全部" value="" />
                <el-option label="正常营业" value="active" />
                <el-option label="待审核" value="pending" />
                <el-option label="暂停营业" value="inactive" />
              </el-select>
            </div>
            <div class="filter-item">
              <el-select v-model="typeFilter" placeholder="餐厅类型" @change="handleFilter">
                <el-option label="全部" value="" />
                <el-option label="食堂" value="canteen" />
                <el-option label="餐厅" value="restaurant" />
                <el-option label="小吃店" value="snack" />
              </el-select>
            </div>
          </div>
        </div>
      </div>

      <!-- 餐厅列表 -->
      <div class="canteen-list">
        <div class="list-card">
          <el-table
            :data="filteredCanteens"
            style="width: 100%"
            border
            stripe
            @row-click="viewCanteenDetail"
          >
            <el-table-column prop="id" label="餐厅ID" width="100" />
            <el-table-column label="餐厅信息" min-width="300">
              <template #default="scope">
                <div class="canteen-info">
                  <div class="canteen-header">
                    <span class="canteen-name">{{ scope.row.name }}</span>
                    <el-tag :type="getStatusType(scope.row.status)">
                      {{ getStatusText(scope.row.status) }}
                    </el-tag>
                  </div>
                  <div class="canteen-details">
                    <div class="detail-item">
                      <el-icon><MapLocation /></el-icon>
                      <span>{{ scope.row.address }}</span>
                    </div>
                    <div class="detail-item">
                      <el-icon><Phone /></el-icon>
                      <span>{{ scope.row.phone }}</span>
                    </div>
                    <div class="detail-item">
                      <el-icon><Star /></el-icon>
                      <span>{{ scope.row.rating }}分 ({{ scope.row.reviews }}条评价)</span>
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="营业时间" width="200">
              <template #default="scope">
                <div class="business-hours">
                  <div>{{ scope.row.openTime }} - {{ scope.row.closeTime }}</div>
                  <div class="status-badge" :class="scope.row.isOpen ? 'open' : 'closed'">
                    {{ scope.row.isOpen ? '营业中' : '已打烊' }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <div class="canteen-actions">
                  <el-button 
                    type="primary" 
                    size="small"
                    @click.stop="editCanteen(scope.row)"
                  >
                    编辑
                  </el-button>
                  <el-button 
                    v-if="scope.row.status === 'pending'" 
                    type="success" 
                    size="small"
                    @click.stop="approveCanteen(scope.row)"
                  >
                    审核通过
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small"
                    @click.stop="deleteCanteen(scope.row.id)"
                  >
                    删除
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
              :total="filteredCanteens.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 餐厅详情对话框 -->
      <el-dialog
        v-model="showDetailDialog"
        title="餐厅详情"
        width="700px"
        destroy-on-close
      >
        <div v-if="selectedCanteen" class="canteen-detail">
          <div class="detail-section">
            <h3 class="section-title">基本信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">餐厅名称：</span>
                <span class="detail-value">{{ selectedCanteen.name }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">餐厅ID：</span>
                <span class="detail-value">{{ selectedCanteen.id }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">餐厅状态：</span>
                <el-tag :type="getStatusType(selectedCanteen.status)">
                  {{ getStatusText(selectedCanteen.status) }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">联系信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">地址：</span>
                <span class="detail-value">{{ selectedCanteen.address }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">电话：</span>
                <span class="detail-value">{{ selectedCanteen.phone }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">负责人：</span>
                <span class="detail-value">{{ selectedCanteen.manager }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">营业信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">营业时间：</span>
                <span class="detail-value">{{ selectedCanteen.openTime }} - {{ selectedCanteen.closeTime }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">餐厅类型：</span>
                <span class="detail-value">{{ getTypeText(selectedCanteen.type) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">是否营业：</span>
                <span class="detail-value">{{ selectedCanteen.isOpen ? '是' : '否' }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">评分信息</h3>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-label">综合评分：</span>
                <span class="detail-value">{{ selectedCanteen.rating }}分</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">评价数量：</span>
                <span class="detail-value">{{ selectedCanteen.reviews }}条</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">平均消费：</span>
                <span class="detail-value">¥{{ selectedCanteen.avgCost }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">餐厅简介</h3>
            <div class="canteen-description">{{ selectedCanteen.description }}</div>
          </div>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showDetailDialog = false">关闭</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 餐厅表单对话框 -->
      <el-dialog
        v-model="showFormDialog"
        :title="editingCanteen ? '编辑餐厅' : '添加餐厅'"
        width="600px"
        destroy-on-close
      >
        <div class="canteen-form">
          <el-form :model="canteenForm" :rules="formRules" ref="canteenFormRef" label-width="100px">
            <el-form-item label="餐厅名称" prop="name">
              <el-input v-model="canteenForm.name" placeholder="请输入餐厅名称" />
            </el-form-item>
            <el-form-item label="餐厅地址" prop="address">
              <el-input v-model="canteenForm.address" placeholder="请输入餐厅地址" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="canteenForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="负责人" prop="manager">
              <el-input v-model="canteenForm.manager" placeholder="请输入负责人姓名" />
            </el-form-item>
            <el-form-item label="餐厅类型" prop="type">
              <el-select v-model="canteenForm.type" placeholder="请选择餐厅类型">
                <el-option label="食堂" value="canteen" />
                <el-option label="餐厅" value="restaurant" />
                <el-option label="小吃店" value="snack" />
              </el-select>
            </el-form-item>
            <el-form-item label="营业时间">
              <div class="time-range">
                <el-time-picker
                  v-model="canteenForm.openTime"
                  placeholder="开始时间"
                  format="HH:mm"
                  value-format="HH:mm"
                />
                <span class="time-separator">-</span>
                <el-time-picker
                  v-model="canteenForm.closeTime"
                  placeholder="结束时间"
                  format="HH:mm"
                  value-format="HH:mm"
                />
              </div>
            </el-form-item>
            <el-form-item label="餐厅简介" prop="description">
              <el-input
                v-model="canteenForm.description"
                type="textarea"
                placeholder="请输入餐厅简介"
                :rows="4"
              />
            </el-form-item>
            <el-form-item label="餐厅状态" prop="status">
              <el-select v-model="canteenForm.status" placeholder="请选择餐厅状态">
                <el-option label="正常营业" value="active" />
                <el-option label="待审核" value="pending" />
                <el-option label="暂停营业" value="inactive" />
              </el-select>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="showFormDialog = false">取消</el-button>
            <el-button type="primary" @click="submitForm">确认提交</el-button>
          </span>
        </template>
      </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { 
  Shop, Plus, Refresh, Search,
  MapLocation, Phone, Star, Clock,
  User, Message 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 餐厅数据
const canteens = ref([])
const searchKeyword = ref('')
const statusFilter = ref('')
const typeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 对话框状态
const showDetailDialog = ref(false)
const showFormDialog = ref(false)
const selectedCanteen = ref(null)
const editingCanteen = ref(false)
const canteenFormRef = ref(null)

// 餐厅表单
const canteenForm = ref({
  id: '',
  name: '',
  address: '',
  phone: '',
  manager: '',
  type: 'canteen',
  openTime: '08:00',
  closeTime: '22:00',
  description: '',
  status: 'pending',
  rating: 0,
  reviews: 0,
  avgCost: 0,
  isOpen: false
})

// 表单规则
const formRules = ref({
  name: [{ required: true, message: '请输入餐厅名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入餐厅地址', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  manager: [{ required: true, message: '请输入负责人姓名', trigger: 'blur' }],
  description: [{ required: true, message: '请输入餐厅简介', trigger: 'blur' }]
})

// 计算属性：筛选后的餐厅
const filteredCanteens = computed(() => {
  let result = [...canteens.value]
  
  // 状态筛选
  if (statusFilter.value) {
    result = result.filter(canteen => canteen.status === statusFilter.value)
  }
  
  // 类型筛选
  if (typeFilter.value) {
    result = result.filter(canteen => canteen.type === typeFilter.value)
  }
  
  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(canteen => 
      canteen.name.toLowerCase().includes(keyword) ||
      canteen.address.toLowerCase().includes(keyword)
    )
  }
  
  return result
})

// 餐厅统计
const totalCanteens = computed(() => canteens.value.length)
const activeCanteens = computed(() => canteens.value.filter(c => c.status === 'active').length)
const pendingCanteens = computed(() => canteens.value.filter(c => c.status === 'pending').length)
const avgRating = computed(() => {
  if (canteens.value.length === 0) return 0
  const sum = canteens.value.reduce((total, canteen) => total + canteen.rating, 0)
  return (sum / canteens.value.length).toFixed(1)
})

// 餐厅状态映射
const getStatusType = (status) => {
  const statusMap = {
    active: 'success',
    pending: 'warning',
    inactive: 'danger'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    active: '正常营业',
    pending: '待审核',
    inactive: '暂停营业'
  }
  return statusMap[status] || '未知状态'
}

// 餐厅类型映射
const getTypeText = (type) => {
  const typeMap = {
    canteen: '食堂',
    restaurant: '餐厅',
    snack: '小吃店'
  }
  return typeMap[type] || '未知类型'
}

// 刷新餐厅
const refreshCanteens = () => {
  loadCanteens()
}

// 加载餐厅数据
const loadCanteens = () => {
  // 模拟餐厅数据
  canteens.value = [
    {
      id: 'CT001',
      name: '一食堂',
      address: '学生宿舍区1号楼对面',
      phone: '13800138001',
      manager: '张师傅',
      type: 'canteen',
      openTime: '06:30',
      closeTime: '22:00',
      description: '学校最大的食堂，提供各种风味美食，环境整洁，价格实惠。',
      status: 'active',
      rating: 4.5,
      reviews: 1250,
      avgCost: 15,
      isOpen: true
    },
    {
      id: 'CT002',
      name: '二食堂',
      address: '教学区2号楼旁边',
      phone: '13800138002',
      manager: '李师傅',
      type: 'canteen',
      openTime: '07:00',
      closeTime: '21:30',
      description: '靠近教学区的食堂，方便学生下课就餐，以快餐为主。',
      status: 'active',
      rating: 4.2,
      reviews: 980,
      avgCost: 12,
      isOpen: true
    },
    {
      id: 'CT003',
      name: '三食堂',
      address: '体育馆附近',
      phone: '13800138003',
      manager: '王师傅',
      type: 'canteen',
      openTime: '08:00',
      closeTime: '21:00',
      description: '新装修的食堂，环境优雅，提供更多特色菜品。',
      status: 'pending',
      rating: 0,
      reviews: 0,
      avgCost: 18,
      isOpen: false
    },
    {
      id: 'RT001',
      name: '川味小厨',
      address: '一食堂二楼',
      phone: '13800138004',
      manager: '刘师傅',
      type: 'restaurant',
      openTime: '10:00',
      closeTime: '22:00',
      description: '正宗川菜，麻辣鲜香，深受学生喜爱。',
      status: 'active',
      rating: 4.8,
      reviews: 560,
      avgCost: 25,
      isOpen: true
    },
    {
      id: 'ST001',
      name: '奶茶店',
      address: '一食堂门口',
      phone: '13800138005',
      manager: '陈小姐',
      type: 'snack',
      openTime: '09:00',
      closeTime: '23:00',
      description: '提供各种奶茶、果茶和小吃。',
      status: 'active',
      rating: 4.6,
      reviews: 320,
      avgCost: 15,
      isOpen: true
    }
  ]
}

// 搜索餐厅
const handleSearch = () => {
  currentPage.value = 1
}

// 筛选餐厅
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

// 添加餐厅
const addCanteen = () => {
  canteenForm.value = {
    id: '',
    name: '',
    address: '',
    phone: '',
    manager: '',
    type: 'canteen',
    openTime: '08:00',
    closeTime: '22:00',
    description: '',
    status: 'pending',
    rating: 0,
    reviews: 0,
    avgCost: 0,
    isOpen: false
  }
  editingCanteen.value = false
  showFormDialog.value = true
}

// 编辑餐厅
const editCanteen = (canteen) => {
  selectedCanteen.value = canteen
  canteenForm.value = { ...canteen }
  editingCanteen.value = true
  showFormDialog.value = true
}

// 查看餐厅详情
const viewCanteenDetail = (canteen) => {
  selectedCanteen.value = canteen
  showDetailDialog.value = true
}

// 审核餐厅
const approveCanteen = (canteen) => {
  ElMessageBox.confirm('确定要审核通过这个餐厅吗？', '审核餐厅', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    canteen.status = 'active'
    canteen.isOpen = true
    ElMessage.success(`餐厅 ${canteen.name} 审核通过`)
  }).catch(() => {
    // 取消操作
  })
}

// 删除餐厅
const deleteCanteen = (canteenId) => {
  ElMessageBox.confirm('确定要删除这个餐厅吗？', '删除餐厅', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = canteens.value.findIndex(c => c.id === canteenId)
    if (index !== -1) {
      const canteenName = canteens.value[index].name
      canteens.value.splice(index, 1)
      ElMessage.success(`餐厅 ${canteenName} 已删除`)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 提交表单
const submitForm = () => {
  if (!canteenFormRef.value) return
  
  canteenFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟提交表单
      if (editingCanteen.value) {
        // 编辑现有餐厅
        const index = canteens.value.findIndex(c => c.id === canteenForm.value.id)
        if (index !== -1) {
          canteens.value[index] = { ...canteenForm.value }
          ElMessage.success('餐厅信息已更新')
        }
      } else {
        // 新增餐厅
        const newCanteen = {
          ...canteenForm.value,
          id: `CT${String(canteens.value.length + 1).padStart(3, '0')}`,
          rating: 0,
          reviews: 0,
          avgCost: 0,
          isOpen: canteenForm.value.status === 'active'
        }
        canteens.value.push(newCanteen)
        ElMessage.success('餐厅添加成功')
      }
      
      showFormDialog.value = false
      // 重置表单
      canteenForm.value = {
        id: '',
        name: '',
        address: '',
        phone: '',
        manager: '',
        type: 'canteen',
        openTime: '08:00',
        closeTime: '22:00',
        description: '',
        status: 'pending',
        rating: 0,
        reviews: 0,
        avgCost: 0,
        isOpen: false
      }
      editingCanteen.value = false
    } else {
      ElMessage.error('表单验证失败，请检查填写内容')
    }
  })
}

// 页面加载时初始化
onMounted(() => {
  loadCanteens()
})
</script>

<style scoped>
.admin-canteen-page {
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

/* 餐厅统计样式 */
.canteen-stats {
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
.canteen-filter {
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

/* 餐厅列表样式 */
.canteen-list {
  margin-bottom: 30px;
}

.list-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 餐厅信息样式 */
.canteen-info {
  padding: 10px 0;
}

.canteen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.canteen-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.canteen-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #666;
}

/* 营业时间样式 */
.business-hours {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.status-badge {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 500;
}

.status-badge.open {
  background: #f6ffed;
  color: #52c41a;
}

.status-badge.closed {
  background: #fff1f0;
  color: #f56c6c;
}

/* 餐厅操作样式 */
.canteen-actions {
  display: flex;
  gap: 8px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情页面样式 */
.canteen-detail {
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

.canteen-description {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
}

/* 表单样式 */
.canteen-form {
  padding: 10px 0;
}

.time-range {
  display: flex;
  align-items: center;
  gap: 10px;
}

.time-separator {
  font-size: 16px;
  color: #999;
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

  .canteen-actions {
    flex-direction: column;
    gap: 5px;
  }

  .detail-row {
    flex-direction: column;
    gap: 10px;
  }

  .detail-item {
    min-width: 100%;
  }

  .time-range {
    flex-direction: column;
    align-items: stretch;
  }

  .time-separator {
    text-align: center;
  }
}
</style>