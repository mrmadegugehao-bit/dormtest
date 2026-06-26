# 入寮管理 API

> **模块**：入寮管理
> **基础路径**：/api/checkins

---

## 1. 查询入寮申请列表

**接口名称：** 查询入寮申请列表
**功能描述：** 支持关键字搜索、状态和日期范围筛选的分页查询
**接口地址：** /api/checkins
**请求方式：** GET

### 功能说明

分页查询入寮申请列表，支持按申请者/寮名关键字、审批状态、希望入寮日期范围组合筛选。

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant API as getCheckins()
    Client->>API: query {keyword, status, startDate, endDate, page, pageSize}
    API->>API: filter mockCheckins
    API-->>Client: {code, data: {list, total, page, pageSize}, message}
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（申请者/寮名/备注） | 山田 |
| status | string | 否 | 状态（PENDING/APPROVED/REJECTED） | PENDING |
| startDate | string | 否 | 希望入寮日开始日期 | 2026-05-01 |
| endDate | string | 否 | 希望入寮日结束日期 | 2026-06-30 |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "ci001",
        "applicantName": "山田太郎",
        "applicantType": "JAPANESE",
        "gender": "MALE",
        "preferredDormId": "d001",
        "preferredDormName": "東京第一寮",
        "preferredDate": "2026-06-01",
        "status": "PENDING",
        "assignedRoomId": "",
        "assignedRoomName": "",
        "remarks": "希望：個室",
        "reviewComment": "",
        "createdAt": "2026-05-20",
        "updatedAt": "2026-05-20"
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
| data.list | array | 申请列表 |
| data.list[].id | string | 申请ID |
| data.list[].applicantName | string | 申请者姓名 |
| data.list[].applicantType | string | 员工类型（JAPANESE/CHINA_ASSIGNMENT） |
| data.list[].gender | string | 性别（MALE/FEMALE） |
| data.list[].preferredDormId | string | 希望寮ID |
| data.list[].preferredDormName | string | 希望寮名称 |
| data.list[].preferredDate | string | 希望入寮日 |
| data.list[].status | string | 状态（PENDING/APPROVED/REJECTED） |
| data.list[].assignedRoomId | string | 分配部屋ID |
| data.list[].assignedRoomName | string | 分配部屋名称 |
| data.list[].remarks | string | 备注 |
| data.list[].reviewComment | string | 审批意见 |
| data.list[].createdAt | string | 申请日期 |
| data.list[].updatedAt | string | 更新日期 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

---

## 2. 查询入寮申请详情

**接口名称：** 查询入寮申请详情
**功能描述：** 根据申请ID查询单个申请完整信息
**接口地址：** /api/checkins/{id}
**请求方式：** GET

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 申请ID（路径参数） | ci001 |

### 响应参数

返回单个 CheckinApplication 实体，字段同列表接口中的 list[] 元素。

---

## 3. 提交入寮申请

**接口名称：** 提交入寮申请
**功能描述：** 提交新的入寮申请，自动关联寮名称
**接口地址：** /api/checkins
**请求方式：** POST

### 功能说明

提交入寮申请，系统自动根据 preferredDormId 查找寮名称填充。新申请状态初始为 PENDING。**前端校验**：希望入寮日不能早于当天、性别需与寮类型一致。

### 请求参数

```json
{
  "applicantName": "山田太郎",
  "applicantType": "JAPANESE",
  "gender": "MALE",
  "preferredDormId": "d001",
  "preferredDate": "2026-06-15",
  "remarks": "希望：個室"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| applicantName | string | 是 | 申请者姓名 |
| applicantType | string | 是 | 员工类型（JAPANESE/CHINA_ASSIGNMENT） |
| gender | string | 是 | 性别（MALE/FEMALE） |
| preferredDormId | string | 是 | 希望寮ID |
| preferredDate | string | 是 | 希望入寮日（≥今日） |
| remarks | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "ci005",
    "applicantName": "山田太郎",
    "applicantType": "JAPANESE",
    "gender": "MALE",
    "preferredDormId": "d001",
    "preferredDormName": "東京第一寮",
    "preferredDate": "2026-06-15",
    "status": "PENDING",
    "assignedRoomId": "",
    "assignedRoomName": "",
    "remarks": "希望：個室",
    "reviewComment": "",
    "createdAt": "2026-06-06",
    "updatedAt": "2026-06-06"
  },
  "message": "申請を提出しました"
}
```

---

## 4. 审批通过

**接口名称：** 入寮申请审批通过
**功能描述：** 审批通过入寮申请，分配部屋并更新部屋/寮入住人数
**接口地址：** /api/checkins/{id}/approve
**请求方式：** PUT

### 功能说明

审批通过后系统自动：
1. 更新申请状态为 APPROVED
2. 分配指定部屋
3. 部屋 occupiedCount +1（满员则状态变为 IN_USE）
4. 寮 occupiedCount +1

### 请求参数

```json
{
  "assignedRoomId": "r008",
  "reviewComment": "205号室に配属"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| assignedRoomId | string | 是 | 分配部屋ID |
| reviewComment | string | 否 | 审批意见 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "ci001",
    "status": "APPROVED",
    "assignedRoomId": "r008",
    "assignedRoomName": "205号室",
    "reviewComment": "205号室に配属",
    "updatedAt": "2026-06-06"
  },
  "message": "申請を承認しました"
}
```

---

## 5. 审批拒绝

**接口名称：** 入寮申请审批拒绝
**功能描述：** 拒绝入寮申请，必须填写拒绝理由
**接口地址：** /api/checkins/{id}/reject
**请求方式：** PUT

### 请求参数

```json
{
  "reviewComment": "満室のため受け入れ不可"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| reviewComment | string | 是 | 拒绝理由 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "ci001",
    "status": "REJECTED",
    "reviewComment": "満室のため受け入れ不可",
    "updatedAt": "2026-06-06"
  },
  "message": "申請を却下しました"
}
```

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 申请不存在 |
