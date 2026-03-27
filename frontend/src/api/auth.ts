import http from './http'

export interface LoginResponse {
  token: string
  username: string
}

export async function login(username: string, password: string) {
  const { data } = await http.post<LoginResponse>('auth/login', { username, password })
  return data
}
