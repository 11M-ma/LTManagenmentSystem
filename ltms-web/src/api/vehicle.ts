import request from './request'

export function getVehicleListApi(params: any) {
  return request.get('/vehicles', { params })
}

export function getAllVehiclesApi() {
  return request.get('/vehicles/all')
}

export function getVehicleApi(id: number) {
  return request.get(`/vehicles/${id}`)
}

export function createVehicleApi(data: any) {
  return request.post('/vehicles', data)
}

export function updateVehicleApi(id: number, data: any) {
  return request.put(`/vehicles/${id}`, data)
}

export function deleteVehicleApi(id: number) {
  return request.delete(`/vehicles/${id}`)
}
