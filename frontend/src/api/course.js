/**
 * 课程管理API接口
 */

import request from '@/utils/request'

export function getCourseList(params) {
  return request.get('/admin/courses', { params })
}

export function getAllCourses() {
  return request.get('/admin/courses/all')
}

export function getCourseById(id) {
  return request.get(`/admin/courses/${id}`)
}

export function addCourse(courseData) {
  return request.post('/admin/courses', courseData)
}

export function updateCourse(id, courseData) {
  return request.put(`/admin/courses/${id}`, courseData)
}

export function deleteCourse(id) {
  return request.delete(`/admin/courses/${id}`)
}

// 学生端API
export function getStudentCourses() {
  return request.get('/student/courses')
}

export function getStudentCourseById(id) {
  return request.get(`/student/courses/${id}`)
}

