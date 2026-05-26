import request from '@/utils/request'

export function listPriceApprovals(params) {
  return request({
    url: '/api/price-approvals',
    method: 'get',
    params
  })
}

export function getPriceApproval(id) {
  return request({
    url: `/api/price-approvals/${id}`,
    method: 'get'
  })
}

export function createPriceApproval(data) {
  return request({
    url: '/api/price-approvals',
    method: 'post',
    data
  })
}

export function updatePriceApproval(id, data) {
  return request({
    url: `/api/price-approvals/${id}`,
    method: 'put',
    data
  })
}

export function deletePriceApproval(id) {
  return request({
    url: `/api/price-approvals/${id}`,
    method: 'delete'
  })
}
