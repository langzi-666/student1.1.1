/**
 * 通知公告API接口
 */

import request from '@/utils/request'

export function getNoticeList(params) {
  return request.get('/admin/notices', { params })
}

export function getNoticeById(id) {
  return request.get(`/admin/notices/${id}`)
}

export function addNotice(noticeData) {
  return request.post('/admin/notices', noticeData)
}

export function updateNotice(id, noticeData) {
  return request.put(`/admin/notices/${id}`, noticeData)
}

export function deleteNotice(id) {
  return request.delete(`/admin/notices/${id}`)
}

export function publishNotice(id) {
  return request.put(`/admin/notices/${id}/publish`)
}

// 学生端API
export function getStudentNotices() {
  return request.get('/student/notices')
}

export function getStudentNoticeById(id) {
  return request.get(`/student/notices/${id}`)
}

