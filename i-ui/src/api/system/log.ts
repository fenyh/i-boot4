import request from '@/utils/request'

export const pageOperationLog = (params: any) => request.get('/apis/sys/admin/operation/log/page', { params })
export const getOperationLog = (params: any) => request.get('/apis/sys/admin/operation/log/get', { params })
export const pageLoginLog = (params: any) => request.get('/apis/sys/admin/login/log/page', { params })
export const pageJobRecord = (params: any) => request.get('/apis/sys/admin/job/record/page', { params })
