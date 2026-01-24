<!-- 分类页面 -->
 <template>
  <div class="common-layout">
    <AppHeader />
    <el-main class="common-layout-main">
      <el-container>
        <el-aside width="600px" class="common-layout-aside">
          <el-col :span="12">
            <h5 class="mb-2">顾客，请点单！</h5>
            <el-menu
              default-active="2"
              class="el-menu-vertical-demo"
            >
              <el-sub-menu index="1">
                <template #title>
                  <el-icon><location /></el-icon>
                  <span>常乐小菜单</span>
                </template>
                <el-sub-menu index="1-1">
                  <template #title>中国八大菜系</template>
                  <el-menu-item 
                    v-for="cuisine in cuisines" 
                    :key="cuisine.id"
                    @click="selectCuisine(cuisine.id)"
                  >
                    {{ cuisine.name }}
                  </el-menu-item>
                </el-sub-menu>
              </el-sub-menu>
            </el-menu>
          </el-col>
        </el-aside>
        <el-container class="right-container">
          <el-main class="cuisine-main">
            <!-- 显示选中的菜系详情 -->
            <div v-if="currentCuisine" class="cuisine-details">
              <h2>{{ currentCuisine.name }}</h2>
              <p>{{ currentCuisine.description }}</p>
              
              <el-divider />
              
              <h3>特色菜品</h3>
              <div class="dishes-container">
                <div 
                  v-for="(dish, index) in currentCuisine.dishes" 
                  :key="index" 
                  class="dish-item"
                >
                  <div class="dish-info">
                    <strong>{{ dish.name }}</strong>
                    <p class="dish-desc">{{ dish.description }}</p>
                    <div class="dish-price">
                      ¥{{ dish.price }}
                      <el-button 
                        type="success" 
                        size="small" 
                        class="add-btn"
                        @click="addToCart(dish)"
                      >
                        +点菜
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              
       <!-- 在 .cuisine-details 内部 -->
<div v-if="currentCuisine" class="cuisine-card">
  <div class="cuisine-image">
    <img :src="currentCuisine.image" alt="菜系图片" />
  </div>
  <div class="cuisine-content">
    <h2>{{ currentCuisine.name }}</h2>
    <p>“齐带山海，膏壤千里（《史记·货殖列传》）。</p>
  </div>
</div>
            </div>
            
            <!-- 默认显示 -->
            <div v-else class="default-content">
              <el-empty description="请选择左侧菜单查看菜系详情" />
            </div>
          </el-main>
        </el-container>
      </el-container>
    </el-main>
    
    <!-- 购物车图标 -->
    <div class="cart-icon-container">
      <el-badge :value="totalQuantity" class="cart-badge" v-if="totalQuantity > 0">
        <el-button 
          type="danger" 
          circle 
          class="cart-icon"
          @click="showCartModal = true"
        >
          <el-icon size="24"><ShoppingCart /></el-icon>
        </el-button>
      </el-badge>
      <el-button 
        v-else
        type="danger" 
        circle 
        class="cart-icon"
        @click="showCartModal = true"
      >
        <el-icon size="24"><ShoppingCart /></el-icon>
      </el-button>
    </div>
    
    <AppFooter />
    
    <!-- 购物车模态框 -->
    <el-dialog
      v-model="showCartModal"
      title="您的点菜单"
      width="600px"
      center
      destroy-on-close
    >
      <div class="modal-cart-content">
        <div v-if="cart.length === 0" class="empty-cart">
          <el-empty description="您的点菜单空空如也" />
          <p>请选择菜品加入购物车</p>
        </div>
        
        <div v-else>
          <div 
            v-for="(item, index) in cart" 
            :key="index" 
            class="cart-item-modal"
          >
            <div class="cart-item-info">
              <span class="item-name">{{ item.dish.name }}</span>
              <span class="item-price">¥{{ item.dish.price }}</span>
            </div>
            <div class="cart-item-actions">
              <el-button 
                size="small" 
                :icon="Minus" 
                @click="decreaseQuantity(index)"
                :disabled="item.quantity <= 1"
              />
              <span class="item-quantity">{{ item.quantity }}</span>
              <el-button 
                size="small" 
                :icon="Plus" 
                @click="increaseQuantity(index)"
              />
              <el-button 
                type="danger" 
                size="small" 
                :icon="Delete"
                @click="removeFromCart(index)"
              />
            </div>
          </div>
          
          <div class="cart-summary">
            <div class="total-info">
              <span>小计:</span>
              <span>¥{{ subtotal }}</span>
            </div>
            <div class="total-info">
              <span>服务费(10%):</span>
              <span>¥{{ serviceFee }}</span>
            </div>
            <div class="total-info total-amount">
              <strong>合计:</strong>
              <strong>¥{{ total }}</strong>
            </div>
          </div>
          
          <div class="cart-actions-modal">
            <el-button 
              type="danger" 
              size="large"
              @click="clearCart"
              :disabled="cart.length === 0"
            >
              清空
            </el-button>
            <el-button 
              type="success" 
              size="large" 
              @click="submitOrder"
              :disabled="cart.length === 0"
            >
              提交订单 (¥{{ total }})
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { 
  Location, 
  Plus, 
  Minus, 
  Delete, 
  ShoppingCart 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import lu from '@/assets/lu.png'
import chuan from '@/assets/chuan.png'
import yue from '@/assets/yue.jpg'
import jiangsu from '@/assets/jiangsu.png'
import min from '@/assets/min.png'
import zhejiang from '@/assets/zhejiang.png'
import xiang from '@/assets/xiang.png'
import hui from '@/assets/hui.png'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 菜系数据（每个菜系20个菜品）
const cuisines = ref([
  { 
    id: 1, 
    name: '鲁菜',
    description: '鲁菜又称山东菜，是中国八大菜系之首，起源于山东齐鲁风味。',
    dishes: [
      { name: '九转大肠', description: '大肠经过特殊处理，口感软糯，味道醇厚', price: 78 },
      { name: '葱烧海参', description: '采用上等海参与山东大葱烹制，营养丰富', price: 168 },
      { name: '糖醋鲤鱼', description: '鱼身炸至金黄，淋上糖醋汁，外酥里嫩', price: 98 },
      { name: '油爆双脆', description: '鸭胗和猪肚脆嫩爽口，火候恰到好处', price: 88 },
      { name: '糟熘鱼片', description: '鱼肉滑嫩，糟香浓郁，色白如玉', price: 76 },
      { name: '德州扒鸡', description: '五香脱骨，肉嫩味纯，鲜美无比', price: 68 },
      { name: '布袋鸡', description: '整鸡脱骨，内填八宝，形如布袋', price: 128 },
      { name: '烩乌鱼蛋', description: '汤色清亮，乌鱼蛋滑嫩，酸辣开胃', price: 98 },
      { name: '锅塌豆腐', description: '豆腐软嫩，芡汁明亮，咸鲜适口', price: 48 },
      { name: '奶汤蒲菜', description: '乳白奶汤配鲜嫩蒲菜，清香可口', price: 58 },
      { name: '拔丝地瓜', description: '地瓜金黄，糖丝绵长，香甜酥脆', price: 38 },
      { name: '爆炒腰花', description: '腰花脆嫩，咸鲜微酸，刀工精致', price: 68 },
      { name: '芫爆里脊', description: '里脊嫩滑，芫荽清香，色味俱佳', price: 78 },
      { name: '四喜丸子', description: '四粒大肉丸，象征福禄寿喜', price: 88 },
      { name: '黄焖鸡块', description: '鸡块酥烂，汤汁浓郁，咸香醇厚', price: 68 },
      { name: '醋椒鱼', description: '鱼肉鲜嫩，酸辣开胃，汤清味美', price: 98 },
      { name: '酱爆鸡丁', description: '鸡丁滑嫩，酱香浓郁，味浓不腻', price: 58 },
      { name: '蜜汁梨球', description: '梨子切块裹粉炸制，淋上蜜汁', price: 42 },
      { name: '海参泡饭', description: '上汤海参配米饭，鲜香浓郁', price: 108 },
      { name: '清蒸加吉鱼', description: '鱼肉细嫩，原汁原味，清淡鲜美', price: 118 }
    ],
    image: lu
  },
  {
    id: 2,
    name: '川菜',
    description: '川菜以麻辣著称，讲究百菜百味，一菜一格，源于四川地区。',
    dishes: [
      { name: '麻婆豆腐', description: '豆腐嫩滑，麻、辣、烫、香、酥、嫩、鲜、活', price: 38 },
      { name: '水煮鱼', description: '鱼肉鲜嫩，麻辣鲜香，汤汁浓郁', price: 88 },
      { name: '宫保鸡丁', description: '鸡肉鲜嫩，花生香脆，微辣中带甜酸', price: 48 },
      { name: '回锅肉', description: '肥而不腻，色泽红亮，蒜苗香味浓郁', price: 56 },
      { name: '鱼香肉丝', description: '酸甜微辣，色香味俱佳，鱼香扑鼻', price: 46 },
      { name: '辣子鸡', description: '鸡肉干香，麻辣浓郁，满盘辣椒红亮', price: 62 },
      { name: '毛血旺', description: '麻辣鲜香，内容丰富，包括毛肚、血旺等', price: 78 },
      { name: '夫妻肺片', description: '牛舌、牛肚等切片，麻辣鲜香，片薄入味', price: 52 },
      { name: '蒜泥白肉', description: '五花肉薄片，蒜泥酱汁，肥而不腻', price: 48 },
      { name: '口水鸡', description: '鸡肉细嫩，麻辣爽口，红油香浓', price: 54 },
      { name: '红油抄手', description: '馅料鲜美，红油浓郁，辣中带甜', price: 32 },
      { name: '酸菜鱼', description: '鱼肉鲜嫩，酸菜爽脆，汤酸鲜辣', price: 76 },
      { name: '担担面', description: '面条劲道，臊子鲜香，麻辣适口', price: 28 },
      { name: '川北凉粉', description: '凉粉滑嫩，红油鲜亮，辣中带香', price: 22 },
      { name: '干煸肥肠', description: '肥肠干香，麻辣可口，嚼劲十足', price: 68 },
      { name: '开水白菜', description: '清汤澄澈，白菜鲜嫩，看似平淡回味悠长', price: 58 },
      { name: '泡椒凤爪', description: '鸡爪脆爽，泡椒味浓，酸辣开胃', price: 36 },
      { name: '椒麻鸡', description: '鸡肉细嫩，椒麻味浓，清香爽口', price: 58 },
      { name: '蚂蚁上树', description: '粉丝Q弹，肉末酥香，麻辣适口', price: 42 },
      { name: '干煸四季豆', description: '四季豆干香，肉末提鲜，微辣爽口', price: 38 }
    ],
    image: chuan
  },
  {
    id: 3,
    name: '粤菜',
    description: '粤菜注重质和味，口味清淡，力求清中鲜、淡中求美。',
    dishes: [
      { name: '白切鸡', description: '皮爽肉滑，原汁原味，鲜美可口', price: 68 },
      { name: '煲仔饭', description: '饭粒饱满，锅巴香脆，配料丰富', price: 58 },
      { name: '蜜汁叉烧', description: '肉质软嫩，肥而不腻，色泽鲜明', price: 52 },
      { name: '烧鹅', description: '皮脆肉嫩，香气四溢，佐梅子酱更佳', price: 88 },
      { name: '虾饺', description: '澄面薄皮，鲜虾满溢，水晶通透', price: 38 },
      { name: '肠粉', description: '米浆蒸制，内馅多样，软滑鲜美', price: 28 },
      { name: '云吞面', description: '竹升面爽弹，云吞鲜美，汤底清澈', price: 36 },
      { name: '豉汁蒸排骨', description: '排骨滑嫩，豆豉香浓，芋头入味', price: 56 },
      { name: '老火靓汤', description: '文火慢炖，汤鲜味美，营养丰富', price: 48 },
      { name: '萝卜牛杂', description: '牛杂软烂，萝卜清甜，秘制汤底', price: 46 },
      { name: '蚝油生菜', description: '生菜翠绿，蚝油鲜美，简单美味', price: 26 },
      { name: '清蒸石斑鱼', description: '鱼肉细嫩，火候精准，原汁原味', price: 168 },
      { name: '炒牛河', description: '干炒牛河，牛肉滑嫩，河粉干香', price: 46 },
      { name: '盐焗鸡', description: '鸡皮金黄，肉质细嫩，咸香入味', price: 72 },
      { name: '豉油鸡', description: '鸡肉滑嫩，豉油鲜甜，色香味全', price: 66 },
      { name: '菠萝咕咾肉', description: '外酥里嫩，酸甜适口，菠萝清香', price: 58 },
      { name: '清蒸螃蟹', description: '蟹肉鲜甜，原汁原味，保留本真', price: 188 },
      { name: '瑶柱扒时蔬', description: '时令蔬菜，瑶柱提鲜，健康美味', price: 58 },
      { name: '脆皮烧肉', description: '皮脆肉嫩，层次分明，肥而不腻', price: 76 },
      { name: '马蹄糕', description: '清爽弹牙，马蹄清甜，粤式点心', price: 28 }
    ],
    image: yue
  },
  {
    id: 4,
    name: '江苏菜',
    description: '江苏菜讲究选料严谨，注重火候，追求本味，清鲜平和。',
    dishes: [
      { name: '狮子头', description: '肉质鲜嫩，入口即化，汤汁醇厚', price: 58 },
      { name: '盐水鸭', description: '皮白肉嫩，肥而不腻，咸鲜适口', price: 48 },
      { name: '松鼠桂鱼', description: '外脆里嫩，甜酸适口，形态逼真', price: 118 },
      { name: '煮干丝', description: '刀工精细，汤浓味鲜，清爽不腻', price: 48 },
      { name: '蟹粉狮子头', description: '狮子头中加入蟹粉，鲜上加鲜', price: 78 },
      { name: '大煮干丝', description: '干丝细如发丝，汤头醇厚鲜美', price: 46 },
      { name: '水晶肴肉', description: '肉冻透明，瘦肉酥香，蘸醋更佳', price: 52 },
      { name: '金陵烤鸭', description: '皮脆肉嫩，汁水丰富，甜咸适口', price: 78 },
      { name: '无锡酱排骨', description: '酱香浓郁，肉质酥软，甜中带咸', price: 58 },
      { name: '清炖鸡孚', description: '汤清味美，鸡肉滑嫩，鲜香四溢', price: 68 },
      { name: '炖生敲', description: '鳝鱼炖煮，肉质松软，味道浓厚', price: 76 },
      { name: '鸭血粉丝汤', description: '鸭血滑嫩，粉丝爽滑，汤鲜味美', price: 36 },
      { name: '梁溪脆鳝', description: '鳝鱼酥脆，酱汁香甜，佐酒佳品', price: 68 },
      { name: '扬州炒饭', description: '饭粒分开，配料丰富，色香味全', price: 38 },
      { name: '三套鸭', description: '家鸭套野鸭套菜鸽，三味融合', price: 138 },
      { name: '文思豆腐', description: '豆腐细如发丝，汤鲜味美', price: 42 },
      { name: '蜜汁火方', description: '火腿切片，蜜汁调味，甜咸适口', price: 88 },
      { name: '软兜长鱼', description: '鳝鱼嫩滑，汤汁鲜美，滋味浓郁', price: 68 },
      { name: '虾仁锅巴', description: '锅巴酥脆，虾仁鲜嫩，浇汁滋滋响', price: 58 },
      { name: '八宝鸭', description: '整鸭脱骨，内填八宝馅料，香味浓郁', price: 128 }
    ],
    image:jiangsu
  },
  {
    id: 5,
    name: '闽菜',
    description: '闽菜以烹制山珍海味著称，注重刀工，口味清鲜。',
    dishes: [
      { name: '佛跳墙', description: '料多味美，香浓醇厚，营养丰富', price: 198 },
      { name: '荔枝肉', description: '肉似荔枝，造型美观，酸甜可口', price: 68 },
      { name: '厦门沙茶面', description: '汤头浓郁，面条筋道，配料丰富', price: 38 },
      { name: '海蛎煎', description: '海蛎鲜嫩，鸡蛋香酥，闽南特色', price: 46 },
      { name: '红糟鱼', description: '鱼肉浸入红糟，酒香浓郁，色泽诱人', price: 58 },
      { name: '太平燕', description: '鸭蛋肉燕，寓意吉祥，汤鲜味美', price: 48 },
      { name: '八宝红鲟饭', description: '红鲟鲜美，糯米香糯，配料丰富', price: 118 },
      { name: '福州鱼丸', description: '鱼肉外皮，猪肉内馅，汤清味鲜', price: 36 },
      { name: '土笋冻', description: '海星虫熬煮成冻，清凉爽口', price: 42 },
      { name: '醉排骨', description: '排骨炸后浸泡料汁，酸甜爽口', price: 56 },
      { name: '面线糊', description: '细面线浓汤，加料丰富，闽南早餐', price: 26 },
      { name: '蚵仔汤', description: '蚵仔鲜嫩，汤清味美，鲜甜可口', price: 46 },
      { name: '爆炒双脆', description: '海蜇皮和猪腰爆炒，爽脆可口', price: 62 },
      { name: '南煎肝', description: '猪肝嫩滑，酱汁浓香，咸甜适口', price: 58 },
      { name: '闽生果', description: '花生酥脆，咸甜味美，下酒小菜', price: 28 },
      { name: '蛏溜羹', description: '蛏肉鲜嫩，滑羹爽口，鲜味十足', price: 58 },
      { name: '西施舌', description: '贝肉嫩滑，汤清味鲜，形似舌状', price: 92 },
      { name: '淡糟香螺片', description: '螺片脆嫩，红糟提香，滋味独特', price: 86 },
      { name: '鸡茸鱼唇', description: '鱼唇软糯，鸡茸鲜美，汤味浓醇', price: 108 },
      { name: '炸糟鳗', description: '海鳗裹糟炸制，外酥里嫩，酒香扑鼻', price: 88 }
    ],
    image: min
  },
  {
    id: 6,
    name: '浙江菜',
    description: '浙江菜制作精细，注重原料鲜嫩，清秀雅丽。',
    dishes: [
      { name: '东坡肉', description: '色泽红亮，酥烂不腻，味醇汁浓', price: 78 },
      { name: '龙井虾仁', description: '虾仁滑嫩，茶香四溢，清新淡雅', price: 88 },
      { name: '西湖醋鱼', description: '鱼肉鲜嫩，酸甜适口，略带蟹味', price: 78 },
      { name: '叫化鸡', description: '泥烤整鸡，肉质酥烂，香气扑鼻', price: 98 },
      { name: '宋嫂鱼羹', description: '鱼羹滑嫩，酸香爽口，鲜美无比', price: 58 },
      { name: '干菜焖肉', description: '肉香酥烂，梅菜浓香，油而不腻', price: 68 },
      { name: '蜜汁火方', description: '火腿切片，蜜汁浸透，甜咸诱人', price: 88 },
      { name: '糟烩鞭笋', description: '笋片脆嫩，糟香四溢，清爽可口', price: 48 },
      { name: '雪菜大汤黄鱼', description: '黄鱼鲜美，雪菜提味，汤白味浓', price: 108 },
      { name: '荷叶粉蒸肉', description: '肉香软糯，荷叶清香，口感丰富', price: 66 },
      { name: '油焖春笋', description: '春笋鲜嫩，酱香浓郁，季节美味', price: 42 },
      { name: '三丝敲鱼', description: '鱼肉敲成薄片，配三丝汤鲜味美', price: 62 },
      { name: '蒜子鳝片', description: '鳝片鲜嫩，蒜香浓郁，浓油赤酱', price: 78 },
      { name: '杭州酱鸭', description: '鸭肉酱香，油润不腻，佐酒佳品', price: 76 },
      { name: '薄片火腿', description: '火腿薄片，肉质细腻，咸香适口', price: 88 },
      { name: '宁式鳝糊', description: '鳝鱼细滑，酱色红亮，咸鲜带甜', price: 68 },
      { name: '芙蓉鱼片', description: '鱼片滑嫩似芙蓉，洁白细腻', price: 72 },
      { name: '虾爆鳝背', description: '虾仁鲜嫩，鳝背香脆，调味独特', price: 88 },
      { name: '钱江肉丝', description: '肉丝滑嫩，配菜丰富，锅气十足', price: 56 },
      { name: '双味蝤蠓', description: '青蟹两吃，滋味丰富，鲜香并存', price: 158 }
    ],
    image: zhejiang
  },
  {
    id: 7,
    name: '湘菜',
    description: '湘菜注重酸辣鲜香，烹调方法多样，浓淡分明。',
    dishes: [
      { name: '剁椒鱼头', description: '鱼头鲜嫩，剁椒咸香，辣度适中', price: 98 },
      { name: '腊味合蒸', description: '腊味浓郁，咸香适口，风味独特', price: 68 },
      { name: '毛氏红烧肉', description: '色泽红亮，肥而不腻，咸甜适口', price: 68 },
      { name: '辣椒炒肉', description: '猪肉滑嫩，辣椒鲜辣，锅气十足', price: 48 },
      { name: '东安子鸡', description: '鸡肉嫩滑，酸辣适口，去骨烹制', price: 72 },
      { name: '永州血鸭', description: '鸭肉鲜嫩，鸭血香滑，滋味浓厚', price: 78 },
      { name: '麻辣子鸡', description: '鸡肉外酥里嫩，麻辣鲜香', price: 62 },
      { name: '湘西酸肉', description: '猪肉发酵，酸香可口，风味独特', price: 66 },
      { name: '豆豉辣椒蒸排骨', description: '排骨软烂，豆豉香浓，辣度适口', price: 62 },
      { name: '干锅牛蛙', description: '牛蛙鲜嫩，干锅味浓，麻辣鲜香', price: 78 },
      { name: '臭豆腐', description: '闻着臭吃着香，外焦里嫩', price: 28 },
      { name: '手撕包菜', description: '包菜爽脆，醋香微辣，家常下饭', price: 32 },
      { name: '小炒黄牛肉', description: '牛肉嫩滑，小米椒鲜辣，回味无穷', price: 68 },
      { name: '萝卜干炒腊肉', description: '腊肉咸香，萝卜干脆，下饭绝配', price: 58 },
      { name: '干锅肥肠', description: '肥肠韧劲十足，香辣过瘾', price: 68 },
      { name: '湘味臭桂鱼', description: '鱼肉蒜瓣状，闻臭食香，鲜美无比', price: 108 },
      { name: '酸辣鸡杂', description: '鸡杂脆嫩，酸辣爽口', price: 48 },
      { name: '酱板鸭', description: '鸭肉紧实，酱香浓郁，辣中带甜', price: 76 },
      { name: '口味蛇', description: '蛇段香辣，肉质细嫩', price: 158 },
      { name: '全家福', description: '十多种食材炖煮，味香浓厚', price: 98 }
    ],
    image: xiang
  },
  {
    id: 8,
    name: '徽菜',
    description: '徽菜擅长烧炖，重油重色重火工，保持原汁原味。',
    dishes: [
      { name: '毛豆腐', description: '外酥里嫩，口感独特，徽州传统', price: 38 },
      { name: '黄山炖鸽', description: '鸽肉鲜嫩，汤汁清纯，营养丰富', price: 98 },
      { name: '火腿炖甲鱼', description: '肉质鲜香，汤汁浓白，营养丰富', price: 188 },
      { name: '腌鲜鳜鱼', description: '鳜鱼轻微发酵，肉质鲜滑，臭味轻微', price: 118 },
      { name: '徽州一品锅', description: '层层叠叠，食材丰富，汤鲜味浓', price: 128 },
      { name: '虎皮毛豆腐', description: '豆腐表面长满白色菌丝，煎炸后虎皮状', price: 42 },
      { name: '清蒸石鸡', description: '石蛙肉质细嫩，清蒸保留原味', price: 138 },
      { name: '杨梅圆子', description: '肉丸配杨梅，色泽红亮，酸甜可口', price: 58 },
      { name: '香菇板栗', description: '板栗香甜，香菇鲜嫩，素菜佳品', price: 46 },
      { name: '刀板香', description: '咸肉蒸熟切片，香而不腻', price: 68 },
      { name: '臭鳜鱼粉', description: '臭鳜鱼加米粉，浓香入味，风味独特', price: 62 },
      { name: '腊香问政笋', description: '问政山笋脆嫩，腊肉提香，汤鲜味美', price: 58 },
      { name: '花菇石耳炖鸡', description: '花菇鲜香，石耳脆爽，鸡汤鲜美', price: 98 },
      { name: '中和汤', description: '冬笋、香菇、豆腐等炖煮，汤鲜味醇', price: 48 },
      { name: '双脆锅巴', description: '锅巴酥脆，双脆爽口，浇汁滋滋响', price: 52 },
      { name: '葛粉圆子', description: '葛粉外皮，内馅丰富，软糯Q弹', price: 38 },
      { name: '朱洪武豆腐', description: '豆腐炸制金黄，馅料丰富，外酥里嫩', price: 46 },
      { name: '金银蹄鸡', description: '火腿、猪蹄、鸡块同炖，香味交融', price: 128 },
      { name: '蛏干烧肉', description: '蛏干鲜香，五花肉酥烂，油而不腻', price: 78 },
      { name: '方腊鱼', description: '整鱼多味烹调，造型美观，滋味丰富', price: 168 }
    ],
    image: hui
  }
])

const currentCuisine = ref(null)
const cart = ref([]) // 购物车数组
const showCartModal = ref(false) // 控制购物车模态框显示

// 计算属性：购物车小计
const subtotal = computed(() => {
  return cart.value.reduce((sum, item) => {
    return sum + (item.dish.price * item.quantity)
  }, 0).toFixed(2)
})

// 计算属性：服务费(10%)
const serviceFee = computed(() => {
  return (subtotal.value * 0.1).toFixed(2)
})

// 计算属性：总金额
const total = computed(() => {
  return (parseFloat(subtotal.value) + parseFloat(serviceFee.value)).toFixed(2)
})

// 计算属性：购物车中商品总数量
const totalQuantity = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.quantity, 0)
})

// 选择菜系的方法
const selectCuisine = (id) => {
  currentCuisine.value = cuisines.value.find(cuisine => cuisine.id === id)
}

// 添加菜品到购物车
const addToCart = (dish) => {
  const existingItemIndex = cart.value.findIndex(item => item.dish.name === dish.name)
  
  if (existingItemIndex !== -1) {
    // 如果菜品已存在，增加数量
    cart.value[existingItemIndex].quantity++
    ElMessage({
      message: `已增加1份 ${dish.name}`,
      type: 'success',
      duration: 1000
    })
  } else {
    // 如果菜品不存在，添加到购物车
    cart.value.push({
      dish: dish,
      quantity: 1
    })
    ElMessage({
      message: `已添加 ${dish.name}`,
      type: 'success',
      duration: 1000
    })
  }
  
  // 自动弹出购物车（可自行决定是否启用）
  // showCartModal.value = true
}

// 增加菜品数量
const increaseQuantity = (index) => {
  cart.value[index].quantity++
}

// 减少菜品数量
const decreaseQuantity = (index) => {
  if (cart.value[index].quantity > 1) {
    cart.value[index].quantity--
  }
}

// 从购物车移除菜品
const removeFromCart = (index) => {
  cart.value.splice(index, 1)
  
  // 如果购物车空了，自动关闭弹窗
  if (cart.value.length === 0) {
    showCartModal.value = false
  }
}

// 清空购物车
const clearCart = () => {
  ElMessageBox.confirm(
    '确定要清空购物车吗？',
    '清空确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    cart.value = []
    ElMessage({
      type: 'success',
      message: '已清空购物车'
    })
  }).catch(() => {})
}

// 提交订单
const submitOrder = () => {
  const orderDetails = cart.value.map(item => 
    `${item.dish.name} × ${item.quantity} - ¥${(item.dish.price * item.quantity).toFixed(2)}`
  ).join('\n')
  
  ElMessageBox.confirm(
    `确认提交订单吗？\n\n订单明细:\n${orderDetails}\n\n小计: ¥${subtotal.value}\n服务费(10%): ¥${serviceFee.value}\n合计: ¥${total.value}`,
    '确认订单',
    {
      confirmButtonText: '确认支付',
      cancelButtonText: '再想想',
      type: 'success',
      customClass: 'order-confirm-dialog'
    }
  ).then(() => {
    ElMessage({
      type: 'success',
      message: `订单提交成功！总金额: ¥${total.value}`
    })
    
    // 清空购物车并关闭弹窗
    cart.value = []
    showCartModal.value = false
  }).catch(() => {})
}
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
  background-image: url('@/assets/banner.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
  color: #333;
  padding: 20px;
  position: relative;
}


.mb-2 {
  font-size: large;
  color: #a53e3e;
  text-align: center;
  margin-bottom: 20px;
}

.cuisine-details {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}
.cuisine-details h2 {
  color: #c00;
  margin-bottom: 15px;
}
.cuisine-details p {
  line-height: 1.6;
  margin-bottom: 20px;
}
.cuisine-details h3 {
  border-left: 4px solid #c00;
  padding-left: 10px;
  margin: 20px 0 15px;
}

.dishes-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 400px; /* 添加固定高度实现滚动效果 */
  overflow-y: auto; /* 垂直滚动 */
  padding-right: 8px;
  margin-bottom: 20px;
}

.dish-item {
  display: flex;
  padding: 12px;
  border-bottom: 1px solid #eee;
}
.dish-info {
  flex-grow: 1;
}
.dish-desc {
  margin: 5px 0;
  color: #666;
  font-size: 0.9em;
}
.dish-price {
  color: #d80000;
  font-size: 1.1em;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.add-btn {
  font-weight: bold;
}

.image-placeholder {
  height: 200px;
  background-color: #f9f9f9;
  border: 1px dashed #ddd;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  margin-top: 20px;
}

.default-content {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 8px;
}

/* 购物车图标样式 */
.cart-icon-container {
  position: fixed;
  bottom: 80px;
  right: 40px;
  z-index: 999;
}

.cart-icon {
  width: 60px;
  height: 60px;
  background-color: #d81e06;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  font-size: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.cart-icon:hover {
  transform: scale(1.1);
  background-color: #c71a05;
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

/* 模态框中购物车样式 */
.modal-cart-content {
  max-height: 60vh;
  overflow-y: auto;
  padding: 0 15px;
}

.cart-item-modal {
  padding: 15px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-name {
  font-weight: bold;
  font-size: 16px;
  flex: 1;
}

.item-price {
  color: #d80000;
  font-weight: bold;
  min-width: 70px;
  text-align: right;
}

.cart-item-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.item-quantity {
  min-width: 30px;
  text-align: center;
  font-weight: bold;
}

.cart-summary {
  margin-top: 25px;
  padding-top: 20px;
  border-top: 2px solid #f0f0f0;
}

.total-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 16px;
}

.total-amount {
  font-size: 18px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px dashed #e0e0e0;
}

.cart-actions-modal {
  display: flex;
  gap: 20px;
  margin-top: 30px;
  justify-content: center;
}

.cart-actions-modal .el-button {
  flex: 1;
  font-size: 16px;
  padding: 20px 0;
}
</style>

<style>
/* 全局对话框样式调整 */
.order-confirm-dialog {
  min-width: 500px;
}

.order-confirm-dialog .el-message-box__content {
  white-space: pre-wrap;
  font-family: monospace;
  line-height: 1.8;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
.cuisine-card {
  display: flex;
  align-items: center;
  gap: 20px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.cuisine-image {
  width: 200px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #eee;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cuisine-image img {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.cuisine-content h2 {
  margin-top: 0;
}
</style>