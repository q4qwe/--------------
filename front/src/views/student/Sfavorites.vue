<template>
  <div class="student-favorites-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><StarFilled /></el-icon>
          我的收藏
        </h1>
      </div>

      <!-- 收藏分类 -->
      <div class="favorites-tabs">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="餐厅" name="canteens">
            <el-icon><Shop /></el-icon>
            餐厅
          </el-tab-pane>
          <el-tab-pane label="菜品" name="dishes">
            <el-icon><Food /></el-icon>
            菜品
          </el-tab-pane>
          <el-tab-pane label="活动" name="activities">
            <el-icon><Promotion /></el-icon>
            活动
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 收藏列表 -->
      <div class="favorites-list">
        <!-- 餐厅收藏 -->
        <div v-if="activeTab === 'canteens'" class="canteen-collections">
          <div v-if="canteenFavorites.length > 0" class="collection-grid">
            <div v-for="item in canteenFavorites" :key="item.id" class="collection-item">
              <div class="item-card">
                <div class="item-image">
                  <img :src="item.image" :alt="item.name" />
                  <button class="unfavorite-btn" @click="removeFavorite('canteens', item.id)">
                    <el-icon><StarFilled /></el-icon>
                  </button>
                </div>
                <div class="item-info">
                  <h3 class="item-name">{{ item.name }}</h3>
                  <div class="item-rating">
                    <el-rate v-model="item.rating" disabled size="small" />
                    <span class="rating-text">{{ item.rating.toFixed(1) }}</span>
                  </div>
                  <div class="item-tags">
                    <el-tag v-for="tag in item.tags" :key="tag" size="small" effect="plain">
                      {{ tag }}
                    </el-tag>
                  </div>
                  <div class="item-actions">
                    <el-button type="primary" size="small" @click="goToDetail('canteen', item.id)">
                      查看详情
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-empty description="暂无收藏的餐厅" />
          </div>
        </div>

        <!-- 菜品收藏 -->
        <div v-else-if="activeTab === 'dishes'" class="dish-collections">
          <div v-if="dishFavorites.length > 0" class="collection-grid">
            <div v-for="item in dishFavorites" :key="item.id" class="collection-item">
              <div class="item-card">
                <div class="item-image">
                  <img :src="item.image" :alt="item.name" />
                  <button class="unfavorite-btn" @click="removeFavorite('dishes', item.id)">
                    <el-icon><StarFilled /></el-icon>
                  </button>
                </div>
                <div class="item-info">
                  <h3 class="item-name">{{ item.name }}</h3>
                  <div class="item-price">
                    <span class="price">￥{{ item.price.toFixed(2) }}</span>
                    <span class="original-price" v-if="item.originalPrice">
                      ￥{{ item.originalPrice.toFixed(2) }}
                    </span>
                  </div>
                  <div class="item-description">{{ item.description }}</div>
                  <div class="item-actions">
                    <el-button type="primary" size="small" @click="addToCartHandler(item)">
                      <el-icon><ShoppingCart /></el-icon>
                      加入购物车
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-empty description="暂无收藏的菜品" />
          </div>
        </div>

        <!-- 活动收藏 -->
        <div v-else-if="activeTab === 'activities'" class="activity-collections">
          <div v-if="activityFavorites.length > 0" class="collection-list">
            <div v-for="item in activityFavorites" :key="item.id" class="activity-item">
              <div class="activity-header">
                <div class="activity-image">
                  <img :src="item.image" :alt="item.title" />
                </div>
                <div class="activity-info">
                  <h3 class="activity-title">{{ item.title }}</h3>
                  <div class="activity-meta">
                    <span class="activity-time">{{ item.time }}</span>
                    <span class="activity-location">{{ item.location }}</span>
                  </div>
                  <div class="activity-description">{{ item.description }}</div>
                </div>
                <button class="unfavorite-btn" @click="removeFavorite('activities', item.id)">
                  <el-icon><StarFilled /></el-icon>
                </button>
              </div>
              <div class="activity-actions">
                <el-button type="primary" size="small" @click="goToDetail('activity', item.id)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-empty description="暂无收藏的活动" />
          </div>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  StarFilled, Shop, Food, Promotion, 
  ShoppingCart, Star 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { useStudentStore } from '../../stores/user/student-store.js'
import { addToCart } from '../../api/cart/cart-api.js'

const router = useRouter()
const studentStore = useStudentStore()

// 活跃标签页
const activeTab = ref('canteens')

// 收藏数据
const canteenFavorites = ref([])
const dishFavorites = ref([])
const activityFavorites = ref([])

// 加载收藏数据
const loadFavorites = async () => {
  const studentId = studentStore.userInfo?.id || 1
  try {
    // 这里应该调用真实的API获取收藏数据
    // 暂时使用模拟数据
    const mockCanteenFavorites = [
      { 
        id: 1, name: '三食堂', image: 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        rating: 4.8, tags: ['川菜', '快餐', '性价比高'] 
      },
      { 
        id: 2, name: '清真食堂', image: 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        rating: 4.6, tags: ['清真', '西北菜', '面食'] 
      }
    ]

    const mockDishFavorites = [
      { 
        id: 1, name: '红烧肉', image: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        price: 18.00, originalPrice: 22.00, description: '肥而不腻，入口即化' 
      },
      { 
        id: 2, name: '宫保鸡丁', image: 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        price: 15.00, description: '经典川菜，酸甜可口' 
      },
      { 
        id: 3, name: '鱼香肉丝', image: 'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        price: 14.00, originalPrice: 16.00, description: '鱼香风味，开胃下饭' 
      }
    ]

    const mockActivityFavorites = [
      { 
        id: 1, title: '校园美食节', image: 'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        time: '2024-03-15 10:00-16:00', location: '中心广场', 
        description: '品尝各地美食，参与烹饪比赛' 
      },
      { 
        id: 2, title: '厨艺大赛', image: 'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80', 
        time: '2024-04-20 14:00-18:00', location: '大学生活动中心', 
        description: '展示你的厨艺才华，赢取丰厚奖品' 
      }
    ]

    canteenFavorites.value = mockCanteenFavorites
    dishFavorites.value = mockDishFavorites
    activityFavorites.value = mockActivityFavorites
  } catch (error) {
    ElMessage.error('获取收藏数据失败')
    console.error('获取收藏数据失败:', error)
  }
}

// 标签页切换
const handleTabChange = () => {
  loadFavorites()
}

// 移除收藏
const removeFavorite = async (type, id) => {
  const studentId = studentStore.userInfo?.id || 1
  try {
    // 这里应该调用真实的API移除收藏
    // 暂时使用模拟数据
    if (type === 'canteens') {
      canteenFavorites.value = canteenFavorites.value.filter(item => item.id !== id)
    } else if (type === 'dishes') {
      dishFavorites.value = dishFavorites.value.filter(item => item.id !== id)
    } else if (type === 'activities') {
      activityFavorites.value = activityFavorites.value.filter(item => item.id !== id)
    }
    ElMessage.success('已取消收藏')
  } catch (error) {
    ElMessage.error('取消收藏失败')
    console.error('取消收藏失败:', error)
  }
}

// 添加到购物车
const addToCartHandler = async (item) => {
  try {
    await addToCart({
      productId: item.id,
      quantity: 1
    })
    ElMessage.success(`已将${item.name}添加到购物车`)
  } catch (error) {
    ElMessage.error('添加到购物车失败')
    console.error('添加到购物车失败:', error)
  }
}

// 查看详情
const goToDetail = (type, id) => {
  if (type === 'canteen') {
    router.push(`/student/canteen/${id}`)
  } else if (type === 'activity') {
    router.push(`/student/activity/${id}`)
  }
}

// 初始化
onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.student-favorites-page {
  min-height: 100vh;
  background: url('@/assets/banner.jpg') no-repeat center center fixed;
  background-size: cover;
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

.favorites-tabs {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.favorites-list {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.collection-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.collection-item {
  background-color: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.collection-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px 0 rgba(0, 0, 0, 0.15);
}

.item-card {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.item-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.collection-item:hover .item-image img {
  transform: scale(1.05);
}

.unfavorite-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(255, 77, 79, 0.8);
  color: white;
  border: none;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 18px;
}

.unfavorite-btn:hover {
  background-color: #ff4d4f;
  transform: scale(1.1);
}

.item-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.item-name {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.item-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.rating-text {
  font-size: 14px;
  color: #e6a23c;
  font-weight: 500;
}

.item-tags {
  margin-bottom: 15px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.item-price {
  margin-bottom: 10px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price {
  font-size: 20px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  font-size: 14px;
  color: #909399;
  text-decoration: line-through;
}

.item-description {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 15px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-actions {
  display: flex;
  justify-content: flex-start;
  gap: 10px;
}

.activity-collections {
  .collection-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
}

.activity-item {
  background-color: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.activity-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px 0 rgba(0, 0, 0, 0.15);
}

.activity-header {
  display: flex;
  gap: 15px;
  padding: 15px;
  align-items: flex-start;
}

.activity-image {
  width: 120px;
  height: 120px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 8px;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.activity-item:hover .activity-image img {
  transform: scale(1.05);
}

.activity-info {
  flex: 1;
}

.activity-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.activity-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.activity-description {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.activity-actions {
  padding: 15px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

@media (max-width: 768px) {
  .collection-grid {
    grid-template-columns: 1fr;
  }
  
  .activity-header {
    flex-direction: column;
  }
  
  .activity-image {
    width: 100%;
    height: 180px;
  }
}
</style>