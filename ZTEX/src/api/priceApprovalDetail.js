import request from '@/utils/request'

export function listPriceApprovalDetails(params) {
  return request({
    url: '/api/price-approval-details',
    method: 'get',
    params
  })
}

export function exportPriceApprovalDetails() {
  return request({
    url: '/api/price-approval-details/export',
    method: 'get',
    responseType: 'blob'
  })
}

export function getPriceApprovalDetail(id) {
  return request({
    url: `/api/price-approval-details/${id}`,
    method: 'get'
  })
}


export function addPriceApprovalDetail(data) {
  return request({
    url: '/api/price-approval-details',
    method: 'post',
    data
  })
}


export function updatePriceApprovalDetail(id, data) {
  return request({
    url: `/api/price-approval-details/${id}`,
    method: 'put',
    data
  })
}

export function deletePriceApprovalDetail(id) {
  return request({
    url: `/api/price-approval-details/${id}`,
    method: 'delete'
  })
}
