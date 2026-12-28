import request from '@/utils/request'
export const pageParam = (params: any) => request.get('/apis/sys/admin/param/page', { params })
export const getParam = (params: any) => request.get('/apis/sys/admin/param/get', { params })
export const addParam = (data: any) => request.post('/apis/sys/admin/param/add', data)
export const updateParam = (data: any) => request.post('/apis/sys/admin/param/update', data)
export const delParam = (data: any) => request.post('/apis/sys/admin/param/del', data)
