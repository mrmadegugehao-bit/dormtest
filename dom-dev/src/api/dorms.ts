/**
 * 寮管理API（Mock实现）
 */
import { mockDorms, Dorm } from './mockData'
import { delay, generateId, filterByKeyword } from '../utils'

export type { Dorm }

export interface DormQuery {
  keyword?: string
  genderType?: string
  location?: string
  page?: number
  pageSize?: number
}

/**
 * 寮一覧取得
 */
export async function getDorms(query: DormQuery = {}) {
  await delay()
  let list = [...mockDorms]

  // 关键字筛选
  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['name', 'address', 'remark'])
  }
  // 性别类型筛选
  if (query.genderType) {
    list = list.filter(d => d.genderType === query.genderType)
  }
  // 所在地筛选（简化为地址包含关键词）
  if (query.location) {
    list = list.filter(d => d.address.includes(query.location))
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 寮詳細取得
 */
export async function getDormById(id: string) {
  await delay()
  const dorm = mockDorms.find(d => d.id === id)
  if (!dorm) throw new Error('寮が見つかりません')
  return { code: 200, data: dorm, message: 'success' }
}

/**
 * 寮新規追加
 */
export async function createDorm(data: Partial<Dorm>) {
  await delay()
  const newDorm: Dorm = {
    id: generateId(),
    name: data.name || '',
    address: data.address || '',
    genderType: data.genderType || 'MALE',
    dormType: data.dormType || '',
    roomCount: data.roomCount || 0,
    capacity: data.capacity || 0,
    occupiedCount: 0,
    remark: data.remark || '',
    createdAt: new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  mockDorms.unshift(newDorm)
  return { code: 200, data: newDorm, message: '寮を追加しました' }
}

/**
 * 寮情報更新
 */
export async function updateDorm(id: string, data: Partial<Dorm>) {
  await delay()
  const index = mockDorms.findIndex(d => d.id === id)
  if (index === -1) throw new Error('寮が見つかりません')
  mockDorms[index] = { ...mockDorms[index], ...data, updatedAt: new Date().toISOString().split('T')[0] }
  return { code: 200, data: mockDorms[index], message: '寮情報を更新しました' }
}

/**
 * 寮削除
 */
export async function deleteDorm(id: string) {
  await delay()
  const index = mockDorms.findIndex(d => d.id === id)
  if (index === -1) throw new Error('寮が見つかりません')
  mockDorms.splice(index, 1)
  return { code: 200, data: null, message: '寮を削除しました' }
}
