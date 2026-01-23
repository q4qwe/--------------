<template>
  <div class="campus-zone">
    <AppHeader />
    <div class="banner">
      <div class="banner-text">
        <h1>校园专区</h1>
        <p>展现校园风采，共享美好时光</p>
      </div>
    </div>
    
    <div class="container">
      <!-- 分类导航 -->
      <div class="category-nav">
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
      
      <!-- 内容列表 -->
      <div class="content-list">
        <div 
          class="content-item" 
          v-for="item in filteredItems" 
          :key="item.id"
          @click="viewDetail(item)"
        >
          <div class="content-image">
            <img :src="item.imageUrl" :alt="item.title" />
          </div>
          <div class="content-info">
            <h3>{{ item.title }}</h3>
            <p class="content-desc">{{ item.description }}</p>
            <div class="content-meta">
              <span class="content-author">{{ item.author }}</span>
              <span class="content-date">{{ formatDate(item.createTime) }}</span>
              <span class="content-views">{{ item.viewCount }} 浏览</span>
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
const activeCategory = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 分类数据
const categories = ref([
  { id: 'all', name: '全部' },
  { id: 'campus_life', name: '校园生活' },
  { id: 'food_culture', name: '饮食文化' },
  { id: 'student_activities', name: '学生活动' },
  { id: 'merchant_shows', name: '商家展示' }
])

// 内容数据
const contentItems = ref([
  {
    id: 1,
    title: '校园美食节成功举办',
    description: '我校举办了为期一周的校园美食节，来自各个餐厅的厨师们展示了各自的拿手好菜，学生们品尝到了各种美食。',
    imageUrl: '../../assets/01.gif',
    author: '校园管理处',
    createTime: '2024-01-10',
    viewCount: 1234,
    category: 'campus_life'
  },
  {
    id: 2,
    title: '新餐厅开业啦',
    description: '位于校园东区的新餐厅正式开业，提供各种风味美食，环境优雅，价格实惠，欢迎同学们前来品尝。',
    imageUrl: '../../assets/2.gif',
    author: '东区餐厅',
    createTime: '2024-01-08',
    viewCount: 987,
    category: 'merchant_shows'
  },
  {
    id: 3,
    title: '校园厨艺大赛',
    description: '我校举办了首届校园厨艺大赛，学生们积极参与，展示了自己的烹饪才华，最终评选出了前三名。',
    imageUrl: '../../assets/R-C.gif',
    author: '学生会',
    createTime: '2024-01-05',
    viewCount: 1567,
    category: 'student_activities'
  },
  {
    id: 4,
    title: '饮食文化讲座',
    description: '邀请了知名营养师来校举办饮食文化讲座，讲解健康饮食知识，受到了同学们的热烈欢迎。',
    imageUrl: '../../assets/R-C (1).gif',
    author: '校团委',
    createTime: '2024-01-01',
    viewCount: 876,
    category: 'food_culture'
  }
])

// 计算过滤后的内容
const filteredItems = computed(() => {
  if (activeCategory.value === 'all') {
    return contentItems.value
  }
  return contentItems.value.filter(item => item.category === activeCategory.value)
})

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 查看详情
const viewDetail = (item) => {
  // 这里可以跳转到详情页面
  ElMessage.info(`查看 ${item.title} 的详情`)
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 组件挂载时加载数据
onMounted(() => {
  // 这里可以从API获取真实数据
  total.value = contentItems.value.length
})
</script>

<style scoped>
.campus-zone {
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

.category-nav {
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

.content-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.content-item {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  cursor: pointer;
}

.content-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px 0 rgba(0, 0, 0, 0.15);
}

.content-image {
  height: 200px;
  overflow: hidden;
}

.content-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.content-item:hover .content-image img {
  transform: scale(1.05);
}

.content-info {
  padding: 20px;
}

.content-info h3 {
  font-size: 20px;
  margin-bottom: 12px;
  color: #333;
  line-height: 1.4;
}

.content-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.content-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.content-author {
  font-weight: 500;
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
  
  .category-nav {
    flex-wrap: wrap;
  }
  
  .category-item {
    margin: 5px;
    padding: 8px 16px;
    font-size: 14px;
  }
  
  .content-list {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .content-info h3 {
    font-size: 18px;
  }
}
</style>