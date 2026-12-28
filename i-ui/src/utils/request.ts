import axios from 'axios'
import { message } from 'ant-design-vue'

const request = axios.create({
  baseURL: '',
  timeout: 15000
})

// 同域 Web：登录态由后端 http-only Cookie 自动携带，无需手动注入 token 请求头。
request.interceptors.request.use((config) => {
  return config
})

request.interceptors.response.use(
  (response) => {
    // 后端统一包装为 {code, data, msg}，直接透传 data
    const res = response.data
    // 业务层 code < 0 视为未授权/登录失效（如 -1：Token 失效），自动跳转登录页
    if (res && typeof res.code !== 'undefined' && res.code < 0) {
      localStorage.removeItem('perms')
      localStorage.removeItem('userInfo')
      if (location.pathname !== '/login') {
        message.error(res.msg || '登录已失效，请重新登录')
        location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || '登录已失效'))
    }
    // 业务层 code 不为 200/0 视为错误
    if (res && typeof res.code !== 'undefined' && res.code !== 200 && res.code !== 0) {
      message.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    // HTTP 401 也视为登录失效
    if (status === 401) {
      localStorage.removeItem('perms')
      localStorage.removeItem('userInfo')
      if (location.pathname !== '/login') {
        location.href = '/login'
      }
    }
    const msg = error.response?.data?.msg || error.message || '网络错误'
    message.error(msg)
    return Promise.reject(error)
  }
)

export default request
