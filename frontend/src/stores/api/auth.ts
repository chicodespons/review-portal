import { api, resetCsrfToken } from '@/stores/api/http.ts'

export interface CurrentUser {
  name: string,
  roles: string[]
}

export function fetchMe(): Promise<CurrentUser> {
  return api<CurrentUser>('/api/auth/me')
}

export async function login(email: string, password: string): Promise<void> {
  await api<void>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password })
  })
}

export async function logout(): Promise<void> {
  await api<void>('/api/auth/logout', {method: 'POST'})
  resetCsrfToken()
}

export async function requestMagicLink(email: string): Promise<void> {
  await api<void>('/api/auth/magic-link', {
    method: 'POST',
    body: JSON.stringify({ email })
  })
}

export async function verifyMagicLink(token: string): Promise<void> {
  await api<void>('/api/auth/magic-link/verify', {
    method: 'POST',
    body: JSON.stringify({ token })
  })
}

