import { createRouter, createWebHistory } from 'vue-router'
import setupRouterGuard from './guard'

// 登录页面
import Login from '../views/login/index.vue'

// 学生页面
import ShomeVew from '../views/student/ShomeVew.vue'
import Srecommend from '../views/student/Srecommend.vue'
import Scategory from '../views/student/Scategory.vue'
import Shot_Dish from '../views/student/Shot_Dish.vue'
import Scampus_Zone from '../views/student/Scampus_Zone.vue'
import Sactivity from '../views/student/Sactivity.vue'
import Sranking from '../views/student/Sranking.vue'
import SchefVew from '../views/student/SchefVew.vue'
import SorderVew from '../views/student/SorderVew.vue'
import Scomment from '../views/student/Scomment.vue'
import Sintake from '../views/student/Sintake.vue'
import Sfavorites from '../views/student/Sfavorites.vue'
import SCart from '../views/student/SCart.vue'
import Saddress from '../views/student/Saddress.vue'
import Sprofile from '../views/student/Sprofile.vue'
import Smessage from '../views/student/Smessage.vue'
import ScustomerService from '../views/student/ScustomerService.vue'
import Swallet from '../views/student/Swallet.vue'
import SproductList from '../views/student/SproductList.vue'

// 商家页面
import MhomeVew from '../views/merchant/MhomeVew.vue'
import McertVew from '../views/merchant/McertVew.vue'
import Mdata_Stat from '../views/merchant/Mdata_Stat.vue'
import MdishVew from '../views/merchant/MdishVew.vue'
import MorderVew from '../views/merchant/MorderVew.vue'
import Mcomment from '../views/merchant/Mcomment.vue'
import MinventoryVew from '../views/merchant/MinventoryVew.vue'
import MemployeeVew from '../views/merchant/MemployeeVew.vue'
import MdeliveryVew from '../views/merchant/MdeliveryVew.vue'
import Mwallet from '../views/merchant/Mwallet.vue'

// 管理员页面
import AhomeVew from '../views/admin/AhomeVew.vue'
import AuserVew from '../views/admin/AuserVew.vue'
import Amerchant from '../views/admin/Amerchant.vue'
import Acanteen from '../views/admin/Acanteen.vue'
import Aactivity from '../views/admin/Aactivity.vue'
import Aranking from '../views/admin/Aranking.vue'
import AchefVew from '../views/admin/AchefVew.vue'
import AauditVew from '../views/admin/AauditVew.vue'
import AriskVew from '../views/admin/AriskVew.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 登录页面
    {
      path: '/login',
      name: 'Login',
      component: Login
    },
    
    // 学生路由
    {
      path: '/',
      redirect: '/student/home'
    },
    {
      path: '/student',
      children: [
        {
          path: 'home',
          name: 'StudentHome',
          component: ShomeVew
        },
        {
          path: 'recommend',
          name: 'StudentRecommend',
          component: Srecommend
        },
        {
          path: 'category',
          name: 'StudentCategory',
          component: Scategory
        },
        {
          path: 'hot',
          name: 'StudentHotDish',
          component: Shot_Dish
        },
        {
          path: 'campus-zone',
          name: 'StudentCampusZone',
          component: Scampus_Zone
        },
        {
          path: 'activity',
          name: 'StudentActivity',
          component: Sactivity
        },
        {
          path: 'ranking',
          name: 'StudentRanking',
          component: Sranking
        },
        {
          path: 'chef',
          name: 'StudentChef',
          component: SchefVew
        },
        {
          path: 'order',
          name: 'StudentOrder',
          component: SorderVew
        },
        {
          path: 'comment',
          name: 'StudentComment',
          component: Scomment
        },
        {
          path: 'intake',
          name: 'StudentIntake',
          component: Sintake
        },
        {
          path: 'favorites',
          name: 'StudentFavorites',
          component: Sfavorites
        },
        {
          path: 'cart',
          name: 'StudentCart',
          component: SCart
        },
        {
          path: 'address',
          name: 'StudentAddress',
          component: Saddress
        },
        {
          path: 'profile',
          name: 'StudentProfile',
          component: Sprofile
        },
        {
          path: 'message',
          name: 'StudentMessage',
          component: Smessage
        },
        {
          path: 'customer-service',
          name: 'StudentCustomerService',
          component: ScustomerService
        },
        {
          path: 'wallet',
          name: 'StudentWallet',
          component: Swallet
        },
        {
          path: 'product-list',
          name: 'StudentProductList',
          component: SproductList
        }
      ]
    },
    
    // 商家路由
    {
      path: '/merchant',
      children: [
        {
          path: 'home',
          name: 'MerchantHome',
          component: MhomeVew
        },
        {
          path: 'cert',
          name: 'MerchantCert',
          component: McertVew
        },
        {
          path: 'data',
          name: 'MerchantData',
          component: Mdata_Stat
        },
        {
          path: 'dish',
          name: 'MerchantDish',
          component: MdishVew
        },
        {
          path: 'order',
          name: 'MerchantOrder',
          component: MorderVew
        },
        {
          path: 'comment',
          name: 'MerchantComment',
          component: Mcomment
        },
        {
          path: 'data-stat',
          name: 'MerchantDataStat',
          component: Mdata_Stat
        },
        {
          path: 'inventory',
          name: 'MerchantInventory',
          component: MinventoryVew
        },
        {
          path: 'employee',
          name: 'MerchantEmployee',
          component: MemployeeVew
        },
        {
          path: 'delivery',
          name: 'MerchantDelivery',
          component: MdeliveryVew
        },
        {
          path: 'wallet',
          name: 'MerchantWallet',
          component: Mwallet
        }
      ]
    },
    
    // 管理员路由
    {
      path: '/admin',
      children: [
        {
          path: 'home',
          name: 'AdminHome',
          component: AhomeVew
        },
        {
          path: 'user',
          name: 'AdminUser',
          component: AuserVew
        },
        {
          path: 'merchant',
          name: 'AdminMerchant',
          component: Amerchant
        },
        {
          path: 'canteen',
          name: 'AdminCanteen',
          component: Acanteen
        },
        {
          path: 'activity',
          name: 'AdminActivity',
          component: Aactivity
        },
        {
          path: 'ranking',
          name: 'AdminRanking',
          component: Aranking
        },
        {
          path: 'chef',
          name: 'AdminChef',
          component: AchefVew
        },
        {
          path: 'audit',
          name: 'AdminAudit',
          component: AauditVew
        },
        {
          path: 'risk',
          name: 'AdminRisk',
          component: AriskVew
        }
      ]
    }
  ]
})

// 设置路由守卫
setupRouterGuard(router)

export default router
