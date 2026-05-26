import request from '@/utils/request'

export function listCustomerDevelopmentTracks(params) {
  return request({
    url: '/api/customer-development-tracks',
    method: 'get',
    params
  })
}

export function getCustomerDevelopmentTrack(id) {
  return request({
    url: `/api/customer-development-tracks/${id}`,
    method: 'get'
  })
}

export function createCustomerDevelopmentTrack(data) {
  return request({
    url: '/api/customer-development-tracks',
    method: 'post',
    data
  })
}

export function updateCustomerDevelopmentTrack(id, data) {
  return request({
    url: `/api/customer-development-tracks/${id}`,
    method: 'put',
    data
  })
}

export function deleteCustomerDevelopmentTrack(id) {
  return request({
    url: `/api/customer-development-tracks/${id}`,
    method: 'delete'
  })
}
