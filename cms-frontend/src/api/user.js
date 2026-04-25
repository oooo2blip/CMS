import request from '@/utils/request'

export function getUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function getUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'get'
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/admin/users/${id}/reset-password`,
    method: 'put',
    params: { newPassword }
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}
