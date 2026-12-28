import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi } from '@/api/system/user'
import { listUserMenu, type MenuRecord } from '@/api/system/menu'

interface LoginForm {
  userName: string
  psd: string
  captcha: string
  captchaKey: string
  rememberMe: boolean
}

interface UserState {
  perms: string[]
  userInfo: any
  menus: MenuRecord[]
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    perms: JSON.parse(localStorage.getItem('perms') || '[]'),
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    menus: JSON.parse(localStorage.getItem('menus') || '[]')
  }),
  actions: {
    // 同域 Web：后端通过 http-only Cookie 维持登录态，前端无需手动持有/透传 token。
    // 这里只记录登录成功返回的用户信息与权限，用于页面展示与按钮级权限控制。
    async login(loginForm: LoginForm) {
      const res: any = await loginApi(loginForm)
      const data = res.data || res
      this.userInfo = data.user || data
      this.perms = data.perms || data.permissions || []
      localStorage.setItem('perms', JSON.stringify(this.perms))
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      await this.loadMenus()
      return data
    },
    async loadMenus() {
      if (!this.userInfo) return []
      const res: any = await listUserMenu()
      const list = res?.data || res || []
      this.menus = Array.isArray(list) ? list : []
      if (!this.perms.length) this.perms = this.menus.map(item => item.permissionMark).filter(Boolean)
      localStorage.setItem('perms', JSON.stringify(this.perms))
      localStorage.setItem('menus', JSON.stringify(this.menus))
      return this.menus
    },
    async logout() {
      try {
        await logoutApi()
      } finally {
        this.perms = []
        this.userInfo = null
        localStorage.removeItem('perms')
        localStorage.removeItem('userInfo')
        localStorage.removeItem('menus')
        this.menus = []
      }
    }
  }
})
