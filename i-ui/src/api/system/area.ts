import request from '@/utils/request'
export const getArea = (params?: any) => request.get('/apis/sys/admin/area/get', { params })
export const getAreaChildren = (params: any) => request.get('/apis/sys/admin/area/child', { params })
export const getAreaParents = (params: any) => request.get('/apis/sys/admin/area/parent', { params })
export const addArea = (data: any) => request.post('/apis/sys/admin/area/add', data)
export const updateArea = (data: any) => request.post('/apis/sys/admin/area/update', data)
export const delArea = (data: any) => request.post('/apis/sys/admin/area/del', data)
