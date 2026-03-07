<template>
  <div class="campus-zone">
    <AppHeader />
    
    <!-- 第一块：模仿图一的"热门景点"模块 -->
    <div class="popular-attractions">
      <!-- 标题部分 -->
      <div class="attractions-header">
        <h2 class="main-title">热门景点</h2>
        <p class="sub-title">Popular attractions</p>
      </div>
      
      <!-- 内容部分 - 四个并排的景点卡片 -->
      <div class="attractions-grid">
        <div 
          class="attraction-item" 
          v-for="(attraction, index) in attractions" 
          :key="attraction.id"
        >
          <!-- 图片占位符 -->
          <div class="attraction-image">
            <img :src="attraction.image" :alt="attraction.name" v-if="attraction.image" />
            <div class="image-placeholder" v-else>
              <span>{{ attraction.name }}</span>
            </div>
          </div>
          
          <!-- 景点名称 -->
          <h3 class="attraction-name">{{ attraction.name }}</h3>
          
          <!-- 景点描述 -->
          <p class="attraction-description">{{ attraction.description }}</p>
        </div>
      </div>
      
      <!-- 切换按钮 -->
      <div class="attractions-controls">
        <button class="control-btn prev" @click="prevAttraction">
          <i class="el-icon-arrow-left"></i>
        </button>
        <button class="control-btn next" @click="nextAttraction">
          <i class="el-icon-arrow-right"></i>
        </button>
      </div>
    </div>
    
    <!-- 第二块：交错排列的内容 - 保持不变 -->
    <div class="alternating-section">
      <div class="section-title">
        <h2>热门推荐</h2>
      </div>
      
      <div class="alternating-controls">
        <button class="alternating-btn prev" @click="prevAlternating">
          <i class="el-icon-arrow-left"></i>
        </button>
        <button class="alternating-btn next" @click="nextAlternating">
          <i class="el-icon-arrow-right"></i>
        </button>
      </div>
      
      <div class="alternating-wrapper">
        <div 
          class="alternating-item" 
          v-for="(item, index) in alternatingItems" 
          :key="item.id"
          :class="{ active: currentAlternatingIndex === index }"
        >
          <div class="alternating-image">
            <img :src="item.imageUrl" :alt="item.title" />
          </div>
          <div class="alternating-text">
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 第三块：分类导航和网格内容 - 保持不变 -->
    <div class="grid-section">
      <!-- 第一行导航栏 -->
      <div class="category-nav">
        <div 
          class="category-item" 
          v-for="category in categories" 
          :key="category.id"
          :class="{ active: activeCategory === category.id }"
          @click="selectCategory(category.id)"
        >
          {{ category.name }}
        </div>
      </div>
      
      <!-- 第二行专区内容 -->
      <div class="grid-container">
        <div class="grid-header">
          <h3>校园活动</h3>
        </div>
        
        <div class="content-grid">
          <div 
            class="grid-item" 
            v-for="item in currentPageItems" 
            :key="item.id"
          >
            <!-- 左上角图标 -->
            <div class="item-icon">
              <i class="el-icon-star-on"></i>
            </div>
            
            <!-- 右上角状态标签 -->
            <div class="item-status" :class="item.status">
              {{ getStatusText(item.status) }}
            </div>
            
            <!-- 左上角小标题 -->
            <div class="item-subtitle">
              {{ item.title }}
            </div>
            
            <!-- 图片区域 -->
            <div class="grid-image">
              <img :src="item.imageUrl" :alt="item.title" />
            </div>
            
            <!-- 文字区域 -->
            <div class="grid-info">
              <h4>{{ item.title }}</h4>
              <p>{{ item.description }}</p>
              
              <div class="grid-actions">
                <button 
                  class="btn-participate"
                  v-if="item.status === 'ongoing' && !item.joined"
                >
                  立即参与
                </button>
                <button 
                  class="btn-participated"
                  disabled
                  v-else-if="item.joined"
                >
                  已参与
                </button>
                <button 
                  class="btn-upcoming"
                  disabled
                  v-else-if="item.status === 'upcoming'"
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
                
                <button class="btn-detail">
                  查看详情
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="gridItems.length > itemsPerPage">
          <el-pagination
            v-model:current-page="currentGridPage"
            v-model:page-size="itemsPerPage"
            :page-sizes="[6, 9, 12, 15]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="gridItems.length"
            @size-change="handleGridSizeChange"
            @current-change="handleGridPageChange"
          />
        </div>
      </div>
    </div>
    
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'

// 第一块：热门景点数据
const currentAttractionGroup = ref(0)
const attractions = ref([
  {
    id: 1,
    name: '东方明珠',
    description: '中国金融体系的中心，也是娱乐场所',
    image: '../../assets/attraction1.jpg'
  },
  {
    id: 2,
    name: '南京路',
    description: '是一个可供游客休闲观光的场所',
    image: '../../assets/attraction2.jpg'
  },
  {
    id: 3,
    name: '陆家嘴',
    description: '现代化的金融中心，高楼林立',
    image: '../../assets/attraction3.jpg'
  },
  {
    id: 4,
    name: '外滩码头',
    description: '历史悠久的码头，欣赏黄浦江美景',
    image: '../../assets/attraction4.jpg'
  },
  {
    id: 5,
    name: '校园美食街',
    description: '汇集各地特色小吃，满足你的味蕾',
    image: '../../assets/attraction5.jpg'
  },
  {
    id: 6,
    name: '图书馆广场',
    description: '安静的学习环境，适合阅读和思考',
    image: '../../assets/attraction6.jpg'
  },
  {
    id: 7,
    name: '体育馆',
    description: '现代化的体育设施，丰富校园生活',
    image: '../../assets/attraction7.jpg'
  },
  {
    id: 8,
    name: '校园湖景',
    description: '优美的自然风光，放松心情的好地方',
    image: '../../assets/attraction8.jpg'
  }
])

// 第二块：交错排列状态
const currentAlternatingIndex = ref(0)
const alternatingItems = ref([
  {
    id: 1,
    title: '校园食堂招牌菜',
    description: '校园食堂的招牌菜肴，由专业厨师团队精心打造，选材讲究，味道鲜美，深受师生喜爱。',
    imageUrl: '../../assets/food1.jpg'
  },
  {
    id: 2,
    title: '健康营养餐',
    description: '科学搭配的营养餐，兼顾美味与健康，适合注重健康饮食的师生选择。',
    imageUrl: '../../assets/food2.jpg'
  },
  {
    id: 3,
    title: '地方特色美食',
    description: '汇集各地特色美食，让你在校园食堂就能品尝到地道的家乡味道。',
    imageUrl: '../../assets/food3.jpg'
  },
  {
    id: 4,
    title: '创新菜品展示',
    description: '食堂厨师团队的创新菜品，融合中西烹饪技艺，带来全新的味觉体验。',
    imageUrl: '../../assets/food4.jpg'
  }
])

// 第三块：网格内容状态
const activeCategory = ref('all')
const currentGridPage = ref(1)
const itemsPerPage = ref(6)
const loading = ref(false)

// 分类数据
const categories = ref([
  { id: 'all', name: '全部' },
  { id: 'exam', name: '考研专区' },
  { id: 'newcomer', name: '新手专区' },
  { id: 'regional', name: '地区特色' },
  { id: 'new_store', name: '新门店' },
  { id: 'healthy', name: '健康饮食' },
  { id: 'night', name: '深夜食堂' },
  { id: 'festival', name: '节日特供' },
  { id: 'cooperation', name: '校企合作' },
  { id: 'sports', name: '运动营养' },
  { id: 'academic', name: '学术交流' }
])

// 网格内容数据
const gridItems = ref([])

// 自动轮播定时器
let alternatingTimer = null

// 第一块热门景点控制
const prevAttraction = () => {
  if (currentAttractionGroup.value > 0) {
    currentAttractionGroup.value--
  } else {
    // 如果已经是第一组，可以循环到最后一组
    const totalGroups = Math.ceil(attractions.value.length / 4)
    currentAttractionGroup.value = totalGroups - 1
  }
}

const nextAttraction = () => {
  const totalGroups = Math.ceil(attractions.value.length / 4)
  if (currentAttractionGroup.value < totalGroups - 1) {
    currentAttractionGroup.value++
  } else {
    // 如果是最后一组，循环到第一组
    currentAttractionGroup.value = 0
  }
}

// 当前显示的景点组
const currentAttractions = computed(() => {
  const start = currentAttractionGroup.value * 4
  const end = start + 4
  return attractions.value.slice(start, end)
})

// 第二块交错排列控制
const prevAlternating = () => {
  currentAlternatingIndex.value = currentAlternatingIndex.value === 0 ? alternatingItems.value.length - 1 : currentAlternatingIndex.value - 1
  resetAlternatingTimer()
}

const nextAlternating = () => {
  currentAlternatingIndex.value = (currentAlternatingIndex.value + 1) % alternatingItems.value.length
  resetAlternatingTimer()
}

const resetAlternatingTimer = () => {
  if (alternatingTimer) {
    clearInterval(alternatingTimer)
  }
  alternatingTimer = setInterval(() => {
    nextAlternating()
  }, 5000)
}

// 第三块网格内容过滤和分页
const filteredGridItems = computed(() => {
  if (activeCategory.value === 'all') {
    return gridItems.value
  }
  return gridItems.value.filter(item => item.category === activeCategory.value)
})

const currentPageItems = computed(() => {
  const start = (currentGridPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredGridItems.value.slice(start, end)
})

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'ongoing': return '进行中'
    case 'upcoming': return '即将开始'
    case 'ended': return '已结束'
    default: return status
  }
}

// 分页处理
const handleGridSizeChange = (size) => {
  itemsPerPage.value = size
  currentGridPage.value = 1
}

const handleGridPageChange = (page) => {
  currentGridPage.value = page
}

// 从后端API获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const response = await fetch(`http://localhost:8080/api/campus-zone/list?category=${activeCategory.value}`)
    if (!response.ok) {
      throw new Error('网络请求失败')
    }
    const data = await response.json()
    if (data.success) {
      // 转换后端数据格式为前端需要的格式
      gridItems.value = data.data.map(item => ({
        id: item.id,
        title: item.zoneName,
        description: item.description,
        imageUrl: item.coverImage,
        status: 'ongoing', // 默认状态
        joined: false, // 默认未参与
        category: item.category
      }))
    } else {
      ElMessage.error(data.message || '获取数据失败')
      useMockData()
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
    useMockData()
  } finally {
    loading.value = false
  }
}

// 使用模拟数据作为 fallback
const useMockData = () => {
  gridItems.value = [
    {
      id: 1,
      title: '考研专区',
      description: '为考研学子提供安静的学习环境和营养餐饮，助力考研成功',
      imageUrl: '../../assets/banner1.jpg',
      status: 'ongoing',
      joined: false,
      category: 'exam'
    },
    {
      id: 2,
      title: '新生专区',
      description: '帮助新生快速适应校园生活，了解校园食堂和餐饮服务',
      imageUrl: '../../assets/banner2.jpg',
      status: 'ongoing',
      joined: false,
      category: 'newcomer'
    },
    {
      id: 3,
      title: '地区特色美食',
      description: '汇集各地特色美食，让你在校园品尝到家乡味道',
      imageUrl: '../../assets/banner3.jpg',
      status: 'ongoing',
      joined: false,
      category: 'regional'
    },
    {
      id: 4,
      title: '新门店推荐',
      description: '校园食堂新开业的门店推荐，品尝新鲜美食',
      imageUrl: '../../assets/banner4.jpg',
      status: 'ongoing',
      joined: true,
      category: 'new_store'
    },
    {
      id: 5,
      title: '健康饮食',
      description: '提供营养均衡的健康餐饮选择，关爱学生健康',
      imageUrl: '../../assets/banner5.jpg',
      status: 'ongoing',
      joined: false,
      category: 'healthy'
    },
    {
      id: 6,
      title: '深夜食堂',
      description: '为熬夜学习的同学提供夜间餐饮服务',
      imageUrl: '../../assets/01.gif',
      status: 'ongoing',
      joined: false,
      category: 'night'
    }
  ]
}

// 分类选择
const selectCategory = (categoryId) => {
  activeCategory.value = categoryId
  currentGridPage.value = 1
  fetchData()
}

// 组件挂载
onMounted(() => {
  resetAlternatingTimer()
  fetchData()
})

// 组件卸载
onUnmounted(() => {
  if (alternatingTimer) {
    clearInterval(alternatingTimer)
  }
})
</script>

<style scoped>
/* 字体设置 */
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

/* 整体布局 */
.campus-zone {
  min-height: 100vh;
  background: url('../../assets/banner5.jpg') no-repeat center center;
  background-size: cover;
  background-attachment: fixed;
  position: relative;
  font-family: '华文中宋', serif;
}

.campus-zone::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(3px);
  z-index: 1;
}

.campus-zone > * {
  position: relative;
  z-index: 2;
}

/* 第一块：热门景点模块 - 模仿图一 */
.popular-attractions {
  max-width: 1200px;
  margin: 40px auto 60px;
  padding: 40px 20px;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  position: relative;
}

.attractions-header {
  text-align: center;
  margin-bottom: 40px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.main-title {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  letter-spacing: 1px;
}

.sub-title {
  font-size: 18px;
  color: #666;
  font-weight: 400;
  letter-spacing: 2px;
  text-transform: uppercase;
  margin: 0;
  opacity: 0.8;
}

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
  margin-bottom: 30px;
}

.attraction-item {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.attraction-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.attraction-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: #f5f5f5; /* 灰色背景占位符 */
  position: relative;
}

.attraction-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.attraction-item:hover .attraction-image img {
  transform: scale(1.05);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 100%);
  color: #999;
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 1px;
}

.attraction-name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 20px 20px 10px;
  line-height: 1.4;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  text-align: center;
}

.attraction-description {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 20px 20px;
  text-align: center;
  min-height: 44px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.attractions-controls {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

.control-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: white;
  border: 2px solid #e8e8e8;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  font-size: 20px;
}

.control-btn:hover {
  background-color: #1890ff;
  border-color: #1890ff;
  color: white;
  transform: scale(1.1);
}

.control-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.control-btn:disabled:hover {
  background-color: white;
  border-color: #e8e8e8;
  color: #666;
}

/* 第二块：交错排列的内容 - 样式保持不变 */
.alternating-section {
  position: relative;
  max-width: 1400px;
  margin: 0 auto 60px;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  margin-bottom: 40px;
}

.section-title h2 {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  position: relative;
  display: inline-block;
  padding-bottom: 15px;
  font-family: 'Ma Shan Zheng', cursive;
  letter-spacing: 4px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.section-title h2::after {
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

.alternating-controls {
  position: absolute;
  top: 50%;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: space-between;
  transform: translateY(-50%);
  z-index: 3;
}

.alternating-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: white;
  border: 2px solid #e8e8e8;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.alternating-btn:hover {
  background-color: #f5f5f5;
  border-color: #1890ff;
  color: #1890ff;
  transform: scale(1.1);
}

.alternating-btn i {
  font-size: 20px;
}

.alternating-wrapper {
  position: relative;
  width: 100%;
  height: 400px;
  overflow: hidden;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.alternating-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 0.8s ease-in-out;
  display: flex;
  align-items: center;
}

.alternating-item.active {
  opacity: 1;
  z-index: 2;
}

.alternating-image {
  flex: 1;
  height: 100%;
  overflow: hidden;
}

.alternating-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.alternating-item:hover .alternating-image img {
  transform: scale(1.05);
}

.alternating-text {
  flex: 1;
  padding: 60px;
  background-color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.alternating-text h3 {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  line-height: 1.3;
  font-family: 'Ma Shan Zheng', cursive;
  letter-spacing: 2px;
}

.alternating-text p {
  font-size: 16px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 30px;
}

/* 第三块：网格内容 - 样式保持不变 */
.grid-section {
  max-width: 1200px;
  margin: 0 auto 60px;
  padding: 0 20px;
}

/* 导航栏 */
.category-nav {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  background-color: white;
  padding: 15px 0;
  border-radius: 12px;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.category-item {
  padding: 12px 32px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  position: relative;
  font-family: '华文中宋', serif;
  border-radius: 20px;
}

.category-item:hover {
  color: #1890ff;
  background-color: #f5f5f5;
}

.category-item.active {
  color: #1890ff;
  font-weight: 600;
  background-color: #e6f7ff;
}

.category-item.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 3px;
  background-color: #1890ff;
  border-radius: 2px;
}

/* 网格内容 */
.grid-container {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.grid-header {
  padding: 25px 30px;
  border-bottom: 1px solid #f0f0f0;
}

.grid-header h3 {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0;
  font-family: 'Ma Shan Zheng', cursive;
  letter-spacing: 2px;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 30px;
  padding: 30px;
}

.grid-item {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  border: 1px solid #f0f0f0;
}

.grid-item:hover {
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
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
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

/* 左上角小标题 */
.item-subtitle {
  position: absolute;
  top: 15px;
  left: 60px;
  font-size: 12px;
  color: #333;
  font-weight: 500;
  z-index: 2;
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2px 8px;
  border-radius: 4px;
  max-width: calc(100% - 100px);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 网格图片 */
.grid-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.grid-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.grid-item:hover .grid-image img {
  transform: scale(1.05);
}

/* 网格信息 */
.grid-info {
  padding: 20px;
}

.grid-info h4 {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.4;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  position: relative;
  padding-left: 10px;
}

.grid-info h4::before {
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

.grid-info p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
  min-height: 66px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 网格操作按钮 */
.grid-actions {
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
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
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
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .attractions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .content-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .alternating-text {
    padding: 40px;
  }
}

@media (max-width: 768px) {
  .popular-attractions {
    margin: 20px auto 40px;
    padding: 30px 15px;
  }
  
  .main-title {
    font-size: 28px;
  }
  
  .sub-title {
    font-size: 16px;
  }
  
  .attractions-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .alternating-section {
    padding: 0 15px;
  }
  
  .alternating-wrapper {
    height: 350px;
  }
  
  .alternating-item {
    flex-direction: column;
  }
  
  .alternating-image {
    flex: none;
    height: 200px;
  }
  
  .alternating-text {
    flex: none;
    height: auto;
    padding: 30px;
  }
  
  .alternating-text h3 {
    font-size: 22px;
  }
  
  .section-title h2 {
    font-size: 28px;
  }
  
  .category-nav {
    flex-wrap: wrap;
    gap: 10px;
    padding: 15px 20px;
  }
  
  .category-item {
    padding: 8px 20px;
    font-size: 14px;
  }
  
  .grid-section {
    padding: 0 15px;
  }
  
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
    padding: 20px;
  }
  
  .grid-header {
    padding: 20px;
  }
  
  .grid-header h3 {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .attractions-controls {
    gap: 10px;
  }
  
  .control-btn {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }
  
  .alternating-wrapper {
    height: 500px;
  }
  
  .alternating-controls {
    display: none;
  }
  
  .alternating-text {
    padding: 20px;
  }
  
  .alternating-text h3 {
    font-size: 18px;
    margin-bottom: 10px;
  }
  
  .alternating-text p {
    font-size: 14px;
    margin-bottom: 20px;
  }
  
  .section-title h2 {
    font-size: 22px;
  }
  
  .category-nav {
    gap: 8px;
    padding: 10px 15px;
  }
  
  .category-item {
    padding: 6px 16px;
    font-size: 12px;
  }
  
  .grid-info p {
    min-height: auto;
    -webkit-line-clamp: 2;
  }
  
  .grid-actions {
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