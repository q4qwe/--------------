<template>
  <div class="campus-dining-header">
    <!-- 顶部导航栏 -->
    <header class="campus-header">
      <div class="header-container">
        <!-- 左侧品牌区域 -->
        <div class="brand-section">
          <div class="logo" @click="goToHome">
            <div class="logo-icon">
              <img src="../../assets/logo.jpg" alt="青衿膳荟" />
            </div>
            <div class="brand-text">
              <h1 class="brand-name">智慧食联</h1>
              <div class="brand-subtitle">校园餐饮服务系统</div>
            </div>
          </div>
        </div>
        
        <!-- 中间时间显示 -->
        <div class="time-section">
          <div class="time-display">
            <span class="current-date">{{ formattedDate }}</span>
            <span class="current-time">{{ formattedTime }}</span>
          </div>
          <div class="greeting">{{ greeting }}</div>
        </div>
        
        <!-- 右侧功能区域 -->
        <div class="action-section">
          <!-- 搜索框 -->
          <div class="search-container">
            <el-input
              v-model="searchInput"
              placeholder="搜索菜品、餐厅、套餐..."
              class="campus-search"
              :prefix-icon="Search"
              size="small"
              @keyup.enter="handleSearch"
            />
          </div>
          
          <!-- 用户区域 -->
          <div class="user-actions">
            <el-tooltip content="我的收藏" placement="bottom">
              <el-button class="action-icon" text @click="goToFavorites">
                <el-icon><Star /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-tooltip content="购物车" placement="bottom">
              <el-button class="action-icon" text @click="goToCart">
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-tooltip content="订单" placement="bottom">
              <el-button class="action-icon" text @click="goToOrders">
                <el-icon><Document /></el-icon>
              </el-button>
            </el-tooltip>
            
            <!-- 用户角色显示 -->
            <div class="user-role-indicator" v-if="userRole">
              <el-tag :type="roleTagType" size="small">
                {{ userRole }}
              </el-tag>
            </div>
            
            <el-dropdown trigger="click">
              <div class="user-profile">
                <el-avatar 
                  :size="32"
                  src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
                  class="user-avatar"
                />
                <div class="user-info">
                  <div class="user-name">{{ displayUserName }}</div>
                  <!-- 学生显示余额，商家显示今日收益 -->
                  <div class="user-balance" v-if="userRole === '学生'">余额: ￥{{ userBalance }}</div>
                  <div class="user-balance" v-else-if="userRole === '商家'">今日收益: ￥{{ todayIncome }}</div>
                </div>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToProfile" v-if="userRole !== '管理员'">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="goToWallet">
                    <el-icon><Wallet /></el-icon>
                    我的钱包
                  </el-dropdown-item>
                  <el-dropdown-item @click="goToAddress" v-if="userRole !== '商家'">
                    <el-icon><Location /></el-icon>
                    收货地址
                  </el-dropdown-item>
                  <!-- 商家专属功能 -->
                  <template v-if="userRole === '商家'">
                    <el-dropdown-item @click="goToShopAuth" divided>
                      <el-icon><Shop /></el-icon>
                      认证开店
                    </el-dropdown-item>
                    <el-dropdown-item @click="goToShopAnalysis">
                      <el-icon><DataAnalysis /></el-icon>
                      数据分析
                    </el-dropdown-item>
                    <el-dropdown-item @click="goToProductManagement">
                      <el-icon><Goods /></el-icon>
                      商品管理
                    </el-dropdown-item>
                    <el-dropdown-item @click="goToFeedbackView">
                      <el-icon><ChatLineSquare /></el-icon>
                      查看反馈
                    </el-dropdown-item>
                  </template>
                  <!-- 管理员专属功能 -->
                  <template v-if="userRole === '管理员'">
                    <el-dropdown-item @click="goToAdminStudents" divided>
                      <el-icon><UserFilled /></el-icon>
                      学生管理
                    </el-dropdown-item>
                    <el-dropdown-item @click="goToAdminShops">
                      <el-icon><Shop /></el-icon>
                      商家管理
                    </el-dropdown-item>
                    <el-dropdown-item @click="goToAdminSystem">
                      <el-icon><Setting /></el-icon>
                      系统管理
                    </el-dropdown-item>
                  </template>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
       <!-- 轮播公告栏 -->
      <section class="announcement-bar">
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
      <!-- 主导航菜单 -->
      <nav class="main-navigation">
        <div class="nav-container">
          <!-- 学生导航菜单 -->
          <el-menu
            v-if="userRole === '学生'"
            mode="horizontal"
            :default-active="activeNav"
            class="campus-menu"
            @select="handleNavSelect"
            :router="true"
          >
            <el-menu-item index="/student/home">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/student/category">
              <el-icon><Menu /></el-icon>
              <span>菜品分类</span>
            </el-menu-item>
            <el-menu-item index="/student/recommend">
              <el-icon><Discount /></el-icon>
              <span>套餐推荐</span>
            </el-menu-item>
            <el-menu-item index="/student/hot">
              <el-icon><HotWater /></el-icon>
              <span>爆款热销</span>
            </el-menu-item>
            <el-menu-item index="/student/campus-zone">
              <el-icon><School /></el-icon>
              <span>校园专区</span>
            </el-menu-item>
            <el-menu-item index="/student/activity">
              <el-icon><Promotion /></el-icon>
              <span>校园活动</span>
            </el-menu-item>
            <el-menu-item index="/student/ranking">
              <el-icon><Trophy /></el-icon>
              <span>校园排行榜</span>
            </el-menu-item>
            <el-menu-item index="/student/chef">
              <el-icon><UserFilled /></el-icon>
              <span>优秀厨师</span>
            </el-menu-item>
          </el-menu>
          
          <!-- 商家导航菜单 -->
          <el-menu
            v-else-if="userRole === '商家'"
            mode="horizontal"
            :default-active="activeNav"
            class="campus-menu"
            @select="handleNavSelect"
            :router="true"
          >
            <el-menu-item index="/merchant/home">
              <el-icon><HomeFilled /></el-icon>
              <span>商家首页</span>
            </el-menu-item>
            <el-menu-item index="/merchant/dish">
              <el-icon><Goods /></el-icon>
              <span>菜品管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/order">
              <el-icon><Document /></el-icon>
              <span>订单管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/comment">
              <el-icon><ChatLineSquare /></el-icon>
              <span>评论管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/data-stat">
              <el-icon><DataAnalysis /></el-icon>
              <span>数据分析</span>
            </el-menu-item>
            <el-menu-item index="/merchant/inventory">
              <el-icon><Goods /></el-icon>
              <span>库存管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/employee">
              <el-icon><UserFilled /></el-icon>
              <span>员工管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/delivery">
              <el-icon><Van /></el-icon>
              <span>配送管理</span>
            </el-menu-item>
            <el-menu-item index="/merchant/cert">
              <el-icon><Stamp /></el-icon>
              <span>商家认证</span>
            </el-menu-item>
          </el-menu>
          
          <!-- 管理员导航菜单 -->
          <el-menu
            v-else-if="userRole === '管理员'"
            mode="horizontal"
            :default-active="activeNav"
            class="campus-menu"
            @select="handleNavSelect"
            :router="true"
          >
            <el-menu-item index="/admin/home">
              <el-icon><HomeFilled /></el-icon>
              <span>管理首页</span>
            </el-menu-item>
            <el-menu-item index="/admin/user">
              <el-icon><UserFilled /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/merchant">
              <el-icon><Shop /></el-icon>
              <span>商家管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/canteen">
              <el-icon><Food /></el-icon>
              <span>餐厅管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/chef">
              <el-icon><UserFilled /></el-icon>
              <span>厨师管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/activity">
              <el-icon><Promotion /></el-icon>
              <span>活动管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/audit">
              <el-icon><DocumentChecked /></el-icon>
              <span>审核管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/risk">
              <el-icon><Warning /></el-icon>
              <span>风控与安全</span>
            </el-menu-item>
            <el-menu-item index="/admin/system">
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </el-menu-item>
          </el-menu>
        </div>
      </nav>
    </header>

    <!-- 轮播图区域 - 仅在学生首页显示 -->
    <section class="carousel-section" v-if="isHomePage && userRole === '学生'">
      <div class="carousel-container">
        <div class="swiper-wrapper">
          <swiper
            :effect="'coverflow'"
            :grabCursor="true"
            :centeredSlides="true"
            :slidesPerView="'auto'"
            :loop="true"
            :autoplay="{
              delay: 4000,
              disableOnInteraction: false,
              pauseOnMouseEnter: true
            }"
            :coverflowEffect="{
              rotate: 10,
              stretch: 0,
              depth: 150,
              modifier: 1.5,
              slideShadows: true,
            }"
            :pagination="{
              clickable: true,
              dynamicBullets: true,
            }"
            :navigation="{
              nextEl: '.swiper-button-next',
              prevEl: '.swiper-button-prev',
            }"
            :modules="modules"
            class="campus-swiper"
          >
            <swiper-slide v-for="(slide, index) in carouselSlides" :key="index">
              <div class="slide-item" @click="goToDetail(slide.id)">
                <div class="slide-image">
                  <img :src="slide.image" :alt="slide.title" />
                  <div class="image-overlay"></div>
                </div>
                <div class="slide-content">
                  <div class="slide-badge">{{ slide.badge }}</div>
                  <h3 class="slide-title">{{ slide.title }}</h3>
                  <p class="slide-description">{{ slide.description }}</p>
                  <div class="slide-actions">
                    <el-button type="primary" size="small" class="action-button" @click.stop="goToDetail(slide.id)">
                      查看详情
                    </el-button>
                    <el-button size="small" class="secondary-button" @click.stop="addToCart(slide.id)">
                      立即订购
                    </el-button>
                  </div>
                </div>
              </div>
            </swiper-slide>
          </swiper>
          
          <!-- 自定义导航按钮 -->
          <div class="swiper-button-prev custom-nav">
            <el-icon><ArrowLeft /></el-icon>
          </div>
          <div class="swiper-button-next custom-nav">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  Search, HomeFilled, Menu, Discount, Star, ShoppingCart, 
  ArrowDown, User, Setting, SwitchButton, ArrowLeft, ArrowRight, 
  Food, Document, Wallet, Location, Shop, School, Promotion,
  HotWater, Trophy, UserFilled, DataAnalysis, Goods, ChatLineSquare,
  DocumentChecked, Warning, Stamp, Close, Van
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 导入Swiper相关组件
import { Swiper, SwiperSlide } from 'swiper/vue'
import { EffectCoverflow, Pagination, Navigation, Autoplay } from 'swiper/modules'
import 'swiper/css'
import 'swiper/css/effect-coverflow'
import 'swiper/css/pagination'
import 'swiper/css/navigation'
import 'swiper/css/autoplay'

const router = useRouter()
const route = useRoute()
const modules = [EffectCoverflow, Pagination, Navigation, Autoplay]

// 公告栏数据
const announcements = ref([
  { type: '限时优惠', text: '校园卡支付享8折优惠，活动截止本周日', typeColor: '#ff4d4f' },
  { type: '新店开业', text: '三食堂新开张「川味小厨」，全场8.8折', typeColor: '#52c41a' },
  { type: '活动预告', text: '下周将举办校园美食节，敬请期待', typeColor: '#1890ff' },
  { type: '温馨提示', text: '雨天路滑，点餐建议选择外卖配送', typeColor: '#faad14' }
])

const showAnnouncement = ref(true)
const closeAnnouncement = () => {
  showAnnouncement.value = false
}

// 计算属性：判断是否为首页
const isHomePage = computed(() => {
  return route.path === '/student/home'
})

// 用户信息
const userRole = ref('学生') // 默认学生，可切换为'商家'或'管理员'
const userName = ref('')
const userBalance = ref('0.00') // 首次登录默认显示00.00
const todayIncome = ref('0.00') // 商家今日收益

// 计算属性：根据用户角色和姓名显示对应的称呼
const displayUserName = computed(() => {
  if (userRole.value === '管理员') {
    return '管理员'
  }
  
  // 提取姓氏（取姓名的第一个字符）
  const surname = userName.value ? userName.value.charAt(0) : ''
  
  if (!surname) {
    return userRole.value
  }
  
  if (userRole.value === '学生') {
    return `${surname}同学（学生）`
  } else if (userRole.value === '商家') {
    return `${surname}老板（商家）`
  }
  
  return userName.value
})

// 从localStorage获取用户信息
const loadUserInfo = () => {
  const userInfoStr = localStorage.getItem('userInfo')
  const role = localStorage.getItem('role') || 'student' // 默认学生角色
  
  // 设置用户角色
  userRole.value = role === 'student' ? '学生' : role === 'merchant' ? '商家' : '管理员'
  
  // 初始化默认值
  userName.value = userRole.value === '学生' ? '学生' : userRole.value === '商家' ? '商家' : '管理员'
  userBalance.value = '0.00'
  todayIncome.value = '0.00'
  
  // 学生余额从localStorage获取，保持与钱包页面同步
  if (role === 'student') {
    const savedBalance = localStorage.getItem('userBalance')
    if (savedBalance) {
      userBalance.value = savedBalance
    }
  }
  
  // 只在userInfoStr存在且不为'undefined'时尝试解析
  if (userInfoStr && userInfoStr !== 'undefined' && userInfoStr !== 'null') {
    try {
      const parsedInfo = JSON.parse(userInfoStr)
      // 确保parsedInfo是对象类型
      if (typeof parsedInfo === 'object' && parsedInfo !== null) {
        // 学生显示真实姓名，商家显示商家名称，管理员显示用户名
        if (role === 'student') {
          userName.value = parsedInfo.name || parsedInfo.username || userName.value
          // 如果localStorage没有余额，使用用户信息中的余额
          if (!localStorage.getItem('userBalance')) {
            userBalance.value = parsedInfo.balance || '0.00'
            // 同步到localStorage
            localStorage.setItem('userBalance', userBalance.value)
          }
        } else if (role === 'merchant') {
          userName.value = parsedInfo.merchantName || parsedInfo.username || userName.value
          todayIncome.value = parsedInfo.todayIncome || '0.00'
        } else {
          userName.value = parsedInfo.username || userName.value
        }
      }
    } catch (e) {
      console.error('解析用户信息失败:', e)
      // 清除无效的userInfo，防止下次继续出错
      localStorage.removeItem('userInfo')
    }
  }
}

// 初始化时加载用户信息
onMounted(() => {
  loadUserInfo()
  updateGreeting()
  // 每秒更新时间
  timeInterval = setInterval(() => {
    currentTime.value = new Date()
    updateGreeting()
  }, 1000)
  
  // 设置当前激活的导航项
  activeNav.value = route.path
  
  // 监听localStorage变化，实现余额实时同步
  window.addEventListener('storage', (event) => {
    if (event.key === 'userBalance' && event.newValue) {
      userBalance.value = event.newValue
    }
  })
  
  // 每5秒轮询一次localStorage，确保余额同步
  setInterval(() => {
    const savedBalance = localStorage.getItem('userBalance')
    if (savedBalance && savedBalance !== userBalance.value) {
      userBalance.value = savedBalance
    }
  }, 5000)
})

// 监听路由变化，更新激活的导航项
watch(() => route.path, (newPath) => {
  activeNav.value = newPath
})

// 根据用户角色显示不同的标签样式
const roleTagType = computed(() => {
  switch(userRole.value) {
    case '学生': return 'success'
    case '商家': return 'warning'
    case '管理员': return 'danger'
    default: return 'info'
  }
})

// 搜索功能
const searchInput = ref('')
const activeNav = ref('/')

// 时间显示
const currentTime = ref(new Date())
const greeting = ref('')

// 格式化日期
const formattedDate = computed(() => {
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return currentTime.value.toLocaleDateString('zh-CN', options)
})

// 格式化时间
const formattedTime = computed(() => {
  return currentTime.value.toLocaleTimeString('zh-CN', { hour12: false })
})

// 问候语
const updateGreeting = () => {
  const hour = currentTime.value.getHours()
  if (hour >= 5 && hour < 9) {
    greeting.value = '早上好！开启美好的一天'
  } else if (hour >= 9 && hour < 12) {
    greeting.value = '上午好！来点美食提提神'
  } else if (hour >= 12 && hour < 14) {
    greeting.value = '中午好！享受美味午餐时光'
  } else if (hour >= 14 && hour < 18) {
    greeting.value = '下午好！补充能量继续奋斗'
  } else if (hour >= 18 && hour < 22) {
    greeting.value = '晚上好！放松身心享受美食'
  } else {
    greeting.value = '夜深了，来点夜宵吗？'
  }
}

// 轮播图数据
const carouselSlides = ref([
  {
    id: 'traditional-food',
    image: 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '传统美食',
    title: '传统美食工艺',
    description: '传承经典烹饪技艺，保留最纯正的传统味道'
  },
  {
    id: 'creative-food',
    image: 'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '创新融合',
    title: '现代创意料理',
    description: '传统与创新完美融合，打造现代美食新体验'
  },
  {
    id: 'campus-special',
    image: 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '校园特供',
    title: '学生营养套餐',
    description: '专为学生设计的营养均衡套餐，价格实惠'
  },
  {
    id: 'healthy-food',
    image: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '健康优选',
    title: '轻食沙拉系列',
    description: '低卡轻食，适合健身减脂的校园学子'
  },
  {
    id: 'local-featured',
    image: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '地方特色',
    title: '各地美食汇聚',
    description: '汇集全国各地的特色美食，满足不同口味需求'
  },
  {
    id: 'festival-food',
    image: 'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '节日特供',
    title: '校园节日套餐',
    description: '节日专属美食，为您的校园生活增添色彩'
  },
  {
    id: 'vegetarian-food',
    image: 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '素食主义',
    title: '精致素食系列',
    description: '纯素食材，精心烹制，满足素食爱好者需求'
  },
  {
    id: 'chef-recommend',
    image: 'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?ixlib=rb-4.0.3&auto=format&fit=crop&w=1350&q=80',
    badge: '主厨推荐',
    title: '食堂推荐菜品',
    description: '校园食堂精选菜品，新鲜美味，健康卫生'
  }
])

// 更新时间
let timeInterval

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
})

// 搜索处理
const handleSearch = () => {
  if (searchInput.value.trim()) {
    ElMessage.success(`搜索: ${searchInput.value}`)
    // 跳转到搜索结果页
    router.push({ 
      path: '/search', 
      query: { keyword: searchInput.value }
    })
    searchInput.value = ''
  }
}

// 导航选择处理
const handleNavSelect = (index) => {
  activeNav.value = index
  router.push(index)
}

// 查看详情
const goToDetail = (id) => {
  ElMessage.info(`查看详情: ${id}`)
  router.push({ 
    path: '/detail', 
    query: { id: id }
  })
}

// 添加到购物车
const addToCart = (id) => {
  ElMessage.success(`已添加到购物车: ${id}`)
}

// 跳转首页
const goToHome = () => {
  if (userRole.value === '学生') {
    router.push('/student/home')
  } else if (userRole.value === '商家') {
    router.push('/merchant/home')
  } else if (userRole.value === '管理员') {
    router.push('/admin/home')
  } else {
    router.push('/student/home')
  }
}

// 收藏页面
const goToFavorites = () => {
  if (userRole.value === '学生') {
    router.push('/student/favorites')
  } else if (userRole.value === '商家') {
    router.push('/merchant/favorites')
  } else {
    ElMessage.info('该功能仅对学生开放')
  }
}

// 购物车页面
const goToCart = () => {
  if (userRole.value === '学生') {
    router.push('/student/cart')
  } else if (userRole.value === '商家') {
    router.push('/merchant/cart')
  } else {
    ElMessage.info('该功能仅对学生和商家开放')
  }
}

// 订单页面
const goToOrders = () => {
  if (userRole.value === '学生') {
    router.push('/student/order')
  } else if (userRole.value === '商家') {
    router.push('/merchant/order')
  } else if (userRole.value === '管理员') {
    router.push('/admin/order')
  }
}

// 个人中心
const goToProfile = () => {
  if (userRole.value === '学生') {
    router.push('/student/profile')
  } else if (userRole.value === '商家') {
    router.push('/merchant/profile')
  } else if (userRole.value === '管理员') {
    router.push('/admin/profile')
  }
}

// 钱包页面
const goToWallet = () => {
  if (userRole.value === '学生') {
    router.push('/student/wallet')
  } else if (userRole.value === '管理员') {
    // 管理员以教师身份点餐，使用学生钱包页面
    router.push('/student/wallet')
  } else if (userRole.value === '商家') {
    router.push('/merchant/wallet')
  } else {
    ElMessage.info('该功能仅对学生、商家和管理员开放')
  }
}

// 地址页面
const goToAddress = () => {
  if (userRole.value === '学生') {
    router.push('/student/address')
  } else if (userRole.value === '商家') {
    router.push('/merchant/address')
  } else if (userRole.value === '管理员') {
    // 管理员以教师身份点餐，使用学生地址页面
    router.push('/student/address')
  } else {
    ElMessage.info('该功能仅对学生和管理员开放')
  }
}

// 商家功能
const goToShopAuth = () => {
  ElMessage.info('跳转至商家认证页面')
  router.push('/merchant/cert')
}

const goToShopAnalysis = () => {
  ElMessage.info('跳转至商家数据分析页面')
  router.push('/merchant/data-stat')
}

const goToProductManagement = () => {
  ElMessage.info('跳转至商品管理页面')
  router.push('/merchant/dish')
}

const goToFeedbackView = () => {
  ElMessage.info('跳转至反馈查看页面')
  router.push('/merchant/comment')
}

// 管理员功能
const goToAdminStudents = () => {
  ElMessage.info('跳转至学生管理页面')
  router.push('/admin/user')
}

const goToAdminShops = () => {
  ElMessage.info('跳转至商家管理页面')
  router.push('/admin/merchant')
}

const goToAdminSystem = () => {
  ElMessage.info('跳转至系统管理页面')
  router.push('/admin/system')
}

// 退出登录
const handleLogout = () => {
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
/* 字体设置 */
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

.campus-dining-header {
  width: 100%;
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

/* 顶部导航栏样式 */
.campus-header {
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  color: white;
  padding: 0;
  position: relative;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 68px;
}

/* 品牌区域 */
.brand-section {
  flex: 0 0 auto;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: opacity 0.3s ease;
}

.logo:hover {
  opacity: 0.9;
}

.logo-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.logo-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-text {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-name {
  font-size: 22px;
  font-weight: bold;
  margin: 0;
  line-height: 1.2;
  color: white;
  letter-spacing: 1px;
}

.brand-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 2px;
  letter-spacing: 0.5px;
}

/* 时间区域 */
.time-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 200px;
}

.time-display {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 4px;
}

.current-date {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.current-time {
  font-size: 18px;
  font-weight: bold;
  font-family: 'Courier New', monospace;
  color: white;
}

.greeting {
  font-size: 13px;
  color: #f39c12;
  font-weight: 500;
}

/* 功能区域 */
.action-section {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
  min-width: 420px;
}

.search-container {
  flex: 1;
  max-width: 280px;
}

.campus-search :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  box-shadow: none;
  transition: all 0.3s ease;
}

.campus-search :deep(.el-input__wrapper:hover),
.campus-search :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: 0 0 0 2px rgba(231, 76, 60, 0.2);
}

.campus-search :deep(.el-input__inner) {
  color: white;
}

.campus-search :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
}

.campus-search :deep(.el-input__prefix) {
  color: rgba(255, 255, 255, 0.7);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-icon {
  padding: 6px;
  border: none;
  color: rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
  cursor: pointer;
}

.action-icon:hover {
  color: #f39c12;
  transform: translateY(-2px);
}

.user-role-indicator {
  margin-right: 8px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.user-profile:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.25);
}

.user-avatar {
  flex-shrink: 0;
}

.user-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 80px;
}

.user-name {
  font-size: 13px;
  color: white;
  font-weight: 500;
  line-height: 1.2;
}

.user-balance {
  font-size: 11px;
  color: #f39c12;
  line-height: 1.2;
  margin-top: 2px;
}

.dropdown-icon {
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  transition: transform 0.3s ease;
}

.user-profile:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* 主导航菜单 */
.main-navigation {
  background: white;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.campus-menu {
  display: flex;
  justify-content: center;
  background: transparent;
  border: none;
  height: 56px;
}

.campus-menu :deep(.el-menu-item) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 20px;
  font-weight: 500;
  color: #5d6d7e;
  border: none;
  transition: all 0.3s ease;
  cursor: pointer;
  height: 100%;
  border-bottom: 3px solid transparent;
}

.campus-menu :deep(.el-menu-item:hover) {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.05);
}

.campus-menu :deep(.el-menu-item.is-active) {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.08);
  border-bottom: 3px solid #e74c3c;
}

/* 轮播图区域 - 放大居中显示 */
.carousel-section {
  background: url('@/assets/banner.jpg') no-repeat center center;
  background-size: cover;
  padding: 60px 0 80px;
  min-height: 70vh;
  display: flex;
  align-items: center;
  position: relative;
}

.carousel-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
}

.carousel-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  position: relative;
  z-index: 2;
  width: 100%;
}

.swiper-wrapper {
  position: relative;
  width: 100%;
}

.campus-swiper {
  width: 100%;
  padding: 20px 0 60px;
}

.campus-swiper .swiper-slide {
  width: 380px;
  height: 480px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.3);
  transition: all 0.4s ease;
  cursor: pointer;
  background: white;
  position: relative;
}

.campus-swiper .swiper-slide-active {
  transform: scale(1.1);
  z-index: 10;
}

.campus-swiper .swiper-slide:hover {
  transform: translateY(-15px) scale(1.05);
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.4);
}

.slide-item {
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.slide-image {
  position: relative;
  height: 250px;
  overflow: hidden;
  flex-shrink: 0;
}

.slide-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.slide-item:hover .slide-image img {
  transform: scale(1.15);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, transparent 0%, rgba(0, 0, 0, 0.3) 100%);
}

.slide-content {
  flex: 1;
  padding: 25px;
  display: flex;
  flex-direction: column;
  background: white;
  position: relative;
  z-index: 2;
}

.slide-badge {
  display: inline-block;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  padding: 6px 16px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: bold;
  margin-bottom: 15px;
  align-self: flex-start;
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.3);
}

.slide-title {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 12px;
  color: #2c3e50;
  line-height: 1.3;
  text-align: center;
}

.slide-description {
  font-size: 14px;
  color: #5d6d7e;
  margin-bottom: 20px;
  line-height: 1.6;
  flex: 1;
  text-align: center;
}

.slide-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  justify-content: center;
}

.action-button {
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  border: none;
  border-radius: 20px;
  padding: 10px 20px;
  font-weight: 500;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: white;
  min-width: 100px;
}

.action-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 15px rgba(52, 152, 219, 0.4);
}

.secondary-button {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  color: #5d6d7e;
  border-radius: 20px;
  padding: 10px 20px;
  font-weight: 500;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 100px;
}

.secondary-button:hover {
  background: #e9ecef;
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.custom-nav {
  width: 50px;
  height: 50px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 50%;
  color: #2c3e50;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(255, 255, 255, 0.3);
  z-index: 10;
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
}

.custom-nav:hover {
  background: white;
  transform: translateY(-50%) scale(1.15);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
}

.custom-nav::after {
  display: none;
}

.swiper-button-prev.custom-nav {
  left: 20px;
}

.swiper-button-next.custom-nav {
  right: 20px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-container {
    padding: 0 20px;
  }
  
  .action-section {
    min-width: 380px;
  }
  
  .user-info {
    min-width: 70px;
  }
  
  .campus-swiper .swiper-slide {
    width: 340px;
    height: 440px;
  }
}

@media (max-width: 992px) {
  .header-container {
    flex-wrap: wrap;
    height: auto;
    padding: 12px 20px;
    gap: 15px;
  }
  
  .brand-section {
    flex: 1;
  }
  
  .time-section {
    order: 3;
    width: 100%;
    min-width: auto;
    margin-top: 10px;
  }
  
  .action-section {
    order: 2;
    min-width: auto;
    justify-content: flex-end;
  }
  
  .search-container {
    display: none;
  }
  
  .campus-menu {
    flex-wrap: wrap;
    height: auto;
    padding: 10px 0;
  }
  
  .campus-menu :deep(.el-menu-item) {
    padding: 0 15px;
    font-size: 13px;
  }
  
  .campus-swiper .swiper-slide {
    width: 300px;
    height: 400px;
  }
  
  .carousel-section {
    padding: 40px 0 60px;
    min-height: 60vh;
  }
}

@media (max-width: 768px) {
  .campus-menu {
    justify-content: flex-start;
    overflow-x: auto;
    white-space: nowrap;
  }
  
  .campus-menu :deep(.el-menu-item) {
    padding: 0 12px;
    font-size: 12px;
  }
  
  .user-name {
    display: none;
  }
  
  .user-info {
    min-width: 0;
  }
  
  .campus-swiper .swiper-slide {
    width: 280px;
    height: 380px;
  }
  
  .slide-image {
    height: 200px;
  }
  
  .carousel-container,
  .nav-container {
    padding: 0 15px;
  }
  
  .custom-nav {
    width: 40px;
    height: 40px;
  }
  
  .swiper-button-prev.custom-nav {
    left: 10px;
  }
  
  .swiper-button-next.custom-nav {
    right: 10px;
  }
}

@media (max-width: 576px) {
  .brand-name {
    font-size: 18px;
  }
  
  .brand-subtitle {
    font-size: 10px;
  }
  
  .logo-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .current-date {
    font-size: 12px;
  }
  
  .current-time {
    font-size: 16px;
  }
  
  .greeting {
    font-size: 11px;
  }
  
  .user-profile {
    padding: 4px 8px;
  }
  
  .campus-swiper .swiper-slide {
    width: 260px;
    height: 350px;
  }
  
  .slide-title {
    font-size: 18px;
  }
  
  .slide-description {
    font-size: 12px;
  }
  
  .carousel-section {
    padding: 30px 0 50px;
    min-height: 50vh;
  }
}
/* 公告栏样式 */
.announcement-bar {
  background: linear-gradient(90deg, #fff2f0, #fff7e6);
  border-bottom: 1px solid #ffd591;
  padding: 8px 0;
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
}

.announcement-content {
  flex: 1;
  overflow: hidden;
}

.announcement-scroll {
  display: flex;
  animation: scrollAnnouncement 30s linear infinite;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-right: 40px;
  white-space: nowrap;
}

.announcement-badge {
  padding: 2px 8px;
  border-radius: 4px;
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.announcement-text {
  color: #d46b08;
  font-size: 14px;
}

.announcement-close {
  color: #999;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.announcement-close:hover {
  background-color: #f5f5f5;
}

@keyframes scrollAnnouncement {
  0% { transform: translateX(100%); }
  100% { transform: translateX(-100%); }
}

</style>