/**
 * Mockデータ存储 - 所有模拟数据集中管理
 * 数据会在页面刷新时重置，模拟后端数据库
 */

import { generateId } from '../utils'

// ==================== 寮(Dorm)数据 ====================
export interface Dorm {
  id: string
  name: string
  address: string
  genderType: 'MALE' | 'FEMALE'
  dormType: string
  roomCount: number
  capacity: number
  occupiedCount: number
  remark: string
  createdAt: string
  updatedAt: string
}

export const mockDorms: Dorm[] = [
  { id: 'd001', name: '東京第一寮', address: '東京都新宿区西新宿2-8-1', genderType: 'MALE', dormType: '男性寮', roomCount: 8, capacity: 16, occupiedCount: 14, remark: '本社近くの主要寮', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'd002', name: '大阪支社寮', address: '大阪市北区梅田3-4-5', genderType: 'MALE', dormType: '男性寮', roomCount: 5, capacity: 10, occupiedCount: 8, remark: '大阪支社専用', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'd003', name: '名古屋女子寮', address: '名古屋市中区栄4-6-7', genderType: 'FEMALE', dormType: '女性寮', roomCount: 6, capacity: 12, occupiedCount: 10, remark: '女性社員専用', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'd004', name: '横浜国際寮', address: '横浜市中区山下町10', genderType: 'MALE', dormType: '混在寮', roomCount: 10, capacity: 20, occupiedCount: 16, remark: '国際部社員向け', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'd005', name: '福岡技術寮', address: '福岡市博多区博多駅前3-2-1', genderType: 'MALE', dormType: '男性寮', roomCount: 4, capacity: 8, occupiedCount: 5, remark: '九州拠点', createdAt: '2025-01-10', updatedAt: '2026-01-05' },
  { id: 'd006', name: '札幌寮', address: '札幌市中央区北1条西4', genderType: 'FEMALE', dormType: '女性寮', roomCount: 3, capacity: 6, occupiedCount: 3, remark: '北海道拠点', createdAt: '2025-04-01', updatedAt: '2026-03-12' },
]

// ==================== 部屋(Room)数据 ====================
export interface Room {
  id: string
  dormId: string
  dormName: string
  name: string
  area: number
  capacity: number
  occupiedCount: number
  status: 'EMPTY' | 'IN_USE' | 'RESERVED'
  type: string
  remark: string
  createdAt: string
  updatedAt: string
}

export const mockRooms: Room[] = [
  { id: 'r001', dormId: 'd001', dormName: '東京第一寮', name: '101号室', area: 25.5, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r002', dormId: 'd001', dormName: '東京第一寮', name: '102号室', area: 25.5, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r003', dormId: 'd001', dormName: '東京第一寮', name: '103号室', area: 30.0, capacity: 3, occupiedCount: 2, status: 'IN_USE', type: '三人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r004', dormId: 'd001', dormName: '東京第一寮', name: '201号室', area: 20.0, capacity: 1, occupiedCount: 1, status: 'IN_USE', type: '個室', remark: '管理職用', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r005', dormId: 'd001', dormName: '東京第一寮', name: '202号室', area: 25.5, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r006', dormId: 'd001', dormName: '東京第一寮', name: '203号室', area: 25.5, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r007', dormId: 'd001', dormName: '東京第一寮', name: '204号室', area: 30.0, capacity: 3, occupiedCount: 2, status: 'IN_USE', type: '三人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r008', dormId: 'd001', dormName: '東京第一寮', name: '205号室', area: 25.5, capacity: 2, occupiedCount: 1, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-01-15', updatedAt: '2026-03-20' },
  { id: 'r009', dormId: 'd002', dormName: '大阪支社寮', name: '101号室', area: 28.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'r010', dormId: 'd002', dormName: '大阪支社寮', name: '102号室', area: 28.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'r011', dormId: 'd002', dormName: '大阪支社寮', name: '103号室', area: 28.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'r012', dormId: 'd002', dormName: '大阪支社寮', name: '201号室', area: 22.0, capacity: 1, occupiedCount: 0, status: 'EMPTY', type: '個室', remark: '', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'r013', dormId: 'd002', dormName: '大阪支社寮', name: '202号室', area: 28.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-03-10', updatedAt: '2026-04-01' },
  { id: 'r014', dormId: 'd003', dormName: '名古屋女子寮', name: '101号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r015', dormId: 'd003', dormName: '名古屋女子寮', name: '102号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r016', dormId: 'd003', dormName: '名古屋女子寮', name: '103号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r017', dormId: 'd003', dormName: '名古屋女子寮', name: '201号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r018', dormId: 'd003', dormName: '名古屋女子寮', name: '202号室', area: 22.0, capacity: 1, occupiedCount: 0, status: 'EMPTY', type: '個室', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r019', dormId: 'd003', dormName: '名古屋女子寮', name: '203号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-05-20', updatedAt: '2026-02-15' },
  { id: 'r020', dormId: 'd004', dormName: '横浜国際寮', name: '101号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r021', dormId: 'd004', dormName: '横浜国際寮', name: '102号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r022', dormId: 'd004', dormName: '横浜国際寮', name: '103号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r023', dormId: 'd004', dormName: '横浜国際寮', name: '104号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r024', dormId: 'd004', dormName: '横浜国際寮', name: '105号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r025', dormId: 'd004', dormName: '横浜国際寮', name: '201号室', area: 20.0, capacity: 1, occupiedCount: 0, status: 'EMPTY', type: '個室', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r026', dormId: 'd004', dormName: '横浜国際寮', name: '202号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r027', dormId: 'd004', dormName: '横浜国際寮', name: '203号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r028', dormId: 'd004', dormName: '横浜国際寮', name: '204号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r029', dormId: 'd004', dormName: '横浜国際寮', name: '205号室', area: 24.0, capacity: 2, occupiedCount: 0, status: 'EMPTY', type: '二人部屋', remark: '', createdAt: '2024-07-01', updatedAt: '2026-05-10' },
  { id: 'r030', dormId: 'd005', dormName: '福岡技術寮', name: '101号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2025-01-10', updatedAt: '2026-01-05' },
  { id: 'r031', dormId: 'd005', dormName: '福岡技術寮', name: '102号室', area: 26.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2025-01-10', updatedAt: '2026-01-05' },
  { id: 'r032', dormId: 'd005', dormName: '福岡技術寮', name: '201号室', area: 22.0, capacity: 1, occupiedCount: 0, status: 'EMPTY', type: '個室', remark: '', createdAt: '2025-01-10', updatedAt: '2026-01-05' },
  { id: 'r033', dormId: 'd005', dormName: '福岡技術寮', name: '202号室', area: 26.0, capacity: 2, occupiedCount: 1, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2025-01-10', updatedAt: '2026-01-05' },
  { id: 'r034', dormId: 'd006', dormName: '札幌寮', name: '101号室', area: 24.0, capacity: 2, occupiedCount: 2, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2025-04-01', updatedAt: '2026-03-12' },
  { id: 'r035', dormId: 'd006', dormName: '札幌寮', name: '102号室', area: 24.0, capacity: 2, occupiedCount: 1, status: 'IN_USE', type: '二人部屋', remark: '', createdAt: '2025-04-01', updatedAt: '2026-03-12' },
  { id: 'r036', dormId: 'd006', dormName: '札幌寮', name: '103号室', area: 24.0, capacity: 2, occupiedCount: 0, status: 'EMPTY', type: '二人部屋', remark: '', createdAt: '2025-04-01', updatedAt: '2026-03-12' },
]

// ==================== 入寮申请(CheckinApplication)数据 ====================
export interface CheckinApplication {
  id: string
  applicantName: string
  applicantType: 'JAPANESE' | 'CHINA_ASSIGNMENT'
  gender: string
  preferredDormId: string
  preferredDormName: string
  preferredDate: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED'
  assignedRoomId: string
  assignedRoomName: string
  remarks: string
  reviewComment: string
  createdAt: string
  updatedAt: string
}

export const mockCheckins: CheckinApplication[] = [
  { id: 'ci001', applicantName: '山田太郎', applicantType: 'JAPANESE', gender: 'MALE', preferredDormId: 'd001', preferredDormName: '東京第一寮', preferredDate: '2026-06-01', status: 'PENDING', assignedRoomId: '', assignedRoomName: '', remarks: '東京本社配属予定', reviewComment: '', createdAt: '2026-05-10', updatedAt: '2026-05-10' },
  { id: 'ci002', applicantName: '李小明', applicantType: 'CHINA_ASSIGNMENT', gender: 'MALE', preferredDormId: 'd001', preferredDormName: '東京第一寮', preferredDate: '2026-06-15', status: 'PENDING', assignedRoomId: '', assignedRoomName: '', remarks: '中国本社からの転勤', reviewComment: '', createdAt: '2026-05-11', updatedAt: '2026-05-11' },
  { id: 'ci003', applicantName: '佐藤花子', applicantType: 'JAPANESE', gender: 'FEMALE', preferredDormId: 'd003', preferredDormName: '名古屋女子寮', preferredDate: '2026-07-01', status: 'APPROVED', assignedRoomId: 'r019', assignedRoomName: '203号室', remarks: '名古屋支社転勤', reviewComment: '承認済み、203号室に配属', createdAt: '2026-04-20', updatedAt: '2026-05-01' },
  { id: 'ci004', applicantName: '張偉', applicantType: 'CHINA_ASSIGNMENT', gender: 'MALE', preferredDormId: 'd002', preferredDormName: '大阪支社寮', preferredDate: '2026-06-20', status: 'PENDING', assignedRoomId: '', assignedRoomName: '', remarks: '', reviewComment: '', createdAt: '2026-05-12', updatedAt: '2026-05-12' },
  { id: 'ci005', applicantName: '田中健太', applicantType: 'JAPANESE', gender: 'MALE', preferredDormId: 'd004', preferredDormName: '横浜国際寮', preferredDate: '2026-05-01', status: 'APPROVED', assignedRoomId: 'r028', assignedRoomName: '204号室', remarks: '国際部配属', reviewComment: '国際部のため横浜国際寮に配属', createdAt: '2026-03-15', updatedAt: '2026-04-01' },
  { id: 'ci006', applicantName: '鈴木一郎', applicantType: 'JAPANESE', gender: 'MALE', preferredDormId: 'd001', preferredDormName: '東京第一寮', preferredDate: '2026-04-01', status: 'REJECTED', assignedRoomId: '', assignedRoomName: '', remarks: '', reviewComment: '定員超過のため不可', createdAt: '2026-02-20', updatedAt: '2026-03-10' },
]

// ==================== 退寮申请(CheckoutApplication)数据 ====================
export interface CheckoutApplication {
  id: string
  residentName: string
  roomId: string
  roomName: string
  dormId: string
  dormName: string
  plannedDate: string
  reason: string
  status: 'PENDING' | 'APPROVED' | 'COMPLETED' | 'REJECTED'
  reviewComment: string
  createdAt: string
  updatedAt: string
}

export const mockCheckouts: CheckoutApplication[] = [
  { id: 'co001', residentName: '伊藤誠', roomId: 'r002', roomName: '102号室', dormId: 'd001', dormName: '東京第一寮', plannedDate: '2026-06-30', reason: '自宅購入のため', status: 'PENDING', reviewComment: '', createdAt: '2026-05-08', updatedAt: '2026-05-08' },
  { id: 'co002', residentName: '高橋美咲', roomId: 'r017', roomName: '201号室', dormId: 'd003', dormName: '名古屋女子寮', plannedDate: '2026-07-15', reason: '結婚のため', status: 'APPROVED', reviewComment: '退寮承認済み', createdAt: '2026-04-25', updatedAt: '2026-05-05' },
  { id: 'co003', residentName: '渡辺隆', roomId: 'r026', roomName: '202号室', dormId: 'd004', dormName: '横浜国際寮', plannedDate: '2026-05-30', reason: '海外赴任', status: 'COMPLETED', reviewComment: '退寮完了', createdAt: '2026-04-10', updatedAt: '2026-05-15' },
  { id: 'co004', residentName: '中村裕子', roomId: 'r015', roomName: '102号室', dormId: 'd003', dormName: '名古屋女子寮', plannedDate: '2026-08-01', reason: '転勤', status: 'PENDING', reviewComment: '', createdAt: '2026-05-15', updatedAt: '2026-05-15' },
]

// ==================== 寮費记录(FeeRecord)数据 ====================
export interface FeeRecord {
  id: string
  residentName: string
  dormName: string
  roomName: string
  feeMonth: string
  amount: number
  paymentStatus: 'UNPAID' | 'PAID' | 'PENDING'
  billingRule: string
  generatedAt: string
  updatedAt: string
}

export const mockFees: FeeRecord[] = [
  { id: 'f001', residentName: '山田太郎', dormName: '東京第一寮', roomName: '101号室', feeMonth: '2026-05', amount: 25000, paymentStatus: 'UNPAID', billingRule: '標準料金', generatedAt: '2026-05-01', updatedAt: '2026-05-01' },
  { id: 'f002', residentName: '佐藤次郎', dormName: '東京第一寮', roomName: '101号室', feeMonth: '2026-05', amount: 25000, paymentStatus: 'PAID', billingRule: '標準料金', generatedAt: '2026-05-01', updatedAt: '2026-05-10' },
  { id: 'f003', residentName: '田中健太', dormName: '横浜国際寮', roomName: '204号室', feeMonth: '2026-05', amount: 22000, paymentStatus: 'UNPAID', billingRule: '標準料金', generatedAt: '2026-05-01', updatedAt: '2026-05-01' },
  { id: 'f004', residentName: '佐藤花子', dormName: '名古屋女子寮', roomName: '203号室', feeMonth: '2026-05', amount: 24000, paymentStatus: 'PAID', billingRule: '女性寮優待', generatedAt: '2026-05-01', updatedAt: '2026-05-08' },
  { id: 'f005', residentName: '鈴木一郎', dormName: '東京第一寮', roomName: '103号室', feeMonth: '2026-05', amount: 20000, paymentStatus: 'PENDING', billingRule: '三人部屋割引', generatedAt: '2026-05-01', updatedAt: '2026-05-01' },
  { id: 'f006', residentName: '張偉', dormName: '大阪支社寮', roomName: '101号室', feeMonth: '2026-05', amount: 23000, paymentStatus: 'UNPAID', billingRule: '中国出向者特別料金', generatedAt: '2026-05-01', updatedAt: '2026-05-01' },
  { id: 'f007', residentName: '高橋美咲', dormName: '名古屋女子寮', roomName: '201号室', feeMonth: '2026-04', amount: 24000, paymentStatus: 'PAID', billingRule: '女性寮優待', generatedAt: '2026-04-01', updatedAt: '2026-04-12' },
  { id: 'f008', residentName: '渡辺隆', dormName: '横浜国際寮', roomName: '202号室', feeMonth: '2026-04', amount: 22000, paymentStatus: 'PAID', billingRule: '標準料金', generatedAt: '2026-04-01', updatedAt: '2026-04-15' },
  { id: 'f009', residentName: '伊藤誠', dormName: '東京第一寮', roomName: '102号室', feeMonth: '2026-04', amount: 25000, paymentStatus: 'PAID', billingRule: '標準料金', generatedAt: '2026-04-01', updatedAt: '2026-04-10' },
  { id: 'f010', residentName: '中村裕子', dormName: '名古屋女子寮', roomName: '102号室', feeMonth: '2026-03', amount: 24000, paymentStatus: 'PAID', billingRule: '女性寮優待', generatedAt: '2026-03-01', updatedAt: '2026-03-08' },
]

// ==================== 角色(Role)数据 ====================
export interface Role {
  id: string
  name: string
  permissions: string[]
  description: string
}

export const mockRoles: Role[] = [
  { id: 'role001', name: 'ADMIN', permissions: ['all'], description: 'システム管理者、全機能利用可能' },
  { id: 'role002', name: 'MANAGER', permissions: ['dorms:read', 'dorms:write', 'rooms:read', 'rooms:write', 'checkins:read', 'checkins:write', 'checkouts:read', 'checkouts:write', 'fees:read', 'fees:write', 'dashboard:read'], description: '寮管理者、寮運営全般を管理' },
  { id: 'role003', name: 'FINANCE', permissions: ['fees:read', 'fees:write', 'dashboard:read'], description: '財務担当、寮費管理のみ可能' },
  { id: 'role004', name: 'USER', permissions: ['checkins:read', 'checkins:write', 'checkouts:read', 'checkouts:write'], description: '一般社員、入退寮申請のみ可能' },
]

// ==================== 操作日志(OperationLog)数据 ====================
export interface OperationLog {
  id: string
  operator: string
  action: string
  target: string
  result: string
  timestamp: string
  detail: string
}

export const mockLogs: OperationLog[] = [
  { id: 'log001', operator: 'admin', action: 'ログイン', target: 'システム', result: '成功', timestamp: '2026-05-23 08:30:00', detail: '管理者がログインしました' },
  { id: 'log002', operator: 'admin', action: '入寮承認', target: '佐藤花子', result: '成功', timestamp: '2026-05-23 09:15:00', detail: '入寮申請ci003を承認、203号室に配属' },
  { id: 'log003', operator: 'admin', action: '寮情報編集', target: '東京第一寮', result: '成功', timestamp: '2026-05-23 10:00:00', detail: '東京第一寮の基本情報を更新' },
  { id: 'log004', operator: 'manager1', action: '退寮承認', target: '高橋美咲', result: '成功', timestamp: '2026-05-23 11:20:00', detail: '退寮申請co002を承認' },
  { id: 'log005', operator: 'finance1', action: '寮費計算', target: '2026年5月分', result: '成功', timestamp: '2026-05-23 14:00:00', detail: '2026年5月分の寮費を一括計算' },
  { id: 'log006', operator: 'admin', action: '部屋追加', target: '札幌寮', result: '成功', timestamp: '2026-05-22 16:30:00', detail: '札幌寮に103号室を追加' },
  { id: 'log007', operator: 'manager2', action: '退寮完了処理', target: '渡辺隆', result: '成功', timestamp: '2026-05-22 15:00:00', detail: '退寮申請co003を完了処理' },
  { id: 'log008', operator: 'admin', action: 'Excelインポート', target: '入居者データ', result: '成功', timestamp: '2026-05-21 10:30:00', detail: '入居者一覧Excelをインポート' },
]

// ==================== 仪表盘摘要数据 ====================
export interface DashboardSummary {
  totalResidents: number
  emptyRooms: number
  monthlyFeeTotal: number
  dormOccupancyRates: { name: string; rate: number; occupied: number; capacity: number }[]
  monthlyFeeTrend: { month: string; amount: number }[]
  pendingCheckins: number
  pendingCheckouts: number
}

export function getDashboardSummary(): DashboardSummary {
  const totalResidents = mockDorms.reduce((sum, d) => sum + d.occupiedCount, 0)
  const totalCapacity = mockDorms.reduce((sum, d) => sum + d.capacity, 0)
  const emptyRooms = mockRooms.filter(r => r.status === 'EMPTY').length
  const monthlyFeeTotal = mockFees
    .filter(f => f.feeMonth === '2026-05')
    .reduce((sum, f) => sum + f.amount, 0)
  const pendingCheckins = mockCheckins.filter(c => c.status === 'PENDING').length
  const pendingCheckouts = mockCheckouts.filter(c => c.status === 'PENDING').length

  return {
    totalResidents,
    emptyRooms,
    monthlyFeeTotal,
    dormOccupancyRates: mockDorms.map(d => ({
      name: d.name,
      rate: d.capacity > 0 ? Math.round((d.occupiedCount / d.capacity) * 100) : 0,
      occupied: d.occupiedCount,
      capacity: d.capacity
    })),
    monthlyFeeTrend: [
      { month: '2026-01', amount: 280000 },
      { month: '2026-02', amount: 290000 },
      { month: '2026-03', amount: 305000 },
      { month: '2026-04', amount: 295000 },
      { month: '2026-05', amount: monthlyFeeTotal },
    ],
    pendingCheckins,
    pendingCheckouts
  }
}

// ==================== 鍵(KeyRecord)データ ====================
export interface KeyRecord {
  id: string
  keyNumber: string
  keyName: string
  dormId: string
  dormName: string
  roomId: string
  roomName: string
  status: 'IN_STOCK' | 'LENT_OUT' | 'LOST'
  holderName: string
  lendDate: string
  returnDate: string
  remark: string
  createdAt: string
  updatedAt: string
}

export const mockKeys: KeyRecord[] = [
  { id: 'k001', keyNumber: 'KEY-001', keyName: '東京第一寮 101号室', dormId: 'd001', dormName: '東京第一寮', roomId: 'r001', roomName: '101号室', status: 'LENT_OUT', holderName: '山田太郎', lendDate: '2026-05-01', returnDate: '', remark: '入居者貸出中', createdAt: '2026-01-10', updatedAt: '2026-05-01' },
  { id: 'k002', keyNumber: 'KEY-002', keyName: '東京第一寮 102号室', dormId: 'd001', dormName: '東京第一寮', roomId: 'r002', roomName: '102号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-04-20', remark: '予備鍵あり', createdAt: '2026-01-10', updatedAt: '2026-04-20' },
  { id: 'k003', keyNumber: 'KEY-003', keyName: '東京第一寮 103号室', dormId: 'd001', dormName: '東京第一寮', roomId: 'r003', roomName: '103号室', status: 'LENT_OUT', holderName: '鈴木一郎', lendDate: '2026-05-10', returnDate: '', remark: '', createdAt: '2026-01-10', updatedAt: '2026-05-10' },
  { id: 'k004', keyNumber: 'KEY-004', keyName: '東京第一寮 201号室', dormId: 'd001', dormName: '東京第一寮', roomId: 'r004', roomName: '201号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-05-15', remark: '管理職用個室', createdAt: '2026-01-10', updatedAt: '2026-05-15' },
  { id: 'k005', keyNumber: 'KEY-005', keyName: '大阪支社寮 101号室', dormId: 'd002', dormName: '大阪支社寮', roomId: 'r009', roomName: '101号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-04-01', remark: '', createdAt: '2026-02-01', updatedAt: '2026-04-01' },
  { id: 'k006', keyNumber: 'KEY-006', keyName: '大阪支社寮 102号室', dormId: 'd002', dormName: '大阪支社寮', roomId: 'r010', roomName: '102号室', status: 'LOST', holderName: '', lendDate: '', returnDate: '', remark: '2026年3月に紛失、再発行予定', createdAt: '2026-02-01', updatedAt: '2026-03-15' },
  { id: 'k007', keyNumber: 'KEY-007', keyName: '名古屋女子寮 101号室', dormId: 'd003', dormName: '名古屋女子寮', roomId: 'r014', roomName: '101号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-05-20', remark: '', createdAt: '2026-02-15', updatedAt: '2026-05-20' },
  { id: 'k008', keyNumber: 'KEY-008', keyName: '名古屋女子寮 102号室', dormId: 'd003', dormName: '名古屋女子寮', roomId: 'r015', roomName: '102号室', status: 'LENT_OUT', holderName: '中村裕子', lendDate: '2026-05-05', returnDate: '', remark: '', createdAt: '2026-02-15', updatedAt: '2026-05-05' },
  { id: 'k009', keyNumber: 'KEY-009', keyName: '横浜国際寮 101号室', dormId: 'd004', dormName: '横浜国際寮', roomId: 'r020', roomName: '101号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-05-01', remark: '', createdAt: '2026-03-01', updatedAt: '2026-05-01' },
  { id: 'k010', keyNumber: 'KEY-010', keyName: '横浜国際寮 102号室', dormId: 'd004', dormName: '横浜国際寮', roomId: 'r021', roomName: '102号室', status: 'LENT_OUT', holderName: '田中健太', lendDate: '2026-04-01', returnDate: '', remark: '国際部社員', createdAt: '2026-03-01', updatedAt: '2026-04-01' },
  { id: 'k011', keyNumber: 'KEY-011', keyName: '福岡技術寮 101号室', dormId: 'd005', dormName: '福岡技術寮', roomId: 'r030', roomName: '101号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-05-12', remark: '', createdAt: '2026-03-15', updatedAt: '2026-05-12' },
  { id: 'k012', keyNumber: 'KEY-012', keyName: '札幌寮 101号室', dormId: 'd006', dormName: '札幌寮', roomId: 'r034', roomName: '101号室', status: 'IN_STOCK', holderName: '', lendDate: '', returnDate: '2026-04-10', remark: '', createdAt: '2026-04-01', updatedAt: '2026-04-10' },
]
