import request from '@/utils/request'

export function listForeignExchangeRates(params) {
  return request({
    url: '/api/foreign-exchange-rates',
    method: 'get',
    params
  })
}
