/**
 * 系统设置API（Mock实现）
 */
import { mockRoles, mockLogs, Role, OperationLog } from './mockData'
import { delay, filterByKeyword } from '../utils'

export type { Role, OperationLog }

export interface LogQuery {
  keyword?: string
  operator?: string
  action?: string
  startDate?: string
  endDate?: string
  page?: number
  pageSize?: number
}

// ==================== 角色权限管理 ====================

/**
 * 角色一覧取得
 */
export async function getRoles() {
  await delay()
  return { code: 200, data: { list: [...mockRoles] }, message: 'success' }
}

/**
 * 角色権限更新
 */
export async function updateRolePermissions(id: string, permissions: string[]) {
  await delay()
  const index = mockRoles.findIndex(r => r.id === id)
  if (index === -1) throw new Error('ロールが見つかりません')
  mockRoles[index].permissions = permissions
  return { code: 200, data: mockRoles[index], message: '権限を更新しました' }
}

// ==================== Excel导入 ====================

/**
 * Excelインポート
 */
export async function importExcel(formData: FormData) {
  await delay(1000)
  return { code: 200, data: { importedCount: 25, totalRows: 30, failedRows: 0 }, message: 'インポート完了：25件成功、0件失敗' }
}

// ==================== 操作日志 ====================

/**
 * 操作ログ一覧取得
 */
export async function getLogs(query: LogQuery = {}) {
  await delay()
  let list = [...mockLogs]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['operator', 'action', 'target', 'detail'])
  }
  if (query.operator) {
    list = list.filter(l => l.operator.includes(query.operator!))
  }
  if (query.action) {
    list = list.filter(l => l.action.includes(query.action!))
  }
  if (query.startDate) {
    list = list.filter(l => l.timestamp >= query.startDate!)
  }
  if (query.endDate) {
    list = list.filter(l => l.timestamp <= query.endDate! + ' 23:59:59')
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}
