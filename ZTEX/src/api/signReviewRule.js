import request from '@/utils/request'

export function listSignReviewRules(params) {
  return request({
    url: '/api/sign-review-rules',
    method: 'get',
    params
  })
}
