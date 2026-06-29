import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, getCurrentUserApi, type LoginResult } from '@/api/auth'
import { setToken, removeToken, setUser, removeUser, getToken, getUser } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(getToken())
  const userInfo = ref<LoginResult | null>(getUser())

  async function login(username: string, password: string) {
    const result = await loginApi({ username, password })
    // 只返回结果，不存储 —— 由调用方校验角色后再决定是否存储
    return result
  }

  function commitLogin(result: LoginResult) {
    token.value = result.token
    userInfo.value = result
    setToken(result.token)
    setUser(result)
  }

  async function fetchUserInfo() {
    try {
      const result = await getCurrentUserApi()
      userInfo.value = result
      setUser(result)
    } catch {
      logout()
    }
  }

  function logout() {
    token.value = null
    userInfo.value = null
    removeToken()
    removeUser()
    window.location.href = '/login'
  }

  return { token, userInfo, login, commitLogin, fetchUserInfo, logout }
})
