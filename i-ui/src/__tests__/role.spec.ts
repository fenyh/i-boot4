import { afterEach, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import Antd from 'ant-design-vue'
import request from '@/utils/request'
import permission from '@/directives/permission'
import RoleList from '@/views/system/role/List.vue'

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
  localStorage.clear()
})

it('角色授权保留长 ID，勾选页面不会自动授予全部操作', async () => {
  const style = window.getComputedStyle.bind(window)
  vi.stubGlobal('getComputedStyle', (el: Element) => style(el))
  vi.stubGlobal('matchMedia', () => ({ matches: false, addListener() {}, removeListener() {} }))
  localStorage.setItem('perms', JSON.stringify(['sys:role:menu:add']))
  const roleId = '2138849663460229121'
  const pageId = '182399024508125185'
  const api = vi.spyOn(request, 'get')
    .mockResolvedValueOnce({ data: { list: [{ id: roleId, roleName: '运营' }], size: 1 } })
    .mockResolvedValueOnce({ data: { menuIds: [], menuList: [
      { id: pageId, menuName: '流控配置' },
      { id: '182399024508125186', pId: pageId, menuName: '新增' }
    ] } })
  const save = vi.spyOn(request, 'post').mockResolvedValue({ data: true })
  const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/', component: RoleList }] })
  const wrapper = mount(RoleList, {
    global: { plugins: [Antd, router], directives: { permission }, stubs: { DictText: true } }
  })
  try {
    await flushPromises()
    await wrapper.get('.ant-table-row button').trigger('click')
    await flushPromises()
    expect(api).toHaveBeenLastCalledWith('/apis/sys/admin/role/menu/get', { params: { id: roleId } })
    const boxes = document.querySelectorAll<HTMLElement>('.ant-modal .ant-tree-checkbox')
    expect(boxes.length).toBe(2)
    boxes[0].click()
    await flushPromises()
    document.querySelector<HTMLButtonElement>('.ant-modal-footer .ant-btn-primary')!.click()
    await vi.waitFor(() => expect(save).toHaveBeenCalledWith('/apis/sys/admin/role/menu/add', {
      roleId, menuIds: [pageId]
    }))
  } finally {
    wrapper.unmount()
  }
})
