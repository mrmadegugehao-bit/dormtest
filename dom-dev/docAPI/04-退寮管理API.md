# 退寮管理 API

> **模块**：退寮管理
> **基础路径**：/api/checkouts

---

## 1. 查询退寮申请列表

**接口名称：** 查询退寮申请列表
**功能描述：** 支持关键字搜索、状态和日期范围筛选的分页查询
**接口地址：** /api/checkouts
**请求方式：** GET

### 功能说明

分页查询退寮申请列表，支持按申请者/寮/部屋关键字、审批状态、退寮预定日期范围组合筛选。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（申请者/寮名/部屋号/理由） | 伊藤 |
| status | string | 否 | 状态（PENDING/APPROVED/COMPLETED/REJECTED） | PENDING |
| startDate | string | 否 | 退寮日开始日期 | 2026-06-01 |
| endDate | string | 否 | 退寮日结束日期 | 2026-08-31 |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "co001",
        "residentName": "伊藤誠",
        "roomId": "r002",
        "roomName": "102号室",
        "dormId": "d001",
        "dormName": "東京第一寮",
        "plannedDate": "2026-06-30",
        "reason": "自宅購入のため",
        "status": "PENDING",
        "reviewComment": "",
        "createdAt": "2026-05-08",
        "updatedAt": "2026-05-08"
      }
    ],
    "total": 4,
    "page": 1,
    "pageSize": 10
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 退寮申请列表 |
| data.list[].id | string | 申请ID |
| data.list[].residentName | string | 入居者姓名 |
| data.list[].roomId | string | 部屋ID |
| data.list[].roomName | string | 部屋名称 |
| data.list[].dormId | string | 寮ID |
| data.list[].dormName | string | 寮名称 |
| data.list[].plannedDate | string | 退寮预定日 |
| data.list[].reason | string | 退寮理由 |
| data.list[].status | string | 状态（PENDING/APPROVED/COMPLETED/REJECTED） |
| data.list[].reviewComment | string | 审批意见 |
| data.list[].createdAt | string | 申请日期 |
| data.list[].updatedAt | string | 更新日期 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

---

## 2. 查询退寮申请详情

**接口名称：** 查询退寮申请详情
**功能描述：** 根据申请ID查询单个退寮申请完整信息
**接口地址：** /api/checkouts/{id}
**请求方式：** GET

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 申请ID（路径参数） | co001 |

### 响应参数

返回单个 CheckoutApplication 实体，字段同列表接口中的 list[] 元素。

---

## 3. 提交退寮申请

**接口名称：** 提交退寮申请
**功能描述：** 提交退寮申请，自动关联寮和部屋名称
**接口地址：** /api/checkouts
**请求方式：** POST

### 功能说明

提交退寮申请。系统自动根据 roomId/dormId 查找对应名称填充。**前端校验**：退寮预定日不能早于当天。

### 请求参数

```json
{
  "residentName": "伊藤誠",
  "roomId": "r002",
  "dormId": "d001",
  "plannedDate": "2026-07-15",
  "reason": "自宅購入のため",
  "remarks": "鍵は管理室に返却済み"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| residentName | string | 是 | 入居者姓名 |
| roomId | string | 是 | 部屋ID |
| dormId | string | 是 | 所属寮ID |
| plannedDate | string | 是 | 退寮预定日（≥今日） |
| reason | string | 是 | 退寮理由 |
| remarks | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "co005",
    "residentName": "伊藤誠",
    "roomId": "r002",
    "roomName": "102号室",
    "dormId": "d001",
    "dormName": "東京第一寮",
    "plannedDate": "2026-07-15",
    "reason": "自宅購入のため",
    "status": "PENDING",
    "reviewComment": "",
    "createdAt": "2026-06-06",
    "updatedAt": "2026-06-06"
  },
  "message": "申請を提出しました"
}
```

---

## 4. 审批退寮申请

**接口名称：** 审批退寮申请
**功能描述：** 审批通过退寮申请，必须填写审批意见
**接口地址：** /api/checkouts/{id}/approve
**请求方式：** PUT

### 请求参数

```json
{
  "reviewComment": "退寮を承認、6月末までに手続き完了のこと"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| reviewComment | string | 是 | 审批意见 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "co001",
    "status": "APPROVED",
    "reviewComment": "退寮を承認、6月末までに手続き完了のこと",
    "updatedAt": "2026-06-06"
  },
  "message": "退寮申請を承認しました"
}
```

---

## 5. 完成退寮

**接口名称：** 完成退寮处理
**功能描述：** 完成退寮，自动将部屋状态恢复为空室并更新寮入住人数
**接口地址：** /api/checkouts/{id}/complete
**请求方式：** PUT

### 功能说明

退寮完成后系统自动：
1. 更新申请状态为 COMPLETED
2. 部屋 occupiedCount -1（归零时状态变更为 EMPTY）
3. 寮 occupiedCount -1

### 请求参数

无

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "co001",
    "status": "COMPLETED",
    "reviewComment": "退寮完了",
    "updatedAt": "2026-06-06"
  },
  "message": "退寮処理が完了しました"
}
```

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 申请不存在 |
