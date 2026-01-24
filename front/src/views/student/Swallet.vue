<template>
  <div class="student-wallet-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Wallet /></el-icon>
          我的钱包
        </h1>
      </div>

      <!-- 钱包余额卡片 -->
      <div class="wallet-balance-section">
        <div class="balance-card">
          <div class="balance-info">
            <div class="balance-label">账户余额</div>
            <div class="balance-amount">￥{{ userBalance }}</div>
          </div>
          <div class="balance-actions">
            <el-button type="primary" @click="showRechargeModal" size="large">充值</el-button>
            <el-button @click="showWithdrawModal" size="large">提现</el-button>
          </div>
        </div>
      </div>

      <!-- 充值模态框 -->
      <el-dialog
        v-model="rechargeDialogVisible"
        title="充值"
        width="400px"
        @close="resetRechargeForm"
      >
        <el-form :model="rechargeForm" :rules="rechargeRules" ref="rechargeFormRef">
          <el-form-item label="充值金额" prop="amount">
            <el-input
              v-model.number="rechargeForm.amount"
              placeholder="请输入充值金额"
              type="number"
              min="1"
              step="1"
              clearable
            >
              <template #append>元</template>
            </el-input>
          </el-form-item>
          <el-form-item label="支付方式" prop="paymentMethod">
            <el-radio-group v-model="rechargeForm.paymentMethod">
              <el-radio value="wechat">微信支付</el-radio>
              <el-radio value="alipay">支付宝</el-radio>
              <el-radio value="campusCard">校园卡</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="rechargeDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleRecharge">确认充值</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 提现模态框 -->
      <el-dialog
        v-model="withdrawDialogVisible"
        title="提现"
        width="400px"
        @close="resetWithdrawForm"
      >
        <el-form :model="withdrawForm" :rules="withdrawRules" ref="withdrawFormRef">
          <el-form-item label="提现金额" prop="amount">
            <el-input
              v-model.number="withdrawForm.amount"
              placeholder="请输入提现金额"
              type="number"
              min="1"
              step="1"
              clearable
            >
              <template #append>元</template>
            </el-input>
            <div class="balance-hint">可用余额：￥{{ userBalance }}</div>
          </el-form-item>
          <el-form-item label="提现方式" prop="withdrawMethod">
            <el-radio-group v-model="withdrawForm.withdrawMethod">
              <el-radio value="wechat">微信</el-radio>
              <el-radio value="alipay">支付宝</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="withdrawDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleWithdraw">确认提现</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 交易记录 -->
      <div class="transaction-section">
        <div class="section-header">
          <h2 class="section-title">交易记录</h2>
          <div class="filter-actions">
            <el-select v-model="transactionFilter" placeholder="交易类型" size="small">
              <el-option label="全部" value="all" />
              <el-option label="充值" value="recharge" />
              <el-option label="消费" value="expense" />
              <el-option label="提现" value="withdraw" />
              <el-option label="退款" value="refund" />
            </el-select>
            <el-date-picker
              v-model="transactionDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
            />
          </div>
        </div>
        <div class="transaction-list">
          <div v-if="filteredTransactions.length === 0" class="empty-state">
            <el-empty description="暂无交易记录" />
          </div>
          <div v-else class="transaction-items">
            <div v-for="item in filteredTransactions" :key="item.id" class="transaction-item">
              <div class="transaction-icon" :class="item.type">
                <el-icon v-if="item.type === 'recharge' || item.type === 'refund'"><ArrowUp /></el-icon>
                <el-icon v-else-if="item.type === 'expense' || item.type === 'withdraw'"><ArrowDown /></el-icon>
              </div>
              <div class="transaction-info">
                <div class="transaction-title">{{ item.title }}</div>
                <div class="transaction-time">{{ item.time }}</div>
              </div>
              <div class="transaction-amount" :class="{ 'income': item.type === 'recharge' || item.type === 'refund', 'expense': item.type === 'expense' || item.type === 'withdraw' }">
                {{ (item.type === 'recharge' || item.type === 'refund') ? '+' : '-' }}￥{{ item.amount.toFixed(2) }}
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
import { ref, computed, onMounted } from 'vue'
import { Wallet, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 用户余额，与AppHeader保持一致
const userBalance = ref('123.45')

// 充值相关
const rechargeDialogVisible = ref(false)
const rechargeForm = ref({
  amount: null,
  paymentMethod: 'wechat'
})
const rechargeFormRef = ref()
const rechargeRules = ref({
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' },
    { type: 'number', min: 1, message: '充值金额不能小于1元', trigger: ['blur', 'input'] }
  ],
  paymentMethod: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
})

// 提现相关
const withdrawDialogVisible = ref(false)
const withdrawForm = ref({
  amount: null,
  withdrawMethod: 'wechat'
})
// 检查提现金额是否超过余额
const checkWithdrawAmount = (rule, value, callback) => {
  // 确保value是数字类型
  if (isNaN(value) || typeof value !== 'number') {
    callback()
    return
  }
  if (value > parseFloat(userBalance.value)) {
    callback(new Error('提现金额不能超过可用余额'))
  } else {
    callback()
  }
}

const withdrawFormRef = ref()
const withdrawRules = ref({
  amount: [
    { required: true, message: '请输入提现金额', trigger: 'blur' },
    { type: 'number', min: 1, message: '提现金额不能小于1元', trigger: 'blur' },
    { validator: checkWithdrawAmount, trigger: 'blur' }
  ],
  withdrawMethod: [
    { required: true, message: '请选择提现方式', trigger: 'change' }
  ]
})

// 交易记录
const transactions = ref([])

// 保存交易记录到localStorage
const saveTransactions = () => {
  localStorage.setItem('transactions', JSON.stringify(transactions.value))
}

// 从localStorage加载交易记录
const loadTransactions = () => {
  const savedTransactions = localStorage.getItem('transactions')
  if (savedTransactions) {
    transactions.value = JSON.parse(savedTransactions)
  } else {
    // 初始交易记录
    transactions.value = [
      { id: 1, title: '充值', type: 'recharge', amount: 50.00, time: '2024-01-23 14:30:25' },
      { id: 2, title: '订单支付 #100123', type: 'expense', amount: 18.50, time: '2024-01-23 12:15:42' },
      { id: 3, title: '退款 #100120', type: 'refund', amount: 15.00, time: '2024-01-22 16:45:18' },
      { id: 4, title: '订单支付 #100118', type: 'expense', amount: 22.00, time: '2024-01-22 12:30:05' },
      { id: 5, title: '充值', type: 'recharge', amount: 100.00, time: '2024-01-21 18:20:33' },
      { id: 6, title: '订单支付 #100115', type: 'expense', amount: 25.50, time: '2024-01-21 12:45:12' }
    ]
    saveTransactions()
  }
}

// 交易记录过滤
const transactionFilter = ref('all')
const transactionDateRange = ref([])

// 过滤后的交易记录
const filteredTransactions = computed(() => {
  let filtered = [...transactions.value]
  
  // 按类型过滤
  if (transactionFilter.value !== 'all') {
    filtered = filtered.filter(item => item.type === transactionFilter.value)
  }
  
  // 按日期范围过滤
  if (transactionDateRange.value && transactionDateRange.value.length === 2) {
    const startDate = new Date(transactionDateRange.value[0])
    const endDate = new Date(transactionDateRange.value[1])
    endDate.setHours(23, 59, 59, 999)
    
    filtered = filtered.filter(item => {
      const itemDate = new Date(item.time)
      return itemDate >= startDate && itemDate <= endDate
    })
  }
  
  return filtered
})

// 显示充值模态框
const showRechargeModal = () => {
  rechargeDialogVisible.value = true
}

// 显示提现模态框
const showWithdrawModal = () => {
  withdrawDialogVisible.value = true
}

// 重置充值表单
const resetRechargeForm = () => {
  rechargeForm.value = {
    amount: null,
    paymentMethod: 'wechat'
  }
  if (rechargeFormRef.value) {
    rechargeFormRef.value.resetFields()
  }
}

// 重置提现表单
const resetWithdrawForm = () => {
  withdrawForm.value = {
    amount: null,
    withdrawMethod: 'wechat'
  }
  if (withdrawFormRef.value) {
    withdrawFormRef.value.resetFields()
  }
}

// 处理充值
const handleRecharge = () => {
  rechargeFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟充值处理
      ElMessageBox.confirm(`确定要充值￥${rechargeForm.value.amount}吗？`, '确认充值', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 更新余额
        const currentBalance = parseFloat(userBalance.value)
        const rechargeAmount = parseFloat(rechargeForm.value.amount)
        userBalance.value = (currentBalance + rechargeAmount).toFixed(2)
        
        // 更新本地存储，与AppHeader同步
        localStorage.setItem('userBalance', userBalance.value)
        
        // 添加交易记录
        const now = new Date()
        const formattedTime = now.toISOString().slice(0, 19).replace('T', ' ')
        transactions.value.unshift({
          id: Date.now(),
          title: '充值',
          type: 'recharge',
          amount: rechargeAmount,
          time: formattedTime
        })
        
        // 保存交易记录到localStorage
        saveTransactions()
        
        rechargeDialogVisible.value = false
        resetRechargeForm()
        ElMessage.success('充值成功')
      }).catch(() => {
        // 取消充值
      })
    }
  })
}

// 处理提现
const handleWithdraw = () => {
  withdrawFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟提现处理
      ElMessageBox.confirm(`确定要提现￥${withdrawForm.value.amount}吗？`, '确认提现', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 更新余额
        const currentBalance = parseFloat(userBalance.value)
        const withdrawAmount = parseFloat(withdrawForm.value.amount)
        userBalance.value = (currentBalance - withdrawAmount).toFixed(2)
        
        // 更新本地存储，与AppHeader同步
        localStorage.setItem('userBalance', userBalance.value)
        
        // 添加交易记录
        const now = new Date()
        const formattedTime = now.toISOString().slice(0, 19).replace('T', ' ')
        transactions.value.unshift({
          id: Date.now(),
          title: '提现',
          type: 'withdraw',
          amount: withdrawAmount,
          time: formattedTime
        })
        
        // 保存交易记录到localStorage
        saveTransactions()
        
        withdrawDialogVisible.value = false
        resetWithdrawForm()
        ElMessage.success('提现申请已提交，处理中')
      }).catch(() => {
        // 取消提现
      })
    }
  })
}

// 从本地存储获取余额
const loadUserBalance = () => {
  const savedBalance = localStorage.getItem('userBalance')
  if (savedBalance) {
    userBalance.value = savedBalance
  } else {
    // 如果localStorage没有余额，初始化一个默认值并同步到localStorage
    localStorage.setItem('userBalance', userBalance.value)
  }
}

// 初始化
onMounted(() => {
  loadUserBalance()
  loadTransactions()
  
  // 监听localStorage变化，实现余额实时同步
  window.addEventListener('storage', (event) => {
    if (event.key === 'userBalance' && event.newValue) {
      userBalance.value = event.newValue
    } else if (event.key === 'transactions' && event.newValue) {
      transactions.value = JSON.parse(event.newValue)
    }
  })
})
</script>

<style scoped>
.student-wallet-page {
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

/* 余额卡片 */
.wallet-balance-section {
  margin-bottom: 20px;
}

.balance-card {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
  padding: 30px;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
}

.balance-info {
  flex: 1;
}

.balance-label {
  font-size: 16px;
  margin-bottom: 10px;
  opacity: 0.9;
}

.balance-amount {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 5px;
}

.balance-actions {
  display: flex;
  gap: 15px;
}

/* 交易记录 */
.transaction-section {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.filter-actions {
  display: flex;
  gap: 10px;
}

.transaction-list {
  margin-top: 20px;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

.transaction-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.transaction-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.transaction-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.transaction-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
  flex-shrink: 0;
}

.transaction-icon.recharge,
.transaction-icon.refund {
  background-color: #f0f9eb;
  color: #67c23a;
}

.transaction-icon.expense,
.transaction-icon.withdraw {
  background-color: #fef0f0;
  color: #f56c6c;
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
  font-size: 18px;
  font-weight: 600;
  flex-shrink: 0;
}

.transaction-amount.income {
  color: #67c23a;
}

.transaction-amount.expense {
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .balance-card {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }
  
  .section-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .filter-actions {
    width: 100%;
    flex-direction: column;
  }
}

@media (max-width: 576px) {
  .balance-amount {
    font-size: 36px;
  }
  
  .balance-actions {
    flex-direction: column;
    width: 100%;
  }
  
  .balance-actions .el-button {
    width: 100%;
  }
}
</style>