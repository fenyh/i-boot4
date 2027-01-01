import { afterEach, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import Antd from 'ant-design-vue'
import request from '@/utils/request'
import permission from '@/directives/permission'
import RateLimitList from '@/views/system/RateLimitList.vue'
import SentinelList from '@/views/system/SentinelList.vue'

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
  localStorage.clear()
})

it.each([
  { component: RateLimitList, mark: 'sys:rate:limit', path: 'rate/limit', fields: { limitForPeriod: 10, limitRefreshPeriod: 1, dicLimit: '1' } },
  { component: SentinelList, mark: 'sys:sentinel', path: 'sentinel', fields: { count: 10, durationInSec: 1, grade: 1, dicType: 'HOT', useLoginToken: 0 } }
])('新增 $mark 只提交本类规则的字段', async ({ component, mark, path, fields }) => {
  const style = window.getComputedStyle.bind(window)
  vi.stubGlobal('getComputedStyle', (el: Element) => style(el))
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  localStorage.setItem('perms', JSON.stringify([mark + ':add', mark + ':refresh']))
  vi.spyOn(request, 'get').mockResolvedValue({ data: { list: [], size: 0 } })
  const post = vi.spyOn(request, 'post').mockResolvedValue({ data: true })
  const wrapper = mount(component, { global: { plugins: [Antd], directives: { permission } } })
  try {
    await flushPromises()
    expect(wrapper.text()).not.toContain('刷新配置')
    await wrapper.get('.push').trigger('click')
    await flushPromises()
    const input = document.querySelector<HTMLInputElement>('.ant-modal input.ant-input')!
    document.querySelector<HTMLButtonElement>('.ant-modal-footer .ant-btn-primary')!.click()
    await vi.waitFor(() => expect(document.querySelector('.ant-modal .ant-form-item-explain-error')).toBeTruthy())
    expect(post).not.toHaveBeenCalled()
    input.value = '/apis/test'
    input.dispatchEvent(new Event('input', { bubbles: true }))
    await flushPromises()
    document.querySelector<HTMLButtonElement>('.ant-modal-footer .ant-btn-primary')!.click()
    await vi.waitFor(() => expect(post).toHaveBeenCalledWith('/apis/sys/admin/' + path + '/rule/add', {
      apiUri: '/apis/test', dicStatus: '1', message: '', ...fields
    }))
  } finally {
    wrapper.unmount()
  }
})
