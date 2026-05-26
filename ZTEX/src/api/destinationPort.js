import request from '@/utils/request'

export function listDestinationPorts(params) {
  return request({
    url: '/api/destination-ports',
    method: 'get',
    params
  })
}
