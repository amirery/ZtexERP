import axios from 'axios'
import { Message } from 'element-ui'
import { getToken } from './auth'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API || '',
  timeout: 10000
})

service.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

service.interceptors.response.use(
  response => {
    const payload = response.data
    if (payload && typeof payload.success === 'boolean') {
      if (!payload.success) {
        Message.error(payload.message || '请求失败')
        return Promise.reject(new Error(payload.message || 'Request failed'))
      }
      return payload.data
    }
    return payload
  },
  error => {
    const message =
      (error.response && error.response.data && error.response.data.message) ||
      error.message ||
      '网络请求失败'
    Message.error(message)
    return Promise.reject(error)
  }
)

export default service
