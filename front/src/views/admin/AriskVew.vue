<template>
  <div class="admin-risk-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Warning /></el-icon>
          风控与安全管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="refreshRiskData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
          <el-button type="success" size="small" @click="exportRiskReport">
            <el-icon><Download /></el-icon>
            导出报告
          </el-button>
          <el-button type="warning" size="small" @click="clearAllAlerts">
            <el-icon><Delete /></el-icon>
            清空预警
          </el-button>
        </div>
      </div>

      <!-- 风险概览 -->
      <div class="risk-overview">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover" class="overview-card">
              <div class="card-content">
                <div class="card-title">今日异常交易</div>
                <div class="card-value">{{ todayAbnormal }}</div>
                <div class="card-trend">
                  <span class="trend-up">+{{ trendAbnormal }}%</span>
                  <span class="trend-text">较昨日</span>
                </div>
              </div>
              <div class="card-icon warning">
                <el-icon><Warning /></el-icon>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="overview-card">
              <div class="card-content">
                <div class="card-title">风险用户数</div>
                <div class="card-value">{{ riskUsers }}</div>
                <div class="card-trend">
                  <span class="trend-down">-{{ trendUsers }}%</span>
                  <span class="trend-text">较昨日</span>
                </div>
              </div>
              <div class="card-icon danger">
                <el-icon><User /></el-icon>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="overview-card">
              <div class="card-content">
                <div class="card-title">冻结金额(元)</div>
                <div class="card-value">¥{{ frozenAmount }}</div>
                <div class="card-trend">
                  <span class="trend-up">+{{ trendFrozen }}%</span>
                  <span class="trend-text">较昨日</span>
                </div>
              </div>
              <div class="card-icon primary">
                <el-icon><Money /></el-icon>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="overview-card">
              <div class="card-content">
                <div class="card-title">处理完成率</div>
                <div class="card-value">{{ processingRate }}%</div>
                <div class="card-trend">
                  <span class="trend-up">+{{ trendRate }}%</span>
                  <span class="trend-text">较昨日</span>
                </div>
              </div>
              <div class="card-icon success">
                <el-icon><CircleCheck /></el-icon>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 风险内容 -->
      <div class="risk-content">
        <!-- 风险标签页 -->
        <div class="risk-tabs">
          <el-tabs v-model="activeTab" type="border-card">
            <!-- 异常交易监控 -->
            <el-tab-pane label="异常交易监控" name="transaction">
              <div class="risk-section">
                <!-- 交易搜索与筛选 -->
                <div class="risk-filter">
                  <el-form :inline="true" :model="transactionFilter" class="filter-form">
                    <el-form-item label="订单号">
                      <el-input
                        v-model="transactionFilter.orderNo"
                        placeholder="请输入订单号"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="用户ID">
                      <el-input
                        v-model="transactionFilter.userId"
                        placeholder="请输入用户ID"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="风险等级">
                      <el-select
                        v-model="transactionFilter.riskLevel"
                        placeholder="请选择风险等级"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="低风险" value="low" />
                        <el-option label="中风险" value="medium" />
                        <el-option label="高风险" value="high" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="交易状态">
                      <el-select
                        v-model="transactionFilter.status"
                        placeholder="请选择交易状态"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="待处理" value="pending" />
                        <el-option label="已处理" value="processed" />
                        <el-option label="已忽略" value="ignored" />
                      </el-select>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="handleTransactionFilter" size="large">
                        <el-icon><Search /></el-icon>
                        搜索
                      </el-button>
                      <el-button @click="resetTransactionFilter" size="large">
                        <el-icon><RefreshRight /></el-icon>
                        重置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>

                <!-- 异常交易列表 -->
                <el-card shadow="hover">
                  <el-table
                    v-loading="transactionLoading"
                    :data="filteredTransactions"
                    border
                    style="width: 100%"
                    @selection-change="handleTransactionSelectionChange"
                  >
                    <el-table-column type="selection" width="55" />
                    <el-table-column prop="id" label="序号" width="80" align="center" />
                    <el-table-column prop="orderNo" label="订单号" min-width="180" />
                    <el-table-column prop="userId" label="用户ID" width="120" align="center" />
                    <el-table-column prop="userName" label="用户姓名" width="120" />
                    <el-table-column prop="amount" label="交易金额" width="120" align="center">
                      <template #default="scope">
                        ￥{{ scope.row.amount.toFixed(2) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="transactionTime" label="交易时间" width="180" align="center" />
                    <el-table-column prop="riskLevel" label="风险等级" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getRiskLevelType(scope.row.riskLevel)">
                          {{ getRiskLevelText(scope.row.riskLevel) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="riskReason" label="风险原因" min-width="200" />
                    <el-table-column prop="status" label="处理状态" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getStatusTagType(scope.row.status)">
                          {{ getStatusText(scope.row.status) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="200" align="center">
                      <template #default="scope">
                        <el-button
                          type="primary"
                          size="small"
                          @click="viewTransactionDetail(scope.row)"
                        >
                          <el-icon><View /></el-icon>
                          查看详情
                        </el-button>
                        <el-button
                          type="success"
                          size="small"
                          @click="markAsProcessed(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleCheck /></el-icon>
                          标记已处理
                        </el-button>
                        <el-button
                          type="warning"
                          size="small"
                          @click="ignoreAlert(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleClose /></el-icon>
                          忽略
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>

                  <!-- 交易分页 -->
                  <div class="pagination-container">
                    <el-pagination
                      v-model:current-page="transactionCurrentPage"
                      v-model:page-size="transactionPageSize"
                      :page-sizes="[10, 20, 50, 100]"
                      layout="total, sizes, prev, pager, next, jumper"
                      :total="filteredTransactions.length"
                      @size-change="handleTransactionSizeChange"
                      @current-change="handleTransactionCurrentChange"
                    />
                  </div>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 风险用户监控 -->
            <el-tab-pane label="风险用户监控" name="user">
              <div class="risk-section">
                <!-- 用户搜索与筛选 -->
                <div class="risk-filter">
                  <el-form :inline="true" :model="userFilter" class="filter-form">
                    <el-form-item label="用户ID">
                      <el-input
                        v-model="userFilter.userId"
                        placeholder="请输入用户ID"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="用户名">
                      <el-input
                        v-model="userFilter.userName"
                        placeholder="请输入用户名"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="风险等级">
                      <el-select
                        v-model="userFilter.riskLevel"
                        placeholder="请选择风险等级"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="低风险" value="low" />
                        <el-option label="中风险" value="medium" />
                        <el-option label="高风险" value="high" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="用户状态">
                      <el-select
                        v-model="userFilter.status"
                        placeholder="请选择用户状态"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="正常" value="normal" />
                        <el-option label="冻结" value="frozen" />
                        <el-option label="封禁" value="banned" />
                      </el-select>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="handleUserFilter" size="large">
                        <el-icon><Search /></el-icon>
                        搜索
                      </el-button>
                      <el-button @click="resetUserFilter" size="large">
                        <el-icon><RefreshRight /></el-icon>
                        重置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>

                <!-- 风险用户列表 -->
                <el-card shadow="hover">
                  <el-table
                    v-loading="userLoading"
                    :data="filteredUsers"
                    border
                    style="width: 100%"
                    @selection-change="handleUserSelectionChange"
                  >
                    <el-table-column type="selection" width="55" />
                    <el-table-column prop="id" label="用户ID" width="120" align="center" />
                    <el-table-column prop="userName" label="用户名" width="120" />
                    <el-table-column prop="userType" label="用户类型" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getUserTypeTagType(scope.row.userType)">
                          {{ getUserTypeText(scope.row.userType) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="abnormalCount" label="异常次数" width="120" align="center" />
                    <el-table-column prop="lastAbnormalTime" label="最后异常时间" width="180" align="center" />
                    <el-table-column prop="riskLevel" label="风险等级" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getRiskLevelType(scope.row.riskLevel)">
                          {{ getRiskLevelText(scope.row.riskLevel) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="用户状态" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getUserStatusTagType(scope.row.status)">
                          {{ getUserStatusText(scope.row.status) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="200" align="center">
                      <template #default="scope">
                        <el-button
                          type="primary"
                          size="small"
                          @click="viewUserDetail(scope.row)"
                        >
                          <el-icon><View /></el-icon>
                          查看详情
                        </el-button>
                        <el-button
                          type="warning"
                          size="small"
                          @click="freezeUser(scope.row)"
                          :disabled="scope.row.status !== 'normal'"
                        >
                          <el-icon><Lock /></el-icon>
                          冻结用户
                        </el-button>
                        <el-button
                          type="danger"
                          size="small"
                          @click="banUser(scope.row)"
                          :disabled="scope.row.status === 'banned'"
                        >
                          <el-icon><Delete /></el-icon>
                          封禁用户
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>

                  <!-- 用户分页 -->
                  <div class="pagination-container">
                    <el-pagination
                      v-model:current-page="userCurrentPage"
                      v-model:page-size="userPageSize"
                      :page-sizes="[10, 20, 50, 100]"
                      layout="total, sizes, prev, pager, next, jumper"
                      :total="filteredUsers.length"
                      @size-change="handleUserSizeChange"
                      @current-change="handleUserCurrentChange"
                    />
                  </div>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 风险统计分析 -->
            <el-tab-pane label="风险统计分析" name="analysis">
              <div class="risk-section">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-card shadow="hover" class="chart-card">
                      <template #header>
                        <div class="card-header">
                          <span>风险等级分布</span>
                        </div>
                      </template>
                      <div class="chart-container">
                        <div ref="riskLevelChart" class="chart"></div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover" class="chart-card">
                      <template #header>
                        <div class="card-header">
                          <span>异常交易趋势</span>
                        </div>
                      </template>
                      <div class="chart-container">
                        <div ref="transactionTrendChart" class="chart"></div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-main>
    <AppFooter />

    <!-- 交易详情对话框 -->
    <el-dialog
      v-model="transactionDetailVisible"
      title="交易详情"
      width="800px"
      :fullscreen="false"
    >
      <div class="transaction-detail" v-if="currentTransaction">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>基本信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">订单号：</span>
                  <span class="detail-value">{{ currentTransaction.orderNo }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">用户ID：</span>
                  <span class="detail-value">{{ currentTransaction.userId }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">用户姓名：</span>
                  <span class="detail-value">{{ currentTransaction.userName }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">交易金额：</span>
                  <span class="detail-value">￥{{ currentTransaction.amount.toFixed(2) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">交易时间：</span>
                  <span class="detail-value">{{ currentTransaction.transactionTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">交易方式：</span>
                  <span class="detail-value">{{ currentTransaction.paymentMethod }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>风险信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">风险等级：</span>
                  <span class="detail-value">
                    <el-tag :type="getRiskLevelType(currentTransaction.riskLevel)">
                      {{ getRiskLevelText(currentTransaction.riskLevel) }}
                    </el-tag>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">风险原因：</span>
                  <span class="detail-value">{{ currentTransaction.riskReason }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">风险分数：</span>
                  <span class="detail-value">{{ currentTransaction.riskScore }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理状态：</span>
                  <span class="detail-value">
                    <el-tag :type="getStatusTagType(currentTransaction.status)">
                      {{ getStatusText(currentTransaction.status) }}
                    </el-tag>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理人：</span>
                  <span class="detail-value">{{ currentTransaction.handler || '未处理' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理时间：</span>
                  <span class="detail-value">{{ currentTransaction.handleTime || '未处理' }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="transactionDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="userDetailVisible"
      title="用户详情"
      width="800px"
      :fullscreen="false"
    >
      <div class="user-detail" v-if="currentUser">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>基本信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">用户ID：</span>
                  <span class="detail-value">{{ currentUser.id }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">用户名：</span>
                  <span class="detail-value">{{ currentUser.userName }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">用户类型：</span>
                  <span class="detail-value">{{ getUserTypeText(currentUser.userType) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">注册时间：</span>
                  <span class="detail-value">{{ currentUser.registerTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">最后登录时间：</span>
                  <span class="detail-value">{{ currentUser.lastLoginTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">用户状态：</span>
                  <span class="detail-value">
                    <el-tag :type="getUserStatusTagType(currentUser.status)">
                      {{ getUserStatusText(currentUser.status) }}
                    </el-tag>
                  </span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>风险信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">风险等级：</span>
                  <span class="detail-value">
                    <el-tag :type="getRiskLevelType(currentUser.riskLevel)">
                      {{ getRiskLevelText(currentUser.riskLevel) }}
                    </el-tag>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">异常次数：</span>
                  <span class="detail-value">{{ currentUser.abnormalCount }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">最后异常时间：</span>
                  <span class="detail-value">{{ currentUser.lastAbnormalTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">风险分数：</span>
                  <span class="detail-value">{{ currentUser.riskScore }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">冻结时间：</span>
                  <span class="detail-value">{{ currentUser.frozenTime || '未冻结' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">封禁时间：</span>
                  <span class="detail-value">{{ currentUser.bannedTime || '未封禁' }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import {
  Warning,
  Refresh,
  Download,
  Delete,
  Search,
  RefreshRight,
  View,
  CircleCheck,
  CircleClose,
  Lock,
  Money
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'



// 加载状态
const loading = ref(false)

// 活跃标签
const activeTab = ref('transaction')

// 风险概览数据
const todayAbnormal = ref(24)
const trendAbnormal = ref(12.5)
const riskUsers = ref(15)
const trendUsers = ref(8.3)
const frozenAmount = ref(5200.00)
const trendFrozen = ref(25.8)
const processingRate = ref(89)
const trendRate = ref(5.2)

// 交易风险数据
const transactionList = ref([
  {
    id: 1,
    orderNo: 'ORDER202401230001',
    userId: 'U001',
    userName: '张三',
    amount: 198.00,
    transactionTime: '2024-01-23 14:30:00',
    riskLevel: 'high',
    riskReason: '短时间内多次交易，金额异常',
    riskScore: 95,
    paymentMethod: '微信支付',
    status: 'pending',
    handler: '',
    handleTime: ''
  },
  {
    id: 2,
    orderNo: 'ORDER202401230002',
    userId: 'U002',
    userName: '李四',
    amount: 88.00,
    transactionTime: '2024-01-23 14:35:00',
    riskLevel: 'medium',
    riskReason: '异地登录交易',
    riskScore: 75,
    paymentMethod: '支付宝',
    status: 'pending',
    handler: '',
    handleTime: ''
  },
  {
    id: 3,
    orderNo: 'ORDER202401230003',
    userId: 'U003',
    userName: '王五',
    amount: 158.00,
    transactionTime: '2024-01-23 14:40:00',
    riskLevel: 'low',
    riskReason: '新用户首单金额较大',
    riskScore: 45,
    paymentMethod: '校园卡',
    status: 'processed',
    handler: '管理员',
    handleTime: '2024-01-23 14:45:00'
  },
  {
    id: 4,
    orderNo: 'ORDER202401230004',
    userId: 'U004',
    userName: '赵六',
    amount: 298.00,
    transactionTime: '2024-01-23 14:45:00',
    riskLevel: 'high',
    riskReason: '异常IP地址交易',
    riskScore: 90,
    paymentMethod: '微信支付',
    status: 'pending',
    handler: '',
    handleTime: ''
  },
  {
    id: 5,
    orderNo: 'ORDER202401230005',
    userId: 'U005',
    userName: '孙七',
    amount: 68.00,
    transactionTime: '2024-01-23 14:50:00',
    riskLevel: 'medium',
    riskReason: '设备信息异常',
    riskScore: 65,
    paymentMethod: '支付宝',
    status: 'ignored',
    handler: '管理员',
    handleTime: '2024-01-23 14:55:00'
  }
])

// 用户风险数据
const userList = ref([
  {
    id: 1,
    userId: 'U001',
    userName: '张三',
    userType: 'student',
    abnormalCount: 5,
    lastAbnormalTime: '2024-01-23 14:30:00',
    riskLevel: 'high',
    riskScore: 95,
    status: 'normal',
    registerTime: '2024-01-01 10:00:00',
    lastLoginTime: '2024-01-23 14:25:00',
    frozenTime: '',
    bannedTime: ''
  },
  {
    id: 2,
    userId: 'U002',
    userName: '李四',
    userType: 'student',
    abnormalCount: 3,
    lastAbnormalTime: '2024-01-23 14:35:00',
    riskLevel: 'medium',
    riskScore: 75,
    status: 'normal',
    registerTime: '2024-01-05 14:00:00',
    lastLoginTime: '2024-01-23 14:30:00',
    frozenTime: '',
    bannedTime: ''
  },
  {
    id: 3,
    userId: 'U006',
    userName: '周八',
    userType: 'merchant',
    abnormalCount: 4,
    lastAbnormalTime: '2024-01-23 14:20:00',
    riskLevel: 'high',
    riskScore: 90,
    status: 'frozen',
    registerTime: '2024-01-10 09:00:00',
    lastLoginTime: '2024-01-23 14:15:00',
    frozenTime: '2024-01-23 14:25:00',
    bannedTime: ''
  },
  {
    id: 4,
    userId: 'U007',
    userName: '吴九',
    userType: 'student',
    abnormalCount: 2,
    lastAbnormalTime: '2024-01-23 13:50:00',
    riskLevel: 'medium',
    riskScore: 65,
    status: 'normal',
    registerTime: '2024-01-15 16:00:00',
    lastLoginTime: '2024-01-23 13:45:00',
    frozenTime: '',
    bannedTime: ''
  },
  {
    id: 5,
    userId: 'U008',
    userName: '郑十',
    userType: 'student',
    abnormalCount: 1,
    lastAbnormalTime: '2024-01-23 12:30:00',
    riskLevel: 'low',
    riskScore: 45,
    status: 'normal',
    registerTime: '2024-01-20 11:00:00',
    lastLoginTime: '2024-01-23 12:25:00',
    frozenTime: '',
    bannedTime: ''
  }
])

// 交易筛选表单
const transactionFilter = ref({
  orderNo: '',
  userId: '',
  riskLevel: '',
  status: ''
})

// 用户筛选表单
const userFilter = ref({
  userId: '',
  userName: '',
  riskLevel: '',
  status: ''
})

// 交易分页
const transactionCurrentPage = ref(1)
const transactionPageSize = ref(10)
const transactionSelection = ref([])

// 用户分页
const userCurrentPage = ref(1)
const userPageSize = ref(10)
const userSelection = ref([])

// 计算筛选后的交易
const filteredTransactions = computed(() => {
  let result = transactionList.value

  // 订单号搜索
  if (transactionFilter.value.orderNo) {
    result = result.filter(item => item.orderNo.includes(transactionFilter.value.orderNo))
  }

  // 用户ID搜索
  if (transactionFilter.value.userId) {
    result = result.filter(item => item.userId.includes(transactionFilter.value.userId))
  }

  // 风险等级筛选
  if (transactionFilter.value.riskLevel) {
    result = result.filter(item => item.riskLevel === transactionFilter.value.riskLevel)
  }

  // 状态筛选
  if (transactionFilter.value.status) {
    result = result.filter(item => item.status === transactionFilter.value.status)
  }

  return result
})

// 计算筛选后的用户
const filteredUsers = computed(() => {
  let result = userList.value

  // 用户ID搜索
  if (userFilter.value.userId) {
    result = result.filter(item => item.userId.includes(userFilter.value.userId))
  }

  // 用户名搜索
  if (userFilter.value.userName) {
    result = result.filter(item => item.userName.includes(userFilter.value.userName))
  }

  // 风险等级筛选
  if (userFilter.value.riskLevel) {
    result = result.filter(item => item.riskLevel === userFilter.value.riskLevel)
  }

  // 用户状态筛选
  if (userFilter.value.status) {
    result = result.filter(item => item.status === userFilter.value.status)
  }

  return result
})

// 交易加载状态
const transactionLoading = ref(false)
// 用户加载状态
const userLoading = ref(false)

// 处理交易搜索
const handleTransactionFilter = () => {
  transactionCurrentPage.value = 1
}

// 重置交易搜索
const resetTransactionFilter = () => {
  transactionFilter.value = {
    orderNo: '',
    userId: '',
    riskLevel: '',
    status: ''
  }
  transactionCurrentPage.value = 1
}

// 处理用户搜索
const handleUserFilter = () => {
  userCurrentPage.value = 1
}

// 重置用户搜索
const resetUserFilter = () => {
  userFilter.value = {
    userId: '',
    userName: '',
    riskLevel: '',
    status: ''
  }
  userCurrentPage.value = 1
}

// 处理交易分页大小变化
const handleTransactionSizeChange = (size) => {
  transactionPageSize.value = size
}

// 处理交易当前页码变化
const handleTransactionCurrentChange = (page) => {
  transactionCurrentPage.value = page
}

// 处理用户分页大小变化
const handleUserSizeChange = (size) => {
  userPageSize.value = size
}

// 处理用户当前页码变化
const handleUserCurrentChange = (page) => {
  userCurrentPage.value = page
}

// 交易选择变化
const handleTransactionSelectionChange = (selection) => {
  transactionSelection.value = selection
}

// 用户选择变化
const handleUserSelectionChange = (selection) => {
  userSelection.value = selection
}

// 刷新风险数据
const refreshRiskData = () => {
  loading.value = true
  // 模拟从API获取风险数据
  setTimeout(() => {
    ElMessage.success('风险数据已刷新')
    loading.value = false
  }, 1000)
}

// 导出风险报告
const exportRiskReport = () => {
  ElMessage.success('风险报告导出成功')
}

// 清空预警
const clearAllAlerts = () => {
  ElMessageBox.confirm('确定要清空所有预警吗？', '清空预警', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清空逻辑
    ElMessage.success('预警已清空')
  }).catch(() => {
    // 取消操作
  })
}

// 风险等级标签类型
const getRiskLevelType = (level) => {
  const types = {
    low: 'success',
    medium: 'warning',
    high: 'danger'
  }
  return types[level] || 'info'
}

// 风险等级文本
const getRiskLevelText = (level) => {
  const texts = {
    low: '低风险',
    medium: '中风险',
    high: '高风险'
  }
  return texts[level] || '未知风险'
}

// 状态标签类型
const getStatusTagType = (status) => {
  const types = {
    pending: 'warning',
    processed: 'success',
    ignored: 'info'
  }
  return types[status] || 'info'
}

// 状态文本
const getStatusText = (status) => {
  const texts = {
    pending: '待处理',
    processed: '已处理',
    ignored: '已忽略'
  }
  return texts[status] || '未知状态'
}

// 用户类型标签类型
const getUserTypeTagType = (type) => {
  const types = {
    student: 'primary',
    merchant: 'success',
    admin: 'danger'
  }
  return types[type] || 'info'
}

// 用户类型文本
const getUserTypeText = (type) => {
  const texts = {
    student: '学生',
    merchant: '商家',
    admin: '管理员'
  }
  return texts[type] || '未知类型'
}

// 用户状态标签类型
const getUserStatusTagType = (status) => {
  const types = {
    normal: 'success',
    frozen: 'warning',
    banned: 'danger'
  }
  return types[status] || 'info'
}

// 用户状态文本
const getUserStatusText = (status) => {
  const texts = {
    normal: '正常',
    frozen: '冻结',
    banned: '封禁'
  }
  return texts[status] || '未知状态'
}

// 交易详情对话框
const transactionDetailVisible = ref(false)
const currentTransaction = ref({})

// 查看交易详情
const viewTransactionDetail = (transaction) => {
  currentTransaction.value = transaction
  transactionDetailVisible.value = true
}

// 标记已处理
const markAsProcessed = (transaction) => {
  ElMessageBox.confirm(`确定要标记订单 ${transaction.orderNo} 为已处理吗？`, '标记已处理', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    transaction.status = 'processed'
    transaction.handler = '管理员'
    transaction.handleTime = new Date().toLocaleString()
    ElMessage.success('已标记为已处理')
  }).catch(() => {
    // 取消操作
  })
}

// 忽略预警
const ignoreAlert = (transaction) => {
  ElMessageBox.confirm(`确定要忽略订单 ${transaction.orderNo} 的预警吗？`, '忽略预警', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    transaction.status = 'ignored'
    transaction.handler = '管理员'
    transaction.handleTime = new Date().toLocaleString()
    ElMessage.success('已忽略预警')
  }).catch(() => {
    // 取消操作
  })
}

// 用户详情对话框
const userDetailVisible = ref(false)
const currentUser = ref({})

// 查看用户详情
const viewUserDetail = (user) => {
  currentUser.value = user
  userDetailVisible.value = true
}

// 冻结用户
const freezeUser = (user) => {
  ElMessageBox.confirm(`确定要冻结用户 ${user.userName} 吗？`, '冻结用户', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    user.status = 'frozen'
    user.frozenTime = new Date().toLocaleString()
    ElMessage.success('用户已冻结')
  }).catch(() => {
    // 取消操作
  })
}

// 封禁用户
const banUser = (user) => {
  ElMessageBox.confirm(`确定要封禁用户 ${user.userName} 吗？此操作不可恢复。`, '封禁用户', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    user.status = 'banned'
    user.bannedTime = new Date().toLocaleString()
    ElMessage.success('用户已封禁')
  }).catch(() => {
    // 取消操作
  })
}

// 图表引用
const riskLevelChart = ref(null)
const transactionTrendChart = ref(null)

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    // 风险等级分布图表
    const riskLevelChartInstance = echarts.init(riskLevelChart.value)
    const riskLevelOption = {
      title: {
        text: '风险等级分布',
        left: 'center',
        textStyle: {
          fontSize: 14,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        data: ['低风险', '中风险', '高风险']
      },
      series: [
        {
          name: '风险等级',
          type: 'pie',
          radius: '70%',
          center: ['50%', '60%'],
          data: [
            { value: 35, name: '低风险' },
            { value: 45, name: '中风险' },
            { value: 20, name: '高风险' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          }
        }
      ]
    }
    riskLevelChartInstance.setOption(riskLevelOption)

    // 异常交易趋势图表
    const transactionTrendChartInstance = echarts.init(transactionTrendChart.value)
    const transactionTrendOption = {
      title: {
        text: '异常交易趋势',
        left: 'center',
        textStyle: {
          fontSize: 14,
          fontWeight: 'normal'
        }
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['异常交易'],
        bottom: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['1月17日', '1月18日', '1月19日', '1月20日', '1月21日', '1月22日', '1月23日']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '异常交易',
          type: 'line',
          data: [12, 19, 15, 23, 20, 18, 24],
          smooth: true,
          itemStyle: {
            color: '#ff4d4f'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: 'rgba(255, 77, 79, 0.3)'
              },
              {
                offset: 1,
                color: 'rgba(255, 77, 79, 0.1)'
              }
            ])
          }
        }
      ]
    }
    transactionTrendChartInstance.setOption(transactionTrendOption)

    // 监听窗口大小变化，调整图表大小
    window.addEventListener('resize', () => {
      riskLevelChartInstance.resize()
      transactionTrendChartInstance.resize()
    })
  })
}

// 初始化
onMounted(() => {
  // 加载风险数据
  loadRiskData()
  // 初始化图表
  initCharts()
})

// 加载风险数据
const loadRiskData = () => {
  loading.value = true
  // 模拟从API获取风险数据
  setTimeout(() => {
    loading.value = false
  }, 500)
}
</script>

<style scoped>
.admin-risk-page {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.page-actions {
  display: flex;
  gap: 10px;
}

/* 风险概览 */
.risk-overview {
  margin-bottom: 20px;
}

.overview-card {
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.overview-card :deep(.el-card__body) {
  padding: 0;
}

.card-content {
  padding: 20px;
  text-align: center;
}

.card-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.card-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.card-trend {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 12px;
}

.trend-up {
  color: #f56c6c;
}

.trend-down {
  color: #67c23a;
}

.trend-text {
  color: #909399;
}

.card-icon {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  opacity: 0.1;
}

.card-icon.primary {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #409eff;
}

.card-icon.success {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: #67c23a;
}

.card-icon.warning {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
  color: #e6a23c;
}

.card-icon.danger {
  background: linear-gradient(135deg, #f56c6c, #f78989);
  color: #f56c6c;
}

/* 风险标签页 */
.risk-tabs {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 风险区域 */
.risk-section {
  padding: 20px;
}

/* 风险筛选 */
.risk-filter {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

/* 图表 */
.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

/* 详情卡片 */
.detail-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.detail-content {
  padding: 10px 0;
}

.detail-item {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;

  &:last-child {
    margin-bottom: 0;
  }

  .detail-label {
    font-weight: 600;
    color: #606266;
    width: 120px;
    flex-shrink: 0;
    margin-right: 10px;
  }

  .detail-value {
    color: #303133;
    flex: 1;
    word-break: break-all;
  }
}
</style>