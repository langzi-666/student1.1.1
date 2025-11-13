/**
 * 成绩管理API接口
 */

import request from '@/utils/request'

export function getGradeList(params) {
  return request.get('/admin/grades', { params })
}

export function getGradeById(id) {
  return request.get(`/admin/grades/${id}`)
}

export function addGrade(gradeData) {
  return request.post('/admin/grades', gradeData)
}

export function updateGrade(id, gradeData) {
  return request.put(`/admin/grades/${id}`, gradeData)
}

export function deleteGrade(id) {
  return request.delete(`/admin/grades/${id}`)
}

// 学生端API
export function getStudentGrades(studentId) {
  return request.get(`/student/grades/${studentId}`)
}

