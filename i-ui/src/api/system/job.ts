import request from '@/utils/request'

export const pageJob = (params: any) => request.get('/apis/sys/admin/job/page', { params })
export const startJob = (data: any) => request.post('/apis/sys/admin/job/start', data)
export const changeJobStatus = (data: any) => request.post('/apis/sys/admin/job/change/status', data)
export const pageJobRecord = (params: any) => request.get('/apis/sys/admin/job/record/page', { params })
export const configureJob = (data: { jobName: string; jobCron: string; jobDesc: string }) => request.post('/apis/sys/admin/job/configure', data)
