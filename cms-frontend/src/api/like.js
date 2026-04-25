import request from '@/utils/request'

export function toggleLike(articleId) {
  return request({
    url: `/public/likes/toggle/${articleId}`,
    method: 'post'
  })
}

export function getLikeStatus(articleId) {
  return request({
    url: `/public/likes/status/${articleId}`,
    method: 'get'
  })
}

export function getLikeStatusBatch(articleIds) {
  return request({
    url: '/public/likes/status/batch',
    method: 'post',
    data: articleIds
  })
}
