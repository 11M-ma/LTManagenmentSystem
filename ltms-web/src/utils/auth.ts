const TOKEN_KEY = 'ltms_token'
const USER_KEY = 'ltms_user'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

export function getUser(): any {
  const user = localStorage.getItem(USER_KEY)
  return user ? JSON.parse(user) : null
}

export function setUser(user: any): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function removeUser(): void {
  localStorage.removeItem(USER_KEY)
}

export function getRole(): string {
  const user = getUser()
  return user?.role || ''
}

export function isAdmin(): boolean {
  return getRole() === 'ADMIN'
}

export function isCompany(): boolean {
  return getRole() === 'COMPANY'
}
