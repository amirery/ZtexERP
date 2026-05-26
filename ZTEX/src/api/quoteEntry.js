import request from '@/utils/request'

export function listQuoteEntries(params) {
  return request({
    url: '/api/quote-entries',
    method: 'get',
    params
  })
}

export function exportQuoteEntries(params) {
  return request({
    url: '/api/quote-entries/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function getQuoteEntry(id) {
  return request({
    url: `/api/quote-entries/${id}`,
    method: 'get'
  })
}

export function createQuoteEntry(data) {
  return request({
    url: '/api/quote-entries',
    method: 'post',
    data
  })
}

export function updateQuoteEntry(id, data) {
  return request({
    url: `/api/quote-entries/${id}`,
    method: 'put',
    data
  })
}

export function deleteQuoteEntry(id) {
  return request({
    url: `/api/quote-entries/${id}`,
    method: 'delete'
  })
}
