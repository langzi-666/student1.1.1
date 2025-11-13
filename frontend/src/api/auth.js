/**
 * 认证相关API接口
 */

import request from '@/utils/request'

/**
 * 登录接口
 * @param {Object} loginData - 登录数据
 * @param {string} loginData.role - 角色：admin（管理员）或 student（学生）
 * @param {string} loginData.username - 用户名（管理员）或学号（学生）
 * @param {string} loginData.password - 密码
 * @returns {Promise} 返回登录结果，包含token、username、role等信息
 */
export function login(loginData) {
  return request.post('/auth/login', loginData)
}

/**
 * 退出登录接口
 * @returns {Promise} 返回退出登录结果
 */
export function logout() {
  return request.post('/auth/logout')
}

/**
 * 管理员登录（便捷方法）
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @returns {Promise} 返回登录结果
 */
export function adminLogin(username, password) {
  return login({
    role: 'admin',
    username,
    password
  })
}

/**
 * 学生登录（便捷方法）
 * @param {string} studentNo - 学号
 * @param {string} password - 密码
 * @returns {Promise} 返回登录结果
 */
export function studentLogin(studentNo, password) {
  return login({
    role: 'student',
    username: studentNo,
    password
  })
}

