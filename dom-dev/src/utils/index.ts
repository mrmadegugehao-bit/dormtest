/**
 * 工具函数集合
 */

/**
 * 模拟网络延迟
 */
export function delay(ms: number = 300): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/**
 * 生成模拟响应数据
 */
export function mockResponse<T>(data: T, code: number = 200, message: string = 'success') {
  return { code, data, message }
}

/**
 * 生成分页响应
 */
export function mockPageResponse<T>(
  list: T[],
  page: number,
  pageSize: number,
  total?: number
) {
  const totalCount = total ?? list.length
  const start = (page - 1) * pageSize
  const pagedList = list.slice(start, start + pageSize)
  return {
    code: 200,
    data: {
      list: pagedList,
      total: totalCount,
      page,
      pageSize
    },
    message: 'success'
  }
}

/**
 * 生成UUID
 */
export function generateId(): string {
  return Date.now().toString(36) + Math.random().toString(36).substring(2, 10)
}

/**
 * 格式化日期
 */
export function formatDate(date: string | Date, format: string = 'YYYY-MM-DD'): string {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 关键词搜索过滤
 */
export function filterByKeyword<T extends Record<string, any>>(
  list: T[],
  keyword: string,
  fields: string[]
): T[] {
  if (!keyword) return list
  const kw = keyword.toLowerCase()
  return list.filter(item =>
    fields.some(field => {
      const val = item[field]
      return val != null && String(val).toLowerCase().includes(kw)
    })
  )
}
