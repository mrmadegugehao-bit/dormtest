/**
 * 鍵管理API（Mock実装）
 * CodeGraphy: domain=key; type=Api
 */
import { mockKeys, mockDorms, mockRooms, type KeyRecord } from './mockData'
import { delay, generateId, filterByKeyword } from '../utils'

export type { KeyRecord }

export interface KeyQuery {
  keyword?: string
  dormId?: string
  status?: string
  page?: number
  pageSize?: number
}

/**
 * 鍵一覧取得
 */
export async function getKeys(query: KeyQuery = {}) {
  await delay()
  let list = [...mockKeys]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['keyNumber', 'keyName', 'dormName', 'roomName', 'holderName'])
  }
  if (query.dormId) {
    list = list.filter(k => k.dormId === query.dormId)
  }
  if (query.status) {
    list = list.filter(k => k.status === query.status)
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 鍵新規追加
 */
export async function createKey(data: Partial<KeyRecord>) {
  await delay()
  const dorm = mockDorms.find(d => d.id === data.dormId)
  const room = mockRooms.find(r => r.id === data.roomId)
  const newKey: KeyRecord = {
    id: generateId(),
    keyNumber: data.keyNumber || '',
    keyName: data.keyName || '',
    dormId: data.dormId || '',
    dormName: dorm?.name || data.dormName || '',
    roomId: data.roomId || '',
    roomName: room?.name || data.roomName || '',
    status: data.status || 'IN_STOCK',
    holderName: data.holderName || '',
    lendDate: data.lendDate || '',
    returnDate: data.returnDate || '',
    remark: data.remark || '',
    createdAt: new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  mockKeys.unshift(newKey)
  return { code: 200, data: newKey, message: '鍵を追加しました' }
}

/**
 * 鍵情報更新
 */
export async function updateKey(id: string, data: Partial<KeyRecord>) {
  await delay()
  const index = mockKeys.findIndex(k => k.id === id)
  if (index === -1) throw new Error('鍵が見つかりません')
  // 同步寮名・部屋名
  if (data.dormId) {
    const dorm = mockDorms.find(d => d.id === data.dormId)
    if (dorm) data.dormName = dorm.name
  }
  if (data.roomId) {
    const room = mockRooms.find(r => r.id === data.roomId)
    if (room) data.roomName = room.name
  }
  mockKeys[index] = { ...mockKeys[index], ...data, updatedAt: new Date().toISOString().split('T')[0] }
  return { code: 200, data: mockKeys[index], message: '鍵情報を更新しました' }
}

/**
 * 鍵削除
 */
export async function deleteKey(id: string) {
  await delay()
  const index = mockKeys.findIndex(k => k.id === id)
  if (index === -1) throw new Error('鍵が見つかりません')
  mockKeys.splice(index, 1)
  return { code: 200, data: null, message: '鍵を削除しました' }
}

/**
 * 鍵貸出
 */
export async function lendKey(id: string, data: { holderName: string; lendDate: string; remark?: string }) {
  await delay()
  const index = mockKeys.findIndex(k => k.id === id)
  if (index === -1) throw new Error('鍵が見つかりません')
  if (mockKeys[index].status !== 'IN_STOCK') {
    throw new Error('この鍵は現在貸出不可です')
  }
  mockKeys[index] = {
    ...mockKeys[index],
    status: 'LENT_OUT',
    holderName: data.holderName,
    lendDate: data.lendDate,
    returnDate: '',
    remark: data.remark || mockKeys[index].remark,
    updatedAt: new Date().toISOString().split('T')[0],
  }
  return { code: 200, data: mockKeys[index], message: '鍵を貸出しました' }
}

/**
 * 鍵返却
 */
export async function returnKey(id: string, data: { returnDate?: string }) {
  await delay()
  const index = mockKeys.findIndex(k => k.id === id)
  if (index === -1) throw new Error('鍵が見つかりません')
  if (mockKeys[index].status !== 'LENT_OUT') {
    throw new Error('この鍵は貸出中ではありません')
  }
  mockKeys[index] = {
    ...mockKeys[index],
    status: 'IN_STOCK',
    holderName: '',
    lendDate: '',
    returnDate: data.returnDate || new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  return { code: 200, data: mockKeys[index], message: '鍵を返却しました' }
}
