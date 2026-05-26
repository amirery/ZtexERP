import request from '@/utils/request'

export function listCompanyNames(params) {
  return request({
    url: '/api/company-names',
    method: 'get',
    params
  })
}
