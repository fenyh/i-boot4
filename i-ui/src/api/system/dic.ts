import request from '@/utils/request'

export const pageDicType = (params: any) => request.get('/apis/sys/admin/dic/type/page', { params })
export const getDicType = (params: any) => request.get('/apis/sys/admin/dic/type/get', { params })
export const addDicType = (data: any) => request.post('/apis/sys/admin/dic/type/add', data)
export const updateDicType = (data: any) => request.post('/apis/sys/admin/dic/type/update', data)
export const delDicType = (data: any) => request.post('/apis/sys/admin/dic/type/del', data)

export const getDicData = (params: any) => request.get('/apis/sys/admin/dic/data/get', { params })
export const addDicData = (data: any) => request.post('/apis/sys/admin/dic/data/add', data)
export const updateDicData = (data: any) => request.post('/apis/sys/admin/dic/data/update', data)
export const delDicData = (data: any) => request.post('/apis/sys/admin/dic/data/del', data)

export const allDicType = (params: any) => request.get('/apis/sys/admin/dic/type/all', { params })
export const oneDicType = (params: any) => request.get('/apis/sys/admin/dic/type/one', { params })
export const oneDicTypeList = (params: any) => request.get('/apis/sys/admin/dic/type/list', { params })
