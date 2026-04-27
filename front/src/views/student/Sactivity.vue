<template>
  <div class="campus-container">
    <AppHeader />
    
    <!-- 校园风采展示轮播图 -->
    <div class="full-bg">
      <div class="campus-gallery">
        <h2 class="section-title">校园风采展示</h2>
        <div class="gallery-container">
          <!-- 左侧小图 -->
          <div class="side-images left">
            <div 
              v-for="(img, index) in leftSideImages" 
              :key="'left-' + index"
              class="side-image"
              @click="selectImage(img)"
              :class="{ active: selectedImage.id === img.id }"
            >
              <img :src="img.url" :alt="img.title" />
            </div>
          </div>
          
          <!-- 中间大图 -->
          <div class="main-image">
            <img :src="selectedImage.url" :alt="selectedImage.title" />
            <div class="image-info">
              <h3>{{ selectedImage.title }}</h3>
              <p>{{ selectedImage.description }}</p>
            </div>
          </div>
          
          <!-- 右侧小图 -->
          <div class="side-images right">
            <div 
              v-for="(img, index) in rightSideImages" 
              :key="'right-' + index"
              class="side-image"
              @click="selectImage(img)"
              :class="{ active: selectedImage.id === img.id }"
            >
              <img :src="img.url" :alt="img.title" />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 页面标题 - 模仿图一中间的标题 -->
    <div class="page-title">
      <h1>校园活动</h1>
    </div>
    

    
    <!-- 第二层筛选栏 - 模仿图一和图二的下方筛选 -->
    <div class="filter-nav">
      <div 
        v-for="filter in filters" 
        :key="filter.id"
        class="filter-item"
        :class="{ active: activeFilter === filter.id }"
        @click="selectFilter(filter.id)"
      >
        {{ filter.name }}
      </div>
    </div>
    
    <!-- 活动列表 - 模仿图三和图四的布局 -->
    <div class="container">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <!-- 错误提示 -->
      <div v-else-if="error" class="error-container">
        <div class="error-message">
          <i class="el-icon-warning-outline"></i>
          <span>{{ error }}</span>
        </div>
        <el-button type="primary" @click="fetchActivities">重试</el-button>
      </div>

      <!-- 活动列表 -->
      <div v-else class="activity-grid">
        <div 
          class="activity-item" 
          v-for="activity in filteredActivities" 
          :key="activity.id"
          @click="viewActivityDetail(activity)"
        >
          <!-- 左上角图标 -->
          <div class="item-icon">
            <i class="el-icon-star-on"></i>
          </div>
          
          <!-- 右上角状态标签 -->
          <div class="item-status" :class="activity.status">
            {{ activity.status === 'ongoing' ? '进行中' : activity.status === 'upcoming' ? '即将开始' : '已结束' }}
          </div>
          
          <!-- 活动图片 -->
          <div class="item-image">
            <img :src="activity.imageUrl" :alt="activity.title" />
          </div>
          
          <!-- 活动信息 - 模仿图三的布局 -->
          <div class="item-info">
            <div class="item-title-group">
              <h3 class="item-title">{{ activity.title }}</h3>
              <div class="item-subtitle">{{ activity.title }}</div>
            </div>
            <p class="item-description">{{ activity.description }}</p>
            
            <div class="item-actions">
              <button 
                class="btn-participate"
                @click.stop="joinActivity(activity)"
                v-if="activity.status === 'ongoing' && !activity.joined"
              >
                立即参与
              </button>
              <button 
                class="btn-participated"
                disabled
                v-else-if="activity.joined"
              >
                已参与
              </button>
              <button 
                class="btn-upcoming"
                disabled
                v-else-if="activity.status === 'upcoming'"
              >
                即将开始
              </button>
              <button 
                class="btn-ended"
                disabled
                v-else
              >
                已结束
              </button>
              
              <button 
                class="btn-detail"
                @click.stop="viewActivityDetail(activity)"
              >
                查看详情
              </button>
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'
import { activityApi } from '../../api/activity/activity-api.js'
import { useStudentStore } from '../../stores/user/student-store.js'

// 轮播图状态
const activeBannerIndex = ref(0)

// 状态管理
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const selectedActivity = ref({})

// 加载状态
const loading = ref(false)
const error = ref('')

// 用户信息
const studentStore = useStudentStore()
const userId = computed(() => studentStore.userInfo?.id || 1)

// 筛选栏状态
const filters = ref([
  { id: 'all', name: '全部' },
  { id: 'culture', name: '文化节' },
  { id: 'cooking', name: '厨艺活动' },
  { id: 'competition', name: '比赛活动' },
  { id: 'exhibition', name: '展览活动' },
  { id: 'other', name: '其他活动' }
])
const activeFilter = ref('all')

// 轮播图数据 - 校园风采展示
const galleryImages = ref([
  {
    id: 1,
    title: '第十届校园美食文化节',
    description: '为期一周的校园美食盛宴，展示各地美食文化，等你来品鉴',
    url: '/src/assets/campus-food1.png'
  },
  {
    id: 2,
    title: '校园厨艺大赛',
    description: '展示你的烹饪才华，赢取丰厚奖品，成为校园厨神',
    url: '/src/assets/campus-food2.png'
  },
  {
    id: 3,
    title: '校园美食展览',
    description: '探索校园特色美食，品味校园饮食文化',
    url: '/src/assets/campus-food3.png'
  },
  {
    id: 4,
    title: '烘焙体验课',
    description: '亲手制作美味甜点，体验烘焙乐趣，感受甜蜜时光',
    url: '/src/assets/campus-food4.png'
  },
  {
    id: 5,
    title: '饮食文化讲座',
    description: '学习健康饮食知识，培养良好饮食习惯，开启健康生活',
    url: '/src/assets/campus-food5.png'
  }
])

// 选中的轮播图片
const selectedImage = ref(galleryImages.value[0])

// 活动数据 - 从后端 API 获取
const activities = ref([])

// 获取活动列表
const fetchActivities = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await activityApi.getActivityList(activeFilter.value, 'all')
    activities.value = response.data?.data || []
    total.value = activities.value.length
  } catch (err) {
    error.value = '获取活动列表失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

// 轮播图自动切换
let bannerTimer = null

const startBannerAutoPlay = () => {
  if (bannerTimer) {
    clearInterval(bannerTimer)
  }
  
  bannerTimer = setInterval(() => {
    activeBannerIndex.value = (activeBannerIndex.value + 1) % galleryImages.value.length
  }, 5000)
}

const changeBanner = (index) => {
  activeBannerIndex.value = index
  startBannerAutoPlay()
}

// 计算轮播图左右两侧图片
const leftSideImages = computed(() => {
  const currentIndex = galleryImages.value.findIndex(img => img.id === selectedImage.value.id)
  const leftIndices = []
  
  for (let i = 1; i <= 3; i++) {
    let index = currentIndex - i
    while (index < 0) index += galleryImages.value.length
    leftIndices.push(index)
  }
  
  return leftIndices.reverse().map(index => galleryImages.value[index])
})

const rightSideImages = computed(() => {
  const currentIndex = galleryImages.value.findIndex(img => img.id === selectedImage.value.id)
  const rightIndices = []
  
  for (let i = 1; i <= 3; i++) {
    let index = currentIndex + i
    while (index >= galleryImages.value.length) index -= galleryImages.value.length
    rightIndices.push(index)
  }
  
  return rightIndices.map(index => galleryImages.value[index])
})

// 筛选
const selectFilter = async (id) => {
  activeFilter.value = id
  await fetchActivities()
}

// 过滤活动
const filteredActivities = computed(() => {
  let result = [...activities.value]
  
  // 分类映射
  const categoryMap = {
    'culture': 'event',     // 文化节 -> event
    'cooking': 'event',     // 厨艺活动 -> event
    'competition': 'contest', // 比赛活动 -> contest
    'exhibition': 'event',   // 展览活动 -> event
    'other': 'promotion'     // 其他活动 -> promotion
  }

  // 根据分类筛选
  if (activeFilter.value !== 'all') {
    const targetCategory = categoryMap[activeFilter.value] || activeFilter.value
    result = result.filter(activity => activity.category === targetCategory)
  }
  
  // 分页
  total.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 选择轮播图片
const selectImage = (image) => {
  selectedImage.value = image
}

// 查看活动详情
const viewActivityDetail = async (activity) => {
  try {
    const response = await activityApi.getActivityDetail(activity.id)
    selectedActivity.value = response.data.data
    // 检查用户是否已参与
    const joinedResponse = await activityApi.checkUserJoined(activity.id, userId.value)
    selectedActivity.value.joined = joinedResponse.data.data
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取活动详情失败')
    console.error(err)
  }
}

// 参与活动
const joinActivity = async (activity) => {
  if (activity.status !== 'ongoing') {
    ElMessage.warning('该活动已结束或尚未开始')
    return
  }
  
  ElMessageBox.confirm('确定要参与该活动吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await activityApi.joinActivity(activity.id, userId.value)
      activity.joined = true
      activity.participantCount++
      ElMessage.success('参与成功')
      if (dialogVisible.value) {
        dialogVisible.value = false
      }
    } catch (err) {
      ElMessage.error('参与失败，请稍后重试')
      console.error(err)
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

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 组件挂载
onMounted(() => {
  startBannerAutoPlay()
  fetchActivities()
})

// 组件卸载前清除定时器
onUnmounted(() => {
  if (bannerTimer) {
    clearInterval(bannerTimer)
  }
})
</script>

<style scoped>
/* 字体设置 */
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

.campus-container {
  min-height: 100vh;
   background: url('../../assets/banner5.jpg') no-repeat center center;
  background-size: cover;
  background-attachment: fixed;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
  background-color: rgba(255, 255, 255, 0.85);
}

/* 全景背景 */
.full-bg {
  width: 100%;
  min-height: 500px;
  background: url('../../assets/banner5.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  padding: 40px 0 60px;
   background-color: rgba(255, 255, 255, 0.85);
}

.full-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.85);
  z-index: 1;
}

/* 校园风采展示轮播图 */
.campus-gallery {
  position: relative;
  z-index: 2;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 36px;
  color: #333;
  margin-bottom: 40px;
  font-weight: 600;
  position: relative;
  padding-bottom: 15px;
  font-family: 'Ma Shan Zheng', cursive;
  letter-spacing: 2px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 3px;
  background-color: #ff4d4f;
  border-radius: 2px;
}

.gallery-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.main-image {
  flex: 1;
  max-width: 800px;
  height: 500px;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.main-image:hover img {
  transform: scale(1.05);
}

.image-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: white;
  padding: 30px 20px 20px;
}

.image-info h3 {
  font-size: 24px;
  margin-bottom: 8px;
  font-weight: 600;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.image-info p {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.5;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.side-images {
  display: flex;
  flex-direction: column;
  gap: 15px;
  width: 180px;
}

.side-image {
  width: 100%;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.side-image:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
}

.side-image.active {
  border-color: #ff4d4f;
}

.side-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.side-image::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.3);
  transition: background-color 0.3s ease;
}

.side-image.active::after,
.side-image:hover::after {
  background-color: transparent;
}

/* 页面标题 - 模仿图一中间标题 */
.page-title {
  text-align: center;
  margin: 30px 0;
  padding: 0 20px;
}

.page-title h1 {
  font-size: 42px;
  color: #333;
  font-weight: 700;
  font-family: 'Ma Shan Zheng', cursive;
  letter-spacing: 3px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
  position: relative;
  display: inline-block;
}

.page-title h1::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 3px;
  background-color: #ff4d4f;
  border-radius: 2px;
}

/* 第二层筛选栏 - 模仿图一，直接在页面上显示文字，没有边框 */
.filter-nav {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  background-color: #fff;
  padding: 20px 0;
  margin-bottom: 30px;
  border-bottom: 1px solid #e8e8e8;
}

.filter-item {
  padding: 8px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #666;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
  position: relative;
}

.filter-item:hover {
  color: #1890ff;
}

.filter-item.active {
  color: #1890ff;
  font-weight: 600;
}

.filter-item.active::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background-color: #1890ff;
  border-radius: 1px;
}

/* 活动列表 - 模仿图三和图四的布局 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 20px 40px;
  flex: 1;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

/* 活动卡片 - 模仿图三：上面图片，下面文字，没有多余的框包裹 */
.activity-item {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  border: 1px solid #f0f0f0;
}

.activity-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

/* 左上角图标 */
.item-icon {
  position: absolute;
  top: 15px;
  left: 15px;
  width: 32px;
  height: 32px;
  background-color: #52c41a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  z-index: 2;
  font-size: 16px;
}

/* 右上角状态标签 */
.item-status {
  position: absolute;
  top: 15px;
  right: 15px;
  padding: 6px 16px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  z-index: 2;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.item-status.ongoing {
  background-color: #52c41a;
  color: white;
}

.item-status.upcoming {
  background-color: #1890ff;
  color: white;
}

.item-status.ended {
  background-color: #999;
  color: white;
}

/* 活动图片 */
.item-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.activity-item:hover .item-image img {
  transform: scale(1.05);
}

/* 活动信息 */
.item-info {
  padding: 20px;
}

.item-title-group {
  margin-bottom: 12px;
  position: relative;
  padding-left: 10px;
}

.item-title-group::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  background-color: #1890ff;
  border-radius: 2px;
}

.item-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 5px;
  line-height: 1.4;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.item-subtitle {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  margin-bottom: 10px;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.item-description {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
  min-height: 66px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

/* 按钮样式 */
.btn-participate,
.btn-participated,
.btn-upcoming,
.btn-ended,
.btn-detail {
  padding: 8px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.btn-participate {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.btn-participate:hover {
  background-color: #40a9ff;
  border-color: #40a9ff;
}

.btn-participated {
  background-color: #b7eb8f;
  color: #389e0d;
  border-color: #b7eb8f;
  cursor: not-allowed;
}

.btn-upcoming {
  background-color: #91d5ff;
  color: #096dd9;
  border-color: #91d5ff;
  cursor: not-allowed;
}

.btn-ended {
  background-color: #d9d9d9;
  color: #595959;
  border-color: #d9d9d9;
  cursor: not-allowed;
}

.btn-detail {
  background-color: white;
  color: #1890ff;
  border-color: #1890ff;
}

.btn-detail:hover {
  background-color: #e6f7ff;
  border-color: #40a9ff;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  gap: 20px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-container p {
  font-size: 16px;
  color: #666;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

/* 错误提示 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  gap: 20px;
}

.error-message {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #ff4d4f;
  background-color: #fff2f0;
  padding: 15px 20px;
  border-radius: 6px;
  border: 1px solid #ffccc7;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.error-message i {
  font-size: 20px;
}

/* 活动详情弹窗 */
.activity-detail {
  display: flex;
  gap: 30px;
}

.detail-image {
  width: 400px;
  height: 300px;
  overflow: hidden;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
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
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.detail-content {
  margin-bottom: 20px;
}

.detail-content h4,
.detail-rules h4 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  padding-bottom: 5px;
  border-bottom: 2px solid #1890ff;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

.detail-content p,
.detail-rules p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  white-space: pre-line;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .gallery-container {
    flex-direction: column;
  }
  
  .main-image {
    width: 100%;
    max-width: 100%;
    height: 400px;
    order: 1;
  }
  
  .side-images {
    flex-direction: row;
    width: 100%;
    order: 2;
    margin-top: 20px;
  }
  
  .side-image {
    flex: 1;
    height: 120px;
  }
  
  .nav-items {
    gap: 30px;
  }
  
  .activity-grid {
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  }
}

@media (max-width: 768px) {
  .full-bg {
    padding: 20px 0 30px;
  }
  
  .section-title {
    font-size: 28px;
    margin-bottom: 20px;
  }
  
  .page-title h1 {
    font-size: 32px;
  }
  
  .main-image {
    height: 300px;
  }
  
  .image-info {
    padding: 20px 15px 15px;
  }
  
  .image-info h3 {
    font-size: 20px;
  }
  
  .image-info p {
    font-size: 14px;
  }
  
  .nav-items {
    flex-wrap: wrap;
    gap: 15px;
  }
  
  .nav-item {
    min-width: 60px;
  }
  
  .nav-text {
    font-size: 14px;
  }
  
  .filter-nav {
    flex-wrap: wrap;
    gap: 10px;
    padding: 15px 0;
  }
  
  .filter-item {
    padding: 6px 16px;
    font-size: 13px;
  }
  
  .container {
    padding: 15px 15px 30px;
  }
  
  .activity-grid {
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

@media (max-width: 480px) {
  .main-image {
    height: 250px;
  }
  
  .side-images {
    flex-wrap: wrap;
  }
  
  .side-image {
    flex: 0 0 calc(50% - 10px);
    height: 100px;
  }
  
  .image-info h3 {
    font-size: 18px;
  }
  
  .image-info p {
    font-size: 13px;
  }
  
  .page-title h1 {
    font-size: 24px;
  }
  
  .nav-items {
    gap: 10px;
  }
  
  .nav-item {
    min-width: 50px;
  }
  
  .nav-text {
    font-size: 12px;
  }
  
  .filter-item {
    font-size: 12px;
    padding: 4px 12px;
  }
  
  .item-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .btn-participate,
  .btn-participated,
  .btn-upcoming,
  .btn-ended,
  .btn-detail {
    width: 100%;
  }
}
</style>