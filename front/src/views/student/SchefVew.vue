<template>
  <div class="chef-container">
    <AppHeader />
    <div class="banner">
      <div class="banner-text">
        <h1>优秀厨师</h1>
        <p>品味匠心之作，感受厨艺魅力</p>
      </div>
    </div>
    
    <div class="container">
      <!-- 筛选条件 -->
      <div class="filter-section">
        <div class="filter-item">
          <label>菜系筛选：</label>
          <el-select v-model="selectedCuisine" placeholder="请选择菜系">
            <el-option label="全部" value="all" />
            <el-option label="川菜" value="sichuan" />
            <el-option label="粤菜" value="cantonese" />
            <el-option label="鲁菜" value="shandong" />
            <el-option label="淮扬菜" value="huaiyang" />
            <el-option label="闽菜" value="fujian" />
            <el-option label="浙菜" value="zhejiang" />
            <el-option label="湘菜" value="hunan" />
            <el-option label="徽菜" value="anhui" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>排序方式：</label>
          <el-select v-model="sortBy" placeholder="请选择排序方式">
            <el-option label="点菜量" value="orderCount" />
            <el-option label="评分" value="rating" />
            <el-option label="受欢迎度" value="popularity" />
          </el-select>
        </div>
      </div>
      
      <!-- 厨师列表 -->
      <div class="chef-list">
        <div 
          class="chef-card" 
          v-for="(chef, index) in filteredChefs" 
          :key="chef.id"
          :class="{ 'top-three': index < 3 }"
          @click="viewChefDetail(chef)"
        >
          <div class="chef-ranking" v-if="index < 3">
            {{ index + 1 }}
          </div>
          <div class="chef-avatar">
            <img :src="chef.avatar" :alt="chef.name" />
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
                <i class="el-icon-sold-out"></i>
                <span>{{ chef.orderCount }} 份</span>
              </div>
              <div class="stat-item">
                <el-rate v-model="chef.rating" disabled size="small" />
                <span>{{ chef.rating.toFixed(1) }}</span>
              </div>
              <div class="stat-item">
                <i class="el-icon-star-on"></i>
                <span>{{ chef.popularity }} 人气</span>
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
              <i class="el-icon-position"></i>
              <span>{{ chef.restaurant }}</span>
            </div>
          </div>
        </div>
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
    avatar: '../../assets/user1.webp',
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
    avatar: '../../assets/user2.jpg',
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
    avatar: '../../assets/user3.jpg',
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
    avatar: '../../assets/user1.webp',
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
    avatar: '../../assets/user2.jpg',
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
    avatar: '../../assets/user3.jpg',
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
    avatar: '../../assets/user1.webp',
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
    avatar: '../../assets/user2.jpg',
    cuisines: ['湘菜'],
    orderCount: 1765,
    rating: 4.2,
    popularity: 2109,
    specialties: ['剁椒鱼头', '红烧肉', '酸辣土豆丝'],
    restaurant: '清真食堂'
  }
])

// 过滤和排序厨师
const filteredChefs = computed(() => {
  let result = [...chefs.value]
  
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

.filter-section {
  display: flex;
  gap: 20px;
  margin-bottom: 40px;
  padding: 20px;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-item label {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.chef-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.chef-card {
  position: relative;
  background-color: white;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  cursor: pointer;
  overflow: hidden;
}

.chef-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px 0 rgba(0, 0, 0, 0.15);
}

.chef-card.top-three {
  background-color: #f0f4ff;
  border: 1px solid #e0e7ff;
}

.chef-ranking {
  position: absolute;
  top: 0;
  right: 0;
  width: 60px;
  height: 60px;
  background-color: #667eea;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  border-bottom-left-radius: 30px;
}

.chef-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 20px;
  border: 3px solid #f0f0f0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.chef-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  color: #666;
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
  background-color: #f0f0f0;
  border-radius: 12px;
  font-size: 12px;
  color: #666;
}

.chef-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.stat-item i {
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

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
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
  
  .filter-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .filter-item {
    width: 100%;
  }
  
  .filter-item el-select {
    flex: 1;
  }
  
  .chef-list {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .chef-card {
    padding: 20px;
  }
  
  .chef-stats {
    flex-direction: column;
    gap: 10px;
  }
  
  .stat-item {
    flex-direction: row;
    justify-content: center;
  }
}
</style>