import request from './request'

export function calculateCostApi(taskId: number) {
  return request.post(`/settlements/calculate/${taskId}`)
}

export function generateSettlementApi(taskId: number) {
  return request.post(`/settlements/generate/${taskId}`)
}

export function confirmSettlementApi(id: number) {
  return request.put(`/settlements/${id}/confirm`)
}

export function getSettlementListApi(params: any) {
  return request.get('/settlements', { params })
}

export function getSettlementApi(id: number) {
  return request.get(`/settlements/${id}`)
}
