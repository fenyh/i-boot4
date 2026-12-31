import request from '@/utils/request'

export const pageJob = (params: any) => request.get('/apis/sys/admin/job/page', { params })
export const startJob = (data: { jobName: string }) => request.post('/apis/sys/admin/job/start', data)
export const changeJobStatus = (data: { jobName: string; dicStatus: string }) => request.post('/apis/sys/admin/job/change/status', data)
export const pageJobRecord = (params: any) => request.get('/apis/sys/admin/job/record/page', { params })
type JobSettings = { jobName: string; jobCron: string; jobDesc: string; jobParam: string }
export const previewJob = (data: JobSettings) => request.post('/apis/sys/admin/job/preview', data)
export const configureJob = (data: JobSettings) => request.post('/apis/sys/admin/job/configure', data)
