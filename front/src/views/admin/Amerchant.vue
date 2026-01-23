<template>
  <div class="admin-merchant">
    <div class="admin-header">
      <h2>商家管理</h2>
      <p>管理所有商家信息和认证状态</p>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商家名称、联系人或手机号"
          clearable
          prefix-icon="el-icon-search"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="filter-box">
        <el-select v-model="certStatusFilter" placeholder="认证状态" clearable>
          <el-option label="全部" value=""></el-option>
          <el-option label="未认证" value="0"></el-option>
          <el-option label="待审核" value="1"></el-option>
          <el-option label="已认证" value="2"></el-option>
          <el-option label="认证失败" value="3"></el-option>
        </el-select>
        <el-select v-model="statusFilter" placeholder="商家状态" clearable>
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="禁用" value="0"></el-option>
        </el-select>
        <el-button type="success" @click="handleAddMerchant">新增商家</el-button>
      </div>
    </div>
    
    <!-- 商家列表 -->
    <div class="merchant-list">
      <el-table :data="merchantList" style="width: 100%">
        <el-table-column prop="id" label="商家ID" width="80" />
        <el-table-column prop="merchantName" label="商家名称" width="180" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="150" />
        <el-table-column prop="address" label="商家地址" />
        <el-table-column prop="certStatus" label="认证状态" width="120">
          <template #default="scope">
            <el-tag :type="getCertStatusType(scope.row.certStatus)">
              {{ getCertStatusText(scope.row.certStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="商家状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEditMerchant(scope.row)">
              编辑
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              v-if="scope.row.certStatus === 1"
              size="small"
              type="warning"
              @click="handleCertification(scope.row)"
            >
              审核认证
            </el-button>
            <el-button size="small" type="info" @click="handleViewDetail(scope.row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑商家对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增商家' : '编辑商家'"
      width="600px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="商家名称" required>
          <el-input v-model="form.merchantName" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="联系人" required>
          <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="商家地址" required>
          <el-input v-model="form.address" placeholder="请输入商家地址" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-time-picker
            v-model="businessHours"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="HH:mm"
            value-format="HH:mm"
          />
        </el-form-item>
        <el-form-item label="商家简介">
          <el-input v-model="form.description" type="textarea" placeholder="请输入商家简介" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 认证审核对话框 -->
    <el-dialog
      v-model="certDialogVisible"
      title="认证审核"
      width="700px"
    >
      <div class="certification-detail">
        <h3>商家基本信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="商家名称">{{ certForm.merchantName }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ certForm.contactPerson }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ certForm.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="商家地址">{{ certForm.address }}</el-descriptions-item>
        </el-descriptions>
        
        <h3>认证材料</h3>
        <div class="cert-materials">
          <div class="material-item">
            <span class="material-label">营业执照:</span>
            <div class="material-images">
              <el-image
                v-for="(img, index) in certForm.businessLicense"
                :key="index"
                :src="img"
                fit="cover"
                style="width: 100px; height: 100px; margin-right: 10px"
                preview-src-list="[img]"
              />
            </div>
          </div>
          <div class="material-item">
            <span class="material-label">身份证正面:</span>
            <div class="material-images">
              <el-image
                v-for="(img, index) in certForm.idCardFront"
                :key="index"
                :src="img"
                fit="cover"
                style="width: 100px; height: 100px; margin-right: 10px"
                preview-src-list="[img]"
              />
            </div>
          </div>
          <div class="material-item">
            <span class="material-label">身份证反面:</span>
            <div class="material-images">
              <el-image
                v-for="(img, index) in certForm.idCardBack"
                :key="index"
                :src="img"
                fit="cover"
                style="width: 100px; height: 100px; margin-right: 10px"
                preview-src-list="[img]"
              />
            </div>
          </div>
          <div class="material-item">
            <span class="material-label">店铺照片:</span>
            <div class="material-images">
              <el-image
                v-for="(img, index) in certForm.storePhotos"
                :key="index"
                :src="img"
                fit="cover"
                style="width: 100px; height: 100px; margin-right: 10px"
                preview-src-list="[img]"
              />
            </div>
          </div>
        </div>
        
        <h3>审核操作</h3>
        <el-form :model="certReviewForm" label-width="80px">
          <el-form-item label="审核结果">
            <el-radio-group v-model="certReviewForm.result">
              <el-radio label="2">通过</el-radio>
              <el-radio label="3">拒绝</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="审核意见">
            <el-input
              v-model="certReviewForm.remark"
              type="textarea"
              placeholder="请输入审核意见"
              :rows="3"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="certDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCertSubmit">提交审核</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

// 搜索和筛选
const searchKeyword = ref('')
const certStatusFilter = ref('')
const statusFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(100)

// 对话框
const dialogVisible = ref(false)
const dialogType = ref('add')
const form = reactive({
  id: '',
  merchantName: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  description: '',
  status: 1
})
const businessHours = ref([])

// 认证对话框
const certDialogVisible = ref(false)
const certForm = reactive({
  merchantName: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  businessLicense: [],
  idCardFront: [],
  idCardBack: [],
  storePhotos: []
})
const certReviewForm = reactive({
  result: '',
  remark: ''
})

// 模拟商家数据
const merchantList = ref([
  {
    id: 1,
    merchantName: '快乐餐厅',
    contactPerson: '张老板',
    contactPhone: '13800138001',
    address: '学校食堂一楼',
    certStatus: 2,
    status: 1,
    createTime: '2024-01-01 10:00:00'
  },
  {
    id: 2,
    merchantName: '美味小厨',
    contactPerson: '李厨师',
    contactPhone: '13800138002',
    address: '学校食堂二楼',
    certStatus: 2,
    status: 1,
    createTime: '2024-01-01 10:30:00'
  },
  {
    id: 3,
    merchantName: '麻辣烫',
    contactPerson: '王经理',
    contactPhone: '13800138003',
    address: '学校食堂三楼',
    certStatus: 1,
    status: 0,
    createTime: '2024-01-01 11:00:00'
  },
  {
    id: 4,
    merchantName: '披萨店',
    contactPerson: '赵老板',
    contactPhone: '13800138004',
    address: '学校商业街',
    certStatus: 0,
    status: 1,
    createTime: '2024-01-01 11:30:00'
  },
  {
    id: 5,
    merchantName: '奶茶店',
    contactPerson: '孙店长',
    contactPhone: '13800138005',
    address: '学校商业街',
    certStatus: 3,
    status: 1,
    createTime: '2024-01-01 12:00:00'
  }
])

// 获取认证状态类型
function getCertStatusType(status) {
  switch (status) {
    case 0: return ''
    case 1: return 'warning'
    case 2: return 'success'
    case 3: return 'danger'
    default: return ''
  }
}

// 获取认证状态文本
function getCertStatusText(status) {
  switch (status) {
    case 0: return '未认证'
    case 1: return '待审核'
    case 2: return '已认证'
    case 3: return '认证失败'
    default: return ''
  }
}

// 搜索
function handleSearch() {
  // 实际项目中这里会调用API进行搜索
  console.log('搜索关键词:', searchKeyword.value)
  console.log('认证状态:', certStatusFilter.value)
  console.log('商家状态:', statusFilter.value)
}

// 新增商家
function handleAddMerchant() {
  dialogType.value = 'add'
  Object.assign(form, {
    id: '',
    merchantName: '',
    contactPerson: '',
    contactPhone: '',
    address: '',
    description: '',
    status: 1
  })
  businessHours.value = []
  dialogVisible.value = true
}

// 编辑商家
function handleEditMerchant(row) {
  dialogType.value = 'edit'
  Object.assign(form, {
    id: row.id,
    merchantName: row.merchantName,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    address: row.address,
    status: row.status
  })
  dialogVisible.value = true
}

// 保存商家
function handleSave() {
  // 实际项目中这里会调用API进行保存
  console.log('保存商家:', form)
  dialogVisible.value = false
}

// 切换商家状态
function handleToggleStatus(row) {
  // 实际项目中这里会调用API进行状态切换
  console.log('切换商家状态:', row.id, row.status === 1 ? 0 : 1)
  row.status = row.status === 1 ? 0 : 1
}

// 审核认证
function handleCertification(row) {
  // 实际项目中这里会调用API获取认证详情
  Object.assign(certForm, {
    merchantName: row.merchantName,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    address: row.address,
    businessLicense: ['https://neeko-copilot.bytedance.net/api/text2image?prompt=business%20license%20certificate&image_size=square'],
    idCardFront: ['https://neeko-copilot.bytedance.net/api/text2image?prompt=ID%20card%20front%20side&image_size=square'],
    idCardBack: ['https://neeko-copilot.bytedance.net/api/text2image?prompt=ID%20card%20back%20side&image_size=square'],
    storePhotos: ['https://neeko-copilot.bytedance.net/api/text2image?prompt=restaurant%20interior&image_size=square']
  })
  Object.assign(certReviewForm, {
    result: '',
    remark: ''
  })
  certDialogVisible.value = true
}

// 提交审核
function handleCertSubmit() {
  // 实际项目中这里会调用API进行审核
  console.log('提交审核:', certReviewForm)
  certDialogVisible.value = false
}

// 查看详情
function handleViewDetail(row) {
  // 实际项目中这里会跳转到详情页或打开详情对话框
  console.log('查看商家详情:', row.id)
}

// 分页变化
function handleSizeChange(size) {
  pageSize.value = size
  // 实际项目中这里会调用API获取数据
}

function handleCurrentChange(current) {
  currentPage.value = current
  // 实际项目中这里会调用API获取数据
}
</script>

<style scoped>
.admin-merchant {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.admin-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.admin-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 10px;
}

.admin-header p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.search-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.search-box {
  flex: 1;
  min-width: 300px;
}

.filter-box {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.merchant-list {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  overflow-x: auto;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.dialog-footer {
  text-align: right;
}

/* 认证详情样式 */
.certification-detail h3 {
  font-size: 16px;
  color: #303133;
  margin: 20px 0 15px 0;
}

.certification-detail h3:first-child {
  margin-top: 0;
}

.cert-materials {
  margin: 15px 0;
}

.material-item {
  margin-bottom: 15px;
}

.material-label {
  display: inline-block;
  width: 100px;
  font-weight: 500;
  color: #303133;
}

.material-images {
  display: inline-block;
  vertical-align: top;
}

/* 响应式 */
@media (max-width: 768px) {
  .search-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    min-width: unset;
  }
  
  .filter-box {
    justify-content: space-between;
  }
  
  .merchant-list {
    overflow-x: auto;
  }
}
</style>