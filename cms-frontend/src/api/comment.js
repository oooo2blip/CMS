import request from '@/utils/request'

export function getCommentsByArticle(articleId) {
  return request({
    url: `/public/comments/article/${articleId}`,
    method: 'get'
  })
}

export function createComment(data) {
  return request({
    url: '/public/comments',
    method: 'post',
    data
  })
}

export function getAdminComments(params) {
  return request({
    url: '/admin/comments',
    method: 'get',
    params
  })
}

export function getAdminComment(id) {
  return request({
    url: `/admin/comments/${id}`,
    method: 'get'
  })
}

export function updateCommentStatus(id, status) {
  return request({
    url: `/admin/comments/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function deleteComment(id) {
  return request({
    url: `/admin/comments/${id}`,
    method: 'delete'
  })
}
