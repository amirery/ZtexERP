import request from '@/utils/request'

export function regionCountriesList(params) {
  return request({
    url: '/api/region-countries',
    method: 'get',
    params
  })
}
