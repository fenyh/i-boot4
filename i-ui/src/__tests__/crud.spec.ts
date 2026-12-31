import { beforeEach, afterEach, describe, it, expect, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import Antd from 'ant-design-vue'
import request from '@/utils/request'
import DictSelect from '@/components/DictSelect.vue'
import ICrud from '@/components/ICrud.vue'
import permission from '@/directives/permission'

describe('业务列表', () => {
  beforeEach(() => {
    const style = window.getComputedStyle.bind(window)
    vi.stubGlobal('getComputedStyle', (el: Element) => style(el))
    vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  })
  afterEach(() => {
    vi.restoreAllMocks()
    vi.unstubAllGlobals()
    localStorage.removeItem('perms')
  })

  it('只读用户看不到写按钮，翻页后搜索从第一页开始', async () => {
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
    }
  })

  it('字典列显示标签、按编码筛选，整数 0 编辑时正确回填', async () => {
    localStorage.setItem('perms', JSON.stringify(['biz:customer:update']))
    const get = vi.spyOn(request, 'get').mockResolvedValue({
      data: { dicDataList: [{ dicName: '不可用', dicValue: '0' }, { dicName: '可用', dicValue: '1' }] }
    })
    const api = {
      page: vi.fn().mockResolvedValue({ list: [{ id: '1', name: '客户甲', dicStatus: 0 }], size: 1 }),
      add: vi.fn(), del: vi.fn(), update: vi.fn()
    }
    const wrapper = mount(ICrud, {
      global: { plugins: [Antd], directives: { permission } },
      props: { title: '客户', permission: 'biz:customer', api, fields: [
        { name: 'dicStatus', label: '状态', numeric: true, required: false, dictType: 'sys_status_code' },
        { name: 'name', label: '名称', numeric: false, required: true }
      ] }
    })
    try {
      await flushPromises()
      expect(wrapper.get('.ant-tag').text()).toBe('不可用')
      expect(wrapper.get('input').attributes('placeholder')).toBe('搜索名称')
      await wrapper.get('input').setValue('客户')
      wrapper.getComponent(DictSelect).vm.$emit('update:modelValue', '0')
      await wrapper.get('button').trigger('click')
      expect(api.page).toHaveBeenLastCalledWith({ pageIndex: 1, pageSize: 10, keyword: '客户', dicStatus: '0' })
      await wrapper.findAll('button')[1].trigger('click')
      expect(api.page).toHaveBeenLastCalledWith({ pageIndex: 1, pageSize: 10, keyword: '' })
      await wrapper.get('[data-row-key="1"] button').trigger('click')
      await flushPromises()
      expect(document.querySelector('.ant-modal .ant-select-selection-item')?.textContent).toBe('不可用')
      expect(get).toHaveBeenCalledTimes(1)
      expect(get).toHaveBeenCalledWith('/apis/sys/admin/dic/type/one', { params: { dicTypeCode: 'sys_status_code' } })
    } finally {
      wrapper.unmount()
    }
  })

  it('文件列支持预览和替换，范围查询保留零起点', async () => {
    localStorage.setItem('perms', JSON.stringify(['biz:product:update']))
    const post = vi.spyOn(request, 'post').mockResolvedValue({ data: { url: '/apis/file/new.png' } })
    const row = { id: '1', cover: '/apis/file/old.png', manual: '/apis/file/guide.pdf', name: '产品' }
    const api = {
      page: vi.fn().mockResolvedValue({ list: [row], size: 1 }),
      add: vi.fn(), del: vi.fn(), update: vi.fn()
    }
    const wrapper = mount(ICrud, {
      global: { plugins: [Antd], directives: { permission } },
      props: { title: '商品', permission: 'biz:product', api, fields: [
        { name: 'cover', label: '封面', numeric: false, required: false, upload: 'image' },
        { name: 'manual', label: '附件', numeric: false, required: false, upload: 'attachment' },
        { name: 'name', label: '名称', numeric: false, required: true },
        { name: 'price', label: '价格', numeric: true, required: false, range: true }
      ] }
    })
    try {
      await flushPromises()
      expect(wrapper.get('input').attributes('placeholder')).toBe('搜索名称')
      expect(wrapper.get('img').attributes('src')).toBe(row.cover)
      expect(wrapper.get('a[download]').attributes('href')).toBe(row.manual)
      await wrapper.get('.ant-input-number-input').setValue('0')
      await wrapper.get('button.ant-btn-primary').trigger('click')
      expect(api.page).toHaveBeenLastCalledWith(expect.objectContaining({ priceStart: '0' }))
      await wrapper.get('[data-row-key="1"] button').trigger('click')
      await flushPromises()
      const file = new File(['image'], 'new.png', { type: 'image/png' })
      const input = document.querySelector<HTMLInputElement>('.ant-modal input[type=file]')!
      Object.defineProperty(input, 'files', { value: [file] })
      input.dispatchEvent(new Event('change', { bubbles: true }))
      await flushPromises()
      expect(post).toHaveBeenCalledWith('/apis/sys/admin/file/upload', expect.any(FormData), expect.anything())
      expect(document.querySelector('.ant-modal img')?.getAttribute('src')).toBe('/apis/file/new.png')
      expect(wrapper.get('img').attributes('src')).toBe(row.cover)
    } finally {
      wrapper.unmount()
    }
  })

  it('树形表格显示关联名称，只读用户可展开并查看明细', async () => {
    const api = {
      page: vi.fn().mockResolvedValue({ list: [
        { id: '2', parentId: '1', name: '分店' }, { id: '1', name: '总店', groupId: '42' }
      ], size: 2 }),
      choices: vi.fn().mockResolvedValue([{ label: '直营', value: '42' }]),
      details: vi.fn().mockResolvedValue([{ id: '3', itemName: '台灯' }]),
      parents: vi.fn(), add: vi.fn(), del: vi.fn(), update: vi.fn()
    }
    const wrapper = mount(ICrud, {
      global: { plugins: [Antd], directives: { permission } },
      props: { title: '客户', permission: 'biz:customer', api, fields: [
        { name: 'parentId', label: '上级', numeric: true, required: false, parent: true },
        { name: 'name', label: '名称', numeric: false, required: true },
        { name: 'groupId', label: '分组', numeric: true, required: false, lookup: true }
      ], detailFields: [{ name: 'itemName', label: '品名', numeric: false, required: true }] }
    })
    try {
      await flushPromises()
      expect(wrapper.text()).toContain('直营')
      expect(wrapper.text()).not.toContain('分店')
      await wrapper.get('.ant-table-row-expand-icon').trigger('click')
      await flushPromises()
      const child = wrapper.get('[data-row-key="2"]')
      expect(child.text()).toContain('分店')
      expect(child.text()).not.toMatch(/编\\s*辑|删\\s*除/)
      await child.get('button.ant-btn-link').trigger('click')
      await flushPromises()
      expect(api.details).toHaveBeenCalledWith('2')
      expect(document.querySelector('.ant-modal')?.textContent).toContain('台灯')
    } finally {
      wrapper.unmount()
    }
  })

  it('搜索选取文本列，编辑回填否、日期和时间，区分未设置', async () => {
    localStorage.setItem('perms', JSON.stringify(['biz:product:update']))
    const row = { id: '1', available: false, name: '商品', made: '2024-02-29', listed: '2026-12-31 16:05:02' }
    const api = {
      page: vi.fn().mockResolvedValue({ list: [row, { id: '2', available: null }], size: 2 }),
      add: vi.fn(), del: vi.fn(), update: vi.fn()
    }
    const wrapper = mount(ICrud, {
      global: { plugins: [Antd], directives: { permission } },
      props: { title: '商品', permission: 'biz:product', api, fields: [
        { name: 'available', label: '在售', numeric: false, required: false, kind: 'bool' },
        { name: 'made', label: '生产日期', numeric: false, required: false, kind: 'date' },
        { name: 'listed', label: '上架时间', numeric: false, required: false, kind: 'timestamp' },
        { name: 'name', label: '名称', numeric: false, required: true }
      ] }
    })
    try {
      await flushPromises()
      expect(wrapper.get('input').attributes('placeholder')).toBe('搜索名称')
      expect(wrapper.get('[data-row-key="1"]').text()).toContain('否')
      expect(wrapper.get('[data-row-key="2"]').text()).toContain('—')
      await wrapper.get('[data-row-key="1"] button').trigger('click')
      await flushPromises()
      expect(document.querySelector('.ant-radio-wrapper-checked')?.textContent).toContain('否')
      const dates = document.querySelectorAll<HTMLInputElement>('.ant-picker input')
      expect(Array.from(dates, el => el.value)).toEqual([row.made, row.listed])
    } finally {
      wrapper.unmount()
    }
  })
})
