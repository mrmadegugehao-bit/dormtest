/**
 * 退寮管理API（Mock实现）
 */
import { mockCheckouts, mockRooms, mockDorms, CheckoutApplication } from './mockData'
import { delay, generateId, filterByKeyword } from '../utils'

export type { CheckoutApplication }

export interface CheckoutQuery {
  keyword?: string
  status?: string
  startDate?: string
  endDate?: string
  page?: number
  pageSize?: number
}

/**
 * 退寮申請一覧取得
 */
export async function getCheckouts(query: CheckoutQuery = {}) {
  await delay()
  let list = [...mockCheckouts]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['residentName', 'dormName', 'roomName', 'reason'])
  }
  if (query.status) {
    list = list.filter(c => c.status === query.status)
  }
  if (query.startDate) {
    list = list.filter(c => c.plannedDate >= query.startDate!)
  }
  if (query.endDate) {
    list = list.filter(c => c.plannedDate <= query.endDate!)
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 退寮申請詳細取得
 */
export async function getCheckoutById(id: string) {
  await delay()
  const checkout = mockCheckouts.find(c => c.id === id)
  if (!checkout) throw new Error('申請が見つかりません')
  return { code: 200, data: checkout, message: 'success' }
}

/**
 * 退寮申請提出
 */
export async function createCheckout(data: Partial<CheckoutApplication>) {
  await delay()
  const room = mockRooms.find(r => r.id === data.roomId)
  const dorm = mockDorms.find(d => d.id === data.dormId)
  const newCheckout: CheckoutApplication = {
    id: generateId(),
    residentName: data.residentName || '',
    roomId: data.roomId || '',
    roomName: room?.name || '',
    dormId: data.dormId || '',
    dormName: dorm?.name || '',
    plannedDate: data.plannedDate || '',
    reason: data.reason || '',
    status: 'PENDING',
    reviewComment: '',
    createdAt: new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  mockCheckouts.unshift(newCheckout)
  return { code: 200, data: newCheckout, message: '申請を提出しました' }
}

/**
 * 退寮申請承認
 */
export async function approveCheckout(id: string, data: { reviewComment?: string }) {
  await delay()
  const index = mockCheckouts.findIndex(c => c.id === id)
  if (index === -1) throw new Error('申請が見つかりません')
  mockCheckouts[index] = {
    ...mockCheckouts[index],
    status: 'APPROVED',
    reviewComment: data.reviewComment || '承認',
    updatedAt: new Date().toISOString().split('T')[0],
  }
  return { code: 200, data: mockCheckouts[index], message: '退寮申請を承認しました' }
}

/**
 * 退寮完了処理
 */
export async function completeCheckout(id: string) {
  await delay()
  const index = mockCheckouts.findIndex(c => c.id === id)
  if (index === -1) throw new Error('申請が見つかりません')
  const checkout = mockCheckouts[index]
  mockCheckouts[index] = {
    ...checkout,
    status: 'COMPLETED',
    reviewComment: checkout.reviewComment || '退寮完了',
    updatedAt: new Date().toISOString().split('T')[0],
  }

  // 更新部屋状态
  const room = mockRooms.find(r => r.id === checkout.roomId)
  if (room) {
    room.occupiedCount = Math.max(0, room.occupiedCount - 1)
    if (room.occupiedCount === 0) {
      room.status = 'EMPTY'
    }
    // 更新寮入住人数
    const dorm = mockDorms.find(d => d.id === checkout.dormId)
    if (dorm) {
      dorm.occupiedCount = Math.max(0, dorm.occupiedCount - 1)
    }
  }

  return { code: 200, data: mockCheckouts[index], message: '退寮処理が完了しました' }
}
