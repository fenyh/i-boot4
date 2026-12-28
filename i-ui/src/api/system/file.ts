import request from '@/utils/request'

export const uploadFile = (data: FormData) =>
  request.post('/apis/sys/admin/file/upload', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })

export const getFileBySha256 = (params: any) => request.get('/apis/sys/admin/file/get', { params })

export const pageFiles = (params: any) => request.get('/apis/sys/admin/file/page', { params })

export const initChunkUpload = (params: any) =>
  request.get('/apis/sys/admin/file/part/upload/init', { params })

export const uploadChunk = (params: any, data: FormData) =>
  request.post('/apis/sys/admin/file/part/upload', data, {
    params,
    headers: { 'Content-Type': 'multipart/form-data' }
  })

export const completeChunkUpload = (data: any) =>
  request.post('/apis/sys/admin/file/part/upload/complete', data)
