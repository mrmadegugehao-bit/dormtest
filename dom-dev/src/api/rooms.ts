/**
 * 部屋管理API（Mock实现）
 */
import { mockRooms, mockDorms, Room } from './mockData'
import { delay, generateId, filterByKeyword } from '../utils'

export type { Room }

export interface RoomQuery {
  keyword?: string
  dormId?: string
  capacity?: number
  status?: string
  page?: number
  pageSize?: number
}

/**
 * 部屋一覧取得
 */
export async function getRooms(query: RoomQuery = {}) {
  await delay()
  let list = [...mockRooms]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['name', 'dormName', 'remark'])
  }
  if (query.dormId) {
    list = list.filter(r => r.dormId === query.dormId)
  }
  if (query.capacity) {
    list = list.filter(r => r.capacity === query.capacity)
  }
  if (query.status) {
    list = list.filter(r => r.status === query.status)
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 部屋詳細取得
 */
export async function getRoomById(id: string) {
  await delay()
  const room = mockRooms.find(r => r.id === id)
  if (!room) throw new Error('部屋が見つかりません')
  return { code: 200, data: room, message: 'success' }
}

/**
 * 部屋新規追加
 */
export async function createRoom(data: Partial<Room>) {
  await delay()
  const dorm = mockDorms.find(d => d.id === data.dormId)
  const newRoom: Room = {
    id: generateId(),
    dormId: data.dormId || '',
    dormName: dorm?.name || data.dormName || '',
    name: data.name || '',
    area: data.area || 0,
    capacity: data.capacity || 1,
    occupiedCount: 0,
    status: data.status || 'EMPTY',
    type: data.type || '',
    remark: data.remark || '',
    createdAt: new Date().toISOString().split('T')[0],
    updatedAt: new Date().toISOString().split('T')[0],
  }
  mockRooms.unshift(newRoom)
  // 更新对应寮的房间数和容量
  if (dorm) {
    dorm.roomCount += 1
    dorm.capacity += newRoom.capacity
  }
  return { code: 200, data: newRoom, message: '部屋を追加しました' }
}

/**
 * 部屋情報更新
 */
export async function updateRoom(id: string, data: Partial<Room>) {
  await delay()
  const index = mockRooms.findIndex(r => r.id === id)
  if (index === -1) throw new Error('部屋が見つかりません')
  const oldRoom = mockRooms[index]
  mockRooms[index] = { ...oldRoom, ...data, updatedAt: new Date().toISOString().split('T')[0] }
  // 同步寮名称
  if (data.dormId) {
    const dorm = mockDorms.find(d => d.id === data.dormId)
    if (dorm) mockRooms[index].dormName = dorm.name
  }
  return { code: 200, data: mockRooms[index], message: '部屋情報を更新しました' }
}

/**
 * 部屋削除
 */
export async function deleteRoom(id: string) {
  await delay()
  const index = mockRooms.findIndex(r => r.id === id)
  if (index === -1) throw new Error('部屋が見つかりません')
  const room = mockRooms[index]
  mockRooms.splice(index, 1)
  // 更新对应寮的房间数和容量
  const dorm = mockDorms.find(d => d.id === room.dormId)
  if (dorm) {
    dorm.roomCount = Math.max(0, dorm.roomCount - 1)
    dorm.capacity = Math.max(0, dorm.capacity - room.capacity)
  }
  return { code: 200, data: null, message: '部屋を削除しました' }
}
