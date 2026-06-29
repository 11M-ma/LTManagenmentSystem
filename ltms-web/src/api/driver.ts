import request from './request'

export function getDriverListApi(params: any) {
  return request.get('/drivers', { params })
}

export function getAllDriversApi() {
  return request.get('/drivers/all')
}

export function getDriverApi(id: number) {
  return request.get(`/drivers/${id}`)
}

export function createDriverApi(data: any) {
  return request.post('/drivers', data)
}

export function updateDriverApi(id: number, data: any) {
  return request.put(`/drivers/${id}`, data)
}

export function deleteDriverApi(id: number) {
  return request.delete(`/drivers/${id}`)
}
