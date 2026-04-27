<template>
  <div class="student-address-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><Location /></el-icon>
          地址管理
        </h1>
      </div>

      <!-- 地址列表和操作 -->
      <div class="address-content">
        <!-- 添加地址按钮 -->
        <div class="add-address-section">
          <el-button type="primary" @click="showAddAddressDialog">
            <el-icon><Plus /></el-icon>
            添加地址
          </el-button>
        </div>

        <!-- 地址列表 -->
        <div class="address-list">
          <div v-for="address in addresses" :key="address.id" class="address-item" :class="{ 'default-address': address.isDefault }">
            <div class="address-info">
              <div class="address-header">
                <div class="name-phone">
                  <span class="name">{{ address.name }}</span>
                  <span class="phone">{{ address.phone }}</span>
                </div>
                <div class="address-actions">
                  <button v-if="!address.isDefault" class="action-btn set-default" @click="setDefaultAddress(address.id)">
                    <el-icon><Star /></el-icon>
                    设为默认
                  </button>
                  <button class="action-btn edit" @click="editAddress(address)">
                    <el-icon><EditPen /></el-icon>
                    编辑
                  </button>
                  <button class="action-btn delete" @click="deleteAddress(address.id)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </button>
                </div>
              </div>
              <div class="address-detail">
                <span v-if="address.isDefault" class="default-tag">默认</span>
                {{ address.province }} {{ address.city }} {{ address.district }} {{ address.detail }}
              </div>
            </div>
          </div>
        </div>

        <!-- 空地址提示 -->
        <div v-if="addresses.length === 0" class="empty-addresses">
          <el-empty description="暂无收货地址" />
          <el-button type="primary" @click="showAddAddressDialog" style="margin-top: 20px;">
            <el-icon><Plus /></el-icon>
            添加第一个地址
          </el-button>
        </div>
      </div>

      <!-- 添加/编辑地址对话框 -->
      <el-dialog
        v-model="addressDialogVisible"
        :title="isEditing ? '编辑地址' : '添加地址'"
        width="600px"
      >
        <el-form :model="addressForm" :rules="addressRules" ref="addressFormRef" label-width="100px">
          <el-form-item label="收货人" prop="name">
            <el-input v-model="addressForm.name" placeholder="请输入收货人姓名" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
          </el-form-item>

          <el-form-item label="所在地区" prop="province">
            <el-cascader
              v-model="addressForm.region"
              :options="regionOptions"
              placeholder="请选择省/市/区"
              @change="handleRegionChange"
            />
          </el-form-item>

          <el-form-item label="详细地址" prop="detail">
            <el-input
              v-model="addressForm.detail"
              placeholder="请输入详细地址（如街道、门牌号、宿舍号等）"
              type="textarea"
              :rows="3"
            />
          </el-form-item>

          <el-form-item label="设为默认">
            <el-switch v-model="addressForm.isDefault" />
          </el-form-item>
        </el-form>

        <template #footer>
          <span class="dialog-footer">
            <el-button @click="addressDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveAddress">确定</el-button>
          </span>
        </template>
      </el-dialog>
    </el-main>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { 
  Location, Plus, Star, EditPen, Delete 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress as deleteAddressApi, setDefaultAddress as setDefaultAddressApi } from '@/api/address/address-api'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 地址数据
const addresses = ref([])
const loading = ref(false)

// 对话框状态
const addressDialogVisible = ref(false)
const isEditing = ref(false)
const addressFormRef = ref(null)

// 地址表单
const addressForm = ref({
  id: null,
  name: '',
  phone: '',
  region: [],
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

// 表单验证规则
const addressRules = {
  name: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度在2到10个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [
    { required: true, message: '请选择所在地区', trigger: 'change' }
  ],
  detail: [
    { required: true, message: '请输入详细地址', trigger: 'blur' },
    { min: 5, max: 100, message: '详细地址长度在5到100个字符', trigger: 'blur' }
  ]
}

// 地区选项（简化版）
const regionOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '北京市',
        label: '北京市',
        children: [
          { value: '东城区', label: '东城区' },
          { value: '西城区', label: '西城区' },
          { value: '朝阳区', label: '朝阳区' },
          { value: '海淀区', label: '海淀区' },
          { value: '丰台区', label: '丰台区' },
          { value: '石景山区', label: '石景山区' }
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '上海市',
        label: '上海市',
        children: [
          { value: '黄浦区', label: '黄浦区' },
          { value: '徐汇区', label: '徐汇区' },
          { value: '长宁区', label: '长宁区' },
          { value: '静安区', label: '静安区' }
        ]
      }
    ]
  }
]

// 加载地址数据
const loadAddresses = async () => {
  loading.value = true
  try {
    const res = await getAddressList()
    if (res.data) {
      addresses.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取地址失败')
  } finally {
    loading.value = false
  }
}

// 显示添加地址对话框
const showAddAddressDialog = () => {
  isEditing.value = false
  resetAddressForm()
  addressDialogVisible.value = true
}

// 编辑地址
const editAddress = (address) => {
  isEditing.value = true
  addressForm.value = {
    ...address,
    region: [address.province, address.city, address.district]
  }
  addressDialogVisible.value = true
}

// 重置表单
const resetAddressForm = () => {
  addressForm.value = {
    id: null,
    name: '',
    phone: '',
    region: [],
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  }
  if (addressFormRef.value) {
    addressFormRef.value.resetFields()
  }
}

// 处理地区选择变化
const handleRegionChange = (value) => {
  if (value && value.length === 3) {
    addressForm.value.province = value[0]
    addressForm.value.city = value[1]
    addressForm.value.district = value[2]
  }
}

// 保存地址
const saveAddress = async () => {
  if (addressFormRef.value) {
    addressFormRef.value.validate(async (valid) => {
      if (valid) {
        try {
          if (isEditing.value) {
            // 编辑现有地址
            await updateAddress(addressForm.value.id, addressForm.value)
            ElMessage.success('地址已更新')
          } else {
            // 添加新地址
            await addAddress(addressForm.value)
            ElMessage.success('地址已添加')
          }
          addressDialogVisible.value = false
          await loadAddresses()
        } catch (error) {
          ElMessage.error('保存失败，请重试')
        }
      }
    })
  }
}

// 设置默认地址
const setDefaultAddress = async (id) => {
  try {
    await setDefaultAddressApi(id)
    ElMessage.success('已设为默认地址')
    await loadAddresses()
  } catch (error) {
    ElMessage.error('设置失败，请重试')
  }
}

// 删除地址
const deleteAddress = async (id) => {
  ElMessageBox.confirm('确定要删除这个地址吗？', '删除地址', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAddressApi(id)
      addresses.value = addresses.value.filter(item => item.id !== id)
      ElMessage.success('地址已删除')
    } catch (error) {
      ElMessage.error('删除失败，请重试')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 初始化
onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.student-address-page {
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

.address-content {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.add-address-section {
  margin-bottom: 20px;
  text-align: right;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.address-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s ease;
  background-color: white;
}

.address-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.address-item.default-address {
  border-color: #e6a23c;
  background-color: rgba(230, 162, 60, 0.05);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.name-phone {
  display: flex;
  align-items: center;
  gap: 15px;
}

.name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.phone {
  font-size: 16px;
  color: #606266;
}

.address-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  background-color: transparent;
  border: none;
  color: #606266;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  padding: 5px 10px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background-color: #f8f9fa;
}

.action-btn.set-default:hover {
  color: #e6a23c;
  background-color: rgba(230, 162, 60, 0.1);
}

.action-btn.edit:hover {
  color: #409eff;
  background-color: rgba(64, 158, 255, 0.1);
}

.action-btn.delete:hover {
  color: #f56c6c;
  background-color: rgba(245, 108, 108, 0.1);
}

.address-detail {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  display: flex;
  align-items: center;
  gap: 10px;
}

.default-tag {
  background-color: #e6a23c;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.empty-addresses {
  text-align: center;
  padding: 40px 0;
}

.empty-addresses :deep(.el-empty) {
  margin-bottom: 20px;
}
</style>