<template>
  <div class="merchant-wallet-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Wallet /></el-icon>
          商家钱包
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
            <el-button type="primary" @click="showWithdrawModal" size="large">提现</el-button>
            <el-button @click="showBillModal" size="large">账单明细</el-button>
          </div>
        </div>
      </div>

      <!-- 收益统计 -->
      <div class="income-section">
        <h2 class="section-title">收益统计</h2>
        <div class="income-cards">
          <div class="income-card">
            <div class="income-label">今日收益</div>
            <div class="income-amount">￥{{ todayIncome }}</div>
          </div>
          <div class="income-card">
            <div class="income-label">本周收益</div>
            <div class="income-amount">￥{{ weekIncome }}</div>
          </div>
          <div class="income-card">
            <div class="income-label">本月收益</div>
            <div class="income-amount">￥{{ monthIncome }}</div>
          </div>
          <div class="income-card">
            <div class="income-label">总收益</div>
            <div class="income-amount">￥{{ totalIncome }}</div>
          </div>
        </div>
      </div>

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
              min="100"
              step="100"
              clearable
            >
              <template #append>元</template>
            </el-input>
            <div class="balance-hint">可用余额：￥{{ userBalance }}</div>
          </el-form-item>
          <el-form-item label="提现方式" prop="withdrawMethod">
            <el-radio-group v-model="withdrawForm.withdrawMethod">
              <el-radio value="bank">银行卡</el-radio>
              <el-radio value="alipay">支付宝</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="提现账户" prop="account">
            <el-input
              v-model="withdrawForm.account"
              placeholder="请输入提现账户"
              clearable
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="withdrawDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleWithdraw">确认提现</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 账单明细模态框 -->
      <el-dialog
        v-model="billDialogVisible"
        title="账单明细"
        width="800px"
        @close="resetBillForm"
      >
        <div class="bill-content">
          <div class="bill-header">
            <el-select v-model="billFilter" placeholder="账单类型" size="small" style="margin-right: 10px;">
              <el-option label="全部" value="all" />
              <el-option label="订单收入" value="order" />
              <el-option label="提现" value="withdraw" />
              <el-option label="平台服务费" value="fee" />
            </el-select>
            <el-date-picker
              v-model="billDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
            />
          </div>
          <div class="bill-list">
            <div v-if="bills.length === 0" class="empty-state">
              <el-empty description="暂无账单记录" />
            </div>
            <div v-else>
              <el-table :data="filteredBills" stripe style="width: 100%">
                <el-table-column prop="time" label="时间" width="200" />
                <el-table-column prop="type" label="类型" width="120">
                  <template #default="scope">
                    <el-tag :type="scope.row.type === 'order' ? 'success' : scope.row.type === 'withdraw' ? 'warning' : 'info'">
                      {{ scope.row.type === 'order' ? '订单收入' : scope.row.type === 'withdraw' ? '提现' : '平台服务费' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="title" label="描述" />
                <el-table-column prop="amount" label="金额" width="150">
                  <template #default="scope">
                    <span :class="{ 'income': scope.row.type === 'order', 'expense': scope.row.type === 'withdraw' || scope.row.type === 'fee' }">
                      {{ scope.row.type === 'order' ? '+' : '-' }}￥{{ scope.row.amount.toFixed(2) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="120">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 'success' ? 'success' : 'warning'">
                      {{ scope.row.status === 'success' ? '成功' : '处理中' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>
      </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Wallet } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

const router = useRouter()

// 用户余额
const userBalance = ref('12345.67')

// 收益统计
const todayIncome = ref('890.50')
const weekIncome = ref('6789.23')
const monthIncome = ref('25678.91')
const totalIncome = ref('156789.00')

// 提现相关
const withdrawDialogVisible = ref(false)
const withdrawForm = ref({
  amount: null,
  withdrawMethod: 'bank',
  account: ''
})
const withdrawFormRef = ref()
const withdrawRules = ref({
  amount: [
    { required: true, message: '请输入提现金额', trigger: 'blur' },
    { type: 'number', min: 100, message: '提现金额不能小于100元', trigger: 'blur' },
    { validator: checkWithdrawAmount, trigger: 'blur' }
  ],
  withdrawMethod: [
    { required: true, message: '请选择提现方式', trigger: 'change' }
  ],
  account: [
    { required: true, message: '请输入提现账户', trigger: 'blur' }
  ]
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

// 账单相关
const billDialogVisible = ref(false)
const billFilter = ref('all')
const billDateRange = ref([])
const bills = ref([
  { id: 1, time: '2024-01-23 14:30:25', type: 'order', title: '订单 #100123', amount: 18.50, status: 'success' },
  { id: 2, time: '2024-01-23 12:15:42', type: 'order', title: '订单 #100122', amount: 22.00, status: 'success' },
  { id: 3, time: '2024-01-23 10:45:18', type: 'order', title: '订单 #100121', amount: 25.50, status: 'success' },
  { id: 4, time: '2024-01-22 16:30:05', type: 'withdraw', title: '提现申请', amount: 5000.00, status: 'success' },
  { id: 5, time: '2024-01-22 14:20:33', type: 'fee', title: '平台服务费', amount: 120.50, status: 'success' },
  { id: 6, time: '2024-01-22 12:05:12', type: 'order', title: '订单 #100120', amount: 32.00, status: 'success' }
])

// 过滤后的账单
const filteredBills = computed(() => {
  let filtered = [...bills.value]
  
  // 按类型过滤
  if (billFilter.value !== 'all') {
    filtered = filtered.filter(item => item.type === billFilter.value)
  }
  
  // 按日期范围过滤
  if (billDateRange.value && billDateRange.value.length === 2) {
    const startDate = new Date(billDateRange.value[0])
    const endDate = new Date(billDateRange.value[1])
    endDate.setHours(23, 59, 59, 999)
    
    filtered = filtered.filter(item => {
      const itemDate = new Date(item.time)
      return itemDate >= startDate && itemDate <= endDate
    })
  }
  
  return filtered
})

// 显示提现模态框
const showWithdrawModal = () => {
  withdrawDialogVisible.value = true
}

// 显示账单明细模态框
const showBillModal = () => {
  billDialogVisible.value = true
}

// 重置提现表单
const resetWithdrawForm = () => {
  withdrawForm.value = {
    amount: null,
    withdrawMethod: 'bank',
    account: ''
  }
  if (withdrawFormRef.value) {
    withdrawFormRef.value.resetFields()
  }
}

// 重置账单表单
const resetBillForm = () => {
  billFilter.value = 'all'
  billDateRange.value = []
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
        
        // 关闭模态框
        withdrawDialogVisible.value = false
        resetWithdrawForm()
        ElMessage.success('提现申请已提交，处理中')
      }).catch(() => {
        // 取消提现
      })
    }
  })
}

// 初始化
onMounted(() => {
  // 加载商家钱包信息
})
</script>

<style scoped>
.merchant-wallet-page {
  min-height: 100vh;
  background-color: #f5f7fa;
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
  background: linear-gradient(135deg, #e6a23c, #f59f00);
  color: white;
  padding: 30px;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.2);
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

/* 收益统计 */
.income-section {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.section-title {
  margin: 0 0 20px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 10px;
  border-bottom: 2px solid #e6a23c;
}

.income-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.income-card {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  transition: all 0.3s ease;
}

.income-card:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.income-label {
  font-size: 16px;
  margin-bottom: 10px;
  color: #606266;
}

.income-amount {
  font-size: 28px;
  font-weight: bold;
  color: #e6a23c;
}

/* 账单明细 */
.bill-content {
  padding: 10px 0;
}

.bill-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.bill-list {
  margin-top: 20px;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .balance-card {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }
  
  .income-cards {
    grid-template-columns: 1fr 1fr;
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
  
  .income-cards {
    grid-template-columns: 1fr;
  }
}
</style>