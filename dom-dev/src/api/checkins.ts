/**
 * 入寮管理API（Mock实现）
 */
import { mockCheckins, mockRooms, mockDorms, CheckinApplication } from './mockData'
import { delay, generateId, filterByKeyword } from '../utils'

export type { CheckinApplication }

export interface CheckinQuery {
  keyword?: string
  status?: string
  startDate?: string
  endDate?: string
  page?: number
  pageSize?: number
}

/**
 * 入寮申請一覧取得
 */
export async function getCheckins(query: CheckinQuery = {}) {
  await delay()
  let list = [...mockCheckins]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['applicantName', 'preferredDormName', 'remarks'])
  }
  if (query.status) {
    list = list.filter(c => c.status === query.status)
  }
  if (query.startDate) {
    list = list.filter(c => c.preferredDate >= query.startDate!)
  }
  if (query.endDate) {
    list = list.filter(c => c.preferredDate <= query.endDate!)
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 入寮申請詳細取得
 */
export async function getCheckinById(id: string) {
  await delay()
  const checkin = mockCheckins.find(c => c.id === id)
  if (!checkin) throw new Error('申請が見つかりません')
  return { code: 200, data: checkin, message: 'success' }
}

/**
 * 入寮申請提出
 */
export async function createCheckin(data: Partial<CheckinApplication>) {
  await delay()
  const dorm = mockDorms.find(d => d.id === data.preferredDormId)
  const newCheckin: CheckinApplication = {
    id: generateId(),
    applicantName: data.applicantName || '',
    applicantType: data.applicantType || 'JAPANESE',
    gender: data.gender || '',
    preferredDormId: data.preferredDormId || '',
    preferredDormName: dorm?.name || '',
    preferredDate: data.preferredDate || '',
    status: 'PENDING',
    assignedRoomId: '',
    assignedRoomName: '',
    remarks: data.remarks || '',
    reviewComment: '',
    createdAt: new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  mockCheckins.unshift(newCheckin)
  return { code: 200, data: newCheckin, message: '申請を提出しました' }
}

/**
 * 入寮申請承認
 */
export async function approveCheckin(id: string, data: { assignedRoomId: string; reviewComment?: string }) {
  await delay()
  const index = mockCheckins.findIndex(c => c.id === id)
  if (index === -1) throw new Error('申請が見つかりません')

  const room = mockRooms.find(r => r.id === data.assignedRoomId)
  mockCheckins[index] = {
    ...mockCheckins[index],
    status: 'APPROVED',
    assignedRoomId: data.assignedRoomId,
    assignedRoomName: room?.name || '',
    reviewComment: data.reviewComment || '承認',
    updatedAt: new Date().toISOString().split('T')[0],
  }

  // 更新部屋入住人数
  if (room) {
    room.occupiedCount += 1
    if (room.occupiedCount >= room.capacity) {
      room.status = 'IN_USE'
    }
    // 更新寮入住人数
    const dorm = mockDorms.find(d => d.id === room.dormId)
    if (dorm) {
      dorm.occupiedCount += 1
    }
  }

  return { code: 200, data: mockCheckins[index], message: '申請を承認しました' }
}

/**
 * 入寮申請却下
 */
export async function rejectCheckin(id: string, data: { reviewComment: string }) {
  await delay()
  const index = mockCheckins.findIndex(c => c.id === id)
  if (index === -1) throw new Error('申請が見つかりません')
  mockCheckins[index] = {
    ...mockCheckins[index],
    status: 'REJECTED',
    reviewComment: data.reviewComment,
    updatedAt: new Date().toISOString().split('T')[0],
  }
  return { code: 200, data: mockCheckins[index], message: '申請を却下しました' }
}
