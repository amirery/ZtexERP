import request from '@/utils/request'

export function listShippingPorts(params) {
  return request({
    url: '/api/shipping-ports',
    method: 'get',
    params
  })
}
