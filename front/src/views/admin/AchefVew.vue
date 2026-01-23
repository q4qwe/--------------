<template>
  <div class="admin-chef">
    <AppHeader />
    <el-main class="main-content">
      <div class="admin-header">
        <h2>厨师管理</h2>
        <p>管理校园餐厅所有厨师信息</p>
      </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索厨师姓名、所属餐厅或招牌菜品"
          clearable
          prefix-icon="el-icon-search"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="filter-box">
        <el-select v-model="merchantFilter" placeholder="所属餐厅">
          <el-option label="全部" value=""></el-option>
          <el-option label="快乐餐厅" value="1"></el-option>
          <el-option label="美味小厨" value="2"></el-option>
          <el-option label="校园食堂" value="3"></el-option>
          <el-option label="麻辣烫" value="4"></el-option>
          <el-option label="披萨店" value="5"></el-option>
        </el-select>
        <el-button type="success" @click="handleAddChef">新增厨师</el-button>
      </div>
    </div>
    
    <!-- 厨师列表 -->
    <div class="chef-list">
      <el-table :data="chefList" style="width: 100%">
        <el-table-column prop="id" label="厨师ID" width="80" />
        <el-table-column label="厨师头像" width="100">
          <template #default="scope">
            <el-avatar :src="scope.row.avatar" size="large">{{ scope.row.chefName.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="chefName" label="厨师姓名" width="120" />
        <el-table-column prop="merchantName" label="所属餐厅" width="150" />
        <el-table-column prop="signatureDishes" label="招牌菜品" />
        <el-table-column prop="experience" label="从业经验" width="100">
          <template #default="scope">
            {{ scope.row.experience }}年
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均评分" width="100">
          <template #default="scope">
            <div class="score">
              <el-rate v-model="scope.row.avgScore" disabled show-score />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEditChef(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="warning" @click="handleViewChef(scope.row)">
              查看
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '离职' : '在职' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑厨师对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增厨师' : '编辑厨师'"
      width="700px"
    >
      <el-form :model="form" label-width="120px">
        <el-form-item label="厨师姓名" required>
          <el-input v-model="form.chefName" placeholder="请输入厨师姓名" />
        </el-form-item>
        <el-form-item label="所属餐厅" required>
          <el-select v-model="form.merchantId" placeholder="请选择所属餐厅">
            <el-option label="快乐餐厅" value="1"></el-option>
            <el-option label="美味小厨" value="2"></el-option>
            <el-option label="校园食堂" value="3"></el-option>
            <el-option label="麻辣烫" value="4"></el-option>
            <el-option label="披萨店" value="5"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="招牌菜品" required>
          <el-input v-model="form.signatureDishes" placeholder="请输入招牌菜品，多个菜品用逗号分隔" />
        </el-form-item>
        <el-form-item label="从业经验">
          <el-input-number v-model="form.experience" :min="0" :max="50" :step="1" placeholder="请输入从业经验" />
          <span class="unit">年</span>
        </el-form-item>
        <el-form-item label="厨师简介">
          <el-input v-model="form.description" type="textarea" placeholder="请输入厨师简介" :rows="4" />
        </el-form-item>
        <el-form-item label="厨师头像">
          <el-upload
            class="upload-demo"
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="avatarList"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                请上传厨师头像
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 厨师详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="厨师详情"
      width="800px"
    >
      <div class="chef-detail">
        <div class="chef-header">
          <el-avatar :src="detailForm.avatar" size="120">{{ detailForm.chefName.charAt(0) }}</el-avatar>
          <div class="chef-info">
            <h3>{{ detailForm.chefName }}</h3>
            <p class="merchant">{{ detailForm.merchantName }}</p>
            <div class="info-row">
              <span class="info-item">
                <el-icon><Timer /></el-icon>
                {{ detailForm.experience }}年从业经验
              </span>
              <span class="info-item">
                <el-icon><Star /></el-icon>
                平均评分: {{ detailForm.avgScore }}
              </span>
              <span class="info-item">
                <el-tag :type="detailForm.status === 1 ? 'success' : 'danger'">
                  {{ detailForm.status === 1 ? '在职' : '离职' }}
                </el-tag>
              </span>
            </div>
          </div>
        </div>
        
        <div class="chef-content">
          <div class="content-section">
            <h4>招牌菜品</h4>
            <div class="signature-dishes">
              <el-tag
                v-for="(dish, index) in detailForm.signatureDishes.split(',')"
                :key="index"
                class="dish-tag"
              >
                {{ dish.trim() }}
              </el-tag>
            </div>
          </div>
          
          <div class="content-section">
            <h4>厨师简介</h4>
            <p class="description">{{ detailForm.description || '暂无简介' }}</p>
          </div>
          
          <div class="content-section">
            <h4>近期作品评价</h4>
            <div class="reviews">
              <el-card
                v-for="(review, index) in detailForm.reviews"
                :key="index"
                class="review-card"
              >
                <div class="review-header">
                  <span class="reviewer">{{ review.reviewer }}</span>
                  <el-rate v-model="review.score" disabled />
                  <span class="review-time">{{ review.time }}</span>
                </div>
                <p class="review-content">{{ review.content }}</p>
                <p class="review-dish">评价菜品: {{ review.dish }}</p>
              </el-card>
              <div v-if="detailForm.reviews.length === 0" class="no-reviews">
                暂无评价
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Plus, Timer, Star } from '@element-plus/icons-vue'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 搜索和筛选
const searchKeyword = ref('')
const merchantFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(50)

// 对话框
const dialogVisible = ref(false)
const dialogType = ref('add')
const form = reactive({
  id: '',
  chefName: '',
  merchantId: '',
  signatureDishes: '',
  experience: 0,
  description: '',
  status: 1,
  avatar: ''
})

// 详情对话框
const detailDialogVisible = ref(false)
const detailForm = reactive({
  chefName: '',
  merchantName: '',
  signatureDishes: '',
  experience: 0,
  description: '',
  status: 1,
  avgScore: 0,
  avatar: '',
  reviews: []
})

// 头像列表
const avatarList = ref([])

// 模拟厨师数据
const chefList = ref([
  {
    id: 1,
    chefName: '王大厨',
    merchantId: '1',
    merchantName: '快乐餐厅',
    signatureDishes: '红烧肉,糖醋排骨,鱼香肉丝',
    experience: 10,
    description: '王大厨拥有10年烹饪经验，擅长川菜和鲁菜，曾在多家知名餐厅担任主厨。',
    status: 1,
    avgScore: 4.9,
    avatar: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=professional%20chef%20portrait&image_size=square'
  },
  {
    id: 2,
    chefName: '李师傅',
    merchantId: '2',
    merchantName: '美味小厨',
    signatureDishes: '宫保鸡丁,麻婆豆腐,水煮鱼',
    experience: 8,
    description: '李师傅擅长川菜，尤其是麻辣口味的菜品，深受学生喜爱。',
    status: 1,
    avgScore: 4.7,
    avatar: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=professional%20chef%20portrait%20asian&image_size=square'
  },
  {
    id: 3,
    chefName: '张厨师',
    merchantId: '3',
    merchantName: '校园食堂',
    signatureDishes: '炒饭,炒菜,炖汤',
    experience: 5,
    description: '张厨师擅长制作家常菜，口味清淡，营养均衡。',
    status: 1,
    avgScore: 4.3,
    avatar: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=professional%20chef%20portrait%20middle%20aged&image_size=square'
  },
  {
    id: 4,
    chefName: '刘师傅',
    merchantId: '4',
    merchantName: '麻辣烫',
    signatureDishes: '麻辣烫,麻辣香锅',
    experience: 6,
    description: '刘师傅专注于麻辣风味的菜品，调料配方独特。',
    status: 1,
    avgScore: 4.5,
    avatar: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=professional%20chef%20portrait%20smiling&image_size=square'
  },
  {
    id: 5,
    chefName: '陈大厨',
    merchantId: '5',
    merchantName: '披萨店',
    signatureDishes: '意式披萨,牛排,意大利面',
    experience: 12,
    description: '陈大厨曾在意大利进修，擅长意式料理，披萨制作技艺精湛。',
    status: 1,
    avgScore: 4.8,
    avatar: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=professional%20chef%20portrait%20western&image_size=square'
  }
])

// 搜索
function handleSearch() {
  // 实际项目中这里会调用API进行搜索
  console.log('搜索关键词:', searchKeyword.value)
  console.log('所属餐厅:', merchantFilter.value)
}

// 新增厨师
function handleAddChef() {
  dialogType.value = 'add'
  Object.assign(form, {
    id: '',
    chefName: '',
    merchantId: '',
    signatureDishes: '',
    experience: 0,
    description: '',
    status: 1,
    avatar: ''
  })
  avatarList.value = []
  dialogVisible.value = true
}

// 编辑厨师
function handleEditChef(row) {
  dialogType.value = 'edit'
  Object.assign(form, {
    id: row.id,
    chefName: row.chefName,
    merchantId: row.merchantId,
    signatureDishes: row.signatureDishes,
    experience: row.experience,
    description: row.description,
    status: row.status,
    avatar: row.avatar
  })
  avatarList.value = []
  dialogVisible.value = true
}

// 查看厨师
function handleViewChef(row) {
  // 实际项目中这里会调用API获取厨师详情
  Object.assign(detailForm, {
    chefName: row.chefName,
    merchantName: row.merchantName,
    signatureDishes: row.signatureDishes,
    experience: row.experience,
    description: row.description,
    status: row.status,
    avgScore: row.avgScore,
    avatar: row.avatar,
    reviews: [
      {
        reviewer: '张三',
        score: 5,
        content: '王大厨做的红烧肉真的太好吃了，肥而不腻，入口即化！',
        dish: '红烧肉',
        time: '2024-01-14 12:30'
      },
      {
        reviewer: '李四',
        score: 4,
        content: '宫保鸡丁味道不错，就是稍微有点辣。',
        dish: '宫保鸡丁',
        time: '2024-01-13 18:20'
      },
      {
        reviewer: '王五',
        score: 5,
        content: '披萨的芝士很足，饼底酥脆，非常推荐！',
        dish: '意式披萨',
        time: '2024-01-12 19:45'
      }
    ]
  })
  detailDialogVisible.value = true
}

// 保存厨师
function handleSave() {
  // 实际项目中这里会调用API进行保存
  console.log('保存厨师:', form)
  dialogVisible.value = false
}

// 切换厨师状态
function handleToggleStatus(row) {
  // 实际项目中这里会调用API进行状态切换
  console.log('切换厨师状态:', row.id, row.status === 1 ? 0 : 1)
  row.status = row.status === 1 ? 0 : 1
}

// 图片上传处理
function handleImageChange(file, fileList) {
  avatarList.value = fileList
  // 实际项目中这里会处理图片上传
}

// 分页变化
function handleSizeChange(size) {
  pageSize.value = size
  // 实际项目中这里会调用API获取数据
}

function handleCurrentChange(current) {
  currentPage.value = current
  // 实际项目中这里会调用API获取数据
}
</script>

<style scoped>
.admin-chef {
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-content {
  padding: 20px;
  margin-top: 0;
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

.search-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.search-box {
  flex: 1;
  min-width: 300px;
}

.filter-box {
  display: flex;
  gap: 10px;
  align-items: center;
}

.chef-list {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  overflow-x: auto;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.dialog-footer {
  text-align: right;
}

.unit {
  margin-left: 10px;
  color: #909399;
}

/* 厨师详情样式 */
.chef-detail {
  padding: 20px 0;
}

.chef-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.chef-info {
  margin-left: 30px;
  flex: 1;
}

.chef-info h3 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 5px 0;
}

.chef-info .merchant {
  font-size: 16px;
  color: #606266;
  margin: 0 0 15px 0;
}

.info-row {
  display: flex;
  gap: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
}

.chef-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.content-section {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.content-section h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 15px 0;
}

.signature-dishes {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.dish-tag {
  margin-bottom: 10px;
}

.description {
  color: #606266;
  line-height: 1.5;
  margin: 0;
}

.reviews {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.review-card {
  margin-bottom: 10px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: wrap;
  gap: 10px;
}

.reviewer {
  font-weight: 500;
  color: #303133;
}

.review-time {
  font-size: 12px;
  color: #909399;
}

.review-content {
  color: #606266;
  margin: 0 0 10px 0;
  line-height: 1.5;
}

.review-dish {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.no-reviews {
  text-align: center;
  color: #909399;
  padding: 20px;
}

.score {
  display: flex;
  align-items: center;
}

/* 响应式 */
@media (max-width: 768px) {
  .search-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    min-width: unset;
  }
  
  .filter-box {
    justify-content: space-between;
  }
  
  .chef-list {
    overflow-x: auto;
  }
  
  .chef-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .chef-info {
    margin-left: 0;
    margin-top: 20px;
    width: 100%;
  }
  
  .info-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>