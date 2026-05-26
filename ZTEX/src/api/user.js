import request from '@/utils/request'

export function listUsers(params) {
  return request({
    url: '/api/users',
    method: 'get',
    params
  })
}

export function getUser(name) {
  return request({
    url: `/api/users/${encodeURIComponent(name)}`,
    method: 'get'
  })
}

export function getUserMetadata() {
  return request({
    url: '/api/users/metadata',
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/api/users',
    method: 'post',
    data
  })
}

export function updateUser(name, data) {
  return request({
    url: `/api/users/${encodeURIComponent(name)}`,
    method: 'put',
    data
  })
}

export function deleteUser(name) {
  return request({
    url: `/api/users/${encodeURIComponent(name)}`,
    method: 'delete'
  })
}
