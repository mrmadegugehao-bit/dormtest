# 寮費管理 API

> **模块**：寮費管理
> **基础路径**：/api/fees

---

## 1. 查询寮費记录列表

**接口名称：** 查询寮費记录列表
**功能描述：** 支持关键字搜索、年月、寮、支付状态筛选的分页查询
**接口地址：** /api/fees
**请求方式：** GET

### 功能说明

分页查询寮費记录，支持按入居者/寮名关键字、费用年月、支付状态组合筛选。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（入居者/寮名/部屋号） | 山田 |
| feeMonth | string | 否 | 费用月份 | 2026-05 |
| dormId | string | 否 | 寮ID | d001 |
| paymentStatus | string | 否 | 支付状态（UNPAID/PAID/PENDING） | UNPAID |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "f001",
        "residentName": "山田太郎",
        "dormName": "東京第一寮",
        "roomName": "101号室",
        "feeMonth": "2026-05",
        "amount": 25000,
        "paymentStatus": "UNPAID",
        "billingRule": "標準料金",
        "generatedAt": "2026-05-01",
        "updatedAt": "2026-05-01"
      }
    ],
    "total": 10,
    "page": 1,
    "pageSize": 10
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 寮費记录列表 |
| data.list[].id | string | 记录ID |
| data.list[].residentName | string | 入居者姓名 |
| data.list[].dormName | string | 寮名称 |
| data.list[].roomName | string | 部屋号 |
| data.list[].feeMonth | string | 费用月份（YYYY-MM） |
| data.list[].amount | int | 应付金额（日元） |
| data.list[].paymentStatus | string | 支付状态（UNPAID/PAID/PENDING） |
| data.list[].billingRule | string | 计费规则说明 |
| data.list[].generatedAt | string | 生成日期 |
| data.list[].updatedAt | string | 更新日期 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

---

## 2. 获取寮費统计摘要

**接口名称：** 获取寮費统计摘要
**功能描述：** 获取仪表盘所需的KPI数据和图表数据
**接口地址：** /api/fees/summary
**请求方式：** GET

### 功能说明

返回仪表盘和寮費管理页面所需的统计摘要数据，包括：
- 总入居人数、空室数、当月寮費合计
- 各寮入居率（用于柱状图）
- 各月寮費趋势（用于折线图）
- 待审批数量

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant API as getFeeSummary()
    Client->>API: 无参数
    API->>API: getDashboardSummary()
    API-->>Client: {totalResidents, emptyRooms, monthlyFeeTotal, ...charts data}
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| yearMonth | string | 否 | 统计月份 | 2026-05 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "totalResidents": 56,
    "emptyRooms": 5,
    "monthlyFeeTotal": 252000,
    "dormOccupancyRates": [
      { "name": "東京第一寮", "rate": 88, "occupied": 14, "capacity": 16 }
    ],
    "monthlyFeeTrend": [
      { "month": "2026-01", "amount": 280000 }
    ],
    "pendingCheckins": 2,
    "pendingCheckouts": 2
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.totalResidents | int | 总入居人数 |
| data.emptyRooms | int | 空室总数 |
| data.monthlyFeeTotal | int | 当月寮費合计（日元） |
| data.dormOccupancyRates | array | 各寮入居率数据 |
| data.dormOccupancyRates[].name | string | 寮名称 |
| data.dormOccupancyRates[].rate | int | 入居率（%） |
| data.dormOccupancyRates[].occupied | int | 入居数 |
| data.dormOccupancyRates[].capacity | int | 定员 |
| data.monthlyFeeTrend | array | 月度寮費趋势 |
| data.monthlyFeeTrend[].month | string | 月份 |
| data.monthlyFeeTrend[].amount | int | 当月合计金额 |
| data.pendingCheckins | int | 待审批入寮数 |
| data.pendingCheckouts | int | 待审批退寮数 |
| message | string | 响应消息 |

---

## 3. 计算寮費

**接口名称：** 寮費再計算
**功能描述：** 按指定月份重新计算寮費
**接口地址：** /api/fees/calculate
**请求方式：** POST

### 功能说明

触发指定月份的寮費重新计算。**前端已加校验**：入居数据为空时禁止计算。

### 请求参数

```json
{
  "yearMonth": "2026-06",
  "dormId": "d001"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| yearMonth | string | 是 | 计算月份（YYYY-MM） |
| dormId | string | 否 | 指定寮ID（不传则全寮计算） |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "calculatedCount": 10,
    "month": "2026-06"
  },
  "message": "2026-06の寮費を再計算しました"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.calculatedCount | int | 计算记录数 |
| data.month | string | 计算月份 |
| message | string | 响应消息 |

---

## 4. 导出寮費报表

**接口名称：** 导出寮費报表
**功能描述：** 按当前筛选条件导出Excel报表
**接口地址：** /api/fees/export
**请求方式：** GET

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| feeMonth | string | 否 | 费用月份 | 2026-05 |
| dormId | string | 否 | 寮ID | d001 |
| paymentStatus | string | 否 | 支付状态 | UNPAID |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "exportUrl": "/api/fees/export/download",
    "fileName": "fees_2026-05.xlsx"
  },
  "message": "エクスポート準備完了"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.exportUrl | string | 下载链接 |
| data.fileName | string | 文件名 |
| message | string | 响应消息 |
