<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo">
        <img src="../../assets/logo.jpg" alt="校园餐厅平台" />
        <h1>青衿膳荟</h1>
        <p>校园智慧餐饮平台</p>
      </div>
      
      <div class="tab-container">
        <div 
          class="tab" 
          :class="{ active: activeTab === 'student' }"
          @click="activeTab = 'student'"
        >
          学生登录/注册
        </div>
        <div 
          class="tab" 
          :class="{ active: activeTab === 'merchant' }"
          @click="activeTab = 'merchant'"
        >
          商家登录/注册
        </div>
        <div 
          class="tab" 
          :class="{ active: activeTab === 'admin' }"
          @click="activeTab = 'admin'"
        >
          管理员登录
        </div>
      </div>
      
      <div class="form-container">
        <!-- 学生表单 -->
        <div v-if="activeTab === 'student'" class="form-content">
          <div v-if="isRegister" class="register-form">
            <h3>学生注册</h3>
            <el-form :model="studentForm" :rules="studentRules" ref="studentFormRef">
              <el-form-item label="学号" prop="studentId">
                <el-input v-model="studentForm.studentId" placeholder="请输入学号" />
              </el-form-item>
              <el-form-item label="姓名" prop="name">
                <el-input v-model="studentForm.name" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="studentForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="studentForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="studentForm.confirmPassword" type="password" placeholder="请确认密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleStudentRegister" class="btn-full">注册</el-button>
              </el-form-item>
              <el-form-item class="toggle-form">
                <span>已有账号？</span>
                <a href="javascript:void(0)" @click="isRegister = false">立即登录</a>
              </el-form-item>
            </el-form>
          </div>
          
          <div v-else class="login-form">
            <h3>学生登录</h3>
            <el-form :model="studentLoginForm" :rules="studentLoginRules" ref="studentLoginFormRef">
              <el-form-item label="学号/手机号" prop="username">
                <el-input v-model="studentLoginForm.username" placeholder="请输入学号或手机号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="studentLoginForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleStudentLogin" class="btn-full">登录</el-button>
              </el-form-item>
              <el-form-item class="toggle-form">
                <span>没有账号？</span>
                <a href="javascript:void(0)" @click="isRegister = true">立即注册</a>
              </el-form-item>
            </el-form>
          </div>
        </div>
        
        <!-- 商家表单 -->
        <div v-else-if="activeTab === 'merchant'" class="form-content">
          <div v-if="isRegister" class="register-form">
            <h3>商家注册</h3>
            <el-form :model="merchantForm" :rules="merchantRules" ref="merchantFormRef">
              <el-form-item label="商家ID" prop="merchantId">
                <el-input v-model="merchantForm.merchantId" placeholder="请输入商家ID" />
              </el-form-item>
              <el-form-item label="商家名称" prop="merchantName">
                <el-input v-model="merchantForm.merchantName" placeholder="请输入商家名称" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="merchantForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="merchantForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="merchantForm.confirmPassword" type="password" placeholder="请确认密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleMerchantRegister" class="btn-full">注册</el-button>
              </el-form-item>
              <el-form-item class="toggle-form">
                <span>已有账号？</span>
                <a href="javascript:void(0)" @click="isRegister = false">立即登录</a>
              </el-form-item>
            </el-form>
          </div>
          
          <div v-else class="login-form">
            <h3>商家登录</h3>
            <el-form :model="merchantLoginForm" :rules="merchantLoginRules" ref="merchantLoginFormRef">
              <el-form-item label="商家ID/手机号" prop="username">
                <el-input v-model="merchantLoginForm.username" placeholder="请输入商家ID或手机号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="merchantLoginForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleMerchantLogin" class="btn-full">登录</el-button>
              </el-form-item>
              <el-form-item class="toggle-form">
                <span>没有账号？</span>
                <a href="javascript:void(0)" @click="isRegister = true">立即注册</a>
              </el-form-item>
            </el-form>
          </div>
        </div>
        
        <!-- 管理员表单 -->
        <div v-else-if="activeTab === 'admin'" class="form-content">
          <div class="login-form">
            <h3>管理员登录</h3>
            <el-form :model="adminLoginForm" :rules="adminLoginRules" ref="adminLoginFormRef">
              <el-form-item label="管理员账号" prop="username">
                <el-input v-model="adminLoginForm.username" placeholder="请输入管理员账号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="adminLoginForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleAdminLogin" class="btn-full">登录</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { studentApi } from '../../api/user/student-api'
import { merchantApi } from '../../api/user/merchant-api'
import { adminApi } from '../../api/user/admin-api'

const router = useRouter()

// 状态管理
const activeTab = ref('student')
const isRegister = ref(false)

// 表单引用
const studentFormRef = ref(null)
const studentLoginFormRef = ref(null)
const merchantFormRef = ref(null)
const merchantLoginFormRef = ref(null)
const adminLoginFormRef = ref(null)

// 学生表单数据
const studentForm = reactive({
  studentId: '',
  name: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const studentRules = reactive({
  studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度至少6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== studentForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

const studentLoginForm = reactive({
  username: '',
  password: ''
})

const studentLoginRules = reactive({
  username: [{ required: true, message: '请输入学号或手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 商家表单数据
const merchantForm = reactive({
  merchantId: '',
  merchantName: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const merchantRules = reactive({
  merchantId: [{ required: true, message: '请输入商家ID', trigger: 'blur' }],
  merchantName: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度至少6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== merchantForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

const merchantLoginForm = reactive({
  username: '',
  password: ''
})

const merchantLoginRules = reactive({
  username: [{ required: true, message: '请输入商家ID或手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 管理员表单数据
const adminLoginForm = reactive({
  username: '',
  password: ''
})

const adminLoginRules = reactive({
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 学生注册
const handleStudentRegister = async () => {
  if (!studentFormRef.value) return
  await studentFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await studentApi.register({
          studentId: studentForm.studentId,
          name: studentForm.name,
          phone: studentForm.phone,
          password: studentForm.password,
          role: 'student'
        })
        ElMessage.success('注册成功')
        isRegister.value = false
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      }
    }
  })
}

// 学生登录
const handleStudentLogin = async () => {
  if (!studentLoginFormRef.value) return
  await studentLoginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        console.log('登录请求参数:', {
          username: studentLoginForm.username,
          password: studentLoginForm.password
        })
        const response = await studentApi.login({
          username: studentLoginForm.username,
          password: studentLoginForm.password,
          role: 'student'
        })
        console.log('登录响应:', response)
        localStorage.setItem('token', response.token)
        localStorage.setItem('userInfo', JSON.stringify(response.userInfo))
        localStorage.setItem('role', 'student')
        ElMessage.success('登录成功')
        router.push('/student/home')
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error(error.message || '登录失败')
      }
    }
  })
}

// 商家注册
const handleMerchantRegister = async () => {
  if (!merchantFormRef.value) return
  await merchantFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await merchantApi.register({
          merchantId: merchantForm.merchantId,
          merchantName: merchantForm.merchantName,
          phone: merchantForm.phone,
          password: merchantForm.password,
          role: 'merchant'
        })
        ElMessage.success('注册成功')
        isRegister.value = false
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      }
    }
  })
}

// 商家登录
const handleMerchantLogin = async () => {
  if (!merchantLoginFormRef.value) return
  await merchantLoginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await merchantApi.login({
          username: merchantLoginForm.username,
          password: merchantLoginForm.password,
          role: 'merchant'
        })
        localStorage.setItem('token', response.token)
        localStorage.setItem('userInfo', JSON.stringify(response.userInfo))
        localStorage.setItem('role', 'merchant')
        ElMessage.success('登录成功')
        router.push('/merchant/home')
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      }
    }
  })
}

// 管理员登录
const handleAdminLogin = async () => {
  if (!adminLoginFormRef.value) return
  await adminLoginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await adminApi.login({
          username: adminLoginForm.username,
          password: adminLoginForm.password,
          role: 'admin'
        })
        localStorage.setItem('token', response.token)
        localStorage.setItem('userInfo', JSON.stringify(response.userInfo))
        localStorage.setItem('role', 'admin')
        ElMessage.success('登录成功')
        router.push('/admin/home')
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-box {
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 450px;
  padding: 30px;
}

.logo {
  text-align: center;
  margin-bottom: 30px;
}

.logo img {
  width: 80px;
  height: 80px;
  margin-bottom: 10px;
}

.logo h1 {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.logo p {
  font-size: 14px;
  color: #666;
}

.tab-container {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid #eaeaea;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 10px;
  cursor: pointer;
  color: #666;
  transition: all 0.3s;
  border-bottom: 2px solid transparent;
}

.tab:hover {
  color: #667eea;
}

.tab.active {
  color: #667eea;
  border-bottom-color: #667eea;
  font-weight: bold;
}

.form-content h3 {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

.btn-full {
  width: 100%;
  padding: 12px;
  font-size: 16px;
}

.toggle-form {
  text-align: center;
  margin-top: 15px;
}

.toggle-form a {
  color: #667eea;
  text-decoration: none;
  margin-left: 5px;
}

.toggle-form a:hover {
  text-decoration: underline;
}

@media (max-width: 480px) {
  .login-box {
    padding: 20px;
  }
  
  .logo h1 {
    font-size: 20px;
  }
}
</style>