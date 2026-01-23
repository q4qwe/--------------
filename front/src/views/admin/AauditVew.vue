<template>
  <div class="admin-audit-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><DocumentChecked /></el-icon>
          审核管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="refreshAudits">
            <el-icon><Refresh /></el-icon>
            刷新审核
          </el-button>
          <el-button type="success" size="small" @click="batchApprove">
            <el-icon><CircleCheck /></el-icon>
            批量通过
          </el-button>
          <el-button type="danger" size="small" @click="batchReject">
            <el-icon><CircleClose /></el-icon>
            批量拒绝
          </el-button>
        </div>
      </div>

      <!-- 审核内容 -->
      <div class="audit-content">
        <!-- 审核标签页 -->
        <div class="audit-tabs">
          <el-tabs v-model="activeTab" type="border-card">
            <!-- 商家入驻审核 -->
            <el-tab-pane label="商家入驻审核" name="merchant">
              <div class="audit-section">
                <!-- 商家搜索与筛选 -->
                <div class="audit-filter">
                  <el-form :inline="true" :model="merchantFilter" class="filter-form">
                    <el-form-item label="商家名称">
                      <el-input
                        v-model="merchantFilter.name"
                        placeholder="请输入商家名称"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="审核状态">
                      <el-select
                        v-model="merchantFilter.status"
                        placeholder="请选择审核状态"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="待审核" value="pending" />
                        <el-option label="已通过" value="approved" />
                        <el-option label="已拒绝" value="rejected" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="入驻时间">
                      <el-date-picker
                        v-model="merchantFilter.dateRange"
                        type="daterange"
                        range-separator="至"
                        start-placeholder="开始日期"
                        end-placeholder="结束日期"
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="handleMerchantFilter" size="large">
                        <el-icon><Search /></el-icon>
                        搜索
                      </el-button>
                      <el-button @click="resetMerchantFilter" size="large">
                        <el-icon><RefreshRight /></el-icon>
                        重置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>

                <!-- 商家审核列表 -->
                <el-card shadow="hover">
                  <el-table
                    v-loading="merchantLoading"
                    :data="filteredMerchants"
                    border
                    style="width: 100%"
                    @selection-change="handleMerchantSelectionChange"
                  >
                    <el-table-column type="selection" width="55" />
                    <el-table-column prop="id" label="商家ID" width="100" align="center" />
                    <el-table-column prop="name" label="商家名称" min-width="150" />
                    <el-table-column prop="category" label="商家类型" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getMerchantTypeTagType(scope.row.category)">
                          {{ getMerchantTypeText(scope.row.category) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="contactPerson" label="联系人" width="120" align="center" />
                    <el-table-column prop="contactPhone" label="联系电话" width="150" align="center" />
                    <el-table-column prop="status" label="审核状态" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getStatusTagType(scope.row.status)">
                          {{ getStatusText(scope.row.status) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="createTime" label="申请时间" width="180" align="center" />
                    <el-table-column prop="updateTime" label="处理时间" width="180" align="center" />
                    <el-table-column prop="auditor" label="审核人" width="120" align="center" />
                    <el-table-column label="操作" width="200" align="center">
                      <template #default="scope">
                        <el-button
                          type="primary"
                          size="small"
                          @click="viewMerchantDetail(scope.row)"
                        >
                          <el-icon><View /></el-icon>
                          查看详情
                        </el-button>
                        <el-button
                          type="success"
                          size="small"
                          @click="approveMerchant(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleCheck /></el-icon>
                          通过
                        </el-button>
                        <el-button
                          type="danger"
                          size="small"
                          @click="rejectMerchant(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleClose /></el-icon>
                          拒绝
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>

                  <!-- 商家分页 -->
                  <div class="pagination-container">
                    <el-pagination
                      v-model:current-page="merchantCurrentPage"
                      v-model:page-size="merchantPageSize"
                      :page-sizes="[10, 20, 50, 100]"
                      layout="total, sizes, prev, pager, next, jumper"
                      :total="filteredMerchants.length"
                      @size-change="handleMerchantSizeChange"
                      @current-change="handleMerchantCurrentChange"
                    />
                  </div>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 菜品上架审核 -->
            <el-tab-pane label="菜品上架审核" name="dish">
              <div class="audit-section">
                <!-- 菜品搜索与筛选 -->
                <div class="audit-filter">
                  <el-form :inline="true" :model="dishFilter" class="filter-form">
                    <el-form-item label="菜品名称">
                      <el-input
                        v-model="dishFilter.name"
                        placeholder="请输入菜品名称"
                        clearable
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item label="审核状态">
                      <el-select
                        v-model="dishFilter.status"
                        placeholder="请选择审核状态"
                        clearable
                        size="large"
                      >
                        <el-option label="全部" value="" />
                        <el-option label="待审核" value="pending" />
                        <el-option label="已通过" value="approved" />
                        <el-option label="已拒绝" value="rejected" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="菜品分类">
                      <el-select
                        v-model="dishFilter.category"
                        placeholder="请选择菜品分类"
                        clearable
                        size="large"
                      >
                        <el-option label="热菜" value="hot" />
                        <el-option label="凉菜" value="cold" />
                        <el-option label="主食" value="staple" />
                        <el-option label="汤品" value="soup" />
                        <el-option label="甜品" value="dessert" />
                        <el-option label="饮料" value="drink" />
                      </el-select>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="handleDishFilter" size="large">
                        <el-icon><Search /></el-icon>
                        搜索
                      </el-button>
                      <el-button @click="resetDishFilter" size="large">
                        <el-icon><RefreshRight /></el-icon>
                        重置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>

                <!-- 菜品审核列表 -->
                <el-card shadow="hover">
                  <el-table
                    v-loading="dishLoading"
                    :data="filteredDishes"
                    border
                    style="width: 100%"
                    @selection-change="handleDishSelectionChange"
                  >
                    <el-table-column type="selection" width="55" />
                    <el-table-column prop="id" label="菜品ID" width="100" align="center" />
                    <el-table-column prop="name" label="菜品名称" min-width="150">
                      <template #default="scope">
                        <div class="dish-info">
                          <img :src="scope.row.image" alt="菜品图片" class="dish-image" />
                          <span class="dish-name">{{ scope.row.name }}</span>
                        </div>
                      </template>
                    </el-table-column>
                    <el-table-column prop="category" label="菜品分类" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getDishCategoryTagType(scope.row.category)">
                          {{ getDishCategoryText(scope.row.category) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="merchantName" label="所属商家" width="150" align="center" />
                    <el-table-column prop="price" label="价格" width="100" align="center">
                      <template #default="scope">
                        ￥{{ scope.row.price.toFixed(2) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="审核状态" width="120" align="center">
                      <template #default="scope">
                        <el-tag :type="getStatusTagType(scope.row.status)">
                          {{ getStatusText(scope.row.status) }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="createTime" label="申请时间" width="180" align="center" />
                    <el-table-column prop="updateTime" label="处理时间" width="180" align="center" />
                    <el-table-column prop="auditor" label="审核人" width="120" align="center" />
                    <el-table-column label="操作" width="200" align="center">
                      <template #default="scope">
                        <el-button
                          type="primary"
                          size="small"
                          @click="viewDishDetail(scope.row)"
                        >
                          <el-icon><View /></el-icon>
                          查看详情
                        </el-button>
                        <el-button
                          type="success"
                          size="small"
                          @click="approveDish(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleCheck /></el-icon>
                          通过
                        </el-button>
                        <el-button
                          type="danger"
                          size="small"
                          @click="rejectDish(scope.row)"
                          :disabled="scope.row.status !== 'pending'"
                        >
                          <el-icon><CircleClose /></el-icon>
                          拒绝
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>

                  <!-- 菜品分页 -->
                  <div class="pagination-container">
                    <el-pagination
                      v-model:current-page="dishCurrentPage"
                      v-model:page-size="dishPageSize"
                      :page-sizes="[10, 20, 50, 100]"
                      layout="total, sizes, prev, pager, next, jumper"
                      :total="filteredDishes.length"
                      @size-change="handleDishSizeChange"
                      @current-change="handleDishCurrentChange"
                    />
                  </div>
                </el-card>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-main>
    <AppFooter />

    <!-- 商家详情对话框 -->
    <el-dialog
      v-model="merchantDetailVisible"
      title="商家详情"
      width="800px"
      :fullscreen="false"
    >
      <div class="merchant-detail" v-if="currentMerchant">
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
                  <span class="detail-label">商家名称：</span>
                  <span class="detail-value">{{ currentMerchant.name }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">商家类型：</span>
                  <span class="detail-value">{{ getMerchantTypeText(currentMerchant.category) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">联系人：</span>
                  <span class="detail-value">{{ currentMerchant.contactPerson }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">联系电话：</span>
                  <span class="detail-value">{{ currentMerchant.contactPhone }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">联系邮箱：</span>
                  <span class="detail-value">{{ currentMerchant.contactEmail }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">店铺地址：</span>
                  <span class="detail-value">{{ currentMerchant.address }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">营业时间：</span>
                  <span class="detail-value">{{ currentMerchant.businessHours }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>审核信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">审核状态：</span>
                  <span class="detail-value">
                    <el-tag :type="getStatusTagType(currentMerchant.status)">
                      {{ getStatusText(currentMerchant.status) }}
                    </el-tag>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">申请时间：</span>
                  <span class="detail-value">{{ currentMerchant.createTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理时间：</span>
                  <span class="detail-value">{{ currentMerchant.updateTime || '未处理' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">审核人：</span>
                  <span class="detail-value">{{ currentMerchant.auditor || '未指定' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">审核备注：</span>
                  <span class="detail-value">{{ currentMerchant.remark || '无' }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="24">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>资质证明</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="certificate-list">
                  <el-image
                    v-for="(cert, index) in currentMerchant.certificates"
                    :key="index"
                    :src="cert"
                    class="certificate-image"
                    fit="contain"
                    :preview-src-list="currentMerchant.certificates"
                  />
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="merchantDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 菜品详情对话框 -->
    <el-dialog
      v-model="dishDetailVisible"
      title="菜品详情"
      width="800px"
      :fullscreen="false"
    >
      <div class="dish-detail" v-if="currentDish">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>基本信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="dish-image-section">
                  <el-image
                    :src="currentDish.image"
                    class="main-dish-image"
                    fit="contain"
                  />
                </div>
                <div class="detail-item">
                  <span class="detail-label">菜品名称：</span>
                  <span class="detail-value">{{ currentDish.name }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">菜品分类：</span>
                  <span class="detail-value">{{ getDishCategoryText(currentDish.category) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">所属商家：</span>
                  <span class="detail-value">{{ currentDish.merchantName }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">价格：</span>
                  <span class="detail-value">￥{{ currentDish.price.toFixed(2) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">库存：</span>
                  <span class="detail-value">{{ currentDish.stock }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">销量：</span>
                  <span class="detail-value">{{ currentDish.sales }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>审核信息</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="detail-item">
                  <span class="detail-label">审核状态：</span>
                  <span class="detail-value">
                    <el-tag :type="getStatusTagType(currentDish.status)">
                      {{ getStatusText(currentDish.status) }}
                    </el-tag>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">申请时间：</span>
                  <span class="detail-value">{{ currentDish.createTime }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理时间：</span>
                  <span class="detail-value">{{ currentDish.updateTime || '未处理' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">审核人：</span>
                  <span class="detail-value">{{ currentDish.auditor || '未指定' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">审核备注：</span>
                  <span class="detail-value">{{ currentDish.remark || '无' }}</span>
                </div>
              </div>
            </el-card>
            <el-card shadow="hover" class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>菜品描述</span>
                </div>
              </template>
              <div class="detail-content">
                <div class="dish-description">{{ currentDish.description || '无' }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dishDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 审核拒绝对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝审核"
      width="500px"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef" label-width="100px">
        <el-form-item label="拒绝原因" prop="reason">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="saveReject">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  DocumentChecked,
  Refresh,
  CircleCheck,
  CircleClose,
  Search,
  RefreshRight,
  View,
  Edit
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 加载状态
const loading = ref(false)

// 活跃标签
const activeTab = ref('merchant')

// 商家审核数据
const merchantList = ref([
  {
    id: 1,
    name: '川味小厨',
    category: 'restaurant',
    contactPerson: '张三',
    contactPhone: '13800138001',
    contactEmail: 'zhangsan@example.com',
    address: '学生食堂三楼',
    businessHours: '09:00-22:00',
    status: 'pending',
    createTime: '2024-01-23 14:30:00',
    updateTime: '',
    auditor: '',
    remark: '',
    certificates: [
      'https://img0.baidu.com/it/u=1091809881,2293626996&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
      'https://img2.baidu.com/it/u=1782202165,3859352161&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500'
    ]
  },
  {
    id: 2,
    name: '北方水饺',
    category: 'restaurant',
    contactPerson: '李四',
    contactPhone: '13800138002',
    contactEmail: 'lisi@example.com',
    address: '学生食堂二楼',
    businessHours: '10:00-21:00',
    status: 'approved',
    createTime: '2024-01-22 10:00:00',
    updateTime: '2024-01-22 14:30:00',
    auditor: '管理员',
    remark: '审核通过',
    certificates: [
      'https://img1.baidu.com/it/u=2872976992,3621615748&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500'
    ]
  },
  {
    id: 3,
    name: '奶茶店',
    category: 'drink',
    contactPerson: '王五',
    contactPhone: '13800138003',
    contactEmail: 'wangwu@example.com',
    address: '学生食堂一楼',
    businessHours: '08:00-23:00',
    status: 'rejected',
    createTime: '2024-01-21 09:00:00',
    updateTime: '2024-01-21 11:30:00',
    auditor: '管理员',
    remark: '资质证明不完整',
    certificates: [
      'https://img2.baidu.com/it/u=2489854320,2880045256&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500'
    ]
  },
  {
    id: 4,
    name: '炸鸡店',
    category: 'snack',
    contactPerson: '赵六',
    contactPhone: '13800138004',
    contactEmail: 'zhaoliu@example.com',
    address: '学生食堂三楼',
    businessHours: '11:00-22:00',
    status: 'pending',
    createTime: '2024-01-23 10:00:00',
    updateTime: '',
    auditor: '',
    remark: '',
    certificates: [
      'https://img0.baidu.com/it/u=3088236297,2663157725&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
      'https://img0.baidu.com/it/u=1419801855,3863256976&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500'
    ]
  }
])

// 菜品审核数据
const dishList = ref([
  {
    id: 1,
    name: '宫保鸡丁',
    category: 'hot',
    merchantName: '川味小厨',
    price: 18.00,
    stock: 100,
    sales: 0,
    image: 'https://img0.baidu.com/it/u=1091809881,2293626996&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    description: '经典川菜，鸡肉与花生米的完美结合，麻辣鲜香',
    status: 'pending',
    createTime: '2024-01-23 14:30:00',
    updateTime: '',
    auditor: '',
    remark: ''
  },
  {
    id: 2,
    name: '水饺',
    category: 'staple',
    merchantName: '北方水饺',
    price: 12.00,
    stock: 200,
    sales: 50,
    image: 'https://img2.baidu.com/it/u=1782202165,3859352161&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    description: '手工水饺，皮薄馅大，味道鲜美',
    status: 'approved',
    createTime: '2024-01-22 10:00:00',
    updateTime: '2024-01-22 14:30:00',
    auditor: '管理员',
    remark: '审核通过'
  },
  {
    id: 3,
    name: '珍珠奶茶',
    category: 'drink',
    merchantName: '奶茶店',
    price: 8.00,
    stock: 300,
    sales: 100,
    image: 'https://img1.baidu.com/it/u=2872976992,3621615748&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    description: '经典珍珠奶茶，口感丝滑，珍珠Q弹',
    status: 'approved',
    createTime: '2024-01-21 09:00:00',
    updateTime: '2024-01-21 11:30:00',
    auditor: '管理员',
    remark: '审核通过'
  },
  {
    id: 4,
    name: '炸鸡套餐',
    category: 'snack',
    merchantName: '炸鸡店',
    price: 25.00,
    stock: 50,
    sales: 0,
    image: 'https://img2.baidu.com/it/u=2489854320,2880045256&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    description: '香脆炸鸡，搭配薯条和饮料，美味又实惠',
    status: 'pending',
    createTime: '2024-01-23 10:00:00',
    updateTime: '',
    auditor: '',
    remark: ''
  },
  {
    id: 5,
    name: '水煮鱼',
    category: 'hot',
    merchantName: '川味小厨',
    price: 38.00,
    stock: 80,
    sales: 0,
    image: 'https://img0.baidu.com/it/u=3088236297,2663157725&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500',
    description: '正宗水煮鱼，鱼肉鲜嫩，麻辣鲜香',
    status: 'pending',
    createTime: '2024-01-23 15:00:00',
    updateTime: '',
    auditor: '',
    remark: ''
  }
])

// 商家筛选表单
const merchantFilter = ref({
  name: '',
  status: '',
  dateRange: []
})

// 菜品筛选表单
const dishFilter = ref({
  name: '',
  status: '',
  category: ''
})

// 商家分页
const merchantCurrentPage = ref(1)
const merchantPageSize = ref(10)
const merchantSelection = ref([])

// 菜品分页
const dishCurrentPage = ref(1)
const dishPageSize = ref(10)
const dishSelection = ref([])

// 计算筛选后的商家
const filteredMerchants = computed(() => {
  let result = merchantList.value

  // 商家名称搜索
  if (merchantFilter.value.name) {
    const name = merchantFilter.value.name.toLowerCase()
    result = result.filter(item => item.name.toLowerCase().includes(name))
  }

  // 状态筛选
  if (merchantFilter.value.status) {
    result = result.filter(item => item.status === merchantFilter.value.status)
  }

  // 日期范围筛选
  if (merchantFilter.value.dateRange && merchantFilter.value.dateRange.length === 2) {
    const start = new Date(merchantFilter.value.dateRange[0])
    const end = new Date(merchantFilter.value.dateRange[1])
    result = result.filter(item => {
      const createTime = new Date(item.createTime)
      return createTime >= start && createTime <= end
    })
  }

  return result
})

// 计算筛选后的菜品
const filteredDishes = computed(() => {
  let result = dishList.value

  // 菜品名称搜索
  if (dishFilter.value.name) {
    const name = dishFilter.value.name.toLowerCase()
    result = result.filter(item => item.name.toLowerCase().includes(name))
  }

  // 状态筛选
  if (dishFilter.value.status) {
    result = result.filter(item => item.status === dishFilter.value.status)
  }

  // 分类筛选
  if (dishFilter.value.category) {
    result = result.filter(item => item.category === dishFilter.value.category)
  }

  return result
})

// 商家加载状态
const merchantLoading = ref(false)
// 菜品加载状态
const dishLoading = ref(false)

// 处理商家搜索
const handleMerchantFilter = () => {
  merchantCurrentPage.value = 1
}

// 重置商家搜索
const resetMerchantFilter = () => {
  merchantFilter.value = {
    name: '',
    status: '',
    dateRange: []
  }
  merchantCurrentPage.value = 1
}

// 处理菜品搜索
const handleDishFilter = () => {
  dishCurrentPage.value = 1
}

// 重置菜品搜索
const resetDishFilter = () => {
  dishFilter.value = {
    name: '',
    status: '',
    category: ''
  }
  dishCurrentPage.value = 1
}

// 处理商家分页大小变化
const handleMerchantSizeChange = (size) => {
  merchantPageSize.value = size
}

// 处理商家当前页码变化
const handleMerchantCurrentChange = (page) => {
  merchantCurrentPage.value = page
}

// 处理菜品分页大小变化
const handleDishSizeChange = (size) => {
  dishPageSize.value = size
}

// 处理菜品当前页码变化
const handleDishCurrentChange = (page) => {
  dishCurrentPage.value = page
}

// 商家选择变化
const handleMerchantSelectionChange = (selection) => {
  merchantSelection.value = selection
}

// 菜品选择变化
const handleDishSelectionChange = (selection) => {
  dishSelection.value = selection
}

// 刷新审核
const refreshAudits = () => {
  loading.value = true
  // 模拟从API获取审核数据
  setTimeout(() => {
    ElMessage.success('审核数据已刷新')
    loading.value = false
  }, 1000)
}

// 批量通过
const batchApprove = () => {
  if (activeTab.value === 'merchant') {
    if (merchantSelection.value.length === 0) {
      ElMessage.error('请选择要通过的商家')
      return
    }
    ElMessageBox.confirm(`确定要批量通过 ${merchantSelection.value.length} 个商家吗？`, '批量通过', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }).then(() => {
      merchantSelection.value.forEach(merchant => {
        merchant.status = 'approved'
        merchant.updateTime = new Date().toLocaleString()
        merchant.auditor = '管理员'
      })
      ElMessage.success(`已批量通过 ${merchantSelection.value.length} 个商家`)
      merchantSelection.value = []
    }).catch(() => {
      // 取消操作
    })
  } else {
    if (dishSelection.value.length === 0) {
      ElMessage.error('请选择要通过的菜品')
      return
    }
    ElMessageBox.confirm(`确定要批量通过 ${dishSelection.value.length} 个菜品吗？`, '批量通过', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }).then(() => {
      dishSelection.value.forEach(dish => {
        dish.status = 'approved'
        dish.updateTime = new Date().toLocaleString()
        dish.auditor = '管理员'
      })
      ElMessage.success(`已批量通过 ${dishSelection.value.length} 个菜品`)
      dishSelection.value = []
    }).catch(() => {
      // 取消操作
    })
  }
}

// 批量拒绝
const batchReject = () => {
  if (activeTab.value === 'merchant') {
    if (merchantSelection.value.length === 0) {
      ElMessage.error('请选择要拒绝的商家')
      return
    }
    // 打开拒绝对话框
    rejectForm.value = {
      reason: '',
      type: 'merchant',
      selection: [...merchantSelection.value]
    }
    rejectDialogVisible.value = true
  } else {
    if (dishSelection.value.length === 0) {
      ElMessage.error('请选择要拒绝的菜品')
      return
    }
    // 打开拒绝对话框
    rejectForm.value = {
      reason: '',
      type: 'dish',
      selection: [...dishSelection.value]
    }
    rejectDialogVisible.value = true
  }
}

// 获取商家类型标签类型
const getMerchantTypeTagType = (type) => {
  const types = {
    restaurant: 'primary',
    drink: 'success',
    snack: 'warning',
    dessert: 'danger'
  }
  return types[type] || 'info'
}

// 获取商家类型文本
const getMerchantTypeText = (type) => {
  const texts = {
    restaurant: '餐馆',
    drink: '饮品店',
    snack: '小吃店',
    dessert: '甜品店'
  }
  return texts[type] || '未知类型'
}

// 获取菜品分类标签类型
const getDishCategoryTagType = (category) => {
  const types = {
    hot: 'primary',
    cold: 'success',
    staple: 'warning',
    soup: 'info',
    dessert: 'danger',
    drink: 'success'
  }
  return types[category] || 'info'
}

// 获取菜品分类文本
const getDishCategoryText = (category) => {
  const texts = {
    hot: '热菜',
    cold: '凉菜',
    staple: '主食',
    soup: '汤品',
    dessert: '甜品',
    drink: '饮料'
  }
  return texts[category] || '未知分类'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || '未知状态'
}

// 商家详情对话框
const merchantDetailVisible = ref(false)
const currentMerchant = ref({})

// 查看商家详情
const viewMerchantDetail = (merchant) => {
  currentMerchant.value = merchant
  merchantDetailVisible.value = true
}

// 菜品详情对话框
const dishDetailVisible = ref(false)
const currentDish = ref({})

// 查看菜品详情
const viewDishDetail = (dish) => {
  currentDish.value = dish
  dishDetailVisible.value = true
}

// 审核拒绝对话框
const rejectDialogVisible = ref(false)
const rejectForm = ref({
  reason: '',
  type: '',
  selection: []
})
const rejectRules = {
  reason: [{ required: true, message: '请输入拒绝原因', trigger: 'blur' }]
}
const rejectFormRef = ref()

// 保存拒绝
const saveReject = () => {
  rejectFormRef.value.validate((valid) => {
    if (valid) {
      if (rejectForm.value.type === 'merchant') {
        rejectForm.value.selection.forEach(merchant => {
          merchant.status = 'rejected'
          merchant.updateTime = new Date().toLocaleString()
          merchant.auditor = '管理员'
          merchant.remark = rejectForm.value.reason
        })
        ElMessage.success(`已拒绝 ${rejectForm.value.selection.length} 个商家`)
      } else {
        rejectForm.value.selection.forEach(dish => {
          dish.status = 'rejected'
          dish.updateTime = new Date().toLocaleString()
          dish.auditor = '管理员'
          dish.remark = rejectForm.value.reason
        })
        ElMessage.success(`已拒绝 ${rejectForm.value.selection.length} 个菜品`)
      }
      rejectDialogVisible.value = false
      rejectForm.value = {
        reason: '',
        type: '',
        selection: []
      }
      // 清空选择
      if (rejectForm.value.type === 'merchant') {
        merchantSelection.value = []
      } else {
        dishSelection.value = []
      }
    }
  })
}

// 批准商家
const approveMerchant = (merchant) => {
  ElMessageBox.confirm(`确定要通过商家 ${merchant.name} 的审核吗？`, '通过审核', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    merchant.status = 'approved'
    merchant.updateTime = new Date().toLocaleString()
    merchant.auditor = '管理员'
    ElMessage.success('商家审核通过')
  }).catch(() => {
    // 取消操作
  })
}

// 拒绝商家
const rejectMerchant = (merchant) => {
  rejectForm.value = {
    reason: '',
    type: 'merchant',
    selection: [merchant]
  }
  rejectDialogVisible.value = true
}

// 批准菜品
const approveDish = (dish) => {
  ElMessageBox.confirm(`确定要通过菜品 ${dish.name} 的审核吗？`, '通过审核', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    dish.status = 'approved'
    dish.updateTime = new Date().toLocaleString()
    dish.auditor = '管理员'
    ElMessage.success('菜品审核通过')
  }).catch(() => {
    // 取消操作
  })
}

// 拒绝菜品
const rejectDish = (dish) => {
  rejectForm.value = {
    reason: '',
    type: 'dish',
    selection: [dish]
  }
  rejectDialogVisible.value = true
}

// 初始化
onMounted(() => {
  // 加载审核数据
  loadAudits()
})

// 加载审核数据
const loadAudits = () => {
  loading.value = true
  // 模拟从API获取审核数据
  setTimeout(() => {
    loading.value = false
  }, 500)
}
</script>

<style scoped>
.admin-audit-page {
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

/* 审核标签页 */
.audit-tabs {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 审核区域 */
.audit-section {
  padding: 20px;
}

/* 审核筛选 */
.audit-filter {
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

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

/* 菜品信息 */
.dish-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dish-image {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.dish-name {
  font-weight: 500;
  color: #303133;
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

/* 资质证明 */
.certificate-list {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.certificate-image {
  width: 200px;
  height: 150px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    transform: scale(1.05);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

/* 菜品详情 */
.main-dish-image {
  width: 100%;
  height: 200px;
  margin-bottom: 20px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
}

.dish-description {
  line-height: 1.6;
  color: #606266;
  white-space: pre-wrap;
}
</style>