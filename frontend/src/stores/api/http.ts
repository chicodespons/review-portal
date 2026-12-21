export class ApiError extends Error {

  constructor(
    public readonly status: number,
    message: string,
  ) {
    super(message)
  }
}

let csrfToken: string | null = null

async function getCsrfToken(): Promise<string> {
  if (csrfToken === null) {
    const response = await fetch('/api/auth/csrf')
    const body = (await response.json()) as { token: string}
    csrfToken = body.token
  }
  return csrfToken
}

export function resetCsrfToken() {
  csrfToken = null
}

const SAFE_METHODS = ['GET', 'HEAD', 'OPTIONS']

export async function api<T>(path: string, options: RequestInit = {}, retry = true): Promise<T> {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers = new Headers(options.headers)

  if (options.body !== undefined && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
  }
  if (!SAFE_METHODS.includes(method)) {
    headers.set('X-CSRF-Token', await getCsrfToken())
  }

  const response = await fetch(path, { ...options, headers })

  if (response.status == 403 && retry && !SAFE_METHODS.includes(method)) {
    resetCsrfToken()
    return api<T>(path, options, false)
  }

  if (!response.ok) {
    throw new ApiError(response.status, `${method} ${path} failed with ${response.status}`)
  }
  if (response.status === 204 || response.headers.get('Content-Length') === '0') {
    return undefined as T
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}
