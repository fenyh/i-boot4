import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const businessRoutes = Object.entries(import.meta.glob('../views/business/*/List.vue')).map(([file, component]) => ({
  path: file.slice('../views'.length, -'/List.vue'.length),
  component
}))

const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...businessRoutes,
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/',
      redirect: '/dashboard'
    },
    {
      path: '/dashboard',
      name: 'Dashboard',
      component: () => import('@/views/dashboard/index.vue')
    },
    {
      path: '/system/user',
      name: 'UserList',
      component: () => import('@/views/system/user/List.vue')
    },
    {
      path: '/system/user/form',
      name: 'UserForm',
      component: () => import('@/views/system/user/Form.vue')
    },
    {
      path: '/system/role',
      name: 'RoleList',
      component: () => import('@/views/system/role/List.vue')
    },
    {
      path: '/system/role/form',
      name: 'RoleForm',
      component: () => import('@/views/system/role/Form.vue')
    },
    {
      path: '/system/menu',
      meta: { menu: 'sys:menu:list' },
      name: 'MenuList',
      component: () => import('@/views/system/menu/List.vue')
    },
    {
      path: '/system/menu/form',
      meta: { menu: 'sys:menu:list' },
      name: 'MenuForm',
      component: () => import('@/views/system/menu/Form.vue')
    },
    {
      path: '/system/dept',
      name: 'DeptList',
      component: () => import('@/views/system/dept/List.vue')
    },
    {
      path: '/system/dept/form',
      name: 'DeptForm',
      component: () => import('@/views/system/dept/Form.vue')
    },
    {
      path: '/system/dic',
      name: 'DicList',
      component: () => import('@/views/system/dic/List.vue')
    },
    {
      path: '/system/dic/form',
      name: 'DicForm',
      component: () => import('@/views/system/dic/Form.vue')
    },
    {
      path: '/system/notice',
      name: 'NoticeList',
      component: () => import('@/views/system/notice/List.vue')
    },
    {
      path: '/system/notice/form',
      name: 'NoticeForm',
      component: () => import('@/views/system/notice/Form.vue')
    },
    {
      path: '/system/log',
      name: 'LogList',
      component: () => import('@/views/system/log/List.vue')
    },
    {
      path: '/system/job',
      name: 'JobList',
      component: () => import('@/views/system/job/List.vue')
    },
    { path: '/system/param', name: 'ParamList', component: () => import('@/views/system/param/List.vue') },
    { path: '/system/param/form', name: 'ParamForm', component: () => import('@/views/system/param/Form.vue') },
    { path: '/system/post', name: 'PostList', component: () => import('@/views/system/post/List.vue') },
    { path: '/system/post/form', name: 'PostForm', component: () => import('@/views/system/post/Form.vue') },
    { path: '/system/online-user', name: 'OnlineUserList', meta: { menu: 'sys:online:user:page' }, component: () => import('@/views/system/online/List.vue') },
    { path: '/system/login-log', name: 'LoginLogList', component: () => import('@/views/system/log/LoginLog.vue') },
    { path: '/system/job-record', name: 'JobRecordList', component: () => import('@/views/system/job/List.vue') },
    { path: '/system/sentinel', name: 'SentinelList', meta: { menu: 'sys:sentinel:page' }, component: () => import('@/views/system/SentinelList.vue') },
    { path: '/system/rate-limit', name: 'RateLimitList', meta: { menu: 'sys:rate:limit:page' }, component: () => import('@/views/system/RateLimitList.vue') },
    { path: '/system/area', name: 'AreaList', component: () => import('@/views/system/area/List.vue') },
    {
      path: '/system/file',
      name: 'FileList',
      component: () => import('@/views/system/file/List.vue')
    },
    { path: '/:pathMatch(.*)*', name: 'NotImplemented', component: () => import('@/views/NotImplemented.vue') }
  ]
})

// 同域 Web：登录态由后端写入的 http-only Cookie 维持，浏览器自动携带。
// 前端仅需在登录成功（响应 data 有值）时记录 userInfo，并据此判断是否已登录。
router.beforeEach(async (to, _from, next) => {
  const userInfo = localStorage.getItem('userInfo')
  if (to.path !== '/login' && !userInfo) {
    next('/login')
  } else {
    if (to.path !== '/login' && userInfo) {
      const userStore = useUserStore()
      if (to.meta.menu || !userStore.menus.length || !userStore.perms.length) {
        try {
          await userStore.loadMenus()
        } catch {
          next('/login')
          return
        }
      }
      if (to.meta.menu && !userStore.menus.some(menu => menu.permissionMark === to.meta.menu)) {
        next('/dashboard')
        return
      }
    }
    next()
  }
})

export default router
