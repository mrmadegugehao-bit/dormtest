/**
 * 用户状态管理
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getCurrentUser } from '@/api/auth'
import type { UserInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // 初始化从localStorage恢复
  const savedUserInfo = localStorage.getItem('userInfo')
  if (savedUserInfo) {
    try {
      userInfo.value = JSON.parse(savedUserInfo)
    } catch (e) {
      // ignore
    }
  }

  /**
   * 登录
   */
  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    token.value = res.token
    userInfo.value = res.userInfo
    return res
  }

  /**
   * 登出
   */
  async function logout() {
    await logoutApi()
    token.value = ''
    userInfo.value = null
    router.push('/login')
  }

  /**
   * 刷新用户信息
   */
  async function refreshUserInfo() {
    const info = await getCurrentUser()
    userInfo.value = info
  }

  return { token, userInfo, login, logout, refreshUserInfo }
})
