import request from '@/utils/request'

export function getAllConfigs() {
  return request({
    url: '/admin/site-config',
    method: 'get'
  })
}

export function getConfigByKey(key) {
  return request({
    url: `/admin/site-config/${key}`,
    method: 'get'
  })
}

export function updateConfigs(configs) {
  return request({
    url: '/admin/site-config',
    method: 'put',
    data: configs
  })
}

export function getBasicSettings() {
  return request({
    url: '/admin/site-config/basic',
    method: 'get'
  })
}

export function saveBasicSettings(settings) {
  return request({
    url: '/admin/site-config/basic',
    method: 'put',
    data: settings
  })
}

export function getEmailSettings() {
  return request({
    url: '/admin/site-config/email',
    method: 'get'
  })
}

export function saveEmailSettings(settings) {
  return request({
    url: '/admin/site-config/email',
    method: 'put',
    data: settings
  })
}

export function getSecuritySettings() {
  return request({
    url: '/admin/site-config/security',
    method: 'get'
  })
}

export function saveSecuritySettings(settings) {
  return request({
    url: '/admin/site-config/security',
    method: 'put',
    data: settings
  })
}
