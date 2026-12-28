import { describe, it, expect, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import Antd from 'ant-design-vue'
import ICrud from '@/components/ICrud.vue'
import permission from '@/directives/permission'

describe('业务列表', () => {
  it('只读用户看不到写按钮，翻页后搜索从第一页开始', async () => {
    const style = window.getComputedStyle.bind(window)
    vi.stubGlobal('getComputedStyle', (el: Element) => style(el))
    vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
    const api = {
      page: vi.fn().mockResolvedValue({ list: [{ id: '1', name: '测试商品' }], size: 12 }),
      add: vi.fn(), del: vi.fn(), update: vi.fn()
    }
    const wrapper = mount(ICrud, {
      global: { plugins: [Antd], directives: { permission } },
      props: { title: '商品', fields: [{ name: 'name', label: '名称', required: true, numeric: false }],
        permission: 'biz:product', api }
    })
    try {
      await flushPromises()
      expect(wrapper.text()).toContain('测试商品')
      expect(wrapper.text()).not.toMatch(/新\s*增|编\s*辑|删\s*除/)
      await wrapper.get('.ant-pagination-item-2').trigger('click')
      await flushPromises()
      expect(api.page).toHaveBeenLastCalledWith({ pageIndex: 2, pageSize: 10, keyword: '' })
      await wrapper.get('input').setValue('商品')
      await wrapper.get('button').trigger('click')
      await flushPromises()
      expect(api.page).toHaveBeenLastCalledWith({ pageIndex: 1, pageSize: 10, keyword: '商品' })
    } finally {
      wrapper.unmount()
      vi.unstubAllGlobals()
    }
  })
})
