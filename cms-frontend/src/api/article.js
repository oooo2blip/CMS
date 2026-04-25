import request from '@/utils/request'

export function getArticles(params) {
  return request({
    url: '/public/articles',
    method: 'get',
    params
  })
}

export function getArticle(id) {
  return request({
    url: `/public/articles/${id}`,
    method: 'get'
  })
}

export function getRecentArticles(limit = 10) {
  return request({
    url: '/public/articles/recent',
    method: 'get',
    params: { limit }
  })
}

export function getHotArticles(limit = 10) {
  return request({
    url: '/public/articles/hot',
    method: 'get',
    params: { limit }
  })
}

export function getAdminArticles(params) {
  return request({
    url: '/admin/articles',
    method: 'get',
    params
  })
}

export function getAdminArticle(id) {
  return request({
    url: `/admin/articles/${id}`,
    method: 'get'
  })
}

export function createArticle(data) {
  return request({
    url: '/admin/articles',
    method: 'post',
    data
  })
}

export function updateArticle(id, data) {
  return request({
    url: `/admin/articles/${id}`,
    method: 'put',
    data
  })
}

export function updateArticleStatus(id, status) {
  return request({
    url: `/admin/articles/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function toggleArticleTop(id) {
  return request({
    url: `/admin/articles/${id}/toggle-top`,
    method: 'put'
  })
}

export function deleteArticle(id) {
  return request({
    url: `/admin/articles/${id}`,
    method: 'delete'
  })
}
