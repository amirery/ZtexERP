import request from '@/utils/request'

export function getApprovalTaskByDocument(params) {
  return request({
    url: '/api/approval-tasks/search',
    method: 'get',
    params
  })
}

export function createApprovalTask(data) {
  return request({
    url: '/api/approval-tasks',
    method: 'post',
    data
  })
}

export function updateApprovalTask(taskId, data) {
  return request({
    url: `/api/approval-tasks/${taskId}`,
    method: 'put',
    data
  })
}
