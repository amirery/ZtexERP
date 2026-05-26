import request from '@/utils/request'

export function listProductCategories(params) {
  return request({
    url: '/api/product-categories',
    method: 'get',
    params
  })
}
