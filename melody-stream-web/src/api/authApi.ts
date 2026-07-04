import request from './http'

export function login(data: { username: string; password: string }) {
  return request.post('/api/v1/auth/login', data)
}

export function register(data: { username: string; password: string; email?: string }) {
  return request.post('/api/v1/auth/register', data)
}

export function guestLogin() {
  return request.post('/api/v1/auth/guest')
}
