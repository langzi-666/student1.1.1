/**
 * 班级管理API接口（管理员端）
 */

import request from '@/utils/request'

/**
 * 查询班级列表（用于下拉选择）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码（从1开始）
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.classNo - 班级编号（可选）
 * @param {string} params.className - 班级名称（可选）
 * @param {string} params.grade - 年级（可选）
 * @returns {Promise} 返回班级列表分页结果
 */
export function getClassList(params) {
  return request.get('/admin/classes', { params })
}

/**
 * 获取所有班级（不分页，用于下拉选择）
 * @param {Object} params - 查询参数
 * @param {string} params.classNo - 班级编号（可选）
 * @param {string} params.className - 班级名称（可选）
 * @param {string} params.grade - 年级（可选）
 * @returns {Promise} 返回班级列表
 */
export function getAllClasses(params = {}) {
  // 设置一个较大的pageSize来获取所有班级
  return request.get('/admin/classes', { 
    params: {
      ...params,
      pageNum: 1,
      pageSize: 1000
    }
  })
}

/**
 * 根据ID查询班级详情
 * @param {number} id - 班级ID
 * @returns {Promise} 返回班级详细信息
 */
export function getClassById(id) {
  return request.get(`/admin/classes/${id}`)
}

/**
 * 添加班级
 * @param {Object} classData - 班级信息
 * @param {string} classData.classNo - 班级编号（必填）
 * @param {string} classData.className - 班级名称（必填）
 * @param {string} classData.grade - 年级（可选）
 * @param {string} classData.major - 专业（可选）
 * @param {string} classData.teacher - 班主任（可选）
 * @returns {Promise} 返回添加的班级信息
 */
export function addClass(classData) {
  return request.post('/admin/classes', classData)
}

/**
 * 修改班级信息
 * @param {number} id - 班级ID
 * @param {Object} classData - 班级信息
 * @returns {Promise} 返回修改后的班级信息
 */
export function updateClass(id, classData) {
  return request.put(`/admin/classes/${id}`, classData)
}

/**
 * 删除班级（逻辑删除）
 * @param {number} id - 班级ID
 * @returns {Promise} 返回删除结果
 */
export function deleteClass(id) {
  return request.delete(`/admin/classes/${id}`)
}

/**
 * 查询班级学生列表
 * @param {number} id - 班级ID
 * @returns {Promise} 返回该班级下的所有学生列表
 */
export function getStudentsByClassId(id) {
  return request.get(`/admin/classes/${id}/students`)
}

