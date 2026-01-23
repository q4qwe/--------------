<!-- 主页 -->
 <template>
  <div class="campus-home-page">
    <!-- 固定背景 -->
    <div class="home-background"></div>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部导航栏 -->
      <AppHeader/>
      
      <!-- 轮播公告栏 - 借鉴图1的简洁设计 -->
      <section class="announcement-bar" v-if="showAnnouncement">
        <div class="announcement-container">
          <div class="announcement-icon">
            <el-icon><Promotion /></el-icon>
          </div>
          <div class="announcement-content">
            <div class="announcement-scroll">
              <div class="announcement-item" v-for="(item, index) in announcements" :key="index">
                <span class="announcement-badge" :style="{ backgroundColor: item.typeColor }">
                  {{ item.type }}
                </span>
                <span class="announcement-text">{{ item.text }}</span>
              </div>
            </div>
          </div>
          <div class="announcement-close" @click="closeAnnouncement">
            <el-icon><Close /></el-icon>
          </div>
        </div>
      </section>

      <!-- 主视觉区域 -->
      <section class="hero-section">
        <div class="hero-container">
          <!-- 左侧：校园活动轮播和今日主推 -->
          <div class="campus-activities">
            <!-- 校园活动轮播 - 借鉴图2的资讯卡片设计 -->
            <div class="section-header">
              <h2 class="section-title">
                <el-icon><Promotion /></el-icon>
                校园活动
              </h2>
              <el-button text @click="goToActivity">
                更多活动 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            
            <!-- 活动轮播区域 -->
            <div class="activities-showcase">
              <div class="activities-list">
                <div class="activity-card" v-for="activity in campusActivities" :key="activity.id">
                  <div class="activity-image">
                    <img :src="activity.image" :alt="activity.title" />
                    <div class="activity-badge">{{ activity.type }}</div>
                  </div>
                  <div class="activity-info">
                    <h3>{{ activity.title }}</h3>
                    <p>{{ activity.description }}</p>
                    <div class="activity-meta">
                      <span><el-icon><Clock /></el-icon> {{ activity.time }}</span>
                      <span><el-icon><Location /></el-icon> {{ activity.location }}</span>
                    </div>
                    <el-button type="primary" size="small" @click="joinActivity(activity)">
                      立即参与
                    </el-button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 今日主推 - 借鉴图1的分类圆形设计 -->
            <div class="featured-today">
              <div class="section-header">
                <h3 class="section-subtitle">
                  <el-icon><Star /></el-icon>
                  今日主推
                </h3>
              </div>
              <div class="featured-circle-grid">
                <div class="circle-item" v-for="item in featuredItems" :key="item.id" 
                     @click="viewFoodDetail(item)">
                  <div class="circle-icon">
                    <img :src="item.image" :alt="item.name" />
                    <div class="circle-badge">{{ item.badge }}</div>
                  </div>
                  <div class="circle-info">
                    <h4>{{ item.name }}</h4>
                    <p class="circle-price">￥{{ item.price }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：热销榜和互动区 -->
          <div class="interaction-area">
            <!-- 热销榜单 - 借鉴图2的资讯列表设计 -->
            <div class="hot-ranking">
              <div class="section-header">
                <h2 class="section-title">
                  <el-icon><Trophy /></el-icon>
                  热销榜单
                </h2>
              </div>
              <div class="ranking-list">
                <div class="ranking-item" v-for="(item, index) in rankings" :key="item.id"
                     :class="['rank-' + (index + 1)]">
                  <div class="rank-number">{{ index + 1 }}</div>
                  <div class="rank-info">
                    <h4>{{ item.name }}</h4>
                    <p>{{ item.description }}</p>
                  </div>
                  <div class="rank-sales">
                    <span>销量: {{ item.sales }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 小游戏和天气 -->
            <div class="mini-games">
              <!-- 吃豆子游戏 -->
              <div class="game-card">
                <div class="game-header">
                  <h3><el-icon><Monitor /></el-icon> 吃豆子小游戏</h3>
                  <el-tag type="warning" size="small">趣味</el-tag>
                </div>
                <div class="game-area">
                  <canvas ref="gameCanvas" class="game-board" width="280" height="280"></canvas>
                  <div class="game-overlay" v-if="gameStatus !== 'playing'">
                    <div class="overlay-content">
                      <h4 v-if="gameStatus === 'ready'">吃豆子小游戏</h4>
                      <h4 v-else-if="gameStatus === 'won'">🎉 游戏胜利！</h4>
                      <p v-if="gameStatus === 'won'">得分: {{ score }}</p>
                      <el-button 
                        :type="gameStatus === 'won' ? 'success' : 'primary'" 
                        size="small" 
                        @click="gameStatus === 'won' ? resetGame() : startGame()"
                      >
                        {{ gameStatus === 'won' ? '再玩一次' : '开始游戏' }}
                      </el-button>
                    </div>
                  </div>
                </div>
                <div class="game-controls">
                  <div class="game-info">
                    <span>得分: <strong>{{ score }}</strong></span>
                    <span>剩余: <strong>{{ remainingFoods }}</strong></span>
                  </div>
                  <div class="game-actions">
                    <el-button type="primary" size="small" @click="startGame" 
                              :disabled="gameStatus === 'playing'">开始</el-button>
                    <el-button type="warning" size="small" @click="pauseGame" 
                              :disabled="gameStatus !== 'playing'">暂停</el-button>
                    <el-button type="info" size="small" @click="resetGame">重置</el-button>
                  </div>
                </div>
              </div>

              <!-- 天气查询 -->
              <div class="weather-card">
                <div class="weather-header">
                  <h3><el-icon><Sunny /></el-icon> 实时天气</h3>
                </div>
                <div class="weather-content">
                  <div class="weather-search">
                    <el-input
                      v-model="cityInput"
                      placeholder="输入城市名称"
                      size="small"
                      @keyup.enter="updateWeather"
                    >
                      <template #append>
                        <el-button @click="updateWeather" :loading="weatherLoading">
                          <el-icon><Search /></el-icon>
                        </el-button>
                      </template>
                    </el-input>
                  </div>
                  
                  <div v-if="weatherData" class="weather-display">
                    <div class="weather-main">
                      <div class="temperature">{{ Math.round(weatherData.main.temp) }}℃</div>
                      <div class="city">{{ weatherData.name }}</div>
                    </div>
                    <div class="weather-details">
                      <div class="detail-item">
                        <el-icon><Cloudy /></el-icon>
                        <span>{{ weatherData.weather[0].description }}</span>
                      </div>
                      <div class="detail-item">
                        <el-icon><Watermelon /></el-icon>
                        <span>湿度 {{ weatherData.main.humidity }}%</span>
                      </div>
                    </div>
                  </div>
                  <div v-else-if="weatherLoading" class="weather-loading">
                    <el-icon><Loading /></el-icon>
                    加载中...
                  </div>
                  <div v-else class="weather-placeholder">
                    <el-icon><Place /></el-icon>
                    <span>查询城市天气信息</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 校园专区 -->
      <section class="campus-zone">
        <div class="section-container">
          <div class="zone-header">
            <h2 class="zone-title">
              <el-icon><School /></el-icon>
              校园专区
            </h2>
            <p class="zone-subtitle">文化节、厨艺大赛等精彩活动</p>
          </div>
          
          <div class="zone-content">
            <!-- 食堂视频 -->
            <div class="canteen-video">
              <div class="video-header">
                <h3><el-icon><VideoCamera /></el-icon> 食堂实拍</h3>
                <el-tag type="danger" size="small">热门</el-tag>
              </div>
              <div class="video-container">
                <video 
                  ref="campusVideo"
                  class="campus-video"
                  :poster="videoPoster"
                  controls
                  @play="handleVideoPlay"
                  @pause="handleVideoPause"
                >
                  <source src="#" type="video/mp4">
                  您的浏览器不支持视频播放
                </video>
                <div class="video-overlay" v-if="!videoPlaying">
                  <el-button 
                    type="primary" 
                    size="large" 
                    circle 
                    class="play-btn"
                    @click="playVideo"
                  >
                    <el-icon><VideoPlay /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="video-info">
                <h4>校园食堂美食之旅</h4>
                <p>带你走进校园食堂，体验美食制作过程</p>
                <div class="video-stats">
                  <span><el-icon><View /></el-icon> 2.3万次播放</span>
                  <span><el-icon><Star /></el-icon> 98%好评</span>
                </div>
              </div>
            </div>

            <!-- 抽奖活动 -->
            <div class="lottery-section">
              <Coupondraw />
            </div>
          </div>
        </div>
      </section>

      <!-- 图文混排推荐区 -->
      <section class="recommend-section">
        <div class="section-container">
          <!-- 优秀厨师介绍 - 借鉴图1的分类展示 -->
          <div class="chef-showcase">
            <div class="showcase-header">
              <h2 class="showcase-title">
                <el-icon><User /></el-icon>
                明星厨师团队
              </h2>
              <el-button text @click="goToChef">
                查看更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            
            <div class="chef-categories">
              <div class="category-item" v-for="category in chefCategories" :key="category.id"
                   @click="viewChefCategory(category)">
                <div class="category-icon" :style="{ backgroundColor: category.color }">
                  <el-icon><component :is="category.icon" /></el-icon>
                </div>
                <div class="category-info">
                  <h3>{{ category.name }}</h3>
                  <p>{{ category.description }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 优质店铺推荐 - 借鉴图4的文创产品布局 -->
          <div class="shop-recommendation">
            <div class="showcase-header">
              <h2 class="showcase-title">
                <el-icon><Shop /></el-icon>
                人气店铺推荐
              </h2>
              <el-button text @click="goToRestaurants">
                查看更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            
            <div class="shop-tabs">
              <el-tabs v-model="activeShopTab" class="shop-tabs-container">
                <el-tab-pane v-for="tab in shopTabs" :key="tab.name" :label="tab.label" :name="tab.name">
                  <div class="shop-grid">
                    <div class="shop-card" v-for="shop in getShopsByType(tab.name)" :key="shop.id">
                      <div class="shop-header">
                        <div class="shop-avatar">
                          <img :src="shop.logo" :alt="shop.name" />
                        </div>
                        <div class="shop-info">
                          <h3>{{ shop.name }}</h3>
                          <div class="shop-rating">
                            <el-rate v-model="shop.rating" disabled show-score />
                            <span>({{ shop.reviews }}评价)</span>
                          </div>
                        </div>
                      </div>
                      <div class="shop-content">
                        <p class="shop-desc">{{ shop.description }}</p>
                        <div class="shop-features">
                          <el-tag v-for="feature in shop.features" :key="feature" size="small">
                            {{ feature }}
                          </el-tag>
                        </div>
                      </div>
                      <div class="shop-footer">
                        <span class="shop-location"><el-icon><Location /></el-icon> {{ shop.location }}</span>
                        <el-button type="primary" size="small" @click="visitShop(shop)">进店看看</el-button>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>
          </div>
        </div>
      </section>

      <!-- 公告评论 - 借鉴图3的三栏布局 -->
      <section class="feedback-section">
        <div class="section-container">
          <div class="feedback-header">
            <h2 class="feedback-title">
              <el-icon><ChatDotRound /></el-icon>
              公告评论
            </h2>
            <el-button text @click="goToFeedback">
              更多评论 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          
          <div class="feedback-grid">
            <div class="feedback-column" v-for="(column, index) in feedbackColumns" :key="index">
              <h3 class="column-title">{{ column.title }}</h3>
              <div class="feedback-list">
                <div class="feedback-item" v-for="item in column.items" :key="item.id">
                  <div class="feedback-marker"></div>
                  <div class="feedback-content">
                    <h4>{{ item.title }}</h4>
                    <p>{{ item.content }}</p>
                  </div>
                  <div class="feedback-meta">
                    <span class="feedback-time">{{ item.time }}</span>
                    <span class="feedback-author">{{ item.author }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 智能助手 -->
      <div class="floating-assistant" @click="showAgentModal = true">
        <div class="assistant-bubble" v-if="hasNewMessage">新消息</div>
        <img src="@/assets/640.gif" alt="智能助手" class="assistant-img" />
        <div class="assistant-name">小助手</div>
      </div>

      <!-- 智能助手对话框 -->
      <el-dialog
        title="智能助手"
        v-model="showAgentModal"
        width="580px"
        :close-on-click-modal="false"
      >
        <InternalDoc />
      </el-dialog>

      <!-- 页脚 -->
      <AppFooter/>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Promotion, Close, Star, Clock, Trophy, ArrowRight, 
  Sunny, Search, Cloudy, Watermelon, School,
  VideoCamera, View, Location, Monitor, User, Shop, 
  ChatDotRound, Loading, Place, VideoPlay
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import Coupondraw from '@/components/student/Coupondraw.vue'
import InternalDoc from '@/components/student/InternalDoc.vue'

const router = useRouter()

// 公告栏数据
const announcements = ref([
  { 
    type: '限时优惠', 
    text: '校园卡支付享8折优惠，活动截止本周日', 
    typeColor: '#ff4d4f' 
  },
  { 
    type: '新店开业', 
    text: '三食堂新开张「川味小厨」，全场8.8折', 
    typeColor: '#52c41a' 
  },
  { 
    type: '活动预告', 
    text: '下周将举办校园美食节，敬请期待', 
    typeColor: '#1890ff' 
  }
])

const showAnnouncement = ref(true)
const closeAnnouncement = () => {
  showAnnouncement.value = false
}

// 校园活动数据
const campusActivities = ref([
  {
    id: 1,
    title: '校园美食文化节',
    description: '品尝各地特色美食，体验饮食文化魅力',
    type: '文化活动',
    time: '下周六 10:00-18:00',
    location: '中心广场',
    image: 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  },
  {
    id: 2,
    title: '厨艺大赛',
    description: '展示你的烹饪才华，赢取丰厚奖品',
    type: '比赛活动',
    time: '本月25日 14:00-17:00',
    location: '学生活动中心',
    image: 'https://images.unsplash.com/photo-1556910103-1c02745aae4d?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  },
  {
    id: 3,
    title: '健康饮食讲座',
    description: '营养师教你科学搭配，健康饮食',
    type: '学术活动',
    time: '本周三 19:00-20:30',
    location: '学术报告厅',
    image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  }
])

// 今日主推 - 圆形图标设计
const featuredItems = ref([
  {
    id: 1,
    name: '招牌牛肉面',
    description: '精选牛腩，慢火熬制6小时，汤鲜味美',
    price: 18,
    originalPrice: 22,
    badge: '招牌',
    image: 'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  },
  {
    id: 2,
    name: '麻辣香锅',
    description: '20+种食材可选，麻辣鲜香，回味无穷',
    price: 25,
    originalPrice: 30,
    badge: '热销',
    image: 'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  },
  {
    id: 3,
    name: '鲜果茶饮',
    description: '新鲜水果制作，清爽解渴，第二杯半价',
    price: 12,
    badge: '新品',
    image: 'https://images.unsplash.com/photo-1570197788417-0e82375c9371?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'
  },
  {
    id: 4,
    name: '烤肉拌饭',
    description: '香酥可口，营养丰富',
    price: 20,
    badge: '热销',
    image: 'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=60'
  }
])

// 热销榜单
const rankings = ref([
  { id: 1, name: '黄焖鸡米饭', description: '鸡肉鲜嫩，汤汁浓郁', sales: 324 },
  { id: 2, name: '重庆小面', description: '麻辣鲜香，地道川味', sales: 298 },
  { id: 3, name: '烤肉拌饭', description: '香酥可口，营养丰富', sales: 267 },
  { id: 4, name: '麻辣烫', description: '自选食材，汤底鲜美', sales: 245 },
  { id: 5, name: '鸡蛋灌饼', description: '外酥里嫩，早餐首选', sales: 223 }
])

// 导航函数
const goToActivity = () => router.push('/activity')
const goToChef = () => router.push('/chef')
const goToRestaurants = () => router.push('/restaurants')
const goToFeedback = () => router.push('/feedback')
const goToCampus = () => router.push('/campus')

const joinActivity = (activity) => {
  ElMessage.success(`已报名参加：${activity.title}`)
}

const viewFoodDetail = (food) => {
  ElMessage.info(`查看详情：${food.name}`)
  // 实际项目中可以跳转到详情页
  // router.push({ path: '/food-detail', query: { id: food.id } })
}

// 视频相关
const campusVideo = ref(null)
const videoPlaying = ref(false)
const videoPoster = 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?ixlib=rb-4.0.3&auto=format&fit=crop&w=500&q=80'

const playVideo = () => {
  if (campusVideo.value) {
    campusVideo.value.play()
  }
}

const handleVideoPlay = () => {
  videoPlaying.value = true
}

const handleVideoPause = () => {
  videoPlaying.value = false
}

// 天气相关
const cityInput = ref('北京')
const weatherData = ref(null)
const weatherLoading = ref(false)

const updateWeather = async () => {
  if (!cityInput.value.trim()) {
    ElMessage.warning('请输入城市名称')
    return
  }
  
  weatherLoading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    weatherData.value = {
      name: cityInput.value,
      main: { 
        temp: Math.floor(Math.random() * 30 + 5), 
        humidity: Math.floor(Math.random() * 50 + 30) 
      },
      weather: [{ 
        description: ['晴', '多云', '阴', '小雨'][Math.floor(Math.random() * 4)] 
      }]
    }
    ElMessage.success(`已获取${cityInput.value}的天气信息`)
  } catch (error) {
    ElMessage.error('获取天气信息失败')
  } finally {
    weatherLoading.value = false
  }
}

// 游戏相关
const gameCanvas = ref(null)
let ctx = null
const gameStatus = ref('ready')
const score = ref(0)
const remainingFoods = ref(0)
let gameInterval = null
const pacman = ref({ x: 140, y: 140, radius: 12, speed: 2, direction: null })
const foods = ref([])
const FOOD_COUNT = 15

const initGame = () => {
  score.value = 0
  pacman.value = { x: 140, y: 140, radius: 12, speed: 2, direction: null }
  foods.value = Array.from({ length: FOOD_COUNT }, () => ({
    x: Math.random() * 240 + 20,
    y: Math.random() * 240 + 20,
    eaten: false,
    radius: 4
  }))
  remainingFoods.value = FOOD_COUNT
  gameStatus.value = 'ready'
  drawGame()
}

const startGame = () => {
  if (gameStatus.value === 'playing') return
  gameStatus.value = 'playing'
  if (gameInterval) clearInterval(gameInterval)
  
  gameInterval = setInterval(() => {
    if (pacman.value.direction) movePacman()
    checkCollisions()
    drawGame()
  }, 16)
}

const pauseGame = () => {
  if (gameStatus.value !== 'playing') return
  gameStatus.value = 'paused'
  clearInterval(gameInterval)
}

const resetGame = () => {
  if (gameInterval) clearInterval(gameInterval)
  initGame()
}

const movePacman = () => {
  const speed = pacman.value.speed
  const radius = pacman.value.radius
  const directions = {
    up: () => pacman.value.y > radius + speed && (pacman.value.y -= speed),
    down: () => pacman.value.y < 280 - radius - speed && (pacman.value.y += speed),
    left: () => pacman.value.x > radius + speed && (pacman.value.x -= speed),
    right: () => pacman.value.x < 280 - radius - speed && (pacman.value.x += speed)
  }
  directions[pacman.value.direction]?.()
}

const checkCollisions = () => {
  let foodsLeft = 0
  foods.value.forEach((food, i) => {
    if (!food.eaten) {
      foodsLeft++
      const distance = Math.hypot(food.x - pacman.value.x, food.y - pacman.value.y)
      if (distance < pacman.value.radius + food.radius) {
        foods.value[i].eaten = true
        score.value += 10
        foodsLeft--
      }
    }
  })
  remainingFoods.value = foodsLeft
  if (foodsLeft === 0) {
    gameStatus.value = 'won'
    clearInterval(gameInterval)
    ElMessage.success('恭喜你赢了！得分：' + score.value)
  }
}

const drawGame = () => {
  if (!ctx) return
  ctx.clearRect(0, 0, 280, 280)
  
  // 绘制背景
  ctx.fillStyle = '#2c3e50'
  ctx.fillRect(0, 0, 280, 280)
  
  // 绘制网格
  ctx.strokeStyle = '#34495e'
  ctx.lineWidth = 0.5
  for (let i = 20; i < 280; i += 20) {
    ctx.beginPath()
    ctx.moveTo(i, 0)
    ctx.lineTo(i, 280)
    ctx.stroke()
    ctx.beginPath()
    ctx.moveTo(0, i)
    ctx.lineTo(280, i)
    ctx.stroke()
  }
  
  // 绘制食物
  ctx.fillStyle = '#f1c40f'
  foods.value.forEach(food => {
    if (!food.eaten) {
      ctx.beginPath()
      ctx.arc(food.x, food.y, food.radius, 0, Math.PI * 2)
      ctx.fill()
    }
  })
  
  // 绘制吃豆人
  ctx.fillStyle = '#e74c3c'
  ctx.beginPath()
  ctx.arc(pacman.value.x, pacman.value.y, pacman.value.radius, 0, Math.PI * 2)
  ctx.fill()
  
  // 绘制眼睛
  ctx.fillStyle = 'white'
  ctx.beginPath()
  ctx.arc(pacman.value.x, pacman.value.y - 4, 2, 0, Math.PI * 2)
  ctx.fill()
}

const handleKeyDown = (e) => {
  const directions = {
    ArrowUp: 'up', ArrowDown: 'down', ArrowLeft: 'left', ArrowRight: 'right',
    w: 'up', s: 'down', a: 'left', d: 'right'
  }
  
  if (directions[e.key] && gameStatus.value === 'playing') {
    pacman.value.direction = directions[e.key]
    e.preventDefault()
  }
}

// 厨师分类 - 借鉴图1的圆形图标设计
const chefCategories = ref([
  { id: 1, name: '川湘菜系', description: '麻辣鲜香，传统川菜', icon: 'Promotion', color: '#ff4d4f' },
  { id: 2, name: '面点大师', description: '手工制作，口感独特', icon: 'Star', color: '#52c41a' },
  { id: 3, name: '粤菜师傅', description: '清淡鲜美，讲究火候', icon: 'Sunny', color: '#1890ff' },
  { id: 4, name: '西餐大厨', description: '国际风味，精致摆盘', icon: 'Trophy', color: '#faad14' }
])

const viewChefCategory = (category) => {
  ElMessage.info(`查看${category.name}厨师`)
  // 实际项目中可以跳转到对应分类页面
}

// 店铺数据
const featuredShops = ref([
  {
    id: 1,
    name: '川味小厨',
    rating: 4.8,
    reviews: 128,
    description: '正宗川菜，麻辣鲜香，食材新鲜，价格实惠',
    features: ['麻辣香锅', '水煮鱼', '回锅肉'],
    location: '一食堂二楼',
    logo: 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80',
    type: '川菜'
  },
  {
    id: 2,
    name: '面面俱到',
    rating: 4.7,
    reviews: 95,
    description: '手工面条，汤底鲜美，多种口味选择',
    features: ['牛肉面', '炸酱面', '热干面'],
    location: '二食堂一楼',
    logo: 'https://images.unsplash.com/photo-1563245372-f21724e3856d?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80',
    type: '面食'
  },
  {
    id: 3,
    name: '粤式茶点',
    rating: 4.9,
    reviews: 156,
    description: '地道粤式点心，精致美味',
    features: ['虾饺', '肠粉', '凤爪'],
    location: '三食堂三楼',
    logo: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80',
    type: '粤菜'
  },
  {
    id: 4,
    name: '西餐厅',
    rating: 4.6,
    reviews: 89,
    description: '西式美食，浪漫氛围',
    features: ['牛排', '意面', '披萨'],
    location: '国际食堂',
    logo: 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=80',
    type: '西餐'
  }
])

const activeShopTab = ref('川菜')
const shopTabs = ref([
  { name: '川菜', label: '川湘美食' },
  { name: '面食', label: '面点小吃' },
  { name: '粤菜', label: '粤式茶点' },
  { name: '西餐', label: '西式料理' }
])

const getShopsByType = (type) => {
  return featuredShops.value.filter(shop => shop.type === type)
}

const visitShop = (shop) => {
  ElMessage.info(`进入店铺：${shop.name}`)
  // 实际项目中可以跳转到店铺页面
  // router.push({ path: '/shop', query: { id: shop.id } })
}

// 公告评论 - 借鉴图3的三栏设计
const feedbackColumns = ref([
  {
    title: '通知公告',
    items: [
      { id: 1, title: '关于调整食堂开放时间的通知', content: '根据学校安排，食堂开放时间有所调整', time: '2024-01-15', author: '后勤部' },
      { id: 2, title: '食品安全检查结果公示', content: '本月食品安全检查全部合格', time: '2024-01-10', author: '后勤部' }
    ]
  },
  {
    title: '新闻资讯',
    items: [
      { id: 3, title: '校园美食节即将开幕', content: '一年一度的校园美食节即将开始', time: '2024-01-12', author: '宣传部' },
      { id: 4, title: '新菜品上线通知', content: '本周推出10款新菜品', time: '2024-01-08', author: '餐饮部' }
    ]
  },
  {
    title: '游玩攻略',
    items: [
      { id: 5, title: '校园美食地图', content: '带你吃遍校园所有美食', time: '2024-01-05', author: '学生会' },
      { id: 6, title: '食堂优惠攻略', content: '最全的食堂优惠信息', time: '2024-01-03', author: '学生会' }
    ]
  }
])

// 智能助手
const showAgentModal = ref(false)
const hasNewMessage = ref(true)

// 初始化
onMounted(() => {
  // 初始化游戏
  nextTick(() => {
    if (gameCanvas.value) {
      ctx = gameCanvas.value.getContext('2d')
      initGame()
    }
  })
  
  window.addEventListener('keydown', handleKeyDown)
  
  // 默认更新天气
  updateWeather()
})

onBeforeUnmount(() => {
  if (gameInterval) clearInterval(gameInterval)
  window.removeEventListener('keydown', handleKeyDown)
})
</script>

<style scoped>
.campus-home-page {
  min-height: 100vh;
  background: #f8f9fa;
  position: relative;
}

.home-background {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('@/assets/banner.jpg');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  background-repeat: no-repeat;
  z-index: 0;
  opacity: 0.1;
}

.main-content {
  position: relative;
  z-index: 1;
}

/* 公告栏样式 - 借鉴图1的简洁设计 */
.announcement-bar {
  background: linear-gradient(90deg, #fff2f0, #fff7e6);
  border-bottom: 1px solid #ffd591;
  padding: 8px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.announcement-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.announcement-icon {
  color: #ff4d4f;
  font-size: 18px;
  flex-shrink: 0;
}

.announcement-content {
  flex: 1;
  overflow: hidden;
  position: relative;
  height: 20px;
}

.announcement-scroll {
  display: flex;
  position: absolute;
  white-space: nowrap;
  animation: scrollAnnouncement 30s linear infinite;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-right: 40px;
  white-space: nowrap;
  flex-shrink: 0;
}

.announcement-badge {
  padding: 2px 8px;
  border-radius: 4px;
  color: white;
  font-size: 12px;
  font-weight: bold;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.announcement-text {
  color: #d46b08;
  font-size: 14px;
  font-weight: 500;
}

.announcement-close {
  color: #999;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: all 0.3s;
  flex-shrink: 0;
}

.announcement-close:hover {
  background-color: #f5f5f5;
  color: #666;
}

@keyframes scrollAnnouncement {
  0% { transform: translateX(100%); }
  100% { transform: translateX(-100%); }
}

/* 主视觉区域 */
.hero-section {
  padding: 30px 20px;
  position: relative;
  z-index: 1;
}

.hero-container {
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 30px;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

/* 左侧：校园活动区域 */
.campus-activities {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e74c3c;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 20px;
  color: #1f2937;
  font-weight: 600;
}

.section-subtitle {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 18px;
  color: #1f2937;
  font-weight: 500;
}

/* 活动展示 - 借鉴图2的资讯卡片 */
.activities-showcase {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.activities-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.activity-card {
  display: flex;
  gap: 20px;
  padding: 15px;
  border-radius: 8px;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
  cursor: pointer;
}

.activity-card:hover {
  border-color: #e74c3c;
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.1);
}

.activity-image {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.activity-card:hover .activity-image img {
  transform: scale(1.05);
}

.activity-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: #e74c3c;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.activity-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.activity-info h3 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.activity-info p {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.4;
  flex: 1;
}

.activity-meta {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #9ca3af;
  margin-bottom: 10px;
}

/* 今日主推 - 借鉴图1的圆形图标设计 */
.featured-today {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.featured-circle-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.circle-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 15px;
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.circle-item:hover {
  border-color: #e74c3c;
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(231, 76, 60, 0.15);
  background: #fef2f2;
}

.circle-icon {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 10px;
  border: 3px solid #f8f9fa;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.circle-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.circle-badge {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  background: #e74c3c;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: bold;
  white-space: nowrap;
}

.circle-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  color: #1f2937;
  font-weight: 600;
}

.circle-price {
  margin: 0;
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
}

/* 右侧互动区 */
.interaction-area {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 热销榜单 - 借鉴图2的资讯列表 */
.hot-ranking {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
  border-left: 3px solid transparent;
}

.ranking-item:hover {
  background: #f8f9fa;
  transform: translateX(5px);
}

.rank-1, .rank-2, .rank-3 {
  border-left-color: #e74c3c;
  background: #fef2f2;
}

.rank-number {
  width: 28px;
  height: 28px;
  background: #f3f4f6;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
  color: #6b7280;
  flex-shrink: 0;
}

.rank-1 .rank-number {
  background: #fef3f2;
  color: #e74c3c;
}

.rank-info {
  flex: 1;
  min-width: 0;
}

.rank-info h4 {
  margin: 0 0 3px 0;
  font-size: 14px;
  color: #1f2937;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-info p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-sales {
  font-size: 12px;
  color: #e74c3c;
  font-weight: 500;
  flex-shrink: 0;
}

/* 小游戏和天气 */
.mini-games {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.game-card, .weather-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.game-card:hover, .weather-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.15);
}

.game-header, .weather-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.game-header h3, .weather-header h3 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.game-area {
  position: relative;
  width: 100%;
  height: 280px;
  background: #2c3e50;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 10px;
  border: 3px solid #2c3e50;
}

.game-board {
  width: 100%;
  height: 100%;
  display: block;
}

.game-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
}

.overlay-content {
  text-align: center;
  color: white;
  padding: 20px;
}

.overlay-content h4 {
  margin: 0 0 10px 0;
  color: #f1c40f;
  font-size: 18px;
}

.overlay-content p {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #f1c40f;
}

.game-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.game-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.game-info strong {
  color: #e74c3c;
  font-size: 16px;
}

.game-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 天气样式 */
.weather-search {
  margin-bottom: 15px;
}

.weather-display {
  text-align: center;
  padding: 10px 0;
}

.weather-main {
  margin-bottom: 15px;
}

.temperature {
  font-size: 36px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 5px;
  text-shadow: 0 2px 4px rgba(231, 76, 60, 0.1);
}

.city {
  font-size: 16px;
  color: #6b7280;
  font-weight: 500;
}

.weather-details {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 13px;
  color: #6b7280;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.weather-loading, .weather-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 150px;
  color: #9ca3af;
  font-size: 14px;
  gap: 10px;
}

/* 校园专区 */
.campus-zone {
  padding: 40px 20px;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
  margin-top: 20px;
}

.section-container {
  max-width: 1400px;
  margin: 0 auto;
}

.zone-header {
  text-align: center;
  margin-bottom: 30px;
}

.zone-title {
  font-size: 28px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #1f2937;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.zone-subtitle {
  font-size: 16px;
  color: #6b7280;
  margin: 0;
  font-weight: 500;
}

.zone-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 30px;
}

/* 食堂视频 */
.canteen-video {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.video-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.video-header h3 {
  margin: 0;
  font-size: 18px;
  color: #1f2937;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.video-container {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 15px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.campus-video {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
  background: #2c3e50;
}

.video-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.3s ease;
}

.play-btn {
  width: 60px;
  height: 60px;
  background: rgba(231, 76, 60, 0.9);
  border: none;
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.3);
  transition: all 0.3s ease;
}

.play-btn:hover {
  background: rgba(231, 76, 60, 1);
  transform: scale(1.1);
}

.video-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.video-info p {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.4;
}

.video-stats {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #9ca3af;
  font-weight: 500;
}

/* 抽奖区域 */
.lottery-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  height: fit-content;
}

/* 推荐区域 */
.recommend-section {
  padding: 40px 20px;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
  margin-top: 20px;
}

.showcase-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e74c3c;
}

.showcase-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 24px;
  color: #1f2937;
  font-weight: 600;
}

/* 厨师展示 - 借鉴图1的分类圆形设计 */
.chef-showcase {
  margin-bottom: 40px;
}

.chef-categories {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 20px;
  border-radius: 12px;
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.category-item:hover {
  border-color: #e74c3c;
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.category-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  margin-bottom: 15px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.category-info h3 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.category-info p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.4;
}

/* 店铺推荐 - 借鉴图4的文创产品布局 */
.shop-recommendation {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.shop-tabs {
  width: 100%;
}

.shop-tabs-container {
  width: 100%;
}

:deep(.shop-tabs-container .el-tabs__nav) {
  width: 100%;
  justify-content: space-around;
}

:deep(.shop-tabs-container .el-tabs__item) {
  padding: 0 20px;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
}

:deep(.shop-tabs-container .el-tabs__item.is-active) {
  color: #e74c3c;
  font-weight: 600;
}

:deep(.shop-tabs-container .el-tabs__active-bar) {
  background-color: #e74c3c;
}

.shop-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding: 20px 0;
}

.shop-card {
  background: white;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.shop-card:hover {
  border-color: #e74c3c;
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(231, 76, 60, 0.1);
}

.shop-header {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
  align-items: center;
}

.shop-avatar {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  border: 2px solid #f0f0f0;
  padding: 2px;
  background: white;
}

.shop-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.shop-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.shop-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

:deep(.shop-rating .el-rate) {
  display: flex;
  align-items: center;
}

:deep(.shop-rating .el-rate__icon) {
  font-size: 16px;
}

.shop-content {
  margin-bottom: 15px;
}

.shop-desc {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.shop-features {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

:deep(.shop-features .el-tag) {
  border: none;
  padding: 3px 8px;
  font-size: 11px;
  background: #f0f2f5;
  color: #606266;
}

.shop-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.shop-location {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 公告评论 - 借鉴图3的三栏布局 */
.feedback-section {
  padding: 40px 20px;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
  margin-top: 20px;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e74c3c;
}

.feedback-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 24px;
  color: #1f2937;
  font-weight: 600;
}

.feedback-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.feedback-column {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.feedback-column:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.15);
}

.column-title {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
  padding-bottom: 10px;
  border-bottom: 2px solid #e74c3c;
  text-align: center;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.feedback-item {
  padding: 12px;
  border-radius: 8px;
  background: #f8f9fa;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  padding-left: 30px;
  border: 1px solid #e9ecef;
}

.feedback-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
  border-color: #e74c3c;
}

.feedback-marker {
  position: absolute;
  left: 10px;
  top: 50%;
  transform: translateY(-50%);
  width: 8px;
  height: 8px;
  background: #e74c3c;
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(231, 76, 60, 0.2);
}

.feedback-content h4 {
  margin: 0 0 5px 0;
  font-size: 13px;
  color: #1f2937;
  font-weight: 600;
  line-height: 1.3;
}

.feedback-content p {
  margin: 0 0 8px 0;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feedback-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #9ca3af;
  font-weight: 500;
}

/* 智能助手 */
.floating-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  z-index: 1000;
  transition: all 0.3s ease;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.2));
}

.floating-assistant:hover {
  transform: scale(1.1) translateY(-5px);
  filter: drop-shadow(0 6px 20px rgba(0, 0, 0, 0.3));
}

.assistant-img {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 3px solid #3498db;
  background: white;
  padding: 3px;
  object-fit: cover;
}

.assistant-name {
  margin-top: 5px;
  background: #3498db;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(52, 152, 219, 0.3);
}

.assistant-bubble {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #e74c3c;
  color: white;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: bold;
  animation: bounce 1s infinite;
  box-shadow: 0 2px 4px rgba(231, 76, 60, 0.3);
  z-index: 1;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .hero-container {
    grid-template-columns: 1fr;
  }
  
  .zone-content {
    grid-template-columns: 1fr;
  }
  
  .featured-circle-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .chef-categories {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .shop-grid {
    grid-template-columns: 1fr;
  }
  
  .feedback-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .announcement-container {
    padding: 0 15px;
  }
  
  .hero-section, .campus-zone, .recommend-section, .feedback-section {
    padding: 20px 15px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .zone-title, .showcase-title, .feedback-title {
    font-size: 20px;
  }
  
  .featured-circle-grid, .chef-categories, .feedback-grid {
    grid-template-columns: 1fr;
  }
  
  .activity-card {
    flex-direction: column;
  }
  
  .activity-image {
    width: 100%;
    height: 150px;
  }
  
  .game-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .game-info {
    justify-content: center;
  }
  
  .game-actions {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .announcement-text {
    font-size: 12px;
  }
  
  .announcement-badge {
    font-size: 10px;
    padding: 1px 6px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .showcase-header, .feedback-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .shop-header {
    flex-direction: column;
    text-align: center;
    gap: 10px;
  }
  
  .shop-footer {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>