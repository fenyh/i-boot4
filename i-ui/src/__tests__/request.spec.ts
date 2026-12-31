import { afterEach, expect, it } from 'vitest'
import { message } from 'ant-design-vue'
import request from '@/utils/request'

afterEach(() => {
  message.destroy()
  localStorage.clear()
  history.replaceState(null, '', '/')
})

it('只有登录失效业务码会清除登录态', async () => {
  history.replaceState(null, '', '/login')
  localStorage.setItem('userInfo', 'user')
  const respond = (code: number) => request.get('/example', {
    adapter: async config => ({ config, status: 200, statusText: 'OK', headers: {}, data: { code, msg: '失败' } })
  })
  for (const code of [-1, 3104]) {
    await expect(respond(code)).rejects.toThrow('失败')
    expect(localStorage.getItem('userInfo')).toBe('user')
  }
  await expect(respond(3103)).rejects.toThrow('失败')
  expect(localStorage.getItem('userInfo')).toBeNull()
})
