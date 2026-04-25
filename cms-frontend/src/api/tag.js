import request from '@/utils/request'

export function getTags() {
  return request({
    url: '/public/tags',
    method: 'get'
  })
}

export function getTag(id) {
  return request({
    url: `/public/tags/${id}`,
    method: 'get'
  })
}

export function getAdminTags(params) {
  return request({
    url: '/admin/tags',
    method: 'get',
    params
  })
}

export function getAdminTagList() {
  return request({
    url: '/admin/tags/list',
    method: 'get'
  })
}

export function getAdminTag(id) {
  return request({
    url: `/admin/tags/${id}`,
    method: 'get'
  })
}

export function createTag(data) {
  return request({
    url: '/admin/tags',
    method: 'post',
    data
  })
}

export function updateTag(id, data) {
  return request({
    url: `/admin/tags/${id}`,
    method: 'put',
    data
  })
}

export function updateTagStatus(id, status) {
  return request({
    url: `/admin/tags/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function deleteTag(id) {
  return request({
    url: `/admin/tags/${id}`,
    method: 'delete'
  })
}
