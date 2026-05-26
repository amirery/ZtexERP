import request from '@/utils/request'

export function customerList(params) {
  return request({
    url: '/api/customers',
    method: 'get',
    params
  })
}
