/**
 * 寮費管理API（Mock实现）
 */
import { mockFees, mockDorms, getDashboardSummary, FeeRecord } from './mockData'
import { delay, filterByKeyword } from '../utils'

export type { FeeRecord }

export interface FeeQuery {
  keyword?: string
  feeMonth?: string
  dormId?: string
  paymentStatus?: string
  page?: number
  pageSize?: number
}

/**
 * 寮費一覧取得
 */
export async function getFees(query: FeeQuery = {}) {
  await delay()
  let list = [...mockFees]

  if (query.keyword) {
    list = filterByKeyword(list, query.keyword, ['residentName', 'dormName', 'roomName'])
  }
  if (query.feeMonth) {
    list = list.filter(f => f.feeMonth === query.feeMonth)
  }
  if (query.paymentStatus) {
    list = list.filter(f => f.paymentStatus === query.paymentStatus)
  }

  const page = query.page || 1
  const pageSize = query.pageSize || 10
  const total = list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)

  return { code: 200, data: { list: pagedList, total, page, pageSize }, message: 'success' }
}

/**
 * 寮費統計摘要
 */
export async function getFeeSummary() {
  await delay()
  return { code: 200, data: getDashboardSummary(), message: 'success' }
}

/**
 * 寮費再計算
 */
export async function calculateFees(month: string) {
  await delay(500)
  // 模拟重新计算
  return { code: 200, data: { calculatedCount: mockFees.length, month }, message: `${month}の寮費を再計算しました` }
}

/**
 * 寮費レポートエクスポート
 */
export async function exportFees(query: FeeQuery = {}) {
  await delay(500)
  // 模拟导出 - 实际上只是返回一个标记
  return { code: 200, data: { exportUrl: '/api/fees/export/download', fileName: `fees_${query.feeMonth || 'all'}.xlsx` }, message: 'エクスポート準備完了' }
}
