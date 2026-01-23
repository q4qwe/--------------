<!-- 爆款页面 -->
 <template>
  <div class="common-layout">
    <AppHeader @menu-change="handleMenuChange" />
    <el-main class="common-layout-main">
      <!-- 爆款菜单内容区域 -->
      <div v-if="activeMenu === 'hot'">
        <div class="hot-header">
          <h1 class="hot-title">💥今日爆款美食 💥</h1>
          <el-button type="warning" size="large" icon="Refresh" @click="refreshHotDishes">
            换一批
          </el-button>
        </div>

        <el-alert :closable="false" type="success" class="hot-promotion">
          今日限定特惠！爆款菜品全部<span class="highlight"> 8.8 折</span>，下单再享<span
            class="highlight"
            >满100减15</span
          >
        </el-alert>

        <el-row :gutter="20" class="hot-dishes-container">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="(dish, index) in hotDishes" :key="index">
            <el-card class="hot-dish-card" shadow="hover" :body-style="{ padding: '15px' }">
              <!-- 爆款标签 -->
              <div class="hot-tag">
                <el-tag type="danger" effect="dark">爆款</el-tag>
                <el-tag v-if="dish.isNew" type="success" effect="plain">新品</el-tag>
              </div>

              <div @click="showDishDetail(dish)">
                <!-- 菜品图片 -->
                <el-image
                  :src="dish.image"
                  :preview-src-list="[dish.image]"
                  fit="cover"
                  class="hot-dish-image"
                >
                  <template #error>
                    <div class="image-errorr">图片加载失败</div>
                  </template>
                </el-image>

                <!-- 菜品信息 -->
                <div class="hot-dish-info">
                  <div class="dish-name">{{ dish.name }}</div>
                  <div class="dish-description">{{ dish.description }}</div>

                  <div class="dish-meta">
                    <el-rate
                      v-model="dish.rating"
                      disabled
                      show-score
                      size="small"
                      :score-template="`${dish.rating}`"
                      class="dish-rating"
                    />
                    <span class="sold-count">已售 {{ dish.soldCount }} 份</span>
                  </div>

                  <!-- 美化菜品价格信息区域 -->
                  <div class="dish-price-info">
                    <span class="current-price">¥{{ dish.price }}</span>
                    <span class="original-price" v-if="dish.originalPrice"
                      >¥{{ dish.originalPrice }}</span
                    >
                    <el-tag type="success" size="small" v-if="dish.discount"
                      >{{ dish.discount }}折</el-tag
                    >
                  </div>
                </div>
              </div>

              <!-- 美化加入购物车和收藏按钮区域 -->
              <div class="hot-dish-action">
                <el-button
                  type="primary"
                  size="small"
                  icon="ShoppingCart"
                  @click="addToCart(dish)"
                  class="add-btn"
                  :class="{ 'hover-effect': true }"
                >
                  加入购物车
                </el-button>

                <el-button
                  type="danger"
                  size="small"
                  icon="Star"
                  @click="likeDish(dish)"
                  :class="{ liked: dish.isLiked, 'hover-effect': true }"
                >
                  收藏
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <!-- 菜品详情弹窗 -->
      <el-dialog v-model="dialogVisible" :title="selectedDish.name" width="60%" center>
        <div class="dish-detail-container">
          <el-image :src="selectedDish.image" fit="cover" class="detail-image"></el-image>

          <div class="dish-detail-info">
            <div class="detail-rating">
              <el-rate v-model="selectedDish.rating" disabled size="large" />
              <span class="rating-value">{{ selectedDish.rating }}分</span>
              <span class="sold-count">已售 {{ selectedDish.soldCount }} 份</span>
            </div>

            <p class="detail-description">{{ selectedDish.description }}</p>

            <div class="detail-price">
              <span class="current-price">¥{{ selectedDish.price }}</span>
              <span class="original-price" v-if="selectedDish.originalPrice"
                >¥{{ selectedDish.originalPrice }}</span
              >
              <el-tag type="success" size="large" v-if="selectedDish.discount"
                >{{ selectedDish.discount }}折</el-tag
              >
            </div>

            <div class="detail-recomend">
              <h4>主厨推荐理由:</h4>
              <p>
                {{
                  selectedDish.recommendation ||
                  '食材新鲜，精选当季时令食材，烹饪技巧精湛，口感层次丰富'
                }}
              </p>
            </div>
          </div>
        </div>

        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="addToCart(selectedDish)">加入购物车</el-button>
        </template>
      </el-dialog>
    </el-main>

    <!-- 购物车提示按钮 -->
    <div class="cart-floating">
      <el-badge :value="cartStore.totalQuantity" :max="99" class="cart-badge">
        <el-button
          type="danger"
          @click="goToCart"
          style="width: 55px; height: 80px; border-radius: 500px"
        >
          <el-icon size="24"><ShoppingCart /></el-icon>
        </el-button>
      </el-badge>
    </div>

    <!-- 购物车弹窗 -->
    <el-dialog v-model="cartDialogVisible" title="购物车" width="60%" center>
      <template #title>
        <el-icon><ShoppingCart /></el-icon>
        <span>购物车</span>
      </template>

      <el-table :data="cartStore.items" style="width: 100%">
        <el-table-column prop="dish.name" label="菜品名称" />
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="dish.price" label="单价" />
        <el-table-column label="小计">
          <template #default="scope">
            {{ (scope.row.dish.price * scope.row.quantity).toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>

      <div v-if="!cartStore.items.length" style="text-align: center; color: #999; margin: 20px">
        购物车为空，请先添加商品
      </div>

      <div style="text-align: right; margin-top: 20px">
        <span>总计: ¥{{ cartStore.totalPrice.toFixed(2) }}</span>
      </div>

      <template #footer>
        <el-button @click="cartDialogVisible = false">关闭</el-button>
        <el-button @click="clearCart">清空购物车</el-button>
        <el-button type="primary" @click="goToCheckout">去结算</el-button>
      </template>
    </el-dialog>
    <AppFooter />
  </div>
</template>

  
  <script setup>
import { useCartStore } from '@/stores/cartStore'
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import { useRouter } from 'vue-router'
import { ShoppingCart } from '@element-plus/icons-vue'

const cartStore = useCartStore()
const router = useRouter()
// const cartDialogVisible = ref(false);

const clearCart = () => {
  cartStore.clearCart()
}

// 动态导入本地图片
const luImage = new URL('@/assets/malaxiaolongxia.jpg', import.meta.url).href
const qingzhengDazhaxieImage = new URL('@/assets/qingzhengdazhaxie.jpg', import.meta.url).href
const jinpaiKaoyaImage = new URL('@/assets/jinpaikaoya.jpg', import.meta.url).href
const haixianpinpanImage = new URL('@/assets/haixianpinpan.jpg', import.meta.url).href
const xianglaxieImage = new URL('@/assets/xianglaxie.jpg', import.meta.url).href
const huoyanniupaiImage = new URL('@/assets/huoyanniupai.jpg', import.meta.url).href
const baozhilaofanImage = new URL('@/assets/baozhilaofan.jpg', import.meta.url).href
const futiaoqiangImage = new URL('@/assets/futiaoqiang.jpg', import.meta.url).href
const heisonglupisaImage = new URL('@/assets/heisonglupisa.jpg', import.meta.url).href
const zhishijulongxiaImage = new URL('@/assets/zhishijulongxia.jpg', import.meta.url).href
const xiangjianeganImage = new URL('@/assets/xiangjianegan.jpg', import.meta.url).href
const cishenpinpanImage = new URL('@/assets/cishenpinpan.jpg', import.meta.url).href

// 初始爆款菜品数据
const dishes = [
  {
    id: 1,
    name: '麻辣小龙虾',
    description: '新鲜小龙虾，麻辣鲜香，回味无穷',
    price: 128,
    originalPrice: 158,
    discount: 8.1,
    image: luImage, // 使用动态导入的图片路径
    rating: 4.8,
    soldCount: 352,
    isNew: true,
    recommendation: '每日鲜活小龙虾，秘制调料，麻辣过瘾',
  },
  {
    id: 2,
    name: '清蒸大闸蟹',
    description: '鲜嫩蟹肉，原汁原味，膏肥黄满',
    price: 158,
    originalPrice: 198,
    discount: 8.0,
    image: qingzhengDazhaxieImage,
    rating: 4.7,
    soldCount: 287,
    isNew: false,
    recommendation: '正宗阳澄湖大闸蟹，清蒸保留原汁原味',
  },
  {
    id: 3,
    name: '金牌烤鸭',
    description: '皮脆肉嫩，传统工艺，香酥可口',
    price: 98,
    originalPrice: 128,
    discount: 7.7,
    image: jinpaiKaoyaImage,
    rating: 4.9,
    soldCount: 412,
    isNew: false,
    recommendation: '48小时排酸工艺,果木炭火烤制,皮脆肉香',
  },
  {
    id: 4,
    name: '海鲜拼盘',
    description: '多样化海鲜，新鲜送达，满足不同口味',
    price: 198,
    originalPrice: 258,
    discount: 7.7,
    image: haixianpinpanImage,
    rating: 4.6,
    soldCount: 198,
    isNew: true,
    recommendation: '当日捕捞进口海鲜，包含三文鱼、扇贝、龙虾等',
  },
  {
    id: 5,
    name: '香辣蟹',
    description: '蟹肉鲜甜，辣味浓郁，香辣过瘾',
    price: 138,
    originalPrice: 168,
    discount: 8.2,
    image: xianglaxieImage,
    rating: 4.5,
    soldCount: 223,
    isNew: false,
    recommendation: '秘制香辣酱料，螃蟹现杀现做，入味十足',
  },
  {
    id: 6,
    name: '火焰牛排',
    description: '现场火焰表演，视觉与味觉的双重享受',
    price: 158,
    originalPrice: 188,
    discount: 8.4,
    image: huoyanniupaiImage,
    rating: 4.8,
    soldCount: 176,
    isNew: true,
    recommendation: '澳洲谷饲牛排，现场烹饪表演，肉质鲜嫩多汁',
  },
  {
    id: 7,
    name: '鲍汁捞饭',
    description: '鲍汁浓郁，米饭香软，营养丰富',
    price: 88,
    originalPrice: 108,
    discount: 8.1,
    image: baozhilaofanImage,
    rating: 4.6,
    soldCount: 305,
    isNew: false,
    recommendation: '12小时熬制鲍鱼汁,浇在五常大米上,营养美味',
  },
  {
    id: 8,
    name: '佛跳墙',
    description: '传统名菜，多种珍贵食材，营养丰富',
    price: 298,
    originalPrice: 398,
    discount: 7.5,
    image: futiaoqiangImage,
    rating: 4.9,
    soldCount: 142,
    isNew: false,
    recommendation: '海参、鲍鱼、花胶等20多种食材炖制,汤浓味美',
  },
  {
    id: 9,
    name: '黑松露披萨',
    description: '进口黑松露，芝士浓郁，薄底香脆',
    price: 78,
    originalPrice: 98,
    discount: 8.0,
    image: heisonglupisaImage,
    rating: 4.4,
    soldCount: 189,
    isNew: true,
    recommendation: '意大利进口黑松露，手拍饼底，现烤现做',
  },
  {
    id: 10,
    name: '芝士焗龙虾',
    description: '波士顿龙虾，浓郁芝士，口感丰富',
    price: 198,
    originalPrice: 258,
    discount: 7.7,
    image: zhishijulongxiaImage,
    rating: 4.7,
    soldCount: 134,
    isNew: false,
    recommendation: '新鲜波士顿龙虾，进口车打芝士焗烤，奶香浓郁',
  },
  {
    id: 11,
    name: '香煎鹅肝',
    description: '法式风味，入口即化，搭配特制酱汁',
    price: 128,
    originalPrice: 158,
    discount: 8.1,
    image: xiangjianeganImage,
    rating: 4.6,
    soldCount: 167,
    isNew: true,
    recommendation: '法国露杰鹅肝，香煎外焦里嫩，搭配特制蓝莓酱',
  },
  {
    id: 12,
    name: '刺身拼盘',
    description: '精选优质鱼生，新鲜直达，三文鱼厚切',
    price: 168,
    originalPrice: 198,
    discount: 8.5,
    image: cishenpinpanImage,
    rating: 4.7,
    soldCount: 208,
    isNew: false,
    recommendation: '挪威三文鱼、北海道甜虾、蓝鳍金枪鱼等高级鱼生',
  },
]

// 当前活跃菜单
const activeMenu = ref('hot')

// 处理菜单变化
const handleMenuChange = (menu) => {
  activeMenu.value = menu
}

// 爆款菜品列表
const hotDishes = ref([])

// 随机选择爆款菜品
const selectHotDishes = () => {
  const randomDishes = [...dishes]
  // 随机排序
  for (let i = randomDishes.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[randomDishes[i], randomDishes[j]] = [randomDishes[j], randomDishes[i]]
  }
  // 取前8个作为爆款
  hotDishes.value = randomDishes.slice(0, 8)

  // 为部分菜品添加折扣标签
  hotDishes.value.forEach((dish) => {
    if (!dish.discount) {
      const discounts = [7.5, 8.0, 8.5, 8.8, 9.0]
      dish.discount = discounts[Math.floor(Math.random() * discounts.length)]
      dish.originalPrice = Math.round(dish.price / (dish.discount / 10))
    }
  })
}

// 换一批爆款菜品
const refreshHotDishes = () => {
  selectHotDishes()
  ElMessage.success('已刷新爆款菜品')
}

// 加入购物车
// Hot.vue
const addToCart = (dish) => {
  console.log('调用 addToCart 方法')
  cartStore.addToCart(dish)
}

// 菜品详情相关
const dialogVisible = ref(false)
const selectedDish = ref({})

// 显示菜品详情
const showDishDetail = (dish) => {
  selectedDish.value = dish
  dialogVisible.value = true
}

// 收藏菜品
const likeDish = (dish) => {
  dish.isLiked = !dish.isLiked
  ElMessage({
    message: dish.isLiked ? `已收藏 ${dish.name}` : `已取消收藏 ${dish.name}`,
    type: dish.isLiked ? 'success' : 'info',
  })
}

// 购物车弹窗相关
const cartDialogVisible = ref(false)

// 前往购物车
const goToCart = () => {
  cartDialogVisible.value = true
}

// 去结算
const goToCheckout = () => {
  cartDialogVisible.value = false
  router.push('/order')
}
// 初始化
onMounted(() => {
  selectHotDishes()
})
</script>
  
  <style scoped>
.common-layout {
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;
}
.common-layout-main {
  flex: 1;
  background-color: #f8f9fa;
  padding: 20px;
}

.hot-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eaeaea;
}

.hot-title {
  color: #e74c3c;
  font-size: 28px;
  margin: 0;
}

.hot-promotion {
  margin-bottom: 25px;
  font-size: 16px;
}
.highlight {
  font-weight: bold;
  color: #e74c3c;
}

.hot-dishes-container {
  margin-top: 20px;
}

.hot-dish-card {
  margin-bottom: 20px;
  transition: all 0.3s;
  border-radius: 12px;
  position: relative;
}
.hot-dish-card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
  transform: translateY(-5px);
}

.hot-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 2;
  display: flex;
  gap: 8px;
}

.hot-dish-image {
  width: 100%;
  height: 200px;
  border-radius: 8px;
  object-fit: cover;
  margin-bottom: 15px;
}

.hot-dish-info {
  padding: 0 5px;
}

.dish-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.dish-description {
  font-size: 14px;
  color: #666;
  height: 40px;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2; /* 添加标准属性 */
  -webkit-box-orient: vertical;
  box-orient: vertical; /* 可选：增加兼容性 */
  overflow: hidden;
}

.dish-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.dish-rating {
  line-height: 1;
}

.sold-count {
  font-size: 13px;
  color: #999;
}

.dish-price-info {
  margin-top: 15px;
}

.current-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
  margin-right: 10px;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  margin-right: 10px;
}

.discount {
  font-size: 14px;
  color: #52c41a;
  font-weight: bold;
}

.hot-dish-action {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
}

.add-btn {
  font-weight: bold;
}

.liked {
  background-color: #ffecf5;
  color: #f50a75;
}

.dish-detail-container {
  display: flex;
  gap: 30px;
}

.detail-image {
  width: 300px;
  height: 300px;
  border-radius: 12px;
}

.dish-detail-info {
  flex: 1;
}

.detail-rating {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.rating-value {
  font-size: 20px;
  color: #f39c12;
  font-weight: bold;
  margin: 0 10px 0 15px;
}

.sold-count {
  font-size: 16px;
  color: #555;
}

.detail-description {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 25px;
}

.detail-price {
  display: flex;
  align-items: center;
  margin-bottom: 25px;
  gap: 15px;
}

.detail-price .current-price {
  font-size: 28px;
}

.detail-price .original-price {
  font-size: 18px;
}

.detail-recomend {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #e74c3c;
}

.detail-recomend h4 {
  color: #e74c3c;
  margin-bottom: 10px;
}

.detail-recomend p {
  color: #555;
  line-height: 1.6;
}

.cart-floating {
  position: fixed;
  bottom: 100px;
  right: 40px;
  z-index: 1000;
}

.cart-btn {
  width: 60px;
  height: 60px;
  font-size: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.cart-badge :deep(.el-badge__content) {
  font-size: 14px;
  height: 22px;
  line-height: 22px;
  padding: 0 6px;
  top: 8px;
  right: 8px;
  border: 2px solid #fff;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #999;
  background: #f5f5f5;
}

.dish-price-info {
  margin-top: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.current-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  opacity: 0.8;
}

.hot-dish-action {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  gap: 10px;
}

.add-btn,
.el-button[icon='Star'] {
  border-radius: 6px;
  transition: all 0.3s ease;
}

.hover-effect:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.liked {
  background-color: #ffecf5;
  color: #f50a75;
  border-color: #f50a75;
}
</style>
  
