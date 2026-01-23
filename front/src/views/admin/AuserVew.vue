<template>
  <div class="admin-user">
    <div class="admin-header">
      <h2>用户管理</h2>
      <p>管理所有学生用户账号</p>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、姓名或学号"
          clearable
          prefix-icon="el-icon-search"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="filter-box">
        <el-select v-model="statusFilter" placeholder="用户状态" clearable>
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="禁用" value="0"></el-option>
        </el-select>
        <el-button type="success" @click="handleAddUser">新增用户</el-button>
      </div>
    </div>
    
    <!-- 用户列表 -->
    <div class="user-list">
      <el-table :data="userList" style="width: 100%">
        <el-table-column prop="id" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="phone" label="手机号码" width="150" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEditUser(scope.row)">
              编辑
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(scope.row)">
              重置密码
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
    
    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增用户' : '编辑用户'"
      width="500px"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="学号" required>
          <el-input v-model="form.studentId" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="form.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" v-if="dialogType === 'add'" required>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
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
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

// 搜索和筛选
const searchKeyword = ref('')
const statusFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(200)

// 对话框
const dialogVisible = ref(false)
const dialogType = ref('add')
const form = reactive({
  id: '',
  username: '',
  name: '',
  studentId: '',
  phone: '',
  email: '',
  password: '',
  status: 1
})

// 模拟用户数据
const userList = ref([
  {
    id: 1,
    username: 'zhangsan',
    name: '张三',
    studentId: '20210001',
    phone: '13800138001',
    email: 'zhangsan@example.com',
    status: 1,
    createTime: '2024-01-01 10:00:00'
  },
  {
    id: 2,
    username: 'lisi',
    name: '李四',
    studentId: '20210002',
    phone: '13800138002',
    email: 'lisi@example.com',
    status: 1,
    createTime: '2024-01-01 10:30:00'
  },
  {
    id: 3,
    username: 'wangwu',
    name: '王五',
    studentId: '20210003',
    phone: '13800138003',
    email: 'wangwu@example.com',
    status: 0,
    createTime: '2024-01-01 11:00:00'
  },
  {
    id: 4,
    username: 'zhaoliu',
    name: '赵六',
    studentId: '20210004',
    phone: '13800138004',
    email: 'zhaoliu@example.com',
    status: 1,
    createTime: '2024-01-01 11:30:00'
  },
  {
    id: 5,
    username: 'sunqi',
    name: '孙七',
    studentId: '20210005',
    phone: '13800138005',
    email: 'sunqi@example.com',
    status: 1,
    createTime: '2024-01-01 12:00:00'
  }
])

// 搜索
function handleSearch() {
  // 实际项目中这里会调用API进行搜索
  console.log('搜索关键词:', searchKeyword.value)
  console.log('状态筛选:', statusFilter.value)
}

// 新增用户
function handleAddUser() {
  dialogType.value = 'add'
  Object.assign(form, {
    id: '',
    username: '',
    name: '',
    studentId: '',
    phone: '',
    email: '',
    password: '',
    status: 1
  })
  dialogVisible.value = true
}

// 编辑用户
function handleEditUser(row) {
  dialogType.value = 'edit'
  Object.assign(form, {
    id: row.id,
    username: row.username,
    name: row.name,
    studentId: row.studentId,
    phone: row.phone,
    email: row.email,
    status: row.status
  })
  dialogVisible.value = true
}

// 保存用户
function handleSave() {
  // 实际项目中这里会调用API进行保存
  console.log('保存用户:', form)
  dialogVisible.value = false
}

// 切换用户状态
function handleToggleStatus(row) {
  // 实际项目中这里会调用API进行状态切换
  console.log('切换用户状态:', row.id, row.status === 1 ? 0 : 1)
  row.status = row.status === 1 ? 0 : 1
}

// 重置密码
function handleResetPassword(row) {
  // 实际项目中这里会调用API进行密码重置
  console.log('重置用户密码:', row.id)
  ElMessage.success('密码已重置为默认密码: 123456')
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
.admin-user {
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
}

.user-list {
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
}
</style>