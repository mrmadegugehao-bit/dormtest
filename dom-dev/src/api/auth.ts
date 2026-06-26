/**
 * 认证相关API（Mock实现）
 */
import { delay, mockResponse, generateId } from '../utils'

// 模拟用户数据
const MOCK_USERS = [
  { id: 'u001', username: 'admin', password: 'admin123', name: 'システム管理者', role: 'ADMIN', avatar: '' },
  { id: 'u002', username: 'manager', password: 'manager123', name: '寮管理者', role: 'MANAGER', avatar: '' },
  { id: 'u003', username: 'finance', password: 'finance123', name: '財務担当', role: 'FINANCE', avatar: '' },
  { id: 'u004', username: 'user', password: 'user123', name: '一般社員', role: 'USER', avatar: '' },
]

export interface LoginParams {
  username: string
  password: string
}

export interface UserInfo {
  id: string
  username: string
  name: string
  role: string
  avatar: string
  token: string
}

/**
 * 登录
 */
export async function login(params: LoginParams): Promise<{ token: string; userInfo: UserInfo }> {
  await delay(500)
  const user = MOCK_USERS.find(u => u.username === params.username && u.password === params.password)
  if (!user) {
    throw new Error('ユーザー名またはパスワードが正しくありません')
  }
  const token = 'mock_token_' + generateId()
  const userInfo: UserInfo = {
    id: user.id,
    username: user.username,
    name: user.name,
    role: user.role,
    avatar: user.avatar,
    token
  }
  // 存储token
  localStorage.setItem('token', token)
  localStorage.setItem('userInfo', JSON.stringify(userInfo))
  return { token, userInfo }
}

/**
 * 登出
 */
export async function logout(): Promise<void> {
  await delay(200)
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
}

/**
 * 获取当前用户信息
 */
export async function getCurrentUser(): Promise<UserInfo> {
  await delay(200)
  const userInfoStr = localStorage.getItem('userInfo')
  if (!userInfoStr) {
    throw new Error('未登录')
  }
  return JSON.parse(userInfoStr)
}
