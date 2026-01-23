// 路由守卫，防止页面互串

// 检查用户是否已登录
const isLoggedIn = () => {
  return localStorage.getItem('role') !== null
}

// 检查用户角色是否有权限访问路由
const hasPermission = (role, path) => {
  // 学生路由
  if (path.startsWith('/student/') && role === 'student') {
    return true
  }
  // 商家路由
  if (path.startsWith('/merchant/') && role === 'merchant') {
    return true
  }
  // 管理员路由
  if (path.startsWith('/admin/') && role === 'admin') {
    return true
  }
  // 登录页面允许所有访问
  if (path === '/login') {
    return true
  }
  return false
}

// 路由守卫函数
const setupRouterGuard = (router) => {
  router.beforeEach((to, from, next) => {
    const role = localStorage.getItem('role')
    
    // 如果用户未登录，重定向到登录页面
    if (!isLoggedIn() && to.path !== '/login') {
      next('/login')
      return
    }
    
    // 如果用户已登录，检查权限
    if (isLoggedIn()) {
      if (hasPermission(role, to.path)) {
        next()
      } else {
        // 根据角色重定向到对应首页
        if (role === 'student') {
          next('/student/home')
        } else if (role === 'merchant') {
          next('/merchant/home')
        } else if (role === 'admin') {
          next('/admin/home')
        } else {
          next('/login')
        }
      }
    } else {
      next()
    }
  })
}

export default setupRouterGuard
