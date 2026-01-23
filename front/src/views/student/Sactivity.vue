<template>
  <div class="activity-container">
    <AppHeader />
    <div class="banner">
      <div class="banner-text">
        <h1>校园活动</h1>
        <p>参与校园活动，丰富校园生活</p>
      </div>
    </div>
    
    <div class="container">
      <!-- 活动分类 -->
      <div class="activity-categories">
        <div 
          class="category-item" 
          v-for="category in categories" 
          :key="category.id"
          :class="{ active: activeCategory === category.id }"
          @click="activeCategory = category.id"
        >
          {{ category.name }}
        </div>
      </div>
      
      <!-- 活动列表 -->
      <div class="activity-list">
        <div 
          class="activity-card" 
          v-for="activity in filteredActivities" 
          :key="activity.id"
          @click="viewActivityDetail(activity)"
        >
          <div class="activity-image">
            <img :src="activity.imageUrl" :alt="activity.title" />
            <div class="activity-status" :class="activity.status">
              {{ activity.status === 'ongoing' ? '进行中' : activity.status === 'upcoming' ? '即将开始' : '已结束' }}
            </div>
          </div>
          <div class="activity-info">
            <h3>{{ activity.title }}</h3>
            <p class="activity-desc">{{ activity.description }}</p>
            <div class="activity-meta">
              <span class="activity-time">
                <i class="el-icon-time"></i>
                {{ formatDate(activity.startTime) }} - {{ formatDate(activity.endTime) }}
              </span>
              <span class="activity-location">
                <i class="el-icon-position"></i>
                {{ activity.location }}
              </span>
              <span class="activity-participants">
                <i class="el-icon-user"></i>
                {{ activity.participantCount }} 人参与
              </span>
            </div>
            <div class="activity-actions">
              <el-button 
                type="primary" 
                size="small" 
                @click.stop="joinActivity(activity)"
                v-if="activity.status === 'ongoing' && !activity.joined"
              >
                立即参与
              </el-button>
              <el-button 
                type="success" 
                size="small" 
                disabled
                v-else-if="activity.joined"
              >
                已参与
              </el-button>
              <el-button 
                type="info" 
                size="small" 
                disabled
                v-else
              >
                {{ activity.status === 'upcoming' ? '即将开始' : '已结束' }}
              </el-button>
              <el-button 
                type="default" 
                size="small" 
                @click.stop="shareActivity(activity)"
              >
                分享
              </el-button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 40]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 活动详情弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="selectedActivity.title" 
      width="80%"
      center
    >
      <div class="activity-detail">
        <div class="detail-image">
          <img :src="selectedActivity.imageUrl" :alt="selectedActivity.title" />
        </div>
        <div class="detail-info">
          <div class="detail-meta">
            <div class="meta-item">
              <i class="el-icon-time"></i>
              <span>{{ formatDate(selectedActivity.startTime) }} - {{ formatDate(selectedActivity.endTime) }}</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-position"></i>
              <span>{{ selectedActivity.location }}</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-user"></i>
              <span>{{ selectedActivity.participantCount }} 人参与</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-date"></i>
              <span>发布时间：{{ formatDate(selectedActivity.createTime) }}</span>
            </div>
          </div>
          <div class="detail-content">
            <h4>活动详情</h4>
            <p>{{ selectedActivity.detail }}</p>
          </div>
          <div class="detail-rules" v-if="selectedActivity.rules">
            <h4>参与规则</h4>
            <p>{{ selectedActivity.rules }}</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button 
          type="primary" 
          @click="joinActivity(selectedActivity)"
          v-if="selectedActivity.status === 'ongoing' && !selectedActivity.joined"
        >
          立即参与
        </el-button>
        <el-button 
          type="success" 
          disabled
          v-else-if="selectedActivity.joined"
        >
          已参与
        </el-button>
      </template>
    </el-dialog>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'

const router = useRouter()

// 状态管理
const activeCategory = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const selectedActivity = ref({})

// 活动分类
const categories = ref([
  { id: 'all', name: '全部' },
  { id: 'culture', name: '文化节' },
  { id: 'cooking', name: '厨艺活动' },
  { id: 'competition', name: '比赛活动' },
  { id: 'exhibition', name: '展览活动' },
  { id: 'other', name: '其他活动' }
])

// 活动数据
const activities = ref([
  {
    id: 1,
    title: '第十届校园美食文化节',
    description: '为期一周的校园美食文化节，展示各种美食文化，还有厨艺比赛等你来参加！',
    detail: '第十届校园美食文化节将于本周一正式开始，为期一周。本次活动将展示来自全国各地的美食文化，包括川菜、粤菜、鲁菜等八大菜系。活动期间还将举办厨艺比赛、美食品尝会、烹饪技巧讲座等多种活动。欢迎全校师生积极参与！',
    imageUrl: '../../assets/640.gif',
    startTime: '2024-01-15T09:00:00',
    endTime: '2024-01-21T18:00:00',
    location: '校园中央广场',
    participantCount: 567,
    status: 'ongoing',
    category: 'culture',
    createTime: '2024-01-10T08:00:00',
    rules: '1. 所有在校师生均可参与\n2. 厨艺比赛需要提前报名\n3. 美食品尝会免费参与\n4. 遵守活动现场秩序',
    joined: false
  },
  {
    id: 2,
    title: '校园厨艺大赛',
    description: '展示你的烹饪才华，赢取丰厚奖品！',
    detail: '校园厨艺大赛是校园美食文化节的重要组成部分。本次比赛分为专业组和业余组，专业组面向食堂厨师，业余组面向在校学生。比赛将评选出金、银、铜奖，获奖者将获得丰厚奖品和荣誉证书。',
    imageUrl: '../../assets/641.jpg',
    startTime: '2024-01-18T14:00:00',
    endTime: '2024-01-18T18:00:00',
    location: '食堂二楼大厅',
    participantCount: 123,
    status: 'upcoming',
    category: 'cooking',
    createTime: '2024-01-12T10:00:00',
    rules: '1. 业余组限在校学生参与\n2. 比赛时间为90分钟\n3. 食材由主办方提供\n4. 需提前报名确认',
    joined: false
  },
  {
    id: 3,
    title: '校园美食展览',
    description: '展示校园特色美食，了解校园饮食文化。',
    detail: '校园美食展览将展示校园各个食堂的特色美食，包括传统美食、创新菜品等。展览期间，你可以了解每种美食的制作过程、历史背景，还可以品尝部分美食样品。',
    imageUrl: '../../assets/642.jpg',
    startTime: '2024-01-10T09:00:00',
    endTime: '2024-01-14T18:00:00',
    location: '图书馆大厅',
    participantCount: 345,
    status: 'ended',
    category: 'exhibition',
    createTime: '2024-01-05T09:00:00',
    joined: true
  },
  {
    id: 4,
    title: '校园烘焙体验课',
    description: '学习烘焙技巧，制作美味甜点。',
    detail: '校园烘焙体验课将邀请专业烘焙师授课，教授蛋糕、饼干等甜点的制作技巧。参与者将亲手制作甜点，并可以将成品带回家。课程材料由主办方提供。',
    imageUrl: '../../assets/643.jpg',
    startTime: '2024-01-22T14:00:00',
    endTime: '2024-01-22T16:00:00',
    location: '食堂三楼烘焙教室',
    participantCount: 45,
    status: 'upcoming',
    category: 'cooking',
    createTime: '2024-01-13T11:00:00',
    rules: '1. 限30人参与，需提前报名\n2. 费用：20元/人\n3. 提供所有烘焙材料\n4. 成品可带走',
    joined: false
  },
  {
    id: 5,
    title: '校园饮食文化讲座',
    description: '了解健康饮食知识，培养良好饮食习惯。',
    detail: '校园饮食文化讲座将邀请营养学专家，讲解健康饮食知识、合理膳食搭配等内容。讲座将帮助同学们了解如何在校园中保持健康的饮食习惯。',
    imageUrl: '../../assets/R-C.gif',
    startTime: '2024-01-16T19:00:00',
    endTime: '2024-01-16T21:00:00',
    location: '教学楼A101',
    participantCount: 89,
    status: 'ongoing',
    category: 'culture',
    createTime: '2024-01-14T09:00:00',
    rules: '1. 免费参与，无需报名\n2. 提前10分钟入场\n3. 可携带笔记本记录',
    joined: false
  }
])

// 过滤活动
const filteredActivities = computed(() => {
  let result = [...activities.value]
  
  // 分类过滤
  if (activeCategory.value !== 'all') {
    result = result.filter(activity => activity.category === activeCategory.value)
  }
  
  // 分页
  total.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 查看活动详情
const viewActivityDetail = (activity) => {
  selectedActivity.value = activity
  dialogVisible.value = true
}

// 参与活动
const joinActivity = (activity) => {
  if (activity.status !== 'ongoing') {
    ElMessage.warning('该活动已结束或尚未开始')
    return
  }
  
  ElMessageBox.confirm('确定要参与该活动吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    activity.joined = true
    activity.participantCount++
    ElMessage.success('参与成功')
    if (dialogVisible.value) {
      dialogVisible.value = false
    }
  }).catch(() => {
    // 取消操作
  })
}

// 分享活动
const shareActivity = (activity) => {
  ElMessage.info('分享功能开发中...')
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 组件挂载
onMounted(() => {
  // 这里可以从API获取真实数据
})
</script>

<style scoped>
.activity-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.banner {
  position: relative;
  height: 400px;
  overflow: hidden;
  background: url('../../assets/banner.jpg') no-repeat center center;
  background-size: cover;
}

.banner-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.container {
  flex: 1;
}

.banner-text h1 {
  font-size: 48px;
  margin-bottom: 20px;
  font-weight: bold;
}

.banner-text p {
  font-size: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.activity-categories {
  display: flex;
  justify-content: center;
  margin-bottom: 40px;
  background-color: white;
  border-radius: 8px;
  padding: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.category-item {
  padding: 12px 24px;
  margin: 0 10px;
  cursor: pointer;
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 16px;
}

.category-item:hover {
  background-color: #f0f0f0;
}

.category-item.active {
  background-color: #667eea;
  color: white;
  font-weight: bold;
}

.activity-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.activity-card {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  cursor: pointer;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px 0 rgba(0, 0, 0, 0.15);
}

.activity-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.activity-card:hover .activity-image img {
  transform: scale(1.05);
}

.activity-status {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.activity-status.ongoing {
  background-color: #52c41a;
  color: white;
}

.activity-status.upcoming {
  background-color: #1890ff;
  color: white;
}

.activity-status.ended {
  background-color: #999;
  color: white;
}

.activity-info {
  padding: 20px;
}

.activity-info h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.4;
}

.activity-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #999;
}

.activity-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.activity-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.activity-detail {
  display: flex;
  gap: 30px;
}

.detail-image {
  width: 400px;
  height: 300px;
  overflow: hidden;
  border-radius: 8px;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-info {
  flex: 1;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.detail-content {
  margin-bottom: 20px;
}

.detail-content h4,
.detail-rules h4 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.detail-content p,
.detail-rules p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .banner {
    height: 250px;
  }
  
  .banner-text h1 {
    font-size: 32px;
  }
  
  .banner-text p {
    font-size: 16px;
  }
  
  .container {
    padding: 20px 15px;
  }
  
  .activity-categories {
    flex-wrap: wrap;
  }
  
  .category-item {
    margin: 5px;
    padding: 10px 20px;
    font-size: 14px;
  }
  
  .activity-list {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .activity-detail {
    flex-direction: column;
  }
  
  .detail-image {
    width: 100%;
    height: 200px;
  }
  
  .detail-meta {
    flex-direction: column;
    gap: 10px;
  }
}
</style>