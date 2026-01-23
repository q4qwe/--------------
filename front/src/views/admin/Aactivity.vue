<template>
  <div class="admin-activity">
    <div class="admin-header">
      <h2>活动管理</h2>
      <p>管理校园活动信息</p>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索活动名称或描述"
          clearable
          prefix-icon="el-icon-search"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="filter-box">
        <el-select v-model="statusFilter" placeholder="活动状态" clearable>
          <el-option label="全部" value=""></el-option>
          <el-option label="进行中" value="1"></el-option>
          <el-option label="已结束" value="0"></el-option>
        </el-select>
        <el-button type="success" @click="handleAddActivity">新增活动</el-button>
      </div>
    </div>
    
    <!-- 活动列表 -->
    <div class="activity-list">
      <el-table :data="activityList" style="width: 100%">
        <el-table-column prop="id" label="活动ID" width="80" />
        <el-table-column prop="title" label="活动标题" width="200" />
        <el-table-column prop="description" label="活动描述" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="location" label="活动地点" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '进行中' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEditActivity(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="warning" @click="handleViewActivity(scope.row)">
              查看
            </el-button>
            <el-button size="small" type="danger" @click="handleDeleteActivity(scope.row)">
              删除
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
    
    <!-- 新增/编辑活动对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增活动' : '编辑活动'"
      width="700px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="活动标题" required>
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动描述" required>
          <el-input v-model="form.description" type="textarea" placeholder="请输入活动描述" :rows="4" />
        </el-form-item>
        <el-form-item label="活动地点" required>
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="活动图片">
          <el-upload
            class="upload-demo"
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="imageList"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                请上传活动图片
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动状态">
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
    
    <!-- 活动详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="活动详情"
      width="800px"
    >
      <div class="activity-detail">
        <h3>{{ detailForm.title }}</h3>
        <div class="activity-info">
          <div class="info-item">
            <span class="info-label">活动时间:</span>
            <span class="info-value">{{ formatDate(detailForm.startTime) }} 至 {{ formatDate(detailForm.endTime) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">活动地点:</span>
            <span class="info-value">{{ detailForm.location }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">活动状态:</span>
            <span class="info-value">
              <el-tag :type="detailForm.status === 1 ? 'success' : 'danger'">
                {{ detailForm.status === 1 ? '进行中' : '已结束' }}
              </el-tag>
            </span>
          </div>
        </div>
        <div class="activity-content">
          <h4>活动描述</h4>
          <p>{{ detailForm.description }}</p>
        </div>
        <div class="activity-images" v-if="detailForm.images && detailForm.images.length > 0">
          <h4>活动图片</h4>
          <div class="image-grid">
            <el-image
              v-for="(img, index) in detailForm.images"
              :key="index"
              :src="img"
              fit="cover"
              style="width: 200px; height: 150px; margin: 10px"
              preview-src-list="[img]"
            />
          </div>
        </div>
        <div class="activity-participants" v-if="detailForm.participants && detailForm.participants.length > 0">
          <h4>参与人员 ({{ detailForm.participants.length }})</h4>
          <el-table :data="detailForm.participants" style="width: 100%">
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="participateTime" label="参与时间" width="180" />
          </el-table>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Plus } from '@element-plus/icons-vue'

// 搜索和筛选
const searchKeyword = ref('')
const statusFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(50)

// 对话框
const dialogVisible = ref(false)
const dialogType = ref('add')
const form = reactive({
  id: '',
  title: '',
  description: '',
  location: '',
  startTime: '',
  endTime: '',
  status: 1,
  images: []
})

// 详情对话框
const detailDialogVisible = ref(false)
const detailForm = reactive({
  title: '',
  description: '',
  location: '',
  startTime: '',
  endTime: '',
  status: 1,
  images: [],
  participants: []
})

// 图片列表
const imageList = ref([])

// 模拟活动数据
const activityList = ref([
  {
    id: 1,
    title: '校园美食文化节',
    description: '展示校园内各餐厅的特色美食，举办烹饪比赛和美食评选活动',
    location: '学校食堂广场',
    startTime: '2024-01-20 10:00:00',
    endTime: '2024-01-20 16:00:00',
    status: 1,
    createTime: '2024-01-10 09:00:00'
  },
  {
    id: 2,
    title: '厨艺大赛',
    description: '邀请校园内的厨师和学生参加厨艺比赛，展示烹饪技巧',
    location: '学校食堂三楼',
    startTime: '2024-01-25 13:00:00',
    endTime: '2024-01-25 17:00:00',
    status: 1,
    createTime: '2024-01-12 10:00:00'
  },
  {
    id: 3,
    title: '新年优惠活动',
    description: '新年期间，校园内各餐厅推出优惠套餐和折扣活动',
    location: '校园各餐厅',
    startTime: '2024-01-01 00:00:00',
    endTime: '2024-01-07 23:59:59',
    status: 0,
    createTime: '2023-12-25 15:00:00'
  },
  {
    id: 4,
    title: '健康饮食讲座',
    description: '邀请营养专家进行健康饮食讲座，指导学生合理膳食',
    location: '学校报告厅',
    startTime: '2024-01-15 14:00:00',
    endTime: '2024-01-15 16:00:00',
    status: 1,
    createTime: '2024-01-08 11:00:00'
  },
  {
    id: 5,
    title: '冬至包饺子活动',
    description: '组织学生和教职工一起包饺子，庆祝冬至节气',
    location: '学校食堂二楼',
    startTime: '2023-12-22 16:00:00',
    endTime: '2023-12-22 19:00:00',
    status: 0,
    createTime: '2023-12-15 09:00:00'
  }
])

// 搜索
function handleSearch() {
  // 实际项目中这里会调用API进行搜索
  console.log('搜索关键词:', searchKeyword.value)
  console.log('状态筛选:', statusFilter.value)
}

// 新增活动
function handleAddActivity() {
  dialogType.value = 'add'
  Object.assign(form, {
    id: '',
    title: '',
    description: '',
    location: '',
    startTime: '',
    endTime: '',
    status: 1,
    images: []
  })
  imageList.value = []
  dialogVisible.value = true
}

// 编辑活动
function handleEditActivity(row) {
  dialogType.value = 'edit'
  Object.assign(form, {
    id: row.id,
    title: row.title,
    description: row.description,
    location: row.location,
    startTime: row.startTime,
    endTime: row.endTime,
    status: row.status
  })
  imageList.value = []
  dialogVisible.value = true
}

// 查看活动
function handleViewActivity(row) {
  // 实际项目中这里会调用API获取活动详情
  Object.assign(detailForm, {
    title: row.title,
    description: row.description,
    location: row.location,
    startTime: row.startTime,
    endTime: row.endTime,
    status: row.status,
    images: [
      'https://neeko-copilot.bytedance.net/api/text2image?prompt=campus%20food%20festival&image_size=landscape_16_9',
      'https://neeko-copilot.bytedance.net/api/text2image?prompt=cooking%20competition&image_size=landscape_16_9'
    ],
    participants: [
      { userId: 1, username: 'zhangsan', name: '张三', participateTime: '2024-01-18 10:00:00' },
      { userId: 2, username: 'lisi', name: '李四', participateTime: '2024-01-18 10:30:00' },
      { userId: 3, username: 'wangwu', name: '王五', participateTime: '2024-01-18 11:00:00' }
    ]
  })
  detailDialogVisible.value = true
}

// 删除活动
function handleDeleteActivity(row) {
  // 实际项目中这里会调用API进行删除
  console.log('删除活动:', row.id)
  // 模拟删除
  const index = activityList.value.findIndex(item => item.id === row.id)
  if (index !== -1) {
    activityList.value.splice(index, 1)
  }
}

// 保存活动
function handleSave() {
  // 实际项目中这里会调用API进行保存
  console.log('保存活动:', form)
  dialogVisible.value = false
}

// 图片上传处理
function handleImageChange(file, fileList) {
  imageList.value = fileList
  // 实际项目中这里会处理图片上传
}

// 格式化日期
function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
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
.admin-activity {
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

.activity-list {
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

/* 活动详情样式 */
.activity-detail {
  padding: 20px 0;
}

.activity-detail h3 {
  font-size: 20px;
  color: #303133;
  margin: 0 0 20px 0;
  text-align: center;
}

.activity-info {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.info-label {
  font-weight: 500;
  color: #606266;
  width: 100px;
}

.info-value {
  color: #303133;
  flex: 1;
}

.activity-content {
  margin-bottom: 20px;
}

.activity-content h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 10px 0;
}

.activity-content p {
  color: #606266;
  line-height: 1.5;
}

.activity-images {
  margin-bottom: 20px;
}

.activity-images h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 10px 0;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
}

.activity-participants {
  margin-top: 20px;
}

.activity-participants h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 10px 0;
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
  
  .activity-list {
    overflow-x: auto;
  }
}
</style>