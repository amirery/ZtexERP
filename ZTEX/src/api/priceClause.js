import request from '@/utils/request'

export function listPriceClauses(params) {
  return request({
    url: '/api/price-clauses',
    method: 'get',
    params
  })
}
