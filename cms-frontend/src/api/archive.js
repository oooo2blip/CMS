import request from '@/utils/request'

export function getArchives() {
  return request({
    url: '/public/archives',
    method: 'get'
  })
}
