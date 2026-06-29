import request from './request'

export function getTaskSummaryApi(params: any) {
  return request.get('/reports/task-summary', { params })
}

export function getDriverPerformanceApi(params: any) {
  return request.get('/reports/driver-performance', { params })
}

export function getCostSummaryApi(params: any) {
  return request.get('/reports/cost-summary', { params })
}

export function exportTasksApi(params: any) {
  return request.get('/reports/export/tasks', { params, responseType: 'blob' })
}

export function exportSettlementsApi(params: any) {
  return request.get('/reports/export/settlements', { params, responseType: 'blob' })
}
