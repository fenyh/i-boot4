import type { Directive } from 'vue'

/**
 * 权限判断工具
 * @param perms 需要校验的权限，支持字符串或字符串数组
 * @param userPerms 当前用户拥有的权限集合
 * @returns 是否拥有权限
 */
export function hasPermission(
  perms: string | string[] | undefined | null,
  userPerms: string[] | undefined | null
): boolean {
  if (!perms) return false
  if (!userPerms || userPerms.length === 0) return false
  // 超级权限通配
  if (userPerms.includes('*') || userPerms.includes('*:*:*')) return true
  if (Array.isArray(perms)) {
    if (perms.length === 0) return false
    return perms.some((p) => userPerms.includes(p))
  }
  if (typeof perms === 'string') {
    if (!perms) return false
    return userPerms.includes(perms)
  }
  return false
}

/**
 * v-permission 指令
 * 用法：<a-button v-permission="'system:user:add'">新增</a-button>
 *       <a-button v-permission="['system:user:add','system:user:edit']">编辑</a-button>
 * 权限来源于 localStorage 的 perms 或 Pinia userStore
 */
function getUserPerms(): string[] {
  let userPerms: string[] = []
  try {
    const raw = localStorage.getItem('perms')
    if (raw) userPerms = JSON.parse(raw)
  } catch {
    userPerms = []
  }
  // 兼容 Pinia 中存储的 perms（若已初始化）
  if (userPerms.length === 0) {
    try {
      const storeRaw = localStorage.getItem('userPerms')
      if (storeRaw) userPerms = JSON.parse(storeRaw)
    } catch {
      // ignore
    }
  }
  return userPerms
}

export const permission: Directive<HTMLElement, string | string[]> = {
  mounted(el, binding) {
    const perms = binding.value
    if (!hasPermission(perms as any, getUserPerms())) {
      el.parentNode?.removeChild(el)
    }
  },
  updated(el, binding) {
    const perms = binding.value
    if (!hasPermission(perms as any, getUserPerms())) {
      if (el.parentNode) el.parentNode.removeChild(el)
    }
  }
}

export default permission
