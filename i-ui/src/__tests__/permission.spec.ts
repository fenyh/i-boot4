import { describe, test, expect } from 'vitest'
import { hasPermission } from '@/directives/permission'

describe('hasPermission', () => {
  test('无 perms 应隐藏', () => expect(hasPermission('system:user:add', [])).toBe(false))
  test('拥有权限应显示', () => expect(hasPermission('system:user:add', ['system:user:add'])).toBe(true))
  test('权限不存在应隐藏', () => expect(hasPermission('system:user:del', ['system:user:add'])).toBe(false))
  test('数组权限任一命中即显示', () => expect(hasPermission(['system:user:add', 'system:user:edit'], ['system:user:edit'])).toBe(true))
  test('数组权限均不命中隐藏', () => expect(hasPermission(['system:user:add', 'system:user:edit'], ['system:role:add'])).toBe(false))
  test('空 perms 隐藏', () => expect(hasPermission('', ['system:user:add'])).toBe(false))
  test('null perms 隐藏', () => expect(hasPermission(null as any, ['system:user:add'])).toBe(false))
  test('userPerms 为空隐藏', () => expect(hasPermission('system:user:add', null as any)).toBe(false))
  test('通配权限 * 放行', () => expect(hasPermission('system:user:add', ['*'])).toBe(true))
  test('通配权限 *:*:* 放行', () => expect(hasPermission('system:user:add', ['*:*:*'])).toBe(true))
})
