<template>
  <div class="merchant-employee-page">
    <AppHeader />
    <el-main class="main-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">
          <el-icon><UserFilled /></el-icon>
          员工管理
        </h1>
        <div class="page-actions">
          <el-button type="primary" size="small" @click="openAddEmployeeDialog">
            <el-icon><Plus /></el-icon>
            添加员工
          </el-button>
          <el-button type="success" size="small" @click="exportEmployees">
            <el-icon><Download /></el-icon>
            导出员工
          </el-button>
        </div>
      </div>

      <!-- 员工内容 -->
      <div class="employee-content">
        <!-- 员工搜索与筛选 -->
        <div class="employee-filter">
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item label="员工姓名">
              <el-input
                v-model="filterForm.keyword"
                placeholder="请输入员工姓名"
                clearable
                size="large"
              />
            </el-form-item>
            <el-form-item label="员工职位">
              <el-select
                v-model="filterForm.position"
                placeholder="请选择员工职位"
                clearable
                size="large"
              >
                <el-option label="店长" value="manager" />
                <el-option label="厨师" value="chef" />
                <el-option label="服务员" value="waiter" />
                <el-option label="收银员" value="cashier" />
              </el-select>
            </el-form-item>
            <el-form-item label="账号状态">
              <el-select
                v-model="filterForm.status"
                placeholder="请选择账号状态"
                clearable
                size="large"
              >
                <el-option label="全部" value="" />
                <el-option label="启用" value="active" />
                <el-option label="禁用" value="inactive" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleFilter" size="large">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="resetFilter" size="large">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 员工列表 -->
        <div class="employee-list">
          <el-card shadow="hover">
            <el-table
              v-loading="loading"
              :data="filteredEmployees"
              border
              style="width: 100%"
            >
              <el-table-column prop="id" label="员工ID" width="100" align="center" />
              <el-table-column prop="name" label="员工姓名" min-width="100" align="center" />
              <el-table-column prop="position" label="职位" width="120" align="center">
                <template #default="scope">
                  <el-tag :type="getPositionTagType(scope.row.position)">
                    {{ getPositionText(scope.row.position) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="phone" label="手机号码" width="150" align="center" />
              <el-table-column prop="email" label="邮箱" min-width="180" align="center" />
              <el-table-column prop="status" label="账号状态" width="120" align="center">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
                    {{ scope.row.status === 'active' ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
              <el-table-column prop="lastLoginTime" label="最后登录" width="180" align="center" />
              <el-table-column label="操作" width="250" align="center">
                <template #default="scope">
                  <el-button
                    type="primary"
                    size="small"
                    @click="openEditEmployeeDialog(scope.row)"
                  >
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                  <el-button
                    type="warning"
                    size="small"
                    @click="openPermissionDialog(scope.row)"
                  >
                    <el-icon><Lock /></el-icon>
                    权限
                  </el-button>
                  <el-button
                    :type="scope.row.status === 'active' ? 'danger' : 'success'"
                    size="small"
                    @click="toggleStatus(scope.row)"
                  >
                    <el-icon>
                      <component :is="scope.row.status === 'active' ? 'SwitchButton' : 'CirclePlus'" />
                    </el-icon>
                    {{ scope.row.status === 'active' ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="filteredEmployees.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </el-card>
        </div>
      </div>
    </el-main>
    <AppFooter />

    <!-- 添加员工对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加员工"
      width="600px"
    >
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="120px">
        <el-form-item label="员工姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入员工姓名" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-select v-model="addForm.position" placeholder="请选择职位">
            <el-option label="店长" value="manager" />
            <el-option label="厨师" value="chef" />
            <el-option label="服务员" value="waiter" />
            <el-option label="收银员" value="cashier" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="addForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="addForm.password" type="password" placeholder="请输入初始密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="addForm.confirmPassword" type="password" placeholder="请确认密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAddEmployee">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑员工对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑员工"
      width="600px"
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="120px">
        <el-form-item label="员工姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入员工姓名" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-select v-model="editForm.position" placeholder="请选择职位">
            <el-option label="店长" value="manager" />
            <el-option label="厨师" value="chef" />
            <el-option label="服务员" value="waiter" />
            <el-option label="收银员" value="cashier" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEditEmployee">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 权限分配对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="权限分配"
      width="500px"
    >
      <div class="permission-dialog">
        <h3 class="permission-title">{{ currentEmployee.name }} - 权限设置</h3>
        <div class="permission-content">
          <el-checkbox-group v-model="currentPermissions" class="permission-group">
            <el-checkbox label="订单管理" />
            <el-checkbox label="菜品管理" />
            <el-checkbox label="库存管理" />
            <el-checkbox label="评论管理" />
            <el-checkbox label="数据分析" />
            <el-checkbox label="员工管理" />
            <el-checkbox label="系统设置" />
            <el-checkbox label="财务报表" />
          </el-checkbox-group>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="permissionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="savePermissions">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  UserFilled,
  Plus,
  Download,
  Search,
  RefreshRight,
  Edit,
  Lock,
  SwitchButton,
  CirclePlus
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'

// 加载状态
const loading = ref(false)

// 员工数据
const employeeList = ref([
  {
    id: 1,
    name: '张三',
    position: 'manager',
    phone: '13800138001',
    email: 'zhangsan@example.com',
    status: 'active',
    createTime: '2024-01-01 10:00:00',
    lastLoginTime: '2024-01-23 14:30:00',
    permissions: ['订单管理', '菜品管理', '库存管理', '评论管理', '数据分析', '员工管理', '系统设置', '财务报表']
  },
  {
    id: 2,
    name: '李四',
    position: 'chef',
    phone: '13800138002',
    email: 'lisi@example.com',
    status: 'active',
    createTime: '2024-01-05 14:20:00',
    lastLoginTime: '2024-01-22 18:45:00',
    permissions: ['菜品管理', '库存管理']
  },
  {
    id: 3,
    name: '王五',
    position: 'waiter',
    phone: '13800138003',
    email: 'wangwu@example.com',
    status: 'active',
    createTime: '2024-01-10 09:15:00',
    lastLoginTime: '2024-01-23 12:10:00',
    permissions: ['订单管理']
  },
  {
    id: 4,
    name: '赵六',
    position: 'cashier',
    phone: '13800138004',
    email: 'zhaoliu@example.com',
    status: 'active',
    createTime: '2024-01-15 16:30:00',
    lastLoginTime: '2024-01-23 13:50:00',
    permissions: ['订单管理', '财务报表']
  },
  {
    id: 5,
    name: '孙七',
    position: 'chef',
    phone: '13800138005',
    email: 'sunqi@example.com',
    status: 'inactive',
    createTime: '2024-01-20 11:00:00',
    lastLoginTime: '2024-01-21 17:20:00',
    permissions: ['菜品管理']
  }
])

// 筛选表单
const filterForm = ref({
  keyword: '',
  position: '',
  status: ''
})

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

// 计算筛选后的员工
const filteredEmployees = computed(() => {
  let result = employeeList.value

  // 关键词搜索
  if (filterForm.value.keyword) {
    const keyword = filterForm.value.keyword.toLowerCase()
    result = result.filter(item => item.name.toLowerCase().includes(keyword))
  }

  // 职位筛选
  if (filterForm.value.position) {
    result = result.filter(item => item.position === filterForm.value.position)
  }

  // 状态筛选
  if (filterForm.value.status) {
    result = result.filter(item => item.status === filterForm.value.status)
  }

  return result
})

// 处理搜索
const handleFilter = () => {
  currentPage.value = 1
}

// 重置搜索
const resetFilter = () => {
  filterForm.value = {
    keyword: '',
    position: '',
    status: ''
  }
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
}

// 处理当前页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 导出员工
const exportEmployees = () => {
  ElMessage.info('导出员工功能开发中')
}

// 获取职位标签类型
const getPositionTagType = (position) => {
  const types = {
    manager: 'success',
    chef: 'warning',
    waiter: 'info',
    cashier: 'primary'
  }
  return types[position] || 'info'
}

// 获取职位文本
const getPositionText = (position) => {
  const texts = {
    manager: '店长',
    chef: '厨师',
    waiter: '服务员',
    cashier: '收银员'
  }
  return texts[position] || '未知职位'
}

// 添加员工对话框
const addDialogVisible = ref(false)
const addForm = ref({
  name: '',
  position: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 添加员工规则
const addRules = {
  name: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  position: [{ required: true, message: '请选择职位', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
        if (value !== addForm.value.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      }, trigger: 'blur' }
  ]
}

// 添加员工表单引用
const addFormRef = ref()

// 打开添加员工对话框
const openAddEmployeeDialog = () => {
  addForm.value = {
    name: '',
    position: '',
    phone: '',
    email: '',
    password: '',
    confirmPassword: ''
  }
  addDialogVisible.value = true
}

// 保存添加员工
const saveAddEmployee = () => {
  addFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟添加员工
      const newEmployee = {
        id: employeeList.value.length + 1,
        name: addForm.value.name,
        position: addForm.value.position,
        phone: addForm.value.phone,
        email: addForm.value.email,
        status: 'active',
        createTime: new Date().toLocaleString(),
        lastLoginTime: '',
        permissions: []
      }
      employeeList.value.push(newEmployee)
      ElMessage.success('员工添加成功')
      addDialogVisible.value = false
    }
  })
}

// 编辑员工对话框
const editDialogVisible = ref(false)
const editForm = ref({
  id: '',
  name: '',
  position: '',
  phone: '',
  email: ''
})

// 编辑员工规则
const editRules = {
  name: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  position: [{ required: true, message: '请选择职位', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 编辑员工表单引用
const editFormRef = ref()

// 打开编辑员工对话框
const openEditEmployeeDialog = (employee) => {
  editForm.value = JSON.parse(JSON.stringify(employee))
  editDialogVisible.value = true
}

// 保存编辑员工
const saveEditEmployee = () => {
  editFormRef.value.validate((valid) => {
    if (valid) {
      // 找到对应的员工并更新
      const index = employeeList.value.findIndex(item => item.id === editForm.value.id)
      if (index !== -1) {
        employeeList.value[index] = {
          ...employeeList.value[index],
          name: editForm.value.name,
          position: editForm.value.position,
          phone: editForm.value.phone,
          email: editForm.value.email
        }
        ElMessage.success('员工编辑成功')
        editDialogVisible.value = false
      }
    }
  })
}

// 权限分配对话框
const permissionDialogVisible = ref(false)
const currentEmployee = ref({})
const currentPermissions = ref([])

// 打开权限分配对话框
const openPermissionDialog = (employee) => {
  currentEmployee.value = JSON.parse(JSON.stringify(employee))
  currentPermissions.value = [...employee.permissions]
  permissionDialogVisible.value = true
}

// 保存权限分配
const savePermissions = () => {
  // 找到对应的员工并更新权限
  const index = employeeList.value.findIndex(item => item.id === currentEmployee.value.id)
  if (index !== -1) {
    employeeList.value[index].permissions = [...currentPermissions.value]
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
  }
}

// 切换员工状态
const toggleStatus = (employee) => {
  const action = employee.status === 'active' ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}员工 ${employee.name} 吗？`, `${action}员工`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: employee.status === 'active' ? 'warning' : 'success'
  }).then(() => {
    employee.status = employee.status === 'active' ? 'inactive' : 'active'
    ElMessage.success(`员工已${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

// 初始化
onMounted(() => {
  // 加载员工数据
  loadEmployees()
})

// 加载员工数据
const loadEmployees = () => {
  loading.value = true
  // 模拟从API获取员工数据
  setTimeout(() => {
    loading.value = false
  }, 500)
}
</script>

<style scoped>
.merchant-employee-page {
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

/* 员工筛选 */
.employee-filter {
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

/* 员工列表 */
.employee-list {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

/* 权限分配对话框 */
.permission-dialog {
  .permission-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 20px;
    color: #303133;
  }

  .permission-content {
    .permission-group {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;

      .el-checkbox {
        margin-right: 0;
      }
    }
  }
}
</style>