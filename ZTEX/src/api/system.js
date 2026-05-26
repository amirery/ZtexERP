import request from '@/utils/request'

export function fetchHealth() {
  return request({
    url: '/api/system/health',
    method: 'get'
  })
}
