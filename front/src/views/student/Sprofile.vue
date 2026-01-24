<template>
  <div class="student-profile-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><User /></el-icon>
          个人中心
        </h1>
      </div>

      <!-- 个人信息卡片 -->
      <div class="profile-content">
        <!-- 左侧菜单 -->
        <div class="profile-sidebar">
          <el-menu
            :default-active="activeMenu"
            class="profile-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="info">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>账号安全</span>
            </el-menu-item>
            <el-menu-item index="wallet">
              <el-icon><Wallet /></el-icon>
              <span>我的钱包</span>
            </el-menu-item>
            <el-menu-item index="coupons">
              <el-icon><Ticket /></el-icon>
              <span>我的优惠券</span>
            </el-menu-item>
            <el-menu-item index="points">
              <el-icon><Star /></el-icon>
              <span>我的积分</span>
            </el-menu-item>
            <el-menu-item index="settings">
              <el-icon><Setting /></el-icon>
              <span>设置</span>
            </el-menu-item>
            <el-menu-item index="customerService">
              <el-icon><ChatDotRound /></el-icon>
              <span>客服中心</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 右侧内容 -->
        <div class="profile-main">
          <!-- 个人信息 -->
          <div v-if="activeMenu === 'info'" class="info-section">
            <h2 class="section-title">个人信息</h2>
            <div class="info-form">
              <el-form :model="userInfo" label-width="120px">
                <el-form-item label="头像">
                  <div class="avatar-uploader">
                    <el-upload
                      action="#"
                      :show-file-list="false"
                      :on-success="handleAvatarSuccess"
                      :before-upload="beforeAvatarUpload"
                    >
                      <img v-if="userInfo.avatar" :src="userInfo.avatar" class="avatar" />
                      <div v-else class="avatar-placeholder">
                        <el-icon><Plus /></el-icon>
                        <div class="placeholder-text">上传头像</div>
                      </div>
                    </el-upload>
                  </div>
                </el-form-item>

                <el-form-item label="姓名">
                  <el-input v-model="userInfo.name" placeholder="请输入姓名" />
                </el-form-item>

                <el-form-item label="学号">
                  <el-input v-model="userInfo.studentId" placeholder="请输入学号" disabled />
                </el-form-item>

                <el-form-item label="性别">
                  <el-select v-model="userInfo.gender" placeholder="请选择性别">
                    <el-option label="男" value="male" />
                    <el-option label="女" value="female" />
                  </el-select>
                </el-form-item>

                <el-form-item label="手机号">
                  <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
                </el-form-item>

                <el-form-item label="邮箱">
                  <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
                </el-form-item>

                <el-form-item label="学院">
                  <el-input v-model="userInfo.college" placeholder="请输入学院" />
                </el-form-item>

                <el-form-item label="专业">
                  <el-input v-model="userInfo.major" placeholder="请输入专业" />
                </el-form-item>

                <el-form-item label="班级">
                  <el-input v-model="userInfo.class" placeholder="请输入班级" />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" @click="saveUserInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>

          <!-- 账号安全 -->
          <div v-else-if="activeMenu === 'security'" class="security-section">
            <h2 class="section-title">账号安全</h2>
            <div class="security-list">
              <div class="security-item">
                <div class="security-info">
                  <div class="security-title">登录密码</div>
                  <div class="security-desc">用于登录账号的密码</div>
                </div>
                <el-button type="primary" size="small" @click="changePassword">修改密码</el-button>
              </div>

              <div class="security-item">
                <div class="security-info">
                  <div class="security-title">手机验证</div>
                  <div class="security-desc">{{ userInfo.phone }}</div>
                </div>
                <el-button type="primary" size="small" @click="bindPhone">更换手机</el-button>
              </div>

              <div class="security-item">
                <div class="security-info">
                  <div class="security-title">邮箱验证</div>
                  <div class="security-desc">{{ userInfo.email }}</div>
                </div>
                <el-button type="primary" size="small" @click="bindEmail">更换邮箱</el-button>
              </div>

              <div class="security-item">
                <div class="security-info">
                  <div class="security-title">支付密码</div>
                  <div class="security-desc">用于支付订单的密码</div>
                </div>
                <el-button type="primary" size="small" @click="setPayPassword">设置密码</el-button>
              </div>
            </div>
          </div>

          <!-- 我的钱包 -->
          <div v-else-if="activeMenu === 'wallet'" class="wallet-section">
            <h2 class="section-title">我的钱包</h2>
            <div class="wallet-balance">
              <div class="balance-card">
                <div class="balance-label">账户余额</div>
                <div class="balance-amount">￥{{ userInfo.balance.toFixed(2) }}</div>
                <div class="balance-actions">
                  <el-button type="primary" @click="recharge">充值</el-button>
                  <el-button @click="withdraw">提现</el-button>
                </div>
              </div>
            </div>

            <div class="transaction-history">
              <div class="transaction-header">
                <h3>交易记录</h3>
                <el-button type="text" @click="viewAllTransactions">查看全部</el-button>
              </div>
              <div class="transaction-list">
                <div v-for="item in transactions" :key="item.id" class="transaction-item">
                  <div class="transaction-info">
                    <div class="transaction-title">{{ item.title }}</div>
                    <div class="transaction-time">{{ item.time }}</div>
                  </div>
                  <div class="transaction-amount" :class="{ 'income': item.type === 'income', 'expense': item.type === 'expense' }">
                    {{ item.type === 'income' ? '+' : '-' }}￥{{ item.amount.toFixed(2) }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 我的优惠券 -->
          <div v-else-if="activeMenu === 'coupons'" class="coupons-section">
            <h2 class="section-title">我的优惠券</h2>
            <div class="coupon-tabs">
              <el-tabs v-model="activeCouponTab">
                <el-tab-pane label="未使用" name="unused">
                  <div v-if="unusedCoupons.length > 0" class="coupon-grid">
                    <div v-for="coupon in unusedCoupons" :key="coupon.id" class="coupon-item unused">
                      <div class="coupon-left">
                        <div class="coupon-amount">
                          <span class="amount-symbol">￥</span>
                          <span class="amount-number">{{ coupon.amount }}</span>
                        </div>
                        <div class="coupon-condition">满{{ coupon.minAmount }}元可用</div>
                      </div>
                      <div class="coupon-right">
                        <div class="coupon-title">{{ coupon.title }}</div>
                        <div class="coupon-expire">有效期至：{{ coupon.expireDate }}</div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="empty-coupons">
                    <el-empty description="暂无可用优惠券" />
                  </div>
                </el-tab-pane>

                <el-tab-pane label="已使用" name="used">
                  <div v-if="usedCoupons.length > 0" class="coupon-grid">
                    <div v-for="coupon in usedCoupons" :key="coupon.id" class="coupon-item used">
                      <div class="coupon-left">
                        <div class="coupon-amount">
                          <span class="amount-symbol">￥</span>
                          <span class="amount-number">{{ coupon.amount }}</span>
                        </div>
                        <div class="coupon-condition">满{{ coupon.minAmount }}元可用</div>
                      </div>
                      <div class="coupon-right">
                        <div class="coupon-title">{{ coupon.title }}</div>
                        <div class="coupon-expire">已使用</div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="empty-coupons">
                    <el-empty description="暂无已使用优惠券" />
                  </div>
                </el-tab-pane>

                <el-tab-pane label="已过期" name="expired">
                  <div v-if="expiredCoupons.length > 0" class="coupon-grid">
                    <div v-for="coupon in expiredCoupons" :key="coupon.id" class="coupon-item expired">
                      <div class="coupon-left">
                        <div class="coupon-amount">
                          <span class="amount-symbol">￥</span>
                          <span class="amount-number">{{ coupon.amount }}</span>
                        </div>
                        <div class="coupon-condition">满{{ coupon.minAmount }}元可用</div>
                      </div>
                      <div class="coupon-right">
                        <div class="coupon-title">{{ coupon.title }}</div>
                        <div class="coupon-expire">已过期</div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="empty-coupons">
                    <el-empty description="暂无已过期优惠券" />
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>
          </div>

          <!-- 我的积分 -->
          <div v-else-if="activeMenu === 'points'" class="points-section">
            <h2 class="section-title">我的积分</h2>
            <div class="points-card">
              <div class="points-info">
                <div class="points-amount">{{ userInfo.points }}</div>
                <div class="points-label">积分</div>
              </div>
              <div class="points-desc">积分可用于兑换优惠券和参与活动</div>
            </div>

            <div class="points-history">
              <div class="points-header">
                <h3>积分记录</h3>
                <el-button type="text" @click="viewAllPoints">查看全部</el-button>
              </div>
              <div class="points-list">
                <div v-for="item in pointsHistory" :key="item.id" class="points-item">
                  <div class="points-info">
                    <div class="points-title">{{ item.title }}</div>
                    <div class="points-time">{{ item.time }}</div>
                  </div>
                  <div class="points-change" :class="{ 'earned': item.change > 0, 'spent': item.change < 0 }">
                    {{ item.change > 0 ? '+' : '' }}{{ item.change }}积分
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 设置 -->
          <div v-else-if="activeMenu === 'settings'" class="settings-section">
            <h2 class="section-title">设置</h2>
            <div class="settings-list">
              <div class="settings-item">
                <div class="settings-info">
                  <div class="settings-title">消息通知</div>
                  <div class="settings-desc">管理消息通知设置</div>
                </div>
                <el-switch v-model="settings.notifications" />
              </div>

              <div class="settings-item">
                <div class="settings-info">
                  <div class="settings-title">隐私设置</div>
                  <div class="settings-desc">管理隐私相关设置</div>
                </div>
                <el-button type="text">进入</el-button>
              </div>

              <div class="settings-item">
                <div class="settings-info">
                  <div class="settings-title">清除缓存</div>
                  <div class="settings-desc">清除本地缓存数据</div>
                </div>
                <el-button type="text" @click="clearCache">清除</el-button>
              </div>

              <div class="settings-item">
                <div class="settings-info">
                  <div class="settings-title">关于我们</div>
                  <div class="settings-desc">了解更多关于我们的信息</div>
                </div>
                <el-button type="text">进入</el-button>
              </div>

              <div class="settings-item">
                <div class="settings-info">
                  <div class="settings-title">退出登录</div>
                  <div class="settings-desc">安全退出当前账号</div>
                </div>
                <el-button type="text" @click="logout" style="color: #f56c6c;">退出</el-button>
              </div>
            </div>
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
  User, Lock, Wallet, Ticket, Star, Setting, 
  Plus, Upload, ArrowRight, RefreshRight 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

const router = useRouter()

// 活跃菜单
const activeMenu = ref('info')

// 用户信息
const userInfo = ref({
  avatar: '',
  name: '张三',
  studentId: '2021001234',
  gender: 'male',
  phone: '138****8888',
  email: 'zhangsan@example.com',
  college: '计算机学院',
  major: '计算机科学与技术',
  class: '2021级1班',
  balance: 123.45,
  points: 580
})

// 优惠券标签
const activeCouponTab = ref('unused')

// 优惠券数据
const unusedCoupons = ref([
  { id: 1, title: '满20减5', amount: 5, minAmount: 20, expireDate: '2024-12-31' },
  { id: 2, title: '满30减10', amount: 10, minAmount: 30, expireDate: '2024-12-31' }
])

const usedCoupons = ref([
  { id: 3, title: '新用户立减15', amount: 15, minAmount: 20, expireDate: '2024-11-30' }
])

const expiredCoupons = ref([
  { id: 4, title: '满15减3', amount: 3, minAmount: 15, expireDate: '2024-10-31' }
])

// 交易记录
const transactions = ref([
  { id: 1, title: '充值', type: 'income', amount: 50.00, time: '2024-01-20 14:30' },
  { id: 2, title: '订单支付', type: 'expense', amount: 18.50, time: '2024-01-20 12:15' },
  { id: 3, title: '退款', type: 'income', amount: 15.00, time: '2024-01-19 16:45' },
  { id: 4, title: '订单支付', type: 'expense', amount: 22.00, time: '2024-01-19 12:30' }
])

// 积分记录
const pointsHistory = ref([
  { id: 1, title: '订单完成', change: 15, time: '2024-01-20 14:30' },
  { id: 2, title: '签到', change: 5, time: '2024-01-20 08:15' },
  { id: 3, title: '参与活动', change: 50, time: '2024-01-19 16:45' },
  { id: 4, title: '兑换优惠券', change: -100, time: '2024-01-18 14:20' }
])

// 设置
const settings = ref({
  notifications: true
})

// 菜单选择
const handleMenuSelect = (index) => {
  if (index === 'customerService') {
    router.push('/student/customer-service')
  } else {
    activeMenu.value = index
  }
}

// 处理头像上传成功
const handleAvatarSuccess = (res, file) => {
  userInfo.value.avatar = URL.createObjectURL(file.raw)
  ElMessage.success('头像上传成功')
}

// 上传头像前的校验
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('请上传图片文件')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
  }

  return isImage && isLt2M
}

// 保存用户信息
const saveUserInfo = () => {
  ElMessage.success('个人信息已更新')
}

// 修改密码
const changePassword = () => {
  ElMessage.info('跳转到修改密码页面')
}

// 更换手机
const bindPhone = () => {
  ElMessage.info('跳转到更换手机页面')
}

// 更换邮箱
const bindEmail = () => {
  ElMessage.info('跳转到更换邮箱页面')
}

// 设置支付密码
const setPayPassword = () => {
  ElMessage.info('跳转到设置支付密码页面')
}

// 充值
const recharge = () => {
  ElMessage.info('跳转到充值页面')
}

// 提现
const withdraw = () => {
  ElMessage.info('跳转到提现页面')
}

// 查看全部交易记录
const viewAllTransactions = () => {
  ElMessage.info('跳转到全部交易记录页面')
}

// 查看全部积分记录
const viewAllPoints = () => {
  ElMessage.info('跳转到全部积分记录页面')
}

// 清除缓存
const clearCache = () => {
  ElMessageBox.confirm('确定要清除缓存吗？', '清除缓存', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('缓存已清除')
  }).catch(() => {
    // 取消清除
  })
}

// 退出登录
const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '退出登录', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}

// 初始化
onMounted(() => {
  // 加载用户信息
})
</script>

<style scoped>
.student-profile-page {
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

.profile-content {
  display: flex;
  gap: 30px;
}

@media (max-width: 992px) {
  .profile-content {
    flex-direction: column;
  }
}

/* 左侧菜单 */
.profile-sidebar {
  width: 240px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

@media (max-width: 992px) {
  .profile-sidebar {
    width: 100%;
  }
}

.profile-menu {
  border: none;
}

/* 右侧内容 */
.profile-main {
  flex: 1;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
}

/* 各部分通用样式 */
.section-title {
  margin: 0 0 20px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 10px;
  border-bottom: 2px solid #e6a23c;
}

/* 个人信息 */
.avatar-uploader {
  display: flex;
  align-items: center;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  cursor: pointer;
  object-fit: cover;
  border: 2px solid #dcdfe6;
  transition: all 0.3s ease;
}

.avatar:hover {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.avatar-placeholder {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 2px dashed #dcdfe6;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #909399;
}

.avatar-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}

.placeholder-text {
  font-size: 12px;
  margin-top: 5px;
}

/* 账号安全 */
.security-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.security-item:hover {
  background-color: #ecf5ff;
}

.security-info {
  flex: 1;
}

.security-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.security-desc {
  font-size: 14px;
  color: #606266;
}

/* 我的钱包 */
.wallet-balance {
  margin-bottom: 30px;
}

.balance-card {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
  padding: 30px;
  border-radius: 12px;
  text-align: center;
}

.balance-label {
  font-size: 16px;
  margin-bottom: 10px;
  opacity: 0.9;
}

.balance-amount {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
}

.balance-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.balance-actions .el-button {
  border-color: white;
  color: white;
}

.transaction-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.transaction-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.transaction-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.transaction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.transaction-item:hover {
  background-color: #ecf5ff;
}

.transaction-info {
  flex: 1;
}

.transaction-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
}

.transaction-time {
  font-size: 14px;
  color: #909399;
}

.transaction-amount {
  font-size: 16px;
  font-weight: 600;
}

.transaction-amount.income {
  color: #67c23a;
}

.transaction-amount.expense {
  color: #f56c6c;
}

/* 我的优惠券 */
.coupon-tabs {
  margin-top: 20px;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.coupon-item {
  display: flex;
  background-color: white;
  border: 1px solid #e6a23c;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.coupon-item.used,
.coupon-item.expired {
  opacity: 0.6;
}

.coupon-left {
  background-color: #e6a23c;
  color: white;
  padding: 20px;
  text-align: center;
  min-width: 120px;
}

.coupon-right {
  flex: 1;
  padding: 20px;
}

.coupon-amount {
  font-size: 32px;
  font-weight: bold;
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 5px;
}

.amount-symbol {
  font-size: 16px;
}

.amount-number {
  font-size: 32px;
}

.coupon-condition {
  font-size: 14px;
  margin-top: 10px;
}

.coupon-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.coupon-expire {
  font-size: 14px;
  color: #606266;
}

.empty-coupons {
  padding: 40px 0;
  text-align: center;
}

/* 我的积分 */
.points-card {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  padding: 30px;
  border-radius: 12px;
  text-align: center;
  margin-bottom: 30px;
}

.points-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 15px;
}

.points-amount {
  font-size: 48px;
  font-weight: bold;
}

.points-label {
  font-size: 16px;
  opacity: 0.9;
  margin-top: 5px;
}

.points-desc {
  font-size: 14px;
  opacity: 0.9;
}

.points-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.points-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.points-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.points-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.points-item:hover {
  background-color: #ecf5ff;
}

.points-info {
  flex: 1;
}

.points-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
}

.points-time {
  font-size: 14px;
  color: #909399;
}

.points-change {
  font-size: 16px;
  font-weight: 600;
}

.points-change.earned {
  color: #67c23a;
}

.points-change.spent {
  color: #f56c6c;
}

/* 设置 */
.settings-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.settings-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.settings-item:hover {
  background-color: #ecf5ff;
}

.settings-info {
  flex: 1;
}

.settings-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.settings-desc {
  font-size: 14px;
  color: #606266;
}
</style>