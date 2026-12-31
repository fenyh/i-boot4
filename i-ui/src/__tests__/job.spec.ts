import { afterEach, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import Antd from 'ant-design-vue'
import request from '@/utils/request'
import permission from '@/directives/permission'
import JobList from '@/views/system/job/List.vue'

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
  localStorage.clear()
})

it.each([true, false])('任务列表按权限展示操作，允许管理：%s', async allowed => {
  const style = window.getComputedStyle.bind(window)
  vi.stubGlobal('getComputedStyle', (el: Element) => style(el))
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  const router = createRouter({ history: createMemoryHistory(), routes: [
    { path: '/system/job', name: 'JobList', component: JobList },
    { path: '/system/job-record', name: 'JobRecordList', component: JobList }
  ] })
  await router.push('/system/job')
  const perms = allowed ? ['sys:job:configure', 'sys:job:changeStatus', 'sys:job:start', 'sys:job:record:page'] : ['sys:job:page']
  localStorage.setItem('perms', JSON.stringify(perms))
  vi.spyOn(request, 'get').mockResolvedValue({ data: { list: [{ id: '123', jobName: 'daily', dicStatus: '0' }], size: 1 } })
  const post = vi.spyOn(request, 'post').mockResolvedValue({ data: true })
  const wrapper = mount(JobList, { global: { plugins: [Antd, router], directives: { permission } } })
  await flushPromises()
  expect(wrapper.text()).toContain('daily')
  const buttons = wrapper.findAll('button')
  for (const label of ['启用', '配置', '执行一次']) {
    expect(buttons.some(button => button.text().replaceAll(' ', '') === label)).toBe(allowed)
  }
  if (allowed) {
    await buttons.find(b => b.text().replaceAll(' ', '') === '启用')!.trigger('click')
    expect(post).toHaveBeenCalledWith('/apis/sys/admin/job/change/status', { jobName: 'daily', dicStatus: '1' })
  }
  wrapper.unmount()
})
