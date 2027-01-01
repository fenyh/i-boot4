import request from '@/utils/request'
export const pageSentinel = (params: any) => request.get('/apis/sys/admin/sentinel/rule/page', { params })
export const addSentinel = (data: any) => request.post('/apis/sys/admin/sentinel/rule/add', data)
export const updateSentinel = (data: any) => request.post('/apis/sys/admin/sentinel/rule/update', data)
export const delSentinel = (data: any) => request.post('/apis/sys/admin/sentinel/rule/del', data)
export const pageRateLimit = (params: any) => request.get('/apis/sys/admin/rate/limit/rule/page', { params })
export const addRateLimit = (data: any) => request.post('/apis/sys/admin/rate/limit/rule/add', data)
export const updateRateLimit = (data: any) => request.post('/apis/sys/admin/rate/limit/rule/update', data)
export const delRateLimit = (data: any) => request.post('/apis/sys/admin/rate/limit/rule/del', data)
