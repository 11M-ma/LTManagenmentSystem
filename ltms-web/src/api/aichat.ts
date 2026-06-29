import request from './request'

export function sendChatApi(data: { sessionId?: string; message: string }) {
  return request.post('/ai/chat', data)
}

export function getChatHistoryApi(sessionId: string, limit = 20) {
  return request.get('/ai/history', { params: { sessionId, limit } })
}

export function getChatSessionsApi() {
  return request.get('/ai/sessions')
}
