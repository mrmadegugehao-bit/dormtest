/**
 * 路由配置
 */
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

// 布局
import MainLayout from '@/layout/MainLayout.vue'

// 懒加载页面组件
const Login = () => import('@/views/Login.vue')
const Dashboard = () => import('@/views/Dashboard.vue')
const Dorms = () => import('@/views/Dorms.vue')
const Rooms = () => import('@/views/Rooms.vue')
const Checkins = () => import('@/views/Checkins.vue')
const CheckinNew = () => import('@/views/CheckinNew.vue')
const Checkouts = () => import('@/views/Checkouts.vue')
const CheckoutNew = () => import('@/views/CheckoutNew.vue')
const Fees = () => import('@/views/Fees.vue')
const Keys = () => import('@/views/Keys.vue')
const Settings = () => import('@/views/Settings.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: 'ログイン', noAuth: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: 'ダッシュボード', icon: 'Odometer' }
      },
      {
        path: 'dorms',
        name: 'Dorms',
        component: Dorms,
        meta: { title: '寮管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'rooms',
        name: 'Rooms',
        component: Rooms,
        meta: { title: '部屋管理', icon: 'Grid' }
      },
      {
        path: 'checkins',
        name: 'Checkins',
        component: Checkins,
        meta: { title: '入寮管理', icon: 'UserFilled' }
      },
      {
        path: 'checkins/new',
        name: 'CheckinNew',
        component: CheckinNew,
        meta: { title: '入寮申請作成', icon: 'UserFilled', hidden: true }
      },
      {
        path: 'checkouts',
        name: 'Checkouts',
        component: Checkouts,
        meta: { title: '退寮管理', icon: 'SwitchButton' }
      },
      {
        path: 'checkouts/new',
        name: 'CheckoutNew',
        component: CheckoutNew,
        meta: { title: '退寮申請作成', icon: 'SwitchButton', hidden: true }
      },
      {
        path: 'fees',
        name: 'Fees',
        component: Fees,
        meta: { title: '寮費管理', icon: 'Money' }
      },
      {
        path: 'keys',
        name: 'Keys',
        component: Keys,
        meta: { title: '鍵管理', icon: 'Key' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: Settings,
        meta: { title: 'システム設定', icon: 'Setting' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 登录验证
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.noAuth) {
    // 登录页，已登录则跳转到仪表盘
    if (token && to.path === '/login') {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    // 需要认证的页面
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
