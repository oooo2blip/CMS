import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/admin/statistics/overview',
    method: 'get'
  })
}

export function getCategoryStatistics() {
  return request({
    url: '/admin/statistics/category',
    method: 'get'
  })
}

export function getArticleTrend(days = 7) {
  return request({
    url: '/admin/statistics/article-trend',
    method: 'get',
    params: { days }
  })
}

export function getViewTrend(days = 7) {
  return request({
    url: '/admin/statistics/view-trend',
    method: 'get',
    params: { days }
  })
}
