<template>
  <div class="dashboard">
    <div class="welcome">
      <div>
        <div class="eyebrow">i-boot4 管理台</div>
        <h1>欢迎回来，{{ userName }}</h1>
        <p>从工作台快速进入系统管理、运行监控和数据配置。</p>
      </div>
      <a-button type="primary" @click="refresh"><ReloadOutlined />刷新菜单</a-button>
    </div>
    <a-row :gutter="16" class="stats">
      <a-col :xs="24" :sm="12" :lg="6" v-for="item in stats" :key="item.label">
        <a-card class="stat-card"><div class="stat-icon" :style="{ background: item.color }"><component :is="item.icon" /></div><div><div class="stat-label">{{ item.label }}</div><div class="stat-value">{{ item.value }}</div></div></a-card>
      </a-col>
    </a-row>
    <a-row :gutter="16">
      <a-col :xs="24" :lg="14"><a-card title="快捷入口" class="panel"><div class="quick-grid"><a-button v-for="item in quickLinks" :key="item.path" @click="router.push(item.path)"><component :is="item.icon" />{{ item.label }}</a-button></div></a-card></a-col>
      <a-col :xs="24" :lg="10"><a-card title="系统状态" class="panel"><a-list size="small"><a-list-item v-for="item in status" :key="item.label"><span>{{ item.label }}</span><a-tag :color="item.color">{{ item.value }}</a-tag></a-list-item></a-list></a-card></a-col>
    </a-row>
  </div>
</template>
<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { UserOutlined, TeamOutlined, AppstoreOutlined, FileTextOutlined, ReloadOutlined } from '@ant-design/icons-vue'
const router = useRouter(); const store = useUserStore()
const userName = computed(() => store.userInfo?.userNickName || store.userInfo?.userName || '管理员')
const stats = computed(() => [
  { label: '可用菜单', value: store.menus.filter(m => m.dicType !== 'B').length, icon: AppstoreOutlined, color: '#e6f4ff' },
  { label: '权限数量', value: store.perms.length, icon: TeamOutlined, color: '#f6ffed' },
  { label: '当前用户', value: store.userInfo?.userName || '-', icon: UserOutlined, color: '#fff7e6' },
  { label: '登录状态', value: '正常', icon: FileTextOutlined, color: '#f9f0ff' }
])
const quickLinks = [
  { label: '用户管理', path: '/system/user', icon: UserOutlined }, { label: '角色管理', path: '/system/role', icon: TeamOutlined },
  { label: '菜单管理', path: '/system/menu', icon: AppstoreOutlined }, { label: '操作日志', path: '/system/log', icon: FileTextOutlined }
]
const status = [{ label: '认证服务', value: '运行中', color: 'green' }, { label: '菜单服务', value: '已连接', color: 'blue' }, { label: '权限校验', value: '正常', color: 'green' }]
async function refresh() { await store.loadMenus() }
</script>
<style scoped>
.dashboard { max-width: 1440px; margin: 0 auto; }
.welcome { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 24px; padding: 28px 32px; background: linear-gradient(120deg, #102a43, #1d4ed8); color: #fff; border-radius: 12px; }
.eyebrow { font-size: 12px; opacity: .72; letter-spacing: .08em; text-transform: uppercase; }
h1 { margin: 8px 0; font-size: 28px; }
.welcome p { margin: 0; opacity: .78; }
.stats { margin-bottom: 16px; }
.stat-card { display: flex; align-items: center; gap: 14px; }
:deep(.stat-card .ant-card-body) { display: flex; align-items: center; gap: 14px; width: 100%; }
.stat-icon { width: 42px; height: 42px; display: flex; align-items: center; justify-content: center; border-radius: 10px; font-size: 20px; }
.stat-label { color: #64748b; font-size: 13px; }.stat-value { margin-top: 4px; font-size: 18px; font-weight: 700; color: #172033; }
.panel { margin-bottom: 16px; }.quick-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }.quick-grid :deep(.ant-btn) { height: 46px; text-align: left; }
</style>
