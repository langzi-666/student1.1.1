/**
 * 学生管理API接口（管理员端）
 */

import request from '@/utils/request'

/**
 * 查询学生列表
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码（从1开始）
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.studentNo - 学号（可选）
 * @param {string} params.name - 姓名（可选）
 * @param {number} params.classId - 班级ID（可选）
 * @returns {Promise} 返回学生列表分页结果
 */
export function getStudentList(params) {
  return request.get('/admin/students', { params })
}

/**
 * 根据ID查询学生详情
 * @param {number} id - 学生ID
 * @returns {Promise} 返回学生详细信息
 */
export function getStudentById(id) {
  return request.get(`/admin/students/${id}`)
}

/**
 * 添加学生
 * @param {Object} studentData - 学生信息
 * @param {string} studentData.studentNo - 学号（必填）
 * @param {string} studentData.name - 姓名（必填）
 * @param {string} studentData.password - 密码（必填，6-20字符）
 * @param {number} studentData.classId - 班级ID（必填）
 * @param {string} studentData.gender - 性别（可选，男/女）
 * @param {number} studentData.age - 年龄（可选）
 * @param {string} studentData.phone - 联系电话（可选）
 * @param {string} studentData.email - 电子邮箱（可选）
 * @param {string} studentData.address - 家庭住址（可选）
 * @param {string} studentData.enrollmentDate - 入学日期（可选，格式：YYYY-MM-DD）
 * @returns {Promise} 返回添加的学生信息
 */
export function addStudent(studentData) {
  return request.post('/admin/students', studentData)
}

/**
 * 修改学生信息
 * @param {number} id - 学生ID
 * @param {Object} studentData - 学生信息
 * @param {string} studentData.name - 姓名（可选）
 * @param {number} studentData.classId - 班级ID（可选）
 * @param {string} studentData.gender - 性别（可选，男/女）
 * @param {number} studentData.age - 年龄（可选）
 * @param {string} studentData.phone - 联系电话（可选）
 * @param {string} studentData.email - 电子邮箱（可选）
 * @param {string} studentData.address - 家庭住址（可选）
 * @param {string} studentData.enrollmentDate - 入学日期（可选，格式：YYYY-MM-DD）
 * @param {number} studentData.status - 状态（可选）
 * @returns {Promise} 返回修改后的学生信息
 */
export function updateStudent(id, studentData) {
  return request.put(`/admin/students/${id}`, studentData)
}

/**
 * 删除学生（逻辑删除）
 * @param {number} id - 学生ID
 * @returns {Promise} 返回删除结果
 */
export function deleteStudent(id) {
  return request.delete(`/admin/students/${id}`)
}

/**
 * ========== 学生端API接口 ==========
 */

/**
 * 获取学生个人信息
 * @param {number} id - 学生ID
 * @returns {Promise} 返回学生详细信息
 */
export function getStudentProfile(id) {
  return request.get(`/student/profile/${id}`)
}

/**
 * 修改密码
 * @param {number} id - 学生ID
 * @param {Object} passwordData - 密码修改信息
 * @param {string} passwordData.oldPassword - 原密码（必填）
 * @param {string} passwordData.newPassword - 新密码（必填，6-20字符）
 * @returns {Promise} 返回修改结果
 */
export function changePassword(id, passwordData) {
  return request.put(`/student/password/${id}`, passwordData)
}

