import request from '@/utils/request'

export function listUserDataPermissions(params) {
  return request({
    url: '/api/user-data-permissions',
    method: 'get',
    params
  })
}

export function getUserDataPermission(id) {
  return request({
    url: `/api/user-data-permissions/${id}`,
    method: 'get'
  })
}

export function createUserDataPermission(data) {
  return request({
    url: '/api/user-data-permissions',
    method: 'post',
    data
  })
}

export function updateUserDataPermission(id, data) {
  return request({
    url: `/api/user-data-permissions/${id}`,
    method: 'put',
    data
  })
}

export function deleteUserDataPermission(id) {
  return request({
    url: `/api/user-data-permissions/${id}`,
    method: 'delete'
  })
}
