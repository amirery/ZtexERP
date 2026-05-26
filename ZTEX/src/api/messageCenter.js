import request from '@/utils/request'

export function createMessageCenter(data) {
  return request({
    url: '/api/message-centers',
    method: 'post',
    data
  })
}

export function updateMessageCenter(id, data) {
  return request({
    url: `/api/message-centers/${id}`,
    method: 'put',
    data
  })
}
