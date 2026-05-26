import request from '@/utils/request'

export function getViewFormatColumns(viewName) {
  return request({
    url: '/api/view-formats/columns',
    method: 'get',
    params: { viewName }
  })
}

export function saveViewFormatColumns(viewName, data) {
  return request({
    url: '/api/view-formats/columns',
    method: 'put',
    params: { viewName },
    data
  })
}
