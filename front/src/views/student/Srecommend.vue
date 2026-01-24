<!-- 推荐页面 -->
 <template>
    <div class="common-layout"> 
      <AppHeader/>
      <el-main class="common-layout-main">
        <div class="wheel-app">
          <div class="container">
            <header>
              <h1>美食大转盘</h1>
              <p class="subtitle">点击旋转，让美味意外来临</p>
            </header>
            
            <div class="main-content">
              <div class="wheel-container">
                <div class="pointer">
                  <div class="pointer-inner"></div>
                  <div class="pointer-tip">今日之选</div>
                </div>
                <div class="wheel" :style="{ transform: `rotate(${rotation}deg)` }">
                  <div 
                    v-for="(cuisine, index) in cuisines" 
                    :key="index"
                    class="wheel-segment" 
                    :style="{
                      transform: `rotate(${index * (360/cuisines.length)}deg)`,
                      background: cuisine.color
                    }"
                  >
                    <div class="segment-content">
                      <div class="segment-name">{{ cuisine.name }}</div>
                      <div class="segment-icon">{{ cuisine.icon }}</div>
                    </div>
                  </div>
                  <div class="wheel-center"></div>
                </div>
                
                <div class="actions">
                  <button 
                    class="spin-btn" 
                    @click="spinWheel" 
                    :disabled="isSpinning"
                  >
                    <span>{{ isSpinning ? '旋转中...' : '开始旋转' }}</span>
                  </button>
                </div>
              </div>
              
              <div class="result-container">
                <div class="result-header">
                  <i class="result-icon">🍽️</i>
                  今日美味
                </div>
                <div class="result-content">
                  <div v-if="selectedCuisine" class="cuisine-result">
                    <div class="cuisine-header">
                      <div class="cuisine-name">{{ selectedCuisine.name }}</div>
                      <div class="cuisine-tag">{{ selectedCuisine.tag }}</div>
                    </div>
                    <p class="cuisine-desc">{{ selectedCuisine.description }}</p>
                    
                    <h3>特色菜品：</h3>
                    <div class="dishes">
                      <div 
                        v-for="(dish, idx) in selectedCuisine.dishes" 
                        :key="idx" 
                        class="dish-card"
                      >
                        <div class="dish-name">{{ dish.name }}</div>
                        <div class="dish-desc">{{ dish.description }}</div>
                        <div class="dish-icon">{{ dish.icon }}</div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="placeholder">
                    <i>🍜</i>
                    <p>转盘还未旋转，美食尚待发现...</p>
                  </div>
                </div>
                
                <div class="history">
                  <div class="history-title">
                    <i>📜</i> 历史选择
                  </div>
                  <div class="history-items">
                    <div 
                      v-for="(item, index) in history" 
                      :key="index" 
                      class="history-item"
                    >
                      <span class="item-index">{{ index+1 }}.</span> {{ item }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-main>
    <AppFooter/>
    </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 转盘相关状态
const rotation = ref(0);
const isSpinning = ref(false);
const selectedIndex = ref(-1);
const history = ref([]);
        
const cuisines = ref([
  { 
    name: '鲁菜', 
    description: '鲁菜是中国八大菜系之首，起源于山东，以咸鲜为主，注重火候，讲究原料质地优良，注重原汁原味。',
    tag: '经典中原味',
    color: 'linear-gradient(145deg, #a5d6a7, #81c784)',
    icon: '🍲',
    dishes: [
      { name: '九转大肠', description: '肥而不腻，色泽红亮', icon: '🥓' },
      { name: '葱烧海参', description: '海参软糯，葱香浓郁', icon: '🦪' },
      { name: '糖醋鲤鱼', description: '外焦里嫩，甜酸可口', icon: '🐟' }
    ]
  },
  { 
    name: '川菜', 
    description: '川菜以麻辣鲜香著称，调味多变，菜式多样，别具一格的烹调方法和浓郁的地方风味。',
    tag: '巴蜀麻辣味',
    color: 'linear-gradient(145deg, #c8e6c9, #a5d6a7)',
    icon: '🌶️',
    dishes: [
      { name: '麻婆豆腐', description: '麻、辣、烫、香、酥、嫩', icon: '🧈' },
      { name: '水煮鱼', description: '鱼肉鲜嫩，麻辣过瘾', icon: '🌶️' },
      { name: '宫保鸡丁', description: '麻辣带甜，鲜香细嫩', icon: '🍗' }
    ]
  },
  { 
    name: '粤菜', 
    description: '粤菜源自广东，用料丰富，选料精细，技艺精良，清而不淡，鲜而不俗，嫩而不生，油而不腻。',
    tag: '岭南精致味',
    color: 'linear-gradient(145deg, #e8f5e9, #c8e6c9)',
    icon: '🍤',
    dishes: [
      { name: '白切鸡', description: '原汁原味，皮爽肉滑', icon: '🍗' },
      { name: '烧鹅', description: '外皮酥脆，肉质鲜美', icon: '🦆' },
      { name: '虾饺', description: '皮薄馅大，鲜美多汁', icon: '🦐' }
    ]
  },
  { 
    name: '江苏菜', 
    description: '江苏菜以南京、淮扬菜为代表，注重鲜活，选料严谨，刀工精细，尤重火候。',
    tag: '江南细腻味',
    color: 'linear-gradient(145deg, #81c784, #66bb6a)',
    icon: '🍖',
    dishes: [
      { name: '狮子头', description: '鲜香可口，松软不腻', icon: '🥣' },
      { name: '盐水鸭', description: '皮白肉嫩，香鲜味美', icon: '🦆' },
      { name: '松鼠桂鱼', description: '形如松鼠，酸甜可口', icon: '🐠' }
    ]
  },
  { 
    name: '闽菜', 
    description: '闽菜以福州菜为代表，以烹制山珍海味而著称，色味清鲜，口味偏甜、酸、淡，尤其讲究调汤。',
    tag: '闽越鲜海味',
    color: 'linear-gradient(145deg, #66bb6a, #43a047)',
    icon: '🐟',
    dishes: [
      { name: '佛跳墙', description: '海味荟萃，汤浓鲜美', icon: '🍲' },
      { name: '海蛎煎', description: '香气扑鼻，酥嫩可口', icon: '🦪' },
      { name: '七星鱼丸', description: '鲜香弹牙，味美汤清', icon: '🍡' }
    ]
  },
  { 
    name: '浙江菜', 
    description: '浙江菜以杭州菜为代表，制作精细，变化多端，口味清鲜爽脆，突出主料本色。',
    tag: '江南诗意味',
    color: 'linear-gradient(145deg, #a5d6a7, #81c784)',
    icon: '🍃',
    dishes: [
      { name: '东坡肉', description: '肥而不腻，色泽红亮', icon: '🥩' },
      { name: '西湖醋鱼', description: '酸甜适口，鱼肉嫩美', icon: '🐟' },
      { name: '龙井虾仁', description: '茶香浓郁，虾仁滑嫩', icon: '🍤' }
    ]
  },
  { 
    name: '湘菜', 
    description: '湘菜以酸辣、香辣突出，油重色浓，以煨、炖、腊、蒸、炒诸法见称，重口味、重油色。',
    tag: '湖湘火辣味',
    color: 'linear-gradient(145deg, #c8e6c9, #a5d6a7)',
    icon: '🌶️',
    dishes: [
      { name: '剁椒鱼头', description: '鲜辣适口，鱼肉细嫩', icon: '🐟' },
      { name: '腊味合蒸', description: '腊香浓郁，咸甜适口', icon: '🥓' },
      { name: '东安子鸡', description: '酸辣爽口，鲜香软嫩', icon: '🍗' }
    ]
  },
  { 
    name: '徽菜', 
    description: '徽菜以烹饪山珍野味著称，选料严谨，注重火功，重色重油，有"三重"之称——重油、重色、重火功。',
    tag: '皖南古韵味',
    color: 'linear-gradient(145deg, #81c784, #66bb6a)',
    icon: '🏔️',
    dishes: [
      { name: '臭鳜鱼', description: '闻臭吃香，肉质鲜嫩', icon: '🐟' },
      { name: '徽州毛豆腐', description: '外皮微皱，内质鲜香', icon: '🧈' },
      { name: '黄山炖鸽', description: '原汁原味，汤清味醇', icon: '🐦' }
    ]
  }
]);
        
const selectedCuisine = computed(() => {
  return selectedIndex.value >= 0 ? cuisines.value[selectedIndex.value] : null;
});
        
const spinWheel = () => {
  if (isSpinning.value) return;
  
  isSpinning.value = true;
  const segments = cuisines.value.length;
  const extraRotation = 5; // 保证多转几圈
  const randomSegment = Math.floor(Math.random() * segments);
  const degreesPerSegment = 360 / segments;
  
  // 计算最终旋转角度（360度*圈数 + 随机段角度 + 指针调整）
  const newRotation = extraRotation * 360 + (randomSegment * degreesPerSegment);
  
  rotation.value += newRotation;
  selectedIndex.value = (segments - 1 - Math.floor((randomSegment + 1) % segments)) % segments;
  
  setTimeout(() => {
    isSpinning.value = false;
    // 添加到历史记录
    if (selectedCuisine.value) {
      history.value.unshift(selectedCuisine.value.name);
      if (history.value.length > 5) {
        history.value.pop();
      }
    }
  }, 4100); // 匹配动画时长
};
</script>

<style scoped>
/* 整体布局 */
.common-layout {
  height: 100%;
  width: 100%;
  background-color: #fcfaf5;
}
.common-layout-header {
  height: 50px;
  background-color: #fcfaf5;
  color: white;
}
.common-layout-main {
  flex: 1;
  background-image: url('@/assets/banner.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
  color: #333;
  padding: 20px;
  position: relative;
}
/* 转盘应用整体样式 */
.wheel-app * {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.wheel-app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: #333;
  min-height: 100%;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
}

/* 标题区域 */
header {
  text-align: center;
  padding: 20px 0 30px;
  position: relative;
}

h1 {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 16px;
  color: #666;
  margin-top: -1px;
}

/* 主内容区域 */
.main-content {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 30px;
  margin-top: 20px;
}

/* 转盘容器 */
.wheel-container {
  width: 460px;
  position: relative;
  margin-bottom: 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.wheel {
  width: 380px;
  height: 380px;
  border-radius: 50%;
  position: relative;
  background: #f5f5f5;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: transform 4s cubic-bezier(0.17, 0.67, 0.22, 0.99);
  margin: 0 auto;
}

/* 指针样式 */
.pointer {
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 20;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.pointer-inner {
  width: 0;
  height: 0;
  border-left: 12px solid transparent;
  border-right: 12px solid transparent;
  border-bottom: 20px solid #4caf50;
  position: relative;
}

.pointer-tip {
  background: #4caf50;
  color: white;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 12px;
  margin-top: 5px;
}

/* 转盘中心点 */
.wheel-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: #4caf50;
  border-radius: 50%;
  border: 4px solid #fff;
  z-index: 10;
}

/* 转盘扇区 */
.wheel-segment {
  position: absolute;
  width: 50%;
  height: 50%;
  transform-origin: bottom right;
  left: 0;
  top: 0;
  clip-path: polygon(100% 0, 0% 100%, 100% 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding-bottom: 40px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.segment-content {
  transform: rotate(22.5deg);
  width: 60%;
  text-align: center;
  padding-top: 35px;
  padding-left: 35px;
}

.segment-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 4px;
  text-shadow: 0 1px 1px rgba(255, 255, 255, 0.7);
  color: #fff;
}

.segment-icon {
  font-size: 16px;
  margin-top: 5px;
  text-shadow: 0 1px 1px rgba(0, 0, 0, 0.2);
  color: #fff;
}

/* 按钮区域 */
.actions {
  text-align: center;
  margin-top: 25px;
  width: 100%;
}

.spin-btn {
  background: #4caf50;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 12px 40px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(76, 175, 80, 0.3);
}

.spin-btn:hover {
  background: #43a047;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(76, 175, 80, 0.4);
}

.spin-btn:disabled {
  background: #a5d6a7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 结果容器 */
.result-container {
  flex: 1;
  min-width: 300px;
  max-width: 500px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.result-header {
  font-size: 20px;
  color: #333;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.result-content {
  padding: 15px;
  border-radius: 10px;
  background: #f9f9f9;
  min-height: 300px;
  position: relative;
}

.cuisine-result {
  text-align: left;
}

.cuisine-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
}

.cuisine-name {
  font-size: 24px;
  color: #333;
  margin: 0;
  font-weight: 600;
}

.cuisine-tag {
  background: #4caf50;
  color: white;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.cuisine-desc {
  font-size: 14px;
  line-height: 1.6;
  color: #666;
  margin: 0 auto 20px;
}

.dishes {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

.dish-card {
  background: white;
  border-radius: 8px;
  padding: 12px;
  width: 140px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border: 1px solid #e0e0e0;
  position: relative;
  text-align: left;
}

.dish-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 4px;
  color: #333;
}

.dish-desc {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

.dish-icon {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 16px;
  color: rgba(76, 175, 80, 0.3);
}

.placeholder {
  font-size: 16px;
  color: #888;
  padding: 40px 0;
  text-align: center;
}

.placeholder i {
  font-size: 32px;
  display: block;
  margin-bottom: 8px;
  color: #4caf50;
}

/* 历史记录 */
.history {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
}

.history-title {
  font-size: 16px;
  margin-bottom: 10px;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.history-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 150px;
  overflow-y: auto;
  padding: 0 10px;
}

.history-item {
  background: #f0f7f0;
  padding: 8px 15px;
  border-radius: 6px;
  font-size: 14px;
  color: #388e3c;
  text-align: left;
}

.history-item .item-index {
  font-weight: bold;
  margin-right: 8px;
  color: #388e3c;
}

/* 响应式设计 */
@media (max-width: 1000px) {
  .main-content {
    flex-direction: column;
    align-items: center;
    gap: 30px;
  }
  
  .wheel-container, .result-container {
    width: 100%;
    max-width: 500px;
  }
  
  .wheel {
    width: 320px;
    height: 320px;
  }
  
  .segment-name {
    font-size: 13px;
  }
}

@media (max-width: 600px) {
  .wheel {
    width: 280px;
    height: 280px;
  }
  
  h1 {
    font-size: 22px;
  }
  
  .segment-name {
    font-size: 12px;
  }
  
  .spin-btn {
    padding: 10px 30px;
    font-size: 14px;
  }
  
  .dishes {
    gap: 10px;
  }
  
  .dish-card {
    width: 120px;
  }
}

@media (max-width: 400px) {
  .wheel {
    width: 240px;
    height: 240px;
  }
  
  .result-container {
    padding: 15px;
  }
}
</style>