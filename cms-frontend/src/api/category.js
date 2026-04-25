import request from '@/utils/request'

export function getCategories() {
  return request({
    url: '/public/categories',
    method: 'get'
  })
}

export function getCategory(id) {
  return request({
    url: `/public/categories/${id}`,
    method: 'get'
  })
}

export function getAdminCategories(params) {
  return request({
    url: '/admin/categories',
    method: 'get',
    params
  })
}

export function getAdminCategoryList() {
  return request({
    url: '/admin/categories/list',
    method: 'get'
  })
}

export function getAdminCategory(id) {
  return request({
    url: `/admin/categories/${id}`,
    method: 'get'
  })
}

export function createCategory(data) {
  return request({
    url: '/admin/categories',
    method: 'post',
    data
  })
}

export function updateCategory(id, data) {
  return request({
    url: `/admin/categories/${id}`,
    method: 'put',
    data
  })
}

export function updateCategoryStatus(id, status) {
  return request({
    url: `/admin/categories/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function deleteCategory(id) {
  return request({
    url: `/admin/categories/${id}`,
    method: 'delete'
  })
}
