import request from '@/utils/request'

export const pageDept = (params: any) => request.get('/apis/sys/admin/department/page', { params })
export const listDept = () => request.get('/apis/sys/admin/department/list')
export const getDept = (params: any) => request.get('/apis/sys/admin/department/get', { params })
export const addDept = (data: any) => request.post('/apis/sys/admin/department/add', data)
export const updateDept = (data: any) => request.post('/apis/sys/admin/department/update', data)
export const delDept = (data: any) => request.post('/apis/sys/admin/department/del', data)
