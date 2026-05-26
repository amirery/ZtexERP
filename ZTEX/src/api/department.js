import request from '@/utils/request'

export function listDepartments(params) {
  return request({
    url: '/api/departments',
    method: 'get',
    params
  })
}
