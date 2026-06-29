import request from './request'

export interface TaskQuery {
  page?: number
  size?: number
  status?: string
  goodsName?: string
  transportCompany?: string
  keyword?: string
}

export interface TaskCreate {
  goodsName: string
  goodsWeight?: number
  fromAddress: string
  toAddress: string
  transportCompany: string
  estimatedShipTime?: string
  distanceKm?: number
  baseFreight?: number
}

export interface TaskUpdate {
  goodsName: string
  goodsWeight?: number
  fromAddress?: string
  toAddress?: string
  transportCompany?: string
  estimatedShipTime?: string
  distanceKm?: number
  baseFreight?: number
}

export interface StatusUpdate {
  status: string
  remark?: string
}

export interface DriverAssign {
  driverId?: number
  vehicleId?: number
}

// 任务列表
export function getTaskListApi(params: TaskQuery) {
  return request.get('/tasks', { params })
}

// 任务详情
export function getTaskDetailApi(id: number) {
  return request.get(`/tasks/${id}`)
}

// 创建任务
export function createTaskApi(data: TaskCreate) {
  return request.post('/tasks', data)
}

// 更新任务
export function updateTaskApi(id: number, data: TaskUpdate) {
  return request.put(`/tasks/${id}`, data)
}

// 删除任务
export function deleteTaskApi(id: number) {
  return request.delete(`/tasks/${id}`)
}

// 更新任务状态
export function updateTaskStatusApi(id: number, data: StatusUpdate) {
  return request.put(`/tasks/${id}/status`, data)
}

// 获取状态变更日志
export function getStatusLogsApi(id: number) {
  return request.get(`/tasks/${id}/status-logs`)
}

// 分配司机和车辆
export function assignDriverApi(id: number, data: DriverAssign) {
  return request.put(`/tasks/${id}/assign`, data)
}
