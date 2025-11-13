/**
 * 数据统计API接口
 */

import request from '@/utils/request'

export function getStatistics() {
  return request.get('/admin/statistics')
}

