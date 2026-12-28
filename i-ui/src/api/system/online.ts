import request from '@/utils/request'
export const pageOnlineUser = (data: any) => request.post('/apis/sys/admin/online/page', data)
export const kickoutUser = (data: any) => request.post('/apis/sys/admin/online/kickout', data)
export const disableUser = (data: any) => request.post('/apis/sys/admin/online/disable', data)
export const disableUserToTime = (data: any) => request.post('/apis/sys/admin/online/disable/time', data)
export const undisableUser = (data: any) => request.post('/apis/sys/admin/online/undisable', data)
