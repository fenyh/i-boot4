import request from '@/utils/request'

export const pageNotice = (params: any) => request.get('/apis/sys/admin/notice/page', { params })
export const getNotice = (params: any) => request.get('/apis/sys/admin/notice/get', { params })
export const addNotice = (data: any) => request.post('/apis/sys/admin/notice/add', data)
export const updateNotice = (data: any) => request.post('/apis/sys/admin/notice/update', data)
export const delNotice = (data: any) => request.post('/apis/sys/admin/notice/del', data)
