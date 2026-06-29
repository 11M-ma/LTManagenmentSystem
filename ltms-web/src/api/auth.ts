import request from './request'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  realName: string
  role: string
}

export function loginApi(params: LoginParams): Promise<LoginResult> {
  return request.post('/auth/login', params)
}

export function getCurrentUserApi(): Promise<LoginResult> {
  return request.get('/auth/me')
}

export function changePasswordApi(data: { oldPassword: string; newPassword: string }) {
  return request.put('/auth/password', data)
}
