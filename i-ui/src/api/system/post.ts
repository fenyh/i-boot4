import request from '@/utils/request'
export const pagePost = (params: any) => request.get('/apis/sys/admin/post/page', { params })
export const listPost = () => request.get('/apis/sys/admin/post/list')
export const getPost = (params: any) => request.get('/apis/sys/admin/post/get', { params })
export const addPost = (data: any) => request.post('/apis/sys/admin/post/add', data)
export const updatePost = (data: any) => request.post('/apis/sys/admin/post/update', data)
export const delPost = (data: any) => request.post('/apis/sys/admin/post/del', data)
