<!-- 商品列表页面 -->
<template>
  <div class="product-list">
    <AppHeader/>
    <el-main class="main-content">
      <div class="container">
        <h1 class="page-title">商品列表</h1>
        
        <!-- 搜索和筛选 -->
        <div class="search-filter">
          <el-input
            v-model="searchQuery"
            placeholder="搜索商品"
            prefix-icon="el-icon-search"
            class="search-input"
            @keyup.enter="fetchProducts"
          />
          <el-select
            v-model="categoryId"
            placeholder="选择分类"
            class="category-select"
            @change="fetchProducts"
          >
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
          </el-select>
        </div>
        
        <!-- 商品列表 -->
        <div class="product-grid" v-if="!loading">
          <el-card
            v-for="product in products"
            :key="product.id"
            class="product-card"
            :body-style="{ padding: '15px' }"
          >
            <div class="product-image">
              <img :src="product.coverImage || '/src/assets/campus-food1.png'" alt="商品图片" />
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description }}</p>
              <div class="product-price">¥{{ product.currentPrice.toFixed(2) }}</div>
              <div class="product-actions">
                <el-button type="primary" size="small" @click="addToCart(product)">
                  <el-icon><ShoppingCart /></el-icon> 加入购物车
                </el-button>
                <el-button size="small" @click="viewDetails(product)">
                  <el-icon><View /></el-icon> 查看详情
                </el-button>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 加载中 -->
        <div class="loading" v-if="loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>加载中...</span>
        </div>
        
        <!-- 无数据 -->
        <div class="empty" v-if="!loading && products.length === 0">
          <el-empty description="暂无商品" />
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="!loading && products.length > 0">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-main>
    
    <!-- AI小助手 -->
    <div class="ai-assistant" @click="toggleAssistant">
      <el-icon class="ai-icon"><ChatLineRound /></el-icon>
    </div>
    
    <!-- AI助手对话框 -->
    <el-drawer
      v-model="assistantVisible"
      title="AI智能助手"
      direction="rtl"
      size="30%"
    >
      <div class="ai-chat">
        <div class="chat-messages">
          <div
            v-for="(message, index) in chatMessages"
            :key="index"
            :class="['message', message.type === 'user' ? 'user-message' : 'ai-message']"
          >
            <div class="message-content">{{ message.content }}</div>
          </div>
        </div>
        <div class="chat-input">
          <el-input
            v-model="aiInput"
            placeholder="输入您的问题..."
            @keyup.enter="sendMessage"
            clearable
          />
          <el-button type="primary" @click="sendMessage">发送</el-button>
        </div>
      </div>
    </el-drawer>
    
    <AppFooter/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { request } from '@/api/common-api';
import AppHeader from '@/components/common/AppHeader.vue';
import AppFooter from '@/components/common/AppFooter.vue';
import { ShoppingCart, View, Loading, ChatLineRound } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

// 商品相关数据
const products = ref([]);
const loading = ref(false);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const searchQuery = ref('');
const categoryId = ref(0);
const categories = ref([]);

// AI小助手相关数据
const assistantVisible = ref(false);
const aiInput = ref('');
const chatMessages = ref([
  { type: 'ai', content: '你好！我是校园智慧餐饮平台的AI助手，有什么可以帮助你的吗？' }
]);

// 切换AI助手显示
const toggleAssistant = () => {
  assistantVisible.value = !assistantVisible.value;
};

// 发送消息给AI
const sendMessage = () => {
  if (!aiInput.value.trim()) return;
  
  // 添加用户消息
  chatMessages.value.push({ type: 'user', content: aiInput.value });
  
  // 模拟AI响应
  setTimeout(() => {
    let response = '';
    const input = aiInput.value.toLowerCase();
    
    if (input.includes('推荐') || input.includes('好吃')) {
      response = '根据你的喜好，我推荐你尝试我们的招牌菜品：红烧肉、宫保鸡丁和鱼香肉丝。';
    } else if (input.includes('价格') || input.includes('优惠')) {
      response = '我们现在有满30减5的优惠活动，还有多种优惠券可以领取哦！';
    } else if (input.includes('营业时间') || input.includes('什么时候开门')) {
      response = '我们的营业时间是周一至周日 8:00-22:00，欢迎随时光临！';
    } else if (input.includes('商品') || input.includes('菜品')) {
      response = `当前共有${products.value.length}个商品可供选择，你可以通过分类筛选或搜索来找到你喜欢的菜品。`;
    } else if (input.includes('帮助') || input.includes('功能')) {
      response = '我可以帮你推荐菜品、查询优惠活动、了解营业时间等信息，你有什么具体问题可以随时问我。';
    } else {
      response = '感谢你的咨询，我会尽快为你解答！如果你有关于菜品、订单或活动的问题，都可以问我哦。';
    }
    
    chatMessages.value.push({ type: 'ai', content: response });
  }, 1000);
  
  aiInput.value = '';
};

// 获取商品列表
const fetchProducts = async () => {
  loading.value = true;
  try {
    let url = '/product/hot';
    if (categoryId.value > 0) {
      url = `/product/category/${categoryId.value}`;
    }
    
    const response = await request({
      url,
      method: 'GET',
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    });
    
    products.value = response.data.records || [];
    total.value = response.data.total || 0;
  } catch (error) {
    console.error('获取商品失败:', error);
    ElMessage.error('获取商品失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await request({
      url: '/category',
      method: 'GET'
    });
    categories.value = response.data || [];
  } catch (error) {
    console.error('获取分类失败:', error);
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  fetchProducts();
};

const handleCurrentChange = (current) => {
  pageNum.value = current;
  fetchProducts();
};

// 加入购物车
const addToCart = (product) => {
  // 这里可以调用购物车API
  ElMessage.success('已加入购物车');
};

// 查看详情
const viewDetails = (product) => {
  // 这里可以跳转到商品详情页
  console.log('查看商品详情:', product.id);
};

// 页面加载时获取数据
onMounted(() => {
  fetchCategories();
  fetchProducts();
});
</script>

<style scoped>
.product-list {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-content {
  padding: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #333;
  text-align: center;
}

.search-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 300px;
}

.category-select {
  width: 200px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.product-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.product-image {
  height: 200px;
  overflow: hidden;
  margin-bottom: 15px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.product-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  line-height: 1.4;
  height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 20px;
  font-weight: 600;
  color: #ff4d4f;
  margin-bottom: 15px;
}

.product-actions {
  display: flex;
  gap: 10px;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
  font-size: 16px;
  color: #666;
}

.loading .el-icon {
  margin-right: 10px;
  font-size: 20px;
}

.empty {
  padding: 50px 0;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* AI助手样式 */
.ai-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  z-index: 1000;
  border: 3px solid white;
}

.ai-assistant:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4);
}

.ai-icon {
  font-size: 24px;
  color: white;
}

.ai-chat {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.message {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 18px;
  word-wrap: break-word;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.user-message {
  align-self: flex-end;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-message {
  align-self: flex-start;
  background: #f8f9fa;
  color: #333;
  border-bottom-left-radius: 4px;
  border: 1px solid #e0e0e0;
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-top: 1px solid #e0e0e0;
  margin-top: 10px;
}

.chat-input .el-input {
  flex: 1;
}
</style>