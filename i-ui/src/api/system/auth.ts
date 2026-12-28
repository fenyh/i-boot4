import request from '@/utils/request'

// 获取图形验证码（前后端分离模式）
export const getCaptcha = () => request.get('/apis/sys/admin/captcha/get2')

// 获取 RSA 公钥，用于前端加密密码
export const getRsaPublicKey = () => request.get('/apis/sys/core/rsa/get')
