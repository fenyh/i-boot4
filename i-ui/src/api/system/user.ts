import request from '@/utils/request'

export const login = (data: any) => request.post('/apis/sys/admin/user/login', data)
export const logout = () => request.post('/apis/sys/admin/user/logout')
export const listUser = (params: any) => request.get('/apis/sys/admin/user/page', { params })
export const getUser = (params: any) => request.get('/apis/sys/admin/user/get', { params })
export const addUser = (data: any) => request.post('/apis/sys/admin/user/add', data)
export const updateUser = (data: any) => request.post('/apis/sys/admin/user/update', data)
export const delUser = (data: any) => request.post('/apis/sys/admin/user/del', data)
export const resetPassword = (data: any) => request.post('/apis/sys/admin/user/reset', data)
export const changeStatus = (data: any) => request.post('/apis/sys/admin/user/changeStatus', data)

// 兼容泛化路径 /apis/system/user/list 映射到真实后端
export const listUserGeneric = (params: any) => request.get('/apis/system/user/list', { params })
