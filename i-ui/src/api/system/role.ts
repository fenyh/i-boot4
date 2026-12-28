import request from '@/utils/request'

export const listRole = (params: any) => request.get('/apis/sys/admin/role/page', { params })
export const listAllRole = (params?: any) => request.get('/apis/sys/admin/role/list', { params })
export const getRole = (params: any) => request.get('/apis/sys/admin/role/get', { params })
export const addRole = (data: any) => request.post('/apis/sys/admin/role/add', data)
export const updateRole = (data: any) => request.post('/apis/sys/admin/role/update', data)
export const delRole = (data: any) => request.post('/apis/sys/admin/role/del', data)
export const getRoleMenu = (params: any) => request.get('/apis/sys/admin/role/menu/get', { params })
export const addRoleMenu = (data: any) => request.post('/apis/sys/admin/role/menu/add', data)
export const addRoleUser = (data: any) => request.post('/apis/sys/admin/role/user/add', data)
export const listRoleUser = (params: any) => request.get('/apis/sys/admin/role/user/list', { params })
