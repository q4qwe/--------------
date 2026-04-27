<template>
  <div class="chef-container">
    <AppHeader />
    
    <div class="container">
      <!-- 数据概览 -->
      <div class="data-overview">
        <div class="overview-card">
          <el-icon :size="24"><User /></el-icon>
          <div class="overview-content">
            <div class="overview-value">{{ totalChefs }}</div>
            <div class="overview-label">厨师总数</div>
          </div>
        </div>
        <div class="overview-card">
          <el-icon :size="24"><Star /></el-icon>
          <div class="overview-content">
            <div class="overview-value">{{ averageRating.toFixed(1) }}</div>
            <div class="overview-label">平均评分</div>
          </div>
        </div>
        <div class="overview-card">
          <el-icon :size="24"><Goods /></el-icon>
          <div class="overview-content">
            <div class="overview-value">{{ totalOrders }}</div>
            <div class="overview-label">总订单量</div>
          </div>
        </div>
        <div class="overview-card">
          <el-icon :size="24"><Trophy /></el-icon>
          <div class="overview-content">
            <div class="overview-value">{{ topCuisine }}</div>
            <div class="overview-label">最受欢迎菜系</div>
          </div>
        </div>
      </div>
      
      <!-- 搜索和筛选 -->
      <div class="search-filter">
        <el-input
          v-model="searchQuery"
          placeholder="搜索厨师姓名"
          prefix-icon="Search"
          class="search-input"
        />
        <el-select v-model="selectedCuisine" placeholder="菜系筛选" class="filter-select">
          <el-option label="全部菜系" value="all" />
          <el-option label="川菜" value="川菜" />
          <el-option label="粤菜" value="粤菜" />
          <el-option label="鲁菜" value="鲁菜" />
          <el-option label="淮扬菜" value="淮扬菜" />
          <el-option label="闽菜" value="闽菜" />
          <el-option label="浙菜" value="浙菜" />
          <el-option label="湘菜" value="湘菜" />
          <el-option label="徽菜" value="徽菜" />
        </el-select>
        <el-select v-model="sortBy" placeholder="排序方式" class="filter-select">
          <el-option label="订单量最高" value="orderCount" />
          <el-option label="评分最高" value="rating" />
          <el-option label="人气最高" value="popularity" />
        </el-select>
      </div>
      
      <!-- 前三名厨师 -->
      <div class="top-chefs-section" v-if="searchQuery === '' && selectedCuisine === 'all'">
        <h2 class="section-title">🏆 TOP 厨师</h2>
        <div class="top-chefs-grid">
          <div 
            class="top-chef-card rank-1" 
            v-if="topThreeChefs[0]"
            @click="viewChefDetail(topThreeChefs[0])"
          >
            <div class="crown-badge">👑</div>
            <div class="top-avatar">
              <img :src="topThreeChefs[0].avatar" :alt="topThreeChefs[0].name" />
            </div>
            <h3>{{ topThreeChefs[0].name }}</h3>
            <p class="top-title">{{ topThreeChefs[0].title }}</p>
            <div class="top-rating">
              <el-rate v-model="topThreeChefs[0].rating" disabled size="small" />
              <span>{{ topThreeChefs[0].rating.toFixed(1) }}</span>
            </div>
            <div class="top-stats">
              <span>{{ topThreeChefs[0].orderCount }} 份</span>
              <span>{{ topThreeChefs[0].popularity }} 人气</span>
            </div>
          </div>
          <div 
            class="top-chef-card rank-2" 
            v-if="topThreeChefs[1]"
            @click="viewChefDetail(topThreeChefs[1])"
          >
            <div class="rank-badge">2</div>
            <div class="top-avatar">
              <img :src="topThreeChefs[1].avatar" :alt="topThreeChefs[1].name" />
            </div>
            <h3>{{ topThreeChefs[1].name }}</h3>
            <p class="top-title">{{ topThreeChefs[1].title }}</p>
            <div class="top-rating">
              <el-rate v-model="topThreeChefs[1].rating" disabled size="small" />
              <span>{{ topThreeChefs[1].rating.toFixed(1) }}</span>
            </div>
            <div class="top-stats">
              <span>{{ topThreeChefs[1].orderCount }} 份</span>
              <span>{{ topThreeChefs[1].popularity }} 人气</span>
            </div>
          </div>
          <div 
            class="top-chef-card rank-3" 
            v-if="topThreeChefs[2]"
            @click="viewChefDetail(topThreeChefs[2])"
          >
            <div class="rank-badge">3</div>
            <div class="top-avatar">
              <img :src="topThreeChefs[2].avatar" :alt="topThreeChefs[2].name" />
            </div>
            <h3>{{ topThreeChefs[2].name }}</h3>
            <p class="top-title">{{ topThreeChefs[2].title }}</p>
            <div class="top-rating">
              <el-rate v-model="topThreeChefs[2].rating" disabled size="small" />
              <span>{{ topThreeChefs[2].rating.toFixed(1) }}</span>
            </div>
            <div class="top-stats">
              <span>{{ topThreeChefs[2].orderCount }} 份</span>
              <span>{{ topThreeChefs[2].popularity }} 人气</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 厨师列表 -->
      <div class="chef-list">
        <div 
          class="chef-card" 
          v-for="(chef, index) in filteredChefs" 
          :key="chef.id"
          @click="viewChefDetail(chef)"
        >
          <div class="chef-rank" :class="getRankClass(chef.id)">
            {{ getChefRank(chef.id) }}
          </div>
          <div class="chef-avatar">
            <img :src="chef.avatar" :alt="chef.name" />
            <div class="avatar-glow"></div>
          </div>
          <div class="chef-info">
            <h3>{{ chef.name }}</h3>
            <p class="chef-title">{{ chef.title }}</p>
            <div class="chef-cuisine">
              <span class="cuisine-tag" v-for="cuisine in chef.cuisines" :key="cuisine">
                {{ cuisine }}
              </span>
            </div>
            <div class="chef-stats">
              <div class="stat-item">
                <el-icon :size="18"><Goods /></el-icon>
                <span>{{ chef.orderCount }} 份</span>
              </div>
              <div class="stat-item">
                <el-rate v-model="chef.rating" disabled size="small" />
                <span>{{ chef.rating.toFixed(1) }}</span>
              </div>
              <div class="stat-item">
                <el-icon :size="18"><Star /></el-icon>
                <span>{{ chef.popularity }}</span>
              </div>
            </div>
            <div class="chef-specialties">
              <h4>招牌菜品：</h4>
              <div class="specialty-list">
                <span class="specialty-tag" v-for="specialty in chef.specialties" :key="specialty">
                  {{ specialty }}
                </span>
              </div>
            </div>
            <div class="chef-restaurant">
              <el-icon :size="14"><Location /></el-icon>
              <span>{{ chef.restaurant }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-if="filteredChefs.length === 0">
        <el-empty description="暂无符合条件的厨师" />
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[6, 12, 18, 24]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../../components/common/AppHeader.vue'
import AppFooter from '../../components/common/AppFooter.vue'

const router = useRouter()

// 状态管理
const searchQuery = ref('')
const selectedCuisine = ref('all')
const sortBy = ref('orderCount')
const currentPage = ref(1)
const pageSize = ref(6)
const total = ref(0)

// 厨师数据
const chefs = ref([
  {
    id: 1,
    name: '王师傅',
    title: '行政总厨',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20middle%20aged%20wearing%20chef%20uniform%20confident%20smile&image_size=portrait_4_3',
    cuisines: ['川菜', '粤菜'],
    orderCount: 5678,
    rating: 4.9,
    popularity: 9876,
    specialties: ['麻婆豆腐', '宫保鸡丁', '清蒸鲈鱼'],
    restaurant: '东区食堂一楼'
  },
  {
    id: 2,
    name: '李师傅',
    title: '粤菜大师',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20white%20chef%20uniform%20cooking%20Cantonese%20food&image_size=portrait_4_3',
    cuisines: ['粤菜'],
    orderCount: 4567,
    rating: 4.8,
    popularity: 8765,
    specialties: ['烧腊', '白切鸡', '煲仔饭'],
    restaurant: '西区食堂二楼'
  },
  {
    id: 3,
    name: '张师傅',
    title: '川菜主厨',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Sichuan%20spicy%20food&image_size=portrait_4_3',
    cuisines: ['川菜'],
    orderCount: 3456,
    rating: 4.7,
    popularity: 7654,
    specialties: ['水煮鱼', '辣子鸡', '火锅'],
    restaurant: '北区食堂'
  },
  {
    id: 4,
    name: '刘师傅',
    title: '鲁菜大师',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Shandong%20cuisine&image_size=portrait_4_3',
    cuisines: ['鲁菜'],
    orderCount: 2345,
    rating: 4.6,
    popularity: 6543,
    specialties: ['糖醋里脊', '九转大肠', '葱烧海参'],
    restaurant: '南区食堂'
  },
  {
    id: 5,
    name: '陈师傅',
    title: '淮扬菜主厨',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Huaiyang%20cuisine&image_size=portrait_4_3',
    cuisines: ['淮扬菜'],
    orderCount: 2134,
    rating: 4.5,
    popularity: 5432,
    specialties: ['扬州炒饭', '松鼠桂鱼', '狮子头'],
    restaurant: '中心食堂'
  },
  {
    id: 6,
    name: '赵师傅',
    title: '闽菜大师',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Fujian%20cuisine&image_size=portrait_4_3',
    cuisines: ['闽菜'],
    orderCount: 1987,
    rating: 4.4,
    popularity: 4321,
    specialties: ['佛跳墙', '沙茶面', '烧肉粽'],
    restaurant: '留学生食堂'
  },
  {
    id: 7,
    name: '孙师傅',
    title: '浙菜主厨',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Zhejiang%20cuisine&image_size=portrait_4_3',
    cuisines: ['浙菜'],
    orderCount: 1876,
    rating: 4.3,
    popularity: 3210,
    specialties: ['西湖醋鱼', '龙井虾仁', '叫花鸡'],
    restaurant: '教师食堂'
  },
  {
    id: 8,
    name: '周师傅',
    title: '湘菜大师',
    avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20chef%20portrait%20Chinese%20male%20wearing%20chef%20uniform%20cooking%20Hunan%20spicy%20food&image_size=portrait_4_3',
    cuisines: ['湘菜'],
    orderCount: 1765,
    rating: 4.2,
    popularity: 2109,
    specialties: ['剁椒鱼头', '红烧肉', '酸辣土豆丝'],
    restaurant: '清真食堂'
  }
])

// 数据概览计算属性
const totalChefs = computed(() => chefs.value.length)

const totalOrders = computed(() => {
  return chefs.value.reduce((sum, chef) => sum + chef.orderCount, 0)
})

const averageRating = computed(() => {
  if (chefs.value.length === 0) return 0
  const sum = chefs.value.reduce((sum, chef) => sum + chef.rating, 0)
  return sum / chefs.value.length
})

const topCuisine = computed(() => {
  const cuisineCount = {}
  chefs.value.forEach(chef => {
    chef.cuisines.forEach(cuisine => {
      cuisineCount[cuisine] = (cuisineCount[cuisine] || 0) + 1
    })
  })
  let maxCount = 0
  let topCuisineName = '川菜'
  for (const cuisine in cuisineCount) {
    if (cuisineCount[cuisine] > maxCount) {
      maxCount = cuisineCount[cuisine]
      topCuisineName = cuisine
    }
  }
  return topCuisineName
})

// 前三名厨师
const topThreeChefs = computed(() => {
  const sorted = [...chefs.value].sort((a, b) => b.orderCount - a.orderCount)
  return sorted.slice(0, 3)
})

// 获取厨师排名
const getChefRank = (chefId) => {
  const sorted = [...chefs.value].sort((a, b) => b.orderCount - a.orderCount)
  const index = sorted.findIndex(chef => chef.id === chefId)
  return index + 1
}

// 获取排名样式类
const getRankClass = (chefId) => {
  const rank = getChefRank(chefId)
  if (rank === 1) return 'rank-gold'
  if (rank === 2) return 'rank-silver'
  if (rank === 3) return 'rank-bronze'
  return ''
}

// 过滤和排序厨师
const filteredChefs = computed(() => {
  let result = [...chefs.value]
  
  // 搜索筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(chef => 
      chef.name.toLowerCase().includes(query)
    )
  }
  
  // 菜系筛选
  if (selectedCuisine.value !== 'all') {
    result = result.filter(chef => chef.cuisines.includes(selectedCuisine.value))
  }
  
  // 排序
  result.sort((a, b) => {
    if (sortBy.value === 'orderCount') {
      return b.orderCount - a.orderCount
    } else if (sortBy.value === 'rating') {
      return b.rating - a.rating
    } else if (sortBy.value === 'popularity') {
      return b.popularity - a.popularity
    }
    return 0
  })
  
  // 分页
  total.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 查看厨师详情
const viewChefDetail = (chef) => {
  ElMessage.info(`查看 ${chef.name} 师傅的详情`)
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
.chef-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.banner {
  position: relative;
  height: 350px;
  overflow: hidden;
  background: url('../../assets/banner.jpg') no-repeat center center;
  background-size: cover;
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.8) 0%, rgba(118, 75, 162, 0.8) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.banner-content {
  text-align: center;
  color: white;
  z-index: 1;
}

.banner-content h1 {
  font-size: 48px;
  margin-bottom: 20px;
  font-weight: bold;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.banner-content p {
  font-size: 20px;
  opacity: 0.95;
}

.container {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 数据概览 */
.data-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.overview-card {
  background-color: white;
  border-radius: 15px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

.overview-card .el-icon {
  font-size: 32px;
  color: #667eea;
}

.overview-content {
  flex: 1;
}

.overview-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.overview-label {
  font-size: 14px;
  color: #666;
}

/* 搜索和筛选 */
.search-filter {
  display: flex;
  gap: 20px;
  margin-bottom: 40px;
  flex-wrap: wrap;
  align-items: center;
}

.search-input {
  flex: 1;
  min-width: 250px;
  border-radius: 50px;
}

.filter-select {
  min-width: 150px;
  border-radius: 50px;
}

/* TOP厨师区域 */
.top-chefs-section {
  margin-bottom: 50px;
}

.section-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
  text-align: center;
  font-weight: bold;
}

.top-chefs-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 30px;
  max-width: 1000px;
  margin: 0 auto;
}

.top-chef-card {
  position: relative;
  background: white;
  border-radius: 20px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  cursor: pointer;
}

.top-chef-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.2);
}

.top-chef-card.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  transform: scale(1.05);
}

.top-chef-card.rank-1:hover {
  transform: scale(1.08);
}

.top-chef-card.rank-2 {
  background: linear-gradient(135deg, #e8e8e8 0%, #f5f5f5 100%);
}

.top-chef-card.rank-3 {
  background: linear-gradient(135deg, #d4a574 0%, #e6c9a8 100%);
}

.crown-badge {
  font-size: 48px;
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
}

.rank-badge {
  position: absolute;
  top: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 40px;
  background: #667eea;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
}

.top-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  margin: 20px auto;
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.top-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.top-chef-card h3 {
  font-size: 22px;
  color: #333;
  margin-bottom: 5px;
  font-weight: bold;
}

.top-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.top-rating {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 15px;
}

.top-rating span {
  font-size: 16px;
  font-weight: bold;
  color: #667eea;
}

.top-stats {
  display: flex;
  justify-content: center;
  gap: 20px;
  font-size: 14px;
  color: #666;
}

/* 厨师列表 */
.chef-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 40px;
  justify-content: flex-start;
}

.chef-card {
  flex: 0 0 calc(25% - 20px);
  max-width: calc(25% - 20px);
  box-sizing: border-box;
  position: relative;
  background: white;
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  cursor: pointer;
}

.chef-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

.chef-rank {
  position: absolute;
  top: 15px;
  right: 15px;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  background: #f0f0f0;
  color: #666;
}

.chef-rank.rank-gold {
  background: linear-gradient(135deg, #ffd700, #ffed4e);
  color: #333;
}

.chef-rank.rank-silver {
  background: linear-gradient(135deg, #c0c0c0, #e0e0e0);
  color: #333;
}

.chef-rank.rank-bronze {
  background: linear-gradient(135deg, #cd7f32, #e6a866);
  color: #333;
}

.chef-avatar {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 20px;
  border: 3px solid #f0f0f0;
  position: relative;
}

.chef-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.chef-card:hover .chef-avatar img {
  transform: scale(1.1);
}

.avatar-glow {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  opacity: 0;
  z-index: -1;
  transition: opacity 0.3s;
}

.chef-card:hover .avatar-glow {
  opacity: 0.5;
}

.chef-info {
  text-align: center;
}

.chef-info h3 {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.chef-title {
  font-size: 14px;
  color: #667eea;
  margin-bottom: 15px;
}

.chef-cuisine {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
  margin-bottom: 20px;
}

.cuisine-tag {
  padding: 4px 12px;
  background-color: #f0f4ff;
  border-radius: 12px;
  font-size: 12px;
  color: #667eea;
}

.chef-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 10px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.stat-item .el-icon {
  font-size: 18px;
  color: #667eea;
}

.stat-item span {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.chef-specialties {
  margin-bottom: 15px;
}

.chef-specialties h4 {
  font-size: 14px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.specialty-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}

.specialty-tag {
  padding: 4px 12px;
  background-color: #e6f7ff;
  border-radius: 12px;
  font-size: 12px;
  color: #1890ff;
  border: 1px solid #b3d8ff;
}

.chef-restaurant {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 14px;
  color: #999;
}

.chef-restaurant .el-icon {
  color: #667eea;
}

/* 空状态 */
.empty-state {
  padding: 60px 20px;
  text-align: center;
  background: white;
  border-radius: 15px;
  margin-bottom: 40px;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

@media (max-width: 992px) {
  .top-chefs-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
  }
  
  .top-chef-card.rank-1 {
    transform: scale(1);
  }
}

@media (max-width: 768px) {
    .container {
      padding: 20px 15px;
    }
    
    .data-overview {
      grid-template-columns: repeat(2, 1fr);
      gap: 15px;
    }
    
    .search-filter {
      flex-direction: column;
      gap: 15px;
    }
    
    .search-input,
    .filter-select {
      width: 100%;
    }
    
    .top-chefs-grid {
      grid-template-columns: 1fr;
      gap: 30px;
    }
    
    .top-chef-card.rank-1 {
      transform: scale(1);
    }
    
    .chef-list {
      justify-content: center;
    }
    
    .chef-card {
      flex: 0 0 calc(50% - 20px);
      max-width: calc(50% - 20px);
    }
    
    .chef-stats {
      flex-direction: column;
      gap: 15px;
    }
  }
  
  @media (max-width: 480px) {
    .chef-card {
      flex: 0 0 100%;
      max-width: 100%;
    }
  }
</style>