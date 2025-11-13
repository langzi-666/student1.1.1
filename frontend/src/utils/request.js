/**
 * HTTP请求封装
 * 基于Axios封装统一的请求和响应拦截器
 * 
 * @author Student Management System
 * @version 1.0
 */

import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '@/router'
import { getToken, clearAuth } from '@/utils/auth'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

/**
 * 请求拦截器
 * 在发送请求之前统一处理：添加Token、设置Content-Type等
 */
request.interceptors.request.use(
  config => {
    // 从本地存储获取Token并添加到请求头
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    // 确保POST/PUT/PATCH请求的Content-Type正确设置
    if (config.method === 'post' || config.method === 'put' || config.method === 'patch') {
      config.headers['Content-Type'] = config.headers['Content-Type'] || 'application/json'
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理响应数据：错误处理、状态码处理等
 */
request.interceptors.response.use(
  response => {
    const res = response.data
    // 如果返回的code不是200，说明请求失败
    if (res.code !== 200) {
      const errorMessage = res.message || '请求失败'
      message.error(errorMessage)
      return Promise.reject(new Error(errorMessage))
    }
    return res
  },
  error => {
    // 处理HTTP错误
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 400:
          // 请求参数错误
          message.error(data?.message || '请求参数错误，请检查输入内容')
          break
        case 401:
          // 未授权，清除认证信息并跳转到登录页
          clearAuth()
          router.push({
            path: '/login',
            query: { redirect: router.currentRoute.value.fullPath }
          })
          message.error(data?.message || '登录已过期，请重新登录')
          break
        case 403:
          // 禁止访问
          message.error(data?.message || '没有权限访问该资源')
          break
        case 404:
          // 资源不存在
          message.error(data?.message || '请求的资源不存在')
          break
        case 500:
          // 服务器错误
          message.error(data?.message || '服务器错误，请稍后重试')
          break
        case 502:
          // 网关错误
          message.error('网关错误，请稍后重试')
          break
        case 503:
          // 服务不可用
          message.error('服务暂时不可用，请稍后重试')
          break
        case 504:
          // 网关超时
          message.error('请求超时，请稍后重试')
          break
        default:
          message.error(data?.message || `请求失败：${status}`)
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
        // 请求超时
        message.error('请求超时，请检查网络连接或稍后重试')
      } else {
        // 网络错误
        message.error('网络错误，请检查网络连接')
      }
    } else {
      // 其他错误
      if (error.message && error.message.includes('timeout')) {
        message.error('请求超时，请稍后重试')
      } else {
        message.error(error.message || '请求失败')
      }
    }
    
    return Promise.reject(error)
  }
)

export default request

