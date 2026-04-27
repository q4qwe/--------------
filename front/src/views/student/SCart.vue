<template>
  <div class="student-cart-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><ShoppingCart /></el-icon>
          购物车
        </h1>
      </div>

      <!-- 购物车内容 -->
      <div class="cart-content">
        <!-- 购物车为空 -->
        <div v-if="cartItems.length === 0" class="empty-cart">
          <div class="empty-icon">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <h2>购物车是空的</h2>
          <p>快去添加喜欢的美食吧！</p>
          <el-button type="primary" @click="goToHome">
            去首页
          </el-button>
        </div>

        <!-- 购物车列表 -->
        <div v-else class="cart-list">
          <!-- 购物车项 -->
          <div class="cart-items">
            <div v-for="item in cartItems" :key="item.id" class="cart-item">
              <div class="item-info">
                <div class="item-image">
                  <img :src="item.image" :alt="item.name" />
                </div>
                <div class="item-details">
                  <h3 class="item-name">{{ item.name }}</h3>
                  <div class="item-desc">{{ item.description }}</div>
                  <div class="item-price">
                    <span class="price">￥{{ item.price.toFixed(2) }}</span>
                    <span v-if="item.originalPrice" class="original-price">
                      ￥{{ item.originalPrice.toFixed(2) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- 数量控制 -->
              <div class="item-quantity">
                <div class="quantity-control">
                  <button class="quantity-btn" @click="decreaseQuantity(item.id)" :disabled="item.quantity <= 1">
                    <el-icon><Minus /></el-icon>
                  </button>
                  <input type="number" v-model.number="item.quantity" min="1" class="quantity-input" />
                  <button class="quantity-btn" @click="increaseQuantity(item.id)">
                    <el-icon><Plus /></el-icon>
                  </button>
                </div>
              </div>

              <!-- 小计和操作 -->
              <div class="item-total">
                <div class="total-price">￥{{ (item.price * item.quantity).toFixed(2) }}</div>
                <button class="delete-btn" @click="removeItem(item.id)">
                  <el-icon><Delete /></el-icon>
                  删除
                </button>
              </div>
            </div>
          </div>

          <!-- 结算区域 -->
          <div class="checkout-section">
            <div class="cart-summary">
              <div class="summary-row">
                <span>商品总价</span>
                <span class="price">￥{{ totalPrice.toFixed(2) }}</span>
              </div>
              <div class="summary-row">
                <span>配送费</span>
                <span class="price">￥{{ deliveryFee.toFixed(2) }}</span>
              </div>
              <div class="summary-row total">
                <span>合计</span>
                <span class="total-price">￥{{ (totalPrice + deliveryFee).toFixed(2) }}</span>
              </div>
            </div>

            <!-- 收货地址 -->
            <div class="address-section">
              <h3>收货地址</h3>
              <div class="address-item" @click="selectAddress">
                <div class="address-info">
                  <div class="address-name">{{ selectedAddress.name }} {{ selectedAddress.phone }}</div>
                  <div class="address-detail">{{ selectedAddress.address }}</div>
                </div>
                <el-icon class="address-arrow">
                  <ArrowRight />
                </el-icon>
              </div>
            </div>

            <!-- 结算按钮 -->
            <div class="checkout-actions">
              <button class="clear-btn" @click="clearCart">
                <el-icon><Delete /></el-icon>
                清空购物车
              </button>
              <button class="checkout-btn" @click="checkout">
                立即结算
                <span class="checkout-price">￥{{ (totalPrice + deliveryFee).toFixed(2) }}</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ShoppingCart, Plus, Minus, Delete, 
  ArrowRight, HomeFilled 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartItems, updateCartItem, removeCartItem, clearCart as clearCartApi } from '@/api/cart/cart-api'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

const router = useRouter()

// 购物车数据
const cartItems = ref([])
const loading = ref(false)

// 配送费
const deliveryFee = ref(5.00)

// 选中的地址
const selectedAddress = ref({
  name: '张三',
  phone: '138****8888',
  address: '学生宿舍1号楼301室'
})

// 加载购物车数据
const loadCartItems = async () => {
  loading.value = true
  try {
    const res = await getCartItems()
    if (res.data) {
      cartItems.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

// 计算总价
const totalPrice = computed(() => {
  return cartItems.value.reduce((total, item) => {
    return total + (item.price * item.quantity)
  }, 0)
})

// 增加数量
const increaseQuantity = async (id) => {
  const item = cartItems.value.find(item => item.id === id)
  if (item) {
    item.quantity++
    try {
      await updateCartItem(id, item.quantity)
      ElMessage.success('数量已增加')
    } catch (error) {
      item.quantity--
      ElMessage.error('更新数量失败')
    }
  }
}

// 减少数量
const decreaseQuantity = async (id) => {
  const item = cartItems.value.find(item => item.id === id)
  if (item && item.quantity > 1) {
    item.quantity--
    try {
      await updateCartItem(id, item.quantity)
      ElMessage.success('数量已减少')
    } catch (error) {
      item.quantity++
      ElMessage.error('更新数量失败')
    }
  }
}

// 移除商品
const removeItem = async (id) => {
  ElMessageBox.confirm('确定要删除这个商品吗？', '删除商品', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await removeCartItem(id)
      cartItems.value = cartItems.value.filter(item => item.id !== id)
      ElMessage.success('商品已删除')
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 清空购物车
const clearCart = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.info('购物车已经是空的了')
    return
  }

  ElMessageBox.confirm('确定要清空购物车吗？', '清空购物车', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await clearCartApi()
      cartItems.value = []
      ElMessage.success('购物车已清空')
    } catch (error) {
      ElMessage.error('清空失败')
    }
  }).catch(() => {
    // 取消清空
  })
}

// 选择地址
const selectAddress = () => {
  ElMessage.info('跳转到地址选择页面')
  // 实际应跳转到地址管理页面
}

// 结算
const checkout = () => {
  ElMessage.success('结算成功！跳转到订单确认页面')
  // 实际应跳转到订单确认页面
  router.push('/student/order/confirm')
}

// 去首页
const goToHome = () => {
  router.push('/student/home')
}

// 初始化
onMounted(() => {
  loadCartItems()
})
</script>

<style scoped>
.student-cart-page {
  min-height: 100vh;
  background: url('@/assets/banner.jpg') no-repeat center center fixed;
  background-size: cover;
}

.main-content {
  padding: 20px;
  background-color: rgba(245, 247, 250, 0.9);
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

.cart-content {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 空购物车 */
.empty-cart {
  text-align: center;
  padding: 60px 0;
}

.empty-icon {
  font-size: 80px;
  color: #e6a23c;
  margin-bottom: 20px;
}

.empty-cart h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.empty-cart p {
  margin: 0 0 30px 0;
  color: #909399;
  font-size: 16px;
}

/* 购物车列表 */
.cart-list {
  display: flex;
  gap: 30px;
}

@media (max-width: 768px) {
  .cart-list {
    flex-direction: column;
  }
}

/* 购物车项 */
.cart-items {
  flex: 1;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.cart-item:hover {
  background-color: #f8f9fa;
}

.item-info {
  flex: 1;
  display: flex;
  gap: 15px;
  align-items: center;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-details {
  flex: 1;
}

.item-name {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.item-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  font-size: 14px;
  color: #909399;
  text-decoration: line-through;
}

/* 数量控制 */
.item-quantity {
  width: 120px;
  flex-shrink: 0;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 10px;
  justify-content: center;
}

.quantity-btn {
  width: 32px;
  height: 32px;
  border: 1px solid #dcdfe6;
  background-color: white;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.quantity-btn:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.quantity-btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.quantity-input {
  width: 50px;
  height: 32px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  outline: none;
  transition: all 0.3s ease;
}

.quantity-input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 小计和操作 */
.item-total {
  width: 150px;
  text-align: right;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.total-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.delete-btn {
  background-color: transparent;
  border: none;
  color: #f56c6c;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  padding: 5px 10px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background-color: rgba(245, 108, 108, 0.1);
}

/* 结算区域 */
.checkout-section {
  width: 350px;
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  height: fit-content;
  position: sticky;
  top: 20px;
}

@media (max-width: 768px) {
  .checkout-section {
    width: 100%;
    position: static;
  }
}

/* 购物车摘要 */
.cart-summary {
  margin-bottom: 20px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  font-size: 16px;
}

.summary-row.total {
  font-weight: 600;
  padding-top: 15px;
  border-top: 2px solid #e6a23c;
  margin-top: 15px;
}

.total-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: 600;
}

/* 收货地址 */
.address-section {
  margin-bottom: 20px;
}

.address-section h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #303133;
}

.address-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: white;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
}

.address-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.address-info {
  flex: 1;
}

.address-name {
  font-weight: 600;
  margin-bottom: 5px;
  color: #303133;
}

.address-detail {
  color: #606266;
  font-size: 14px;
  line-height: 1.4;
}

.address-arrow {
  color: #909399;
  font-size: 16px;
}

/* 结算按钮 */
.checkout-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.clear-btn {
  background-color: white;
  border: 1px solid #dcdfe6;
  color: #606266;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 16px;
  transition: all 0.3s ease;
}

.clear-btn:hover {
  color: #f56c6c;
  border-color: #fbc4c4;
  background-color: rgba(245, 108, 108, 0.1);
}

.checkout-btn {
  background-color: #e6a23c;
  color: white;
  border: none;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.3s ease;
}

.checkout-btn:hover {
  background-color: #cf922a;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.4);
}

.checkout-price {
  font-size: 20px;
}
</style>