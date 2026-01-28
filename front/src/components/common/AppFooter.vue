<template>
  <!-- 首页底部：不仅是导航栏，还补充一些信息内容 -->
  <div class="footer-wrap">
    <!-- 首页额外信息 -->
    <div class="footer-extra" v-if="isHome">
      <div class="extra-left">
        <div class="extra-title">青衿膳荟 · 今日服务</div>
        <div class="extra-text">甄选餐品 / 热门爆款 / 搭配推荐 · 下单更省心</div>
      </div>
      <div class="extra-right">
        <div class="extra-item"><span class="k">营业时间</span><span class="v">10:00-22:00</span></div>
        <div class="extra-item"><span class="k">客服</span><span class="v">400-000-0000</span></div>
      </div>
    </div>

    <!-- 版权信息 -->
    <div class="copyright-section">
      <div class="copyright-container">
        <div class="copyright-left">
          <p>© 2023 青衿衿膳荟校园智慧餐饮平台 版权所有</p>
          <p>校园食品安全保障 | 学生营养健康管理 | 智慧餐饮解决方案</p>
        </div>
        <div class="copyright-right">
          <div class="links">
            <a href="#">关于我们</a>
            <a href="#">联系我们</a>
            <a href="#">隐私政策</a>
            <a href="#">用户协议</a>
            <a href="#">帮助中心</a>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部导航栏 -->
    <el-footer class="common-layout-footer">
      <el-row style="width: 100%;">
        <!-- 学生端导航 -->
        <template v-if="userRole === '学生'">
          <el-col :span="6" style="text-align: center;">
            <router-link to="/student/home">
              <el-icon><HomeFilled /></el-icon>
              <div>首页</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/student/order">
              <el-icon><Document /></el-icon>
              <div>订单</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/student/comment">
              <el-icon><ChatLineSquare /></el-icon>
              <div>评论</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/student/intake">
              <el-icon><DataAnalysis /></el-icon>
              <div>分析</div>
            </router-link>
          </el-col>
        </template>
        
        <!-- 商家端导航 -->
        <template v-else-if="userRole === '商家'">
          <el-col :span="6" style="text-align: center;">
            <router-link to="/merchant/home">
              <el-icon><HomeFilled /></el-icon>
              <div>首页</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/merchant/order">
              <el-icon><Document /></el-icon>
              <div>订单</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/merchant/dish">
              <el-icon><Goods /></el-icon>
              <div>菜品</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/merchant/data">
              <el-icon><DataAnalysis /></el-icon>
              <div>数据</div>
            </router-link>
          </el-col>
        </template>
        
        <!-- 管理员端导航 -->
        <template v-else-if="userRole === '管理员'">
          <el-col :span="6" style="text-align: center;">
            <router-link to="/admin/home">
              <el-icon><HomeFilled /></el-icon>
              <div>首页</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/admin/user">
              <el-icon><UserFilled /></el-icon>
              <div>用户</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/admin/merchant">
              <el-icon><Shop /></el-icon>
              <div>商家</div>
            </router-link>
          </el-col>
          <el-col :span="6" style="text-align: center;">
            <router-link to="/admin/activity">
              <el-icon><Promotion /></el-icon>
              <div>活动</div>
            </router-link>
          </el-col>
        </template>
      </el-row>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { HomeFilled, Document, ChatLineSquare, DataAnalysis, Goods, UserFilled, Shop, Promotion } from '@element-plus/icons-vue'

const route = useRoute()
const userRole = ref('学生')

// 从localStorage获取用户角色
const loadUserRole = () => {
  const role = localStorage.getItem('role')
  if (role) {
    userRole.value = role === 'student' ? '学生' : role === 'merchant' ? '商家' : '管理员'
  }
}

// 计算是否为首页
const isHome = computed(() => {
  if (userRole.value === '学生') {
    return route.path === '/student/home'
  } else if (userRole.value === '商家') {
    return route.path === '/merchant/home'
  } else if (userRole.value === '管理员') {
    return route.path === '/admin/home'
  }
  return false
})

// 初始化时加载用户角色
onMounted(() => {
  loadUserRole()
})
</script>

<style scoped>
/* 字体设置 */
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&display=swap');

.footer-wrap {
  width: 100%;
  background: #f8f9fa;
  margin-top: auto;
  font-family: '华文中宋', 'STZhongsong', 'SimSun', serif;
}

/* 底部额外信息样式 */
.footer-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 20px;
  background: rgba(252, 250, 245, 0.92);
  backdrop-filter: saturate(180%) blur(10px);
  border-top: 1px solid rgba(0,0,0,0.06);
  border-bottom: 1px solid rgba(0,0,0,0.04);
}

.extra-left {
  display: flex;
  flex-direction: column;
}

.extra-title {
  font-weight: 800;
  font-size: 14px;
  color: #2c3e50;
}

.extra-text {
  font-size: 12px;
  opacity: 0.85;
  margin-top: 4px;
  color: #5d6d7e;
}

.extra-right {
  display: grid;
  gap: 6px;
  text-align: right;
  font-size: 12px;
}

.extra-item .k {
  opacity: 0.75;
  margin-right: 8px;
  color: #5d6d7e;
}

.extra-item .v {
  font-weight: 600;
  color: #2c3e50;
}

/* 版权信息样式 */
.copyright-section {
  background: #2c3e50;
  color: white;
  padding: 20px 0;
}

.copyright-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.copyright-left p {
  margin: 4px 0;
  font-size: 12px;
  opacity: 0.8;
}

.copyright-left p:first-child {
  font-size: 13px;
  font-weight: 600;
  opacity: 0.9;
}

.copyright-right .links {
  display: flex;
  gap: 20px;
}

.copyright-right .links a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 12px;
  transition: color 0.3s ease;
}

.copyright-right .links a:hover {
  color: #f39c12;
}

/* 底部导航栏样式 */
.common-layout-footer .el-row {
  display: flex;
  align-items: center;
  height: 100%;
}

.common-layout-footer .el-col {
  color: white;
  font-size: 14px;
  padding: 8px 0;
}

.common-layout-footer {
  height: auto;
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  color: white;
  padding: 0;
}

.common-layout-footer a {
  color: white;
  text-decoration: none;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 0;
  transition: all 0.3s ease;
}

.common-layout-footer a:hover,
.common-layout-footer a.router-link-exact-active {
  color: #ffd700;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
}

.common-layout-footer a div {
  margin-top: 4px;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer-extra {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
  
  .extra-right {
    text-align: center;
  }
  
  .copyright-container {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .copyright-right .links {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .common-layout-footer .el-col {
    padding: 6px 0;
  }
  
  .common-layout-footer a div {
    font-size: 11px;
  }
}

@media (max-width: 576px) {
  .footer-extra {
    padding: 12px 16px;
  }
  
  .copyright-container {
    padding: 0 16px;
  }
  
  .copyright-right .links {
    gap: 12px;
  }
}
</style>