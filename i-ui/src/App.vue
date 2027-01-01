<template>
  <a-config-provider :locale="zhCN">
    <a-layout class="app-shell">
      <a-layout-sider v-if="!isLogin" v-model:collapsed="collapsed" collapsible breakpoint="lg" :width="248" class="app-sider">
        <div class="brand"><span class="brand-mark">i4</span><span v-if="!collapsed">i-boot4 管理台</span></div>
        <a-menu v-model:selectedKeys="selectedKeys" v-model:openKeys="openKeys" theme="dark" mode="inline" :items="menuItems" @click="onMenuClick" />
      </a-layout-sider>
      <a-layout>
        <a-layout-header v-if="!isLogin" class="app-header">
          <div class="header-title">{{ route.meta.title || currentTitle }}</div>
          <a-space>
            <AdminAssistant v-if="userStore.userInfo" />
            <a-tag color="blue">{{ userName }}</a-tag>
            <a-button type="text" class="logout-button" @click="onLogout"><LogoutOutlined />退出登录</a-button>
          </a-space>
        </a-layout-header>
        <a-layout-content class="app-content"><router-view /></a-layout-content>
      </a-layout>
    </a-layout>
  </a-config-provider>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import { useUserStore } from '@/stores/user'
import { LogoutOutlined } from '@ant-design/icons-vue'
import AdminAssistant from '@/components/AdminAssistant.vue'
import type { MenuRecord } from '@/api/system/menu'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const selectedKeys = ref<string[]>([route.path])
const openKeys = ref<string[]>([])
const collapsed = ref(false)
const menuItems = ref<any[]>([])

watch(() => route.path, (v) => (selectedKeys.value = [v]))
watch(() => userStore.menus, buildMenu, { deep: true, immediate: true })

const isLogin = computed(() => route.path === '/login')
const userName = computed(() => userStore.userInfo?.userNickName || userStore.userInfo?.userName || '管理员')
const currentTitle = computed(() => findTitle(userStore.menus, route.path) || '工作台')

function menuPath(menu: MenuRecord) {
  if (menu.outerUrl && menu.dicOuter === '1') return menu.outerUrl
  const aliases: Record<string, string> = { 'dashboard/workplace': '/dashboard', 'system/dic-type': '/system/dic', 'system/operation-log': '/system/log' }
  const path = menu.modulePath || ''
  if (!path) return ''
  if (aliases[path]) return aliases[path]
  return path.startsWith('/') ? path : `/${path.replace(/^views\//, '').replace(/\.vue$/, '')}`
}
function toItems(nodes: MenuRecord[]): any[] {
  return nodes
    .filter(m => m.dicType !== 'B' && m.dicShow !== '0' && m.dicStatus !== '0')
    .sort((a, b) => (a.firstSort || 0) - (b.firstSort || 0))
    .map(m => {
      const children = m.children?.length ? toItems(m.children) : []
      return {
        key: menuPath(m) || `menu-${m.id}`,
        label: m.menuName,
        ...(children.length ? { children } : {})
      }
    })
    .filter(m => m.children?.length || m.key.startsWith('/') || m.key.startsWith('http'))
}
function buildMenu() {
  const flat = userStore.menus || []
  const byParent = new Map<string, MenuRecord[]>()
  flat.forEach(m => { const parent = String(m.parentId ?? m.pId ?? 0); if (!byParent.has(parent)) byParent.set(parent, []); byParent.get(parent)!.push(m) })
  const attach = (parent: string): MenuRecord[] => (byParent.get(parent) || []).map(m => ({ ...m, children: attach(String(m.id)) }))
  menuItems.value = toItems(attach('0'))
  if (!menuItems.value.length && userStore.userInfo) menuItems.value = [{ key: '/dashboard', label: '工作台' }]
  openKeys.value = menuItems.value.filter(i => i.children).map(i => i.key)
}
function findTitle(nodes: MenuRecord[], path: string): string | undefined { for (const m of nodes) { if (menuPath(m) === path) return m.menuName; const child = m.children && findTitle(m.children, path); if (child) return child } }
function onMenuClick({ key }: { key: string }) {
  if (key.startsWith('/') && !key.startsWith('//')) {
    router.push(key)
  } else if (/^https?:\/\//.test(key)) {
    window.open(key, '_blank')
  }
}

async function onLogout() {
  await userStore.logout()
  router.push('/login')
}
onMounted(async () => { if (userStore.userInfo && !userStore.menus.length) { try { await userStore.loadMenus() } catch {} } })
</script>

<style>
:root { font-family: Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; color: #172033; background: #f4f7fb; }
* { box-sizing: border-box; }
body { margin: 0; }
.app-shell { min-height: 100vh; }
.app-sider { box-shadow: 2px 0 12px rgba(15, 23, 42, .08); z-index: 2; }
.brand { height: 64px; display: flex; align-items: center; gap: 10px; padding: 0 22px; color: #fff; font-weight: 700; font-size: 17px; white-space: nowrap; }
.brand-mark { width: 30px; height: 30px; display: inline-flex; align-items: center; justify-content: center; border-radius: 8px; background: #1677ff; color: #fff; font-size: 20px; font-weight: 800; }
.app-header { height: 64px; padding: 0 28px; background: #fff; border-bottom: 1px solid #e8edf5; display: flex; justify-content: space-between; align-items: center; }
.header-title { font-size: 18px; font-weight: 650; }
.logout-button { color: #c2410c !important; font-weight: 600; }
.logout-button:hover, .logout-button:focus { color: #9a3412 !important; background: #fff1f0 !important; }
.app-content { min-height: calc(100vh - 64px); padding: 24px; background: #f4f7fb; }
</style>
