import request from '@/utils/request'

export const listMenu = (params: any) => request.get('/apis/sys/admin/menu/list', { params })
export const listUserMenu = () => request.get('/apis/sys/admin/menu/list/user')
export const getMenu = (params: any) => request.get('/apis/sys/admin/menu/get', { params })
export const addMenu = (data: any) => request.post('/apis/sys/admin/menu/add', data)
export const updateMenu = (data: any) => request.post('/apis/sys/admin/menu/update', data)
export const delMenu = (data: any) => request.post('/apis/sys/admin/menu/del', data)

export type MenuRecord = {
  id: number | string
  parentId?: number | string
  pId?: number | string
  menuName: string
  modulePath?: string
  dicType?: string
  dicShow?: string
  dicStatus?: string
  firstSort?: number
  pic?: string
  outerUrl?: string
  permissionMark?: string
  children?: MenuRecord[]
}
